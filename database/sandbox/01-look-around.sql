-- 01: Look around the database, the way you would in SSMS's Object Explorer.
-- Run:  psql service=who-am-i--local -f database/sandbox/01-look-around.sql
-- Read-only: changes nothing.

-- Lines starting with a backslash are psql commands, not SQL (like SSMS's menus, or sp_help).
\echo '== Schemas (T-SQL: sys.schemas). auth holds everything the application owns.'
\dn

\echo '== Tables in auth (T-SQL: sys.tables)'
\dt auth.*

\echo '== One table in detail: columns, primary key, constraints (T-SQL: sp_help app_user)'
\d auth.app_user

\echo '== Functions in auth (T-SQL: sys.procedures)'
\df auth.*

\echo '== A function''s source (T-SQL: sp_helptext)'
\sf auth.app_user_find_by_id

\echo '== What Flyway has run, in order. It reads this table to decide what is new.'
SELECT installed_rank, version, description, type, checksum, success
FROM auth.flyway_schema_history
ORDER BY installed_rank;
