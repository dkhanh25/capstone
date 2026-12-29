#!/usr/bin/env bash
set -Eeuo pipefail

readonly here=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
readonly deploy_user=deploy-eterate

[[ $EUID -eq 0 ]] || { echo 'Run with sudo.' >&2; exit 1; }

install_app() {
    install -d -m 0755 /srv/eterate /srv/eterate/state /srv/eterate/web /srv/eterate/web/releases
    install -d -m 0750 /etc/eterate
    install -m 0644 "$here/compose.yaml" /srv/eterate/compose.yaml
    install -m 0755 "$here/eterate-deploy" /usr/local/sbin/eterate-deploy
    install -m 0755 "$here/eterate-ssh" /usr/local/bin/eterate-ssh
    [[ -f /etc/eterate/deploy.conf ]] || install -m 0600 "$here/deploy.conf" /etc/eterate/deploy.conf
    [[ -f /etc/eterate/backend.env ]] || install -m 0600 "$here/backend.env.example" /etc/eterate/backend.env
}

install_deploy_user() {
    local public_key=$1 rule
    [[ $public_key =~ ^ssh-ed25519\ [A-Za-z0-9+/=]+(\ [A-Za-z0-9@._-]+)?$ ]] || { echo 'Expected one ssh-ed25519 public key.' >&2; exit 1; }
    id "$deploy_user" > /dev/null 2>&1 || useradd --create-home --shell /bin/bash "$deploy_user"
    usermod --password '*' "$deploy_user"
    install -d -m 0755 -o root -g root "/home/$deploy_user/.ssh"
    printf 'restrict,command="/usr/local/bin/eterate-ssh" %s\n' "$public_key" > "/home/$deploy_user/.ssh/authorized_keys"
    chmod 0644 "/home/$deploy_user/.ssh/authorized_keys"
    rule=$(mktemp)
    printf '%s ALL=(root) NOPASSWD: /usr/local/sbin/eterate-deploy\n' "$deploy_user" > "$rule"
    visudo -cqf "$rule"
    install -m 0440 "$rule" /etc/sudoers.d/eterate-deploy
    rm -f "$rule"
}

install_site() {
    local domain=$1 site=/etc/nginx/conf.d/eterate.conf backup
    [[ $domain =~ ^[a-z0-9-]+(\.[a-z0-9-]+)+$ ]] || { echo 'Invalid domain.' >&2; exit 1; }
    install -d -m 0755 /var/www/eterate-acme
    backup=$(mktemp)
    [[ ! -f $site ]] || cp "$site" "$backup"
    restore() { if [[ -s $backup ]]; then cp "$backup" "$site"; else rm -f "$site"; fi; nginx -t && systemctl reload nginx; }
    if [[ ! -f /etc/letsencrypt/live/$domain/fullchain.pem ]]; then
        sed "s/__DOMAIN__/$domain/g" "$here/nginx/eterate-http.conf" > "$site"
        nginx -t || { restore; exit 1; }
        systemctl reload nginx
        certbot certonly --webroot -w /var/www/eterate-acme -d "$domain" --non-interactive --agree-tos \
            --deploy-hook 'systemctl reload nginx' || { restore; exit 1; }
    fi
    { sed "s/__DOMAIN__/$domain/g" "$here/nginx/eterate-http.conf"; sed "s/__DOMAIN__/$domain/g" "$here/nginx/eterate-https.conf"; } > "$site"
    nginx -t || { restore; exit 1; }
    systemctl reload nginx
    rm -f "$backup"
}

configure_mail() {
    local env_file=/etc/eterate/backend.env host port from username password recipient curl_user curl_pass updated
    [[ -t 0 ]] || { echo 'Run this in an interactive terminal.' >&2; exit 1; }
    read -rp 'SMTP host [smtp.gmail.com]: ' host
    host=${host:-smtp.gmail.com}
    [[ $host =~ ^[A-Za-z0-9.-]+$ ]] || { echo 'Invalid SMTP host. Nothing changed.' >&2; exit 1; }
    read -rp 'SMTP port [587]: ' port
    port=${port:-587}
    [[ $port =~ ^[0-9]+$ ]] || { echo 'Invalid SMTP port. Nothing changed.' >&2; exit 1; }
    read -rp 'From address (e.g. no-reply@eterate.dpdns.org): ' from
    [[ $from =~ ^[A-Za-z0-9._+-]+@[A-Za-z0-9.-]+$ ]] || { echo 'Not an email address. Nothing changed.' >&2; exit 1; }
    read -rp "SMTP username [$from]: " username
    username=${username:-$from}
    [[ -n $username ]] || { echo 'SMTP username is required. Nothing changed.' >&2; exit 1; }
    read -rsp 'SMTP password (hidden while you type): ' password
    echo
    [[ $host != smtp.gmail.com ]] || password=${password//[[:space:]]/}
    [[ -n $password ]] || { echo 'SMTP password is required. Nothing changed.' >&2; exit 1; }
    read -rp "Test recipient [$from]: " recipient
    recipient=${recipient:-$from}
    [[ $recipient =~ ^[A-Za-z0-9._+-]+@[A-Za-z0-9.-]+$ ]] || { echo 'Not an email address. Nothing changed.' >&2; exit 1; }
    curl_user=${username//\\/\\\\}
    curl_user=${curl_user//\"/\\\"}
    curl_pass=${password//\\/\\\\}
    curl_pass=${curl_pass//\"/\\\"}
    printf 'From: Eterate <%s>\r\nTo: <%s>\r\nSubject: Eterate mail test\r\n\r\nThe server can send email.\r\n' "$from" "$recipient" |
        curl -sS --max-time 30 --ssl-reqd --url "smtp://${host}:${port}" --config <(printf 'user = "%s:%s"\n' "$curl_user" "$curl_pass") \
            --mail-from "$from" --mail-rcpt "$recipient" --upload-file - ||
        { echo 'The SMTP server did not accept the test email. Nothing changed.' >&2; exit 1; }
    echo "Test email sent to $recipient."
    updated=$(mktemp /etc/eterate/.backend.env.XXXXXX)
    {
        grep -vE '^MAIL_(HOST|PORT|FROM|USERNAME|PASSWORD)=' "$env_file" || true
        printf 'MAIL_HOST=%s\nMAIL_PORT=%s\nMAIL_FROM=%s\nMAIL_USERNAME=%s\nMAIL_PASSWORD=%s\n' "$host" "$port" "$from" "$username" "$password"
    } > "$updated"
    chmod 0600 "$updated"
    mv -f "$updated" "$env_file"
    /usr/local/sbin/eterate-deploy deploy "$(cat /srv/eterate/state/current)"
}

configure_ai() {
    local env_file=/etc/eterate/backend.env primary backup updated
    [[ -t 0 ]] || { echo 'Run this in an interactive terminal.' >&2; exit 1; }
    read -rsp 'AMD Token Lab key (hidden while you type): ' primary
    echo
    read -rsp 'Gemini key for the backup model (hidden while you type): ' backup
    echo
    [[ $primary =~ ^tl-[A-Za-z0-9]+$ && $backup =~ ^[A-Za-z0-9._-]{20,}$ ]] || { echo 'These do not look like the two keys. Nothing changed.' >&2; exit 1; }
    curl -fsS --max-time 30 -o /dev/null --config <(printf 'header = "Authorization: Bearer %s"\n' "$primary") \
        https://api.tokenlab.amd.com/v1/models ||
        { echo 'Token Lab did not accept the key. Nothing changed.' >&2; exit 1; }
    curl -fsS --max-time 30 -o /dev/null --config <(printf 'header = "x-goog-api-key: %s"\n' "$backup") \
        https://generativelanguage.googleapis.com/v1beta/models/gemini-helium ||
        { echo 'Google did not accept the key. Nothing changed.' >&2; exit 1; }
    updated=$(mktemp /etc/eterate/.backend.env.XXXXXX)
    { grep -vE '^(INFERENCE_LIVE|TOKENLAB_API_KEY|GEMINI_API_KEY)=' "$env_file" || true; printf 'INFERENCE_LIVE=true\nTOKENLAB_API_KEY=%s\nGEMINI_API_KEY=%s\n' "$primary" "$backup"; } > "$updated"
    chmod 0600 "$updated"
    mv -f "$updated" "$env_file"
    /usr/local/sbin/eterate-deploy deploy "$(cat /srv/eterate/state/current)"
}

case "${1:-}" in
    app) install_app ;;
    deploy-key) install_deploy_user "${2:?public key}" ;;
    site) install_site "${2:?domain}" ;;
    mail) configure_mail ;;
    ai) configure_ai ;;
    *) echo 'Usage: setup.sh app | deploy-key "<ssh-ed25519 public key>" | site <domain> | mail | ai' >&2; exit 1 ;;
esac
