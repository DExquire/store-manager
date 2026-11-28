create table stores (
    id              bigserial primary key,
    name            varchar(120)  not null,
    city            varchar(120)  not null,
    address         varchar(200),
    manager         varchar(120),
    status          varchar(20)   not null default 'OPEN',
    employees       integer       not null default 0,
    monthly_revenue numeric(14, 2) not null default 0
);

create index idx_stores_city on stores (city);
