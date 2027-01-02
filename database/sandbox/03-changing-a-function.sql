-- 03: What CREATE OR REPLACE can and can't change.
-- Run:  psql service=who-am-i--local -f database/sandbox/03-changing-a-function.sql
-- Two statements below fail on purpose; psql carries on to show the next step.

CREATE SCHEMA IF NOT EXISTS sandbox;

CREATE OR REPLACE FUNCTION sandbox.full_name(p_first text, p_last text)
    RETURNS text
    LANGUAGE sql
    IMMUTABLE
AS $$
    SELECT p_first || ' ' || p_last;
$$;

\echo '== Changing only the body works: same parameters, same return type.'
CREATE OR REPLACE FUNCTION sandbox.full_name(p_first text, p_last text)
    RETURNS text
    LANGUAGE sql
    IMMUTABLE
AS $$
    SELECT p_last || ', ' || p_first;
$$;
SELECT sandbox.full_name('Johnny', 'Appleseed');

\echo '== Changing the return type fails: "cannot change return type of existing function".'
CREATE OR REPLACE FUNCTION sandbox.full_name(p_first text, p_last text)
    RETURNS varchar(91)
    LANGUAGE sql
    IMMUTABLE
AS $$
    SELECT p_last || ', ' || p_first;
$$;

\echo '== Changing the parameters does NOT replace it: Postgres allows overloads, so this creates a'
\echo '== second function with the same name. T-SQL has no overloading; ALTER would have replaced it.'
CREATE OR REPLACE FUNCTION sandbox.full_name(p_first text, p_middle text, p_last text)
    RETURNS text
    LANGUAGE sql
    IMMUTABLE
AS $$
    SELECT p_first || ' ' || p_middle || ' ' || p_last;
$$;
\df sandbox.full_name

\echo '== So a signature change means DROP first, naming the parameter types to say which one.'
DROP FUNCTION sandbox.full_name(text, text, text);
DROP FUNCTION sandbox.full_name(text, text);
CREATE FUNCTION sandbox.full_name(p_first text, p_last text)
    RETURNS varchar(91)
    LANGUAGE sql
    IMMUTABLE
AS $$
    SELECT p_last || ', ' || p_first;
$$;
\df sandbox.full_name

DROP SCHEMA sandbox CASCADE;
