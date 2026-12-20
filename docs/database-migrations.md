# Database Migrations (Flyway)

**Story:** E10-04 · **Requirements:** NFR-12, FR-D4

## What this is

WanderSync never creates or changes database tables by hand. Every change to the
schema is a numbered SQL script in:

```
src/main/resources/db/migration/
```

When the app starts, **Flyway** checks the table `flyway_schema_history` to see
which scripts this database has already run, and runs only the new ones, in order.
So every laptop, the CI server and the production server end up with exactly the
same schema. Hibernate is set to `ddl-auto: validate`, so it only *checks* the
tables and never creates them itself.

## How to add a database change

1. Find the highest version number in `db/migration/` (for example `V1__...`).
2. Create a new file with the next number:

   ```
   V2__create_trips_table.sql
   ```

   - Capital `V`, the version number, **two** underscores, a short description.
   - Use only MySQL SQL.
3. Update the matching `@Entity` class so Hibernate validation passes.
4. Run the app locally. The log should say
   `Successfully applied 1 migration ... now at version v2`.
5. Open a pull request. The **DB migration check** workflow starts the app on an
   empty MySQL database and fails the PR if any migration is broken.

## Golden rules

- **Never edit a migration that is already merged into `main`.** Flyway stores a
  checksum of each script; changing an old one breaks every existing database.
  To fix a mistake, add a new script (for example `V3__fix_trips_currency.sql`).
- **Never delete a migration** that has been merged.
- **One change per script**, with a clear name.
- **No manual SQL** on shared databases. If it isn't in a migration, it doesn't exist.
- **If two people pick the same version number**, the second one to merge renames
  theirs to the next free number before merging.

## Starting from an empty database (local check)

```sql
DROP DATABASE IF EXISTS wandersync_db;
```

Set `DB_USERNAME` / `DB_PASSWORD` (see `.env.example`) and run the app. Then:

```sql
USE wandersync_db;
SHOW TABLES;                          -- users, flyway_schema_history, ...
SELECT version, description, success FROM flyway_schema_history;
```

Restart the app: Flyway should report `Schema ... is up to date. No migration necessary.`

## Current migrations

| Version | Script | What it does |
|---|---|---|
| V1 | `V1__create_users_table.sql` | Creates the `users` table (E1 accounts) |
