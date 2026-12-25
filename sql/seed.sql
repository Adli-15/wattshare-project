INSERT INTO resident (full_name, is_admin) VALUES ('Ali',1), ('Ahmad',0), ('Siti',0);

INSERT INTO appliance (name, owner_id, allocation_method, calc_method,
  rated_wattage, daily_kwh_estimate, kwh_per_unit, usage_unit)
VALUES ('Fridge', NULL, 'EQUAL', 'FIXED_DAILY', NULL, 1, NULL, NULL),
       ('Fan', NULL, 'USAGE_BASED', 'RATED_HOURS', 60, NULL, NULL, 'hours'),
       ('Washer', NULL, 'USAGE_BASED', 'PER_CYCLE', NULL, NULL, 0.5, 'cycles'),
       ('Ali PC', 1, 'INDIVIDUAL', 'RATED_HOURS', 200, NULL, NULL, NULL);

INSERT INTO bill_period (start_date, end_date, actual_kwh, total_amount)
VALUES (DATE '2026-11-01', DATE '2026-11-30', 80, 48);

INSERT INTO bill_summary (period_id, resident_id) VALUES (1,1), (1,2), (1,3);
INSERT INTO energy_record VALUES (2,1,200), (4,1,100);
INSERT INTO usage_log (appliance_id, resident_id, usage_date, quantity)
VALUES (2,1,DATE '2026-11-05',30), (2,2,DATE '2026-11-05',60),
       (2,3,DATE '2026-11-05',10), (3,1,DATE '2026-11-06',4),
       (3,2,DATE '2026-11-06',2);
COMMIT;