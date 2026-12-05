-- Review first; execute only on the intended application schema.
-- Preserves legacy student_id values and all user/booking/wallet data.
-- Set search_path explicitly before running this script.
SELECT current_schema();
SELECT indexname, indexdef FROM pg_indexes
 WHERE schemaname=current_schema() AND tablename='users';
BEGIN;
SET LOCAL lock_timeout = '5s';
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_verified_student;
DROP INDEX IF EXISTS users_verified_student;
ALTER TABLE users ALTER COLUMN student_id DROP NOT NULL;
ALTER TABLE users ALTER COLUMN student_id DROP DEFAULT;
COMMIT;
-- Verify: no users_verified_student index remains in the selected schema.
