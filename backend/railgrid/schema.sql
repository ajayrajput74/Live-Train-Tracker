CREATE TABLE IF NOT EXISTS railgrid_observations (
 train TEXT NOT NULL, run_date TEXT NOT NULL, from_station TEXT NOT NULL, to_station TEXT NOT NULL,
 state TEXT NOT NULL CHECK(state IN ('moving','stopped','unknown')),
 observed_at INTEGER NOT NULL, source TEXT NOT NULL,
 PRIMARY KEY(train,run_date)
);
CREATE INDEX IF NOT EXISTS railgrid_section ON railgrid_observations(from_station,to_station,observed_at);
