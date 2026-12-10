-- Stage 14: account status and registration decision metadata.
-- NOT EXECUTED AUTOMATICALLY. Run only after an owner-approved backup and review.

-- Procedure:
-- 1. Back up the target database.
-- 2. Run USE <target_database>; so DATABASE() points to the approved target.
-- 3. Run the preflight queries below and confirm account_status is absent.
-- 4. Run this script against the approved target schema.
-- 5. Run the verification queries at the bottom.
-- 6. If rollback is required, run db/migrations/002_add_account_status_rollback.sql
--    from the same USE database. Rollback removes status metadata only.

SELECT VERSION() AS mysql_version, DATABASE() AS target_schema;
SELECT COUNT(*) AS existing_users FROM users;
SELECT id, username, role, is_active FROM users ORDER BY id;

SELECT COUNT(*) AS account_status_column_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'users'
  AND COLUMN_NAME = 'account_status';

ALTER TABLE users
    ADD COLUMN account_status ENUM('PENDING', 'ACTIVE', 'REJECTED', 'DEACTIVATED')
        NOT NULL DEFAULT 'ACTIVE' AFTER is_active,
    ADD COLUMN reviewed_by INT NULL AFTER account_status,
    ADD COLUMN reviewed_at TIMESTAMP NULL DEFAULT NULL AFTER reviewed_by,
    ADD COLUMN review_note VARCHAR(255) NULL AFTER reviewed_at,
    ADD INDEX idx_users_account_status (account_status),
    ADD INDEX idx_users_reviewed_by (reviewed_by),
    ADD CONSTRAINT fk_users_reviewed_by
        FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL;

UPDATE users
SET account_status = CASE
        WHEN is_active = 1 THEN 'ACTIVE'
        ELSE 'DEACTIVATED'
    END;

UPDATE users
SET is_active = CASE
        WHEN account_status = 'ACTIVE' THEN 1
        ELSE 0
    END;

SELECT account_status, COUNT(*) AS users_count
FROM users
GROUP BY account_status
ORDER BY account_status;

SELECT id, username, role, is_active, account_status, reviewed_by, reviewed_at, review_note
FROM users
ORDER BY id;
