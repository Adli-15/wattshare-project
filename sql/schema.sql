CREATE TABLE resident (
  resident_id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  full_name   VARCHAR2(100) NOT NULL,
  room_number VARCHAR2(10),
  is_active   NUMBER(1) DEFAULT 1 NOT NULL CHECK (is_active IN (0,1)),
  created_at  TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL
);

CREATE TABLE appliance (
  appliance_id       NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name               VARCHAR2(100) NOT NULL,
  category           VARCHAR2(50),
  owner_id           NUMBER REFERENCES resident,
  allocation_method  VARCHAR2(20) NOT NULL
    CHECK (allocation_method IN ('EQUAL','USAGE_BASED','INDIVIDUAL')),
  calc_method        VARCHAR2(20) NOT NULL
    CHECK (calc_method IN ('FIXED_DAILY','PER_CYCLE','RATED_HOURS')),
  rated_wattage      NUMBER(8,2) CHECK (rated_wattage > 0),
  daily_kwh_estimate NUMBER(8,4) CHECK (daily_kwh_estimate > 0),
  kwh_per_unit       NUMBER(8,4) CHECK (kwh_per_unit > 0),
  usage_unit         VARCHAR2(20),
  is_active          NUMBER(1) DEFAULT 1 NOT NULL CHECK (is_active IN (0,1)),
  created_at         TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
  CHECK ((allocation_method = 'INDIVIDUAL' AND owner_id IS NOT NULL)
      OR (allocation_method <> 'INDIVIDUAL' AND owner_id IS NULL)),
  CHECK (allocation_method <> 'USAGE_BASED' OR usage_unit IS NOT NULL),
  CHECK ((calc_method = 'RATED_HOURS' AND rated_wattage IS NOT NULL)
      OR (calc_method = 'FIXED_DAILY' AND daily_kwh_estimate IS NOT NULL)
      OR (calc_method = 'PER_CYCLE' AND kwh_per_unit IS NOT NULL))
);

CREATE TABLE usage_log (
  log_id       NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  appliance_id NUMBER NOT NULL REFERENCES appliance,
  resident_id  NUMBER NOT NULL REFERENCES resident,
  usage_date   DATE NOT NULL,
  quantity     NUMBER(10,2) NOT NULL CHECK (quantity > 0),
  is_deleted   NUMBER(1) DEFAULT 0 NOT NULL CHECK (is_deleted IN (0,1)),
  created_at   TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL
);

CREATE TABLE bill_period (
  period_id    NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  start_date   DATE NOT NULL,
  end_date     DATE NOT NULL,
  status       VARCHAR2(12) DEFAULT 'OPEN' NOT NULL
    CHECK (status IN ('OPEN','PROCESSING','FINALIZED')),
  actual_kwh   NUMBER(12,4) CHECK (actual_kwh > 0),
  total_amount NUMBER(10,2) CHECK (total_amount >= 0),
  scale_factor NUMBER(12,8),
  residual_kwh NUMBER(12,4),
  is_deleted   NUMBER(1) DEFAULT 0 NOT NULL CHECK (is_deleted IN (0,1)),
  CHECK (end_date >= start_date),
  CHECK (status <> 'FINALIZED'
      OR (actual_kwh IS NOT NULL AND total_amount IS NOT NULL))
);

CREATE TABLE energy_record (
  appliance_id NUMBER NOT NULL REFERENCES appliance,
  period_id    NUMBER NOT NULL REFERENCES bill_period,
  quantity     NUMBER(10,2) NOT NULL CHECK (quantity >= 0),
  PRIMARY KEY (appliance_id, period_id)
);

CREATE TABLE bill_summary (
  period_id   NUMBER NOT NULL REFERENCES bill_period,
  resident_id NUMBER NOT NULL REFERENCES resident,
  final_kwh   NUMBER(12,4),
  amount_due  NUMBER(10,2),
  PRIMARY KEY (period_id, resident_id)
);

CREATE TABLE allocation (
  period_id    NUMBER NOT NULL,
  appliance_id NUMBER NOT NULL REFERENCES appliance,
  resident_id  NUMBER NOT NULL,
  method       VARCHAR2(20) NOT NULL
    CHECK (method IN ('EQUAL','USAGE_BASED','INDIVIDUAL')),
  total_kwh    NUMBER(12,4) NOT NULL,
  usage_qty    NUMBER(10,2),
  raw_kwh      NUMBER(12,4) NOT NULL,
  adjusted_kwh NUMBER(12,4) NOT NULL,
  PRIMARY KEY (period_id, appliance_id, resident_id),
  FOREIGN KEY (period_id, resident_id) REFERENCES bill_summary
);