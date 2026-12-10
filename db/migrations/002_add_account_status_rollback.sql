-- Stage 14 rollback for db/migrations/002_add_account_status.sql.
-- Run only after an owner-approved backup and review.

-- Procedure:
-- 1. Run USE <target_database>; so DATABASE() points to the migrated database.
-- 2. Confirm the account_status columns exist.
-- 3. Run this script against the same database migrated by 002.
-- 4. Run the verification query at the bottom.
-- 5. Existing user rows and historical transactions are preserved.

SELECT DATABASE() AS target_schema;
SELECT COUNT(*) AS account_status_column_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'users'
  AND COLUMN_NAME = 'account_status';

ALTER TABLE users
    DROP FOREIGN KEY fk_users_reviewed_by,
    DROP INDEX idx_users_reviewed_by,
    DROP INDEX idx_users_account_status,
    DROP COLUMN review_note,
    DROP COLUMN reviewed_at,
    DROP COLUMN reviewed_by,
    DROP COLUMN account_status;

SELECT COUNT(*) AS account_status_column_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'users'
  AND COLUMN_NAME = 'account_status';

SELECT id, username, role, is_active FROM users ORDER BY id;
