-- ============================================================
-- Rwanda Government ERP - Database Trigger (Task 6)
-- Purpose: Auto-generate salary notification messages when
--          a payslip status is updated to 'PAID'
-- Run this script manually after the application has created
-- the tables (after first startup with ddl-auto=update/create)
-- ============================================================

-- -------------------------------------------------------
-- TRIGGER FUNCTION: Generates message on payslip approval
-- -------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_generate_payslip_message()
RETURNS TRIGGER AS $$
DECLARE
    v_first_name    VARCHAR;
    v_last_name     VARCHAR;
    v_employee_code VARCHAR;
    v_month_name    TEXT;
    v_message       TEXT;
    v_institution   TEXT := 'Government of Rwanda';
BEGIN
    -- Only fire when status changes from PENDING -> PAID
    IF NEW.status = 'PAID' AND OLD.status = 'PENDING' THEN

        -- Fetch employee details
        SELECT e.first_name, e.last_name, e.code
          INTO v_first_name, v_last_name, v_employee_code
          FROM employees e
         WHERE e.id = NEW.employee_id;

        -- Build month name
        v_month_name := TO_CHAR(TO_DATE(NEW.month::TEXT, 'MM'), 'Month');
        -- Remove trailing spaces from TO_CHAR
        v_month_name := TRIM(v_month_name);

        -- Compose the notification message
        v_message := 'Dear ' || v_first_name ||
                     ' Your salary of ' || v_month_name || '/' || NEW.year::TEXT ||
                     ' from ' || v_institution ||
                     ' ' || TO_CHAR(NEW.net_salary, 'FM999,999,999.00') || ' FRW' ||
                     ' has been credited to your ' || v_employee_code ||
                     ' account Successfully.';

        -- Insert into messages table
        INSERT INTO messages (employee_id, message, month, year, sent_at)
        VALUES (NEW.employee_id, v_message, NEW.month, NEW.year, NOW());

        RAISE NOTICE 'Salary message generated for employee % (%)', v_employee_code, NEW.employee_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;


-- -------------------------------------------------------
-- TRIGGER: Fires AFTER each row UPDATE on payslips
-- -------------------------------------------------------
DROP TRIGGER IF EXISTS trg_payslip_approval ON payslips;

CREATE TRIGGER trg_payslip_approval
    AFTER UPDATE ON payslips
    FOR EACH ROW
    EXECUTE FUNCTION fn_generate_payslip_message();


-- -------------------------------------------------------
-- STORED PROCEDURE: Approve all payslips for a month/year
-- (Alternative to calling the REST API)
-- Usage: CALL sp_approve_payroll(6, 2025);
-- -------------------------------------------------------
CREATE OR REPLACE PROCEDURE sp_approve_payroll(
    p_month INT,
    p_year  INT
)
LANGUAGE plpgsql AS $$
DECLARE
    v_count INT;
BEGIN
    SELECT COUNT(*) INTO v_count
      FROM payslips
     WHERE month = p_month AND year = p_year AND status = 'PENDING';

    IF v_count = 0 THEN
        RAISE EXCEPTION 'No pending payslips found for %/%. Payroll may not have been processed yet.',
            p_month, p_year;
    END IF;

    UPDATE payslips
       SET status = 'PAID', updated_at = NOW()
     WHERE month = p_month
       AND year  = p_year
       AND status = 'PENDING';

    RAISE NOTICE 'Approved % payslip(s) for %/%', v_count, p_month, p_year;
END;
$$;


-- -------------------------------------------------------
-- VIEW: Payroll summary per month/year
-- -------------------------------------------------------
CREATE OR REPLACE VIEW v_payroll_summary AS
SELECT
    p.month,
    p.year,
    COUNT(*)                                AS total_employees,
    SUM(p.gross_salary)                     AS total_gross,
    SUM(p.employee_tax + p.pension + p.medical_insurance + p.others) AS total_deductions,
    SUM(p.net_salary)                       AS total_net,
    p.status
FROM payslips p
GROUP BY p.month, p.year, p.status
ORDER BY p.year DESC, p.month DESC;


-- -------------------------------------------------------
-- VIEW: Full payslip detail (joins employee name)
-- -------------------------------------------------------
CREATE OR REPLACE VIEW v_payslip_detail AS
SELECT
    p.id,
    e.code                      AS employee_code,
    e.first_name || ' ' || e.last_name AS employee_name,
    p.month,
    p.year,
    p.base_salary,
    p.house_amount,
    p.transport_amount,
    p.gross_salary,
    p.employee_tax,
    p.pension,
    p.medical_insurance,
    p.others,
    (p.employee_tax + p.pension + p.medical_insurance + p.others) AS total_deductions,
    p.net_salary,
    p.status,
    p.created_at
FROM payslips p
JOIN employees e ON e.id = p.employee_id
ORDER BY p.year DESC, p.month DESC;
