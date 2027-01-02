-- app_user_find_by_id: one app user by id, or no rows if nobody has it.
-- Called by JdbcAppUserStore.findById as:  SELECT * FROM app_user_find_by_id(:id)
--
-- Repeatable migration (R__): Flyway runs this file again whenever its contents change, after all
-- versioned (V__) migrations. So it must be safe to run many times, hence CREATE OR REPLACE.
-- See database/README.md for the walkthrough.

-- T-SQL: CREATE OR ALTER PROCEDURE dbo.AppUserFindById @Id uniqueidentifier AS ...
-- In Postgres, anything that returns rows is a FUNCTION; a PROCEDURE can't return a result set.
-- CREATE OR REPLACE only works while the parameters and RETURNS stay the same; changing either
-- needs DROP FUNCTION first.
CREATE OR REPLACE FUNCTION app_user_find_by_id(p_id uuid)
    -- The function's contract: the columns and types every caller gets back.
    -- T-SQL procedures have no declared result shape; this is closer to an inline TVF.
    RETURNS TABLE (
        id            uuid,
        email_address varchar(100),
        first_name    varchar(45),
        last_name     varchar(45),
        created_at    timestamptz,
        updated_at    timestamptz
    )
    -- Plain SQL, no procedural code. Like an inline table-valued function, Postgres can inline it
    -- into the calling query, so EXPLAIN shows the index scan on app_user itself.
    LANGUAGE sql
    -- Reads but never writes, and gives the same answer within one statement. Lets the planner
    -- inline it. (VOLATILE, the default, is for functions that write; IMMUTABLE never reads tables.)
    STABLE
-- $$ ... $$ is dollar quoting: the body is a string literal that needs no escaped quotes.
-- It plays the role of T-SQL's AS BEGIN ... END; there is no GO batch separator.
AS $$
    -- The table is not schema-qualified: it is found through search_path, which Flyway sets to
    -- the auth schema while migrating and the application sets on every connection.
    -- Columns are qualified with the alias "u", so they can't be confused with the RETURNS TABLE
    -- names, which are also in scope. Parameters are referenced by name (T-SQL's @Id is p_id here).
    SELECT u.id, u.email_address, u.first_name, u.last_name, u.created_at, u.updated_at
    FROM app_user AS u
    WHERE u.id = p_id;
$$;

-- Comments above live only in this file; the database stores just the body between the $$.
-- COMMENT ON is how a description travels with the object (T-SQL: the MS_Description extended
-- property). psql shows it in \df+ and DBeaver in the object's properties.
COMMENT ON FUNCTION app_user_find_by_id(uuid) IS
    'One app user by id, or no rows. Called by JdbcAppUserStore.findById.';
