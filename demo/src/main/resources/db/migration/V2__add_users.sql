create table users (
    id bigint generated always as identity,
    first_name text not null,
    last_name text not null,
    email text not null,
    address text not null,

    constraint pk_users primary key (id)
);
