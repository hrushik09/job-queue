create table job_queue (
    id bigint generated always as identity,

    constraint pk_job_queue primary key (id)
);
