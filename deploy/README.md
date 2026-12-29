# Eterate deployment

One Oracle VM runs the backend in Docker Compose behind the nginx already on that machine. The same nginx serves the frontend as static files, so both share one origin. PostgreSQL is on Neon. Decision: [D40](../docs/decisions/d40.md). Other products share this VM, so nothing here touches their users, ports or files.

## How a release works

1. A push to `main` that changes `backend/` or `contracts/` starts [deploy.yml](../.github/workflows/deploy.yml). It runs the backend tests, then puts the tested jar into an `arm64` image tagged with the commit in GitHub Packages. The Java base image is pinned by digest in `backend/Dockerfile`; update the digest on purpose, not automatically.
2. GitHub connects to the VM and asks for one exact image digest.
3. `eterate-deploy` starts it, waits for the health check, then expects readiness `200` and `401` from `/api/v1/sessions/current`. If any of this fails, it restores the previous version and the workflow turns red.

The backend is down for roughly 15 seconds while it restarts. A database migration is never rolled back, so add columns first and remove them in a later release.

The frontend is released separately and never restarts the backend:

1. A push to `main` that changes `frontend/` or `contracts/` starts [deploy-frontend.yml](../.github/workflows/deploy-frontend.yml). It runs the frontend checks, then puts the tested `dist/client` into an image that holds only those files.
2. `eterate-deploy deploy-web` unpacks that image into its own folder and switches a link, so visitors never see a half-copied site.
3. The previous release stays on disk. A tab opened before the switch can still load its old scripts, and `rollback-web` goes back at once.

The page contains two small inline scripts from TanStack Start. nginx gives every script tag a fresh nonce per request, because the Content-Security-Policy blocks inline scripts without one.

## What is on the VM

| Path | Purpose |
| --- | --- |
| `/srv/eterate/compose.yaml` | Container definition, listening on `127.0.0.1:8080` only |
| `/srv/eterate/state/` | Digests of the current and previous version |
| `/srv/eterate/web/` | Website releases, with links to the current and previous one |
| `/etc/eterate/backend.env` | Database and email credentials, readable by root only |
| `/etc/eterate/deploy.conf` | Image repository |
| `/usr/local/sbin/eterate-deploy` | Deploy, roll back and status for both parts |
| `/var/log/eterate-deploy.log` | Deployment log. Never copied to GitHub, because the repository is public |

The GitHub key belongs to `deploy-eterate`. It can only run `deploy sha256:<digest>`, `deploy-web sha256:<digest>`, `rollback`, `rollback-web` and `status`. It opens no shell and cannot reach the other products. CI cannot change files in this folder on the VM; an administrator applies them.

## Set up or update the VM

Copy this folder to the VM, then run there. Every command can be repeated.

```bash
sudo bash deploy/setup.sh app
sudo bash deploy/setup.sh deploy-key "ssh-ed25519 AAAA... eterate-github-actions"
sudo nano /etc/eterate/backend.env
sudo bash deploy/setup.sh site eterate.dpdns.org
```

Run `site` only after the domain points to the VM, with the Cloudflare record set to DNS only. It requests the certificate and restores the previous nginx file if anything fails.

`FLYWAY_URL` uses Neon's direct address. `DATABASE_URL` may use the pooled one. Both start with `jdbc:postgresql://` and need `sslmode=require`.

## Turn on email

The recommended option on a Pay-As-You-Go Oracle Cloud account is **OCI Email Delivery** (the first 3,000 emails per month are free, billed at $0.085 per 1,000 emails after that). In the same OCI region as the VM:

1. Create an **Email Domain** for `eterate.dpdns.org`.
2. Generate **DKIM** and add its `CNAME` record in Cloudflare DNS as **DNS only** (grey cloud). Also add the **SPF** `TXT` record shown by OCI and a basic **DMARC** record (`_dmarc.eterate.dpdns.org` → `TXT` `v=DMARC1; p=none;`).
3. Create an **Approved Sender** such as `no-reply@eterate.dpdns.org`.
4. Under **IAM → Users → (your user) → SMTP Credentials**, generate a username (`ocid1.user...`) and password.

`MAIL_FROM` is stored separately from `MAIL_USERNAME` so SMTP relays with non-email usernames work cleanly (when `MAIL_FROM` is omitted, the backend still falls back to `MAIL_USERNAME`). A dedicated Gmail account with two-step verification and an [app password](https://myaccount.google.com/apppasswords) also works.

Copy this folder to the VM and run this in an interactive terminal:

```bash
sudo bash deploy/setup.sh mail
```

It asks for the SMTP host, port (`587` with STARTTLS), `From` address, username, password, and a test recipient (enter a real inbox when `From` is `no-reply@...`), sends a test email, and only then saves the values and restarts the backend. Nothing changes if the SMTP server refuses. Run it again to rotate credentials. To stop sending, delete the SMTP credential in OCI (or revoke the app password at Google).

## Turn on the live models

```bash
sudo bash deploy/setup.sh ai
```

It asks for the AMD Token Lab key and the Gemini key without showing them, checks both with their provider, then saves them and restarts the backend. To return to simulated results, set `INFERENCE_LIVE=false` in `/etc/eterate/backend.env` and run `sudo eterate-deploy deploy "$(cat /srv/eterate/state/current)"`. The Token Lab key from 2026-12-28 stops working after 30 days unless it is extended.

## Set up GitHub

A collaborator can add these under Settings → Secrets and variables → Actions.

| Where | Name | Value |
| --- | --- | --- |
| Repository secret | `DEPLOY_SSH_KEY` | Private key of `deploy-eterate` |
| Repository secret | `DEPLOY_HOST` | IP address of the VM |
| Repository secret | `DEPLOY_HOST_KEY` | `ssh-ed25519 ...` from `/etc/ssh/ssh_host_ed25519_key.pub` |
| Repository secret | `SITE_URL` | `https://eterate.dpdns.org` |
| Repository variable | `DEPLOY_ENABLED` | `true` when everything above is ready |
| Repository variable | `DEPLOY_WEB_ENABLED` | `true` when the VM can serve the frontend |

GitHub creates the `production` environment on the first deployment. If the VM cannot pull the first image, the repository owner makes the `eterate-backend` package public.

## Turn on the frontend

1. Copy this folder to the VM again and run `sudo bash deploy/setup.sh app`, then `sudo bash deploy/setup.sh site eterate.dpdns.org`. The site answers `404` outside `/api/` until the first release.
2. Merge a frontend change, or run the Deploy frontend workflow by hand, so the `eterate-frontend` package exists. The repository owner then makes that package public.
3. Set `DEPLOY_WEB_ENABLED` to `true` and run the workflow again.

## Daily use

```bash
ssh ubuntu@<vm> sudo eterate-deploy status
ssh ubuntu@<vm> sudo eterate-deploy rollback
ssh ubuntu@<vm> sudo eterate-deploy rollback-web
ssh ubuntu@<vm> sudo docker logs --tail 100 eterate-backend-1
```

## Not covered yet

Database backups belong to BE-43.
