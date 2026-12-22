create sequence products_seq start with 1 increment by 50;

create table products (
    id       bigint       not null primary key,
    name     varchar(255) not null,
    price    numeric(12, 2),
    stock    integer      not null,
    category varchar(50)
);
