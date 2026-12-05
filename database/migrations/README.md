# Remove Student ID requirement
Do not run automatically on production. Back up and inspect the intended Neon branch/database/schema first.
Set search_path to the application schema (for example ducky_booking), then inspect the SELECT results in 005_remove_student_requirement.sql before executing its BEGIN/COMMIT block.
The script drops only the old Student ID uniqueness constraint/index, NOT NULL and default. It preserves the nullable student_id column and existing values, users, pending OTP records, bookings and wallet history.
New application SQL does not read or write this legacy column. Fresh installations retain it for legacy compatibility but do not create users_verified_student.
If another custom constraint involves student_id, inspect it manually before applying; do not drop unrelated constraints.
Email providers are unchanged: EMAIL_PROVIDER=BREVO selects HTTPS; EMAIL_PROVIDER=SMTP selects the existing SMTP sender as an operational fallback. The password-reset update adds optional SMTP_FALLBACK_ENABLED=true for automatic fallback; its default is false. No credentials were added.
After migration: register Gmail/Outlook/Yahoo accounts without Student ID, verify OTP, resume a pending account with its original password, resend after cooldown, reject duplicates, and inspect User/Admin tickets and wallet pages.

# Password reset (006)
Run preflight SELECTs in 006_password_reset.sql first, with search_path set to the application's DATABASE_SCHEMA. Run its BEGIN/COMMIT block only after reviewing the branch, database and schema. No application startup executes migrations automatically.

Adds users.auth_version (existing users start at 0), password_resets and password_reset_limits with expiry indexes. Does not alter existing passwords, roles, verification flags, student data, balances, bookings, registration OTPs or transactions. Re-running the migration is safe for the expected schema.

Deploy the application only after applying this migration. Old sessions lacking authVersion will need to log in again. A reset increments only that USER's version. ADMIN cannot use reset. No production migration or deployment was performed by this change.

The normal cleanup job removes expired reset state and rate buckets idle for more than one day. It does not delete user accounts. See README.md for provider configuration, reverse-proxy IP handling and manual acceptance checks.
