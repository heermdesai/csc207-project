-- Splitter database setup for Supabase.

create table if not exists public.users (
  email text primary key,
  password_hash text not null,
  name text,
  created_at timestamptz not null default now()
);
-- Accounts made before names were added get a name column too (empty names fall back to the email)
alter table public.users add column if not exists name text;
do $$
begin
  if exists (select 1 from information_schema.columns
             where table_schema = 'public' and table_name = 'users' and column_name = 'password') then
    alter table public.users rename column password to password_hash;
  end if;
end $$;
-- Only hashes made by the app's PasswordHasher are accepted, so a plain password can never be saved
alter table public.users drop constraint if exists users_password_is_hashed;
alter table public.users add constraint users_password_is_hashed
  check (password_hash like 'pbkdf2$%') not valid;

create table if not exists public.groups (
  id text primary key,
  name text not null,
  join_code text not null unique,
  base_currency text not null,
  members jsonb not null default '[]'::jsonb,
  created_at timestamptz not null default now()
);
alter table public.groups add column if not exists created_at timestamptz not null default now();

create table if not exists public.expenses (
  id text primary key,
  group_id text not null references public.groups(id) on delete cascade,
  description text not null,
  payer_email text not null,
  participants jsonb not null,
  amount numeric(12, 2) not null check (amount > 0),
  currency text not null,
  date date not null,
  split text not null default 'equal',
  created_at timestamptz not null default now()
);
create index if not exists expenses_group_id on public.expenses (group_id);
-- Foreign-currency expenses: what the user typed and the rate used to convert it to the group's currency
alter table public.expenses add column if not exists original_amount numeric(12, 2);
alter table public.expenses add column if not exists original_currency text;
alter table public.expenses add column if not exists exchange_rate numeric(18, 8);

create table if not exists public.settlements (
  id text primary key,
  group_id text not null references public.groups(id) on delete cascade,
  from_email text not null,
  to_email text not null,
  amount numeric(12, 2) not null check (amount > 0),
  date date not null,
  created_at timestamptz not null default now()
);
create index if not exists settlements_group_id on public.settlements (group_id);

-- The app talks to Supabase with the publishable key (the "anon" role).
-- Row level security is on, and these policies let the app read and write its tables.
alter table public.users enable row level security;
alter table public.groups enable row level security;
alter table public.expenses enable row level security;
alter table public.settlements enable row level security;

drop policy if exists "Splitter app can read and write users" on public.users;
create policy "Splitter app can read and write users"
  on public.users for all to anon using (true) with check (true);

drop policy if exists "Splitter app can read and write groups" on public.groups;
create policy "Splitter app can read and write groups"
  on public.groups for all to anon using (true) with check (true);

drop policy if exists "Splitter app can read and write expenses" on public.expenses;
create policy "Splitter app can read and write expenses"
  on public.expenses for all to anon using (true) with check (true);

drop policy if exists "Splitter app can read and write settlements" on public.settlements;
create policy "Splitter app can read and write settlements"
  on public.settlements for all to anon using (true) with check (true);

grant select, insert, update on public.users to anon;
grant select, insert, update, delete on public.groups, public.expenses, public.settlements to anon;
