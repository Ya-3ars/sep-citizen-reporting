-- DEFECT previously appeared as Schaden. Preserve that meaning in existing data.
ALTER TABLE report DROP CONSTRAINT report_category_valid;
-- Older Hibernate-created installations have this additional enum constraint.
ALTER TABLE report DROP CONSTRAINT IF EXISTS report_category_check;
ALTER TABLE report ADD CONSTRAINT report_category_valid
    CHECK (category IN ('DEFECT','DAMAGE','POLLUTION','PARKING'));
UPDATE report SET category='DAMAGE' WHERE category='DEFECT';

CREATE TABLE report_reservation (
    client_request_id UUID PRIMARY KEY,
    report_id BIGINT NOT NULL UNIQUE,
    submitted BOOLEAN NOT NULL DEFAULT FALSE,
    reserved_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
-- Deliberately no cascading FK: deleted reports must not make an ID reusable.
INSERT INTO report_reservation(client_request_id,report_id,submitted)
    SELECT client_request_id,id,TRUE FROM report;
