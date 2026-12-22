create table job_queue (
    id bigint generated always as identity,
    job_type text not null,
    job_payload jsonb not null,

    constraint pk_job_queue primary key (id),
    constraint ck_job_queue_job_type_range check (length(job_type) between 1 and 36)
);
