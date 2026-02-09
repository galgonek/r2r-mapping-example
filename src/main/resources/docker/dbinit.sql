create schema uuid;
create schema pgcrypto;
create schema sparql;

create extension "uuid-ossp" with schema uuid;
create extension "pgcrypto" with schema pgcrypto;
create extension "pgsparql";

create schema example;


create function example.twointiri(par1 in integer, par2 in integer) returns varchar language sql as
$$
  select 'http://example.com/iri/general/' || par1 || '_' || par2;
$$
immutable parallel safe;


create function example.twointiri_inv1(iri in varchar) returns integer language sql as
$$
  select substring(split_part(iri, '_', 1), 32)::integer;
$$
immutable parallel safe;


create function example.twointiri_inv2(iri in varchar) returns integer language sql as
$$
  select split_part(iri, '_', 2)::integer;
$$
immutable parallel safe;


create table example.iri_map
(
  id int not null,
  iri varchar unique not null,
  primary key(id)
);


create table example.iri_list
(
  iri varchar not null,
  primary key(iri)
);


create table example.data
(
  id int not null,
  label varchar,
  primary key(id)
);


create function example.range_table(
  p_start numeric,
  p_stop  numeric,
  p_step  numeric
)
returns table (
  row_no bigint,
  value  numeric
)
language sql stable as
$$
  select
    row_number() over (order by s) as row_no,
    s as value
  from generate_series(p_start, p_stop, p_step) as s;
$$;
