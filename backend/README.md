# Local backend setup

Use Java 17 and the included Maven 3.9.9 wrapper. IntelliJ can also run the project.
PostgreSQL is the default database. The repository's Compose service uses a named
volume and binds PostgreSQL to `127.0.0.1:5432`.

On this Mac, start the installed Colima runtime. The installed standalone Compose
command is docker-compose. Run from the repository root.

```sh
colima start
docker-compose up -d --wait postgres
```

From `backend/`, run the application through IntelliJ or Maven.

```sh
./mvnw spring-boot:run
```

The local defaults are database/user `cityreports` and password `cityreports-local`.
Set `DB_PASSWORD` in both Compose's environment and the backend process to override
the password. The backend also accepts `DB_URL` and `DB_USER` for an existing
PostgreSQL installation. The server listens on `127.0.0.1:8080`.
Compose initializes the database password only when the volume is first created.
For an existing volume, changing the environment also requires changing the
database role's password.

After an emulator cold boot, establish its connection to the backend.

```sh
~/Library/Android/sdk/platform-tools/adb reverse tcp:8080 tcp:8080
```

`docker-compose stop` and `docker-compose start` retain the named database volume.
Volume removal deletes its data. Use a separate test database or disposable test
container for destructive QA and backup/restore exercises.

Flyway migrates the schema and Hibernate validates the mappings at startup. The
migration supports a fresh database and the old scaffold. Existing descriptions,
titles, and report rows are preserved. Unused legacy columns/account tables may
remain unmapped. Legacy photo paths with existing rows require an explicit import;
migration refuses safely rather than losing those images.

Create the separate test database once from the repository root.

```sh
docker-compose exec postgres createdb -U cityreports cityreports_test
```

From backend/, run `./mvnw clean verify`. Integration tests require a database
whose name ends in `_test`; each suite uses a unique schema and cleans only its
own schema. Override `TEST_DB_URL`, `TEST_DB_USER`, and `TEST_DB_PASSWORD` when
needed. CI provisions PostgreSQL 16 and runs the same wrapper command. The test
credentials default to the local Compose values.

For combined startup, the emulator, seeded demo data and backup/recovery exercises,
see [the demo guide](../docs/demo.md). Maven verify also runs JaCoCo coverage and
SpotBugs; CI retains those reports alongside JUnit results.
