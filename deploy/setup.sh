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

case "${1:-}" in
    app) install_app ;;
    deploy-key) install_deploy_user "${2:?public key}" ;;
    site) install_site "${2:?domain}" ;;
    *) echo 'Usage: setup.sh app | deploy-key "<ssh-ed25519 public key>" | site <domain>' >&2; exit 1 ;;
esac
