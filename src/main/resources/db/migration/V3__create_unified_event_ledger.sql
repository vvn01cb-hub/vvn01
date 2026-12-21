create table if not exists scam_integration_event (
  event_id varchar(128) primary key,
  case_id varchar(128) not null,
  trace_id varchar(128) not null,
  event_type varchar(64) not null,
  channel varchar(64) not null,
  source varchar(128) not null,
  occurred_at timestamp not null,
  details text
);

create index if not exists idx_scam_event_case_time
  on scam_integration_event(case_id, occurred_at);

create index if not exists idx_scam_event_trace_time
  on scam_integration_event(trace_id, occurred_at);
