-- 02: Create, call and drop functions in a schema of your own.
-- Run:  psql service=who-am-i--local -f database/sandbox/02-your-first-function.sql
-- Everything goes into a "sandbox" schema, which Flyway never touches, and is dropped at the end.

CREATE SCHEMA IF NOT EXISTS sandbox;

-- The smallest possible function. IMMUTABLE: the same input always gives the same output,
-- and it reads no tables.
-- T-SQL: CREATE FUNCTION dbo.Greet (@Name nvarchar(100)) RETURNS nvarchar(110) AS BEGIN ... END
CREATE OR REPLACE FUNCTION sandbox.greet(p_name text)
    RETURNS text
    LANGUAGE sql
    IMMUTABLE
AS $$
    SELECT 'Hello, ' || p_name;
$$;

\echo '== Calling it. There is no EXEC: a function is called inside a query.'
SELECT sandbox.greet('Johnny');

-- Two copies of app_user_find_by_id that differ only in volatility, to see what the planner
-- does with each. They read the real table, so they need a row to find.
CREATE OR REPLACE FUNCTION sandbox.find_stable(p_id uuid)
    RETURNS TABLE (id uuid, email_address varchar(100))
    LANGUAGE sql
    STABLE
AS $$
    SELECT u.id, u.email_address FROM auth.app_user AS u WHERE u.id = p_id;
$$;

CREATE OR REPLACE FUNCTION sandbox.find_volatile(p_id uuid)
    RETURNS TABLE (id uuid, email_address varchar(100))
    LANGUAGE sql
    VOLATILE
AS $$
    SELECT u.id, u.email_address FROM auth.app_user AS u WHERE u.id = p_id;
$$;

\echo '== STABLE: inlined. The plan shows the index scan on app_user, as if you wrote the SELECT.'
EXPLAIN SELECT * FROM sandbox.find_stable('00000000-0000-7000-8000-000000000000');

\echo '== VOLATILE: not inlined. The plan only shows "Function Scan"; what runs inside is hidden.'
EXPLAIN SELECT * FROM sandbox.find_volatile('00000000-0000-7000-8000-000000000000');

-- Clean up. Comment this out to keep the functions and look at them with \df sandbox.*
DROP SCHEMA sandbox CASCADE;
