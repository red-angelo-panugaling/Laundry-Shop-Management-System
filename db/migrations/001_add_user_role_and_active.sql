-- DRAFT ONLY — NOT EXECUTED.
-- Do not uncomment the schema changes until an owner confirms a role for every
-- existing user ID and confirms that at least one account is ADMIN.
-- No role is inferred from usernames or seed-data comments.

-- Read-only preflight (safe to run before approval):
SELECT VERSION() AS mysql_version;
SELECT id, username, created_at FROM laundry_shop.users ORDER BY id;

-- After roles are confirmed and the database backup is verified, apply the
-- following additive schema change:
-- ALTER TABLE laundry_shop.users
--     ADD COLUMN role ENUM('ADMIN', 'STAFF') NULL,
--     ADD COLUMN is_active TINYINT(1) NOT NULL DEFAULT 1;

-- Assign every existing account explicitly by confirmed ID. These are examples
-- only; replace the placeholders with the owner-confirmed complete mapping:
-- UPDATE laundry_shop.users SET role = 'ADMIN' WHERE id = <confirmed_admin_id>;
-- UPDATE laundry_shop.users SET role = 'STAFF' WHERE id = <confirmed_staff_id>;

-- Required checks before making role mandatory:
-- SELECT id, username, role, is_active FROM laundry_shop.users ORDER BY id;
-- SELECT COUNT(*) AS unassigned_users
--   FROM laundry_shop.users WHERE role IS NULL;
-- SELECT COUNT(*) AS confirmed_admins
--   FROM laundry_shop.users WHERE role = 'ADMIN' AND is_active = 1;
-- Do not continue unless unassigned_users = 0 and confirmed_admins >= 1.

-- After the checks pass, enforce the role requirement:
-- ALTER TABLE laundry_shop.users
--     MODIFY COLUMN role ENUM('ADMIN', 'STAFF') NOT NULL;
