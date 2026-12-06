# Local backend setup

Use Java 17 and Maven. IntelliJ can run this project with its bundled Maven.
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
mvn spring-boot:run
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

The current endpoints are scaffolds returning HTTP 501. Schema migrations, report
services, and functional tests follow tasks T01–T03 in
[the implementation plan](../docs/implementation-plan.md). Until T01 lands,
Hibernate updates the scaffold schema. T01 must migrate existing scaffold tables
and introduce Flyway with `ddl-auto=validate`.
