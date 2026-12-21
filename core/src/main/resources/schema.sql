create table job_queue (
    id bigint generated always as identity,
    job_type text not null,
    status text not null,
    job_payload jsonb not null,
    created_at timestamptz not null default now(),

    constraint pk_job_queue primary key (id),
    constraint ck_job_queue_status check (status in ('PENDING', 'IN_PROGRESS', 'FAILED', 'DONE'))
);
