create table if not exists scam_cases (
  case_id varchar(128) primary key,
  payload text not null,
  created_at timestamp not null default current_timestamp,
  updated_at timestamp not null default current_timestamp
);
create index if not exists idx_scam_cases_updated_at on scam_cases(updated_at);
