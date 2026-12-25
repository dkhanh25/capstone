create index ix_job_live on job (kind, available_at, id) where state in ('ready', 'claimed');
