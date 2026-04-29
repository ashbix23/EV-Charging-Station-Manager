INSERT INTO chargers (id, station_name, location, connector_type, max_kw, status, created_at)
VALUES
  (1001, 'Market Street Hub', 'San Francisco, CA', 'CCS', 150.00, 'AVAILABLE', CURRENT_TIMESTAMP),
  (1002, 'Downtown Garage', 'San Jose, CA', 'NACS', 250.00, 'AVAILABLE', CURRENT_TIMESTAMP),
  (1003, 'Airport Long-Term Lot', 'Oakland, CA', 'CHADEMO', 50.00, 'OFFLINE', CURRENT_TIMESTAMP);
