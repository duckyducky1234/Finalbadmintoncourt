# Remove Student ID requirement
Do not run automatically on production. Back up and inspect the intended Neon branch/database/schema first.
Set search_path to the application schema (for example ducky_booking), then inspect the SELECT results in 005_remove_student_requirement.sql before executing its BEGIN/COMMIT block.
The script drops only the old Student ID uniqueness constraint/index, NOT NULL and default. It preserves the nullable student_id column and existing values, users, pending OTP records, bookings and wallet history.
New application SQL does not read or write this legacy column. Fresh installations retain it for legacy compatibility but do not create users_verified_student.
If another custom constraint involves student_id, inspect it manually before applying; do not drop unrelated constraints.
Email providers are unchanged: EMAIL_PROVIDER=BREVO selects HTTPS; EMAIL_PROVIDER=SMTP selects the existing SMTP sender as an operational fallback. No automatic failover or credentials were added.
After migration: register Gmail/Outlook/Yahoo accounts without Student ID, verify OTP, resume a pending account with its original password, resend after cooldown, reject duplicates, and inspect User/Admin tickets and wallet pages.
