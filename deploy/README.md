# Eterate deployment

One Oracle VM runs the backend in Docker Compose behind the nginx already on that machine. PostgreSQL is on Neon. Decision: [D40](../docs/decisions/d40.md). Other products share this VM, so nothing here touches their users, ports or files.

## How a release works

1. A push to `main` that changes `backend/` or `contracts/` starts [deploy.yml](../.github/workflows/deploy.yml). It runs the backend tests, then puts the tested jar into an `arm64` image tagged with the commit in GitHub Packages. The Java base image is pinned by digest in `backend/Dockerfile`; update the digest on purpose, not automatically.
2. GitHub connects to the VM and asks for one exact image digest.
3. `eterate-deploy` starts it, waits for the health check, then expects readiness `200` and `401` from `/api/v1/sessions/current`. If any of this fails, it restores the previous version and the workflow turns red.

The backend is down for roughly 15 seconds while it restarts. A database migration is never rolled back, so add columns first and remove them in a later release.

## What is on the VM

| Path | Purpose |
| --- | --- |
| `/srv/eterate/compose.yaml` | Container definition, listening on `127.0.0.1:8080` only |
| `/srv/eterate/state/` | Digests of the current and previous version |
| `/etc/eterate/backend.env` | Database credentials, readable by root only |
| `/etc/eterate/deploy.conf` | Image repository |
| `/usr/local/sbin/eterate-deploy` | Deploy, roll back, status |
| `/var/log/eterate-deploy.log` | Deployment log. Never copied to GitHub, because the repository is public |

The GitHub key belongs to `deploy-eterate`. It can only run `deploy sha256:<digest>`, `rollback` and `status`. It opens no shell and cannot reach the other products. CI cannot change files in this folder on the VM; an administrator applies them.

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

## Set up GitHub

A collaborator can add these under Settings → Secrets and variables → Actions.

| Where | Name | Value |
| --- | --- | --- |
| Repository secret | `DEPLOY_SSH_KEY` | Private key of `deploy-eterate` |
| Repository secret | `DEPLOY_HOST` | IP address of the VM |
| Repository secret | `DEPLOY_HOST_KEY` | `ssh-ed25519 ...` from `/etc/ssh/ssh_host_ed25519_key.pub` |
| Repository secret | `SITE_URL` | `https://eterate.dpdns.org` |
| Repository variable | `DEPLOY_ENABLED` | `true` when everything above is ready |

GitHub creates the `production` environment on the first deployment. If the VM cannot pull the first image, the repository owner makes the `eterate-backend` package public.

## Daily use

```bash
ssh ubuntu@<vm> sudo eterate-deploy status
ssh ubuntu@<vm> sudo eterate-deploy rollback
ssh ubuntu@<vm> sudo docker logs --tail 100 eterate-backend-1
```

## Not covered yet

The frontend is not in the repository, so nginx answers `404` outside `/api/`. Database backups belong to BE-43.
