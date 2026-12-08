# SIAKAD

Java 25 / Swing academic information system using JDBC and MariaDB/MySQL. The application uses the existing Model → DAO → ViewModel → View structure and starts at `siakad.app.Main`.

## Current features

- Admin login using the `user` table; legacy SHA-256 password hashes are verified and upgraded to salted PBKDF2-HMAC-SHA256 after successful login. Only the Admin application is implemented; lecturer and student portals are not.
- Existing academic master-data, scheduling, and enrollment screens.
- Faculty/program codes use strings, class-schedule foreign keys use the target column names, and academic periods support an active flag.
- Task CRUD and class filtering.
- Per-class task submission and grading, including students with no submission or score, nullable dates/scores, and checks that tasks and registrations belong to the same class.
- KST filtering by academic period and duplicate student/class registration checks.

## Build and launch

Requirements: JDK 25 and Maven. Open the project in Apache NetBeans and run `siakad.app.Main`, or build it from the project directory:

```text
mvn clean package
```

The build produces `target/siakad-1.0-SNAPSHOT.jar`. The project has no configured executable/fat-JAR packaging, so launch the application from NetBeans with the project dependencies on its classpath.

## Database connection

The default JDBC URL is `jdbc:mariadb://localhost:3306/siakad_db`, with default user `root` and a blank password. Configure non-default values using either JVM properties or environment variables:

| JVM property | Environment variable |
| --- | --- |
| `siakad.db.url` | `SIAKAD_DB_URL` |
| `siakad.db.user` | `SIAKAD_DB_USER` |
| `siakad.db.password` | `SIAKAD_DB_PASSWORD` |

The application does not create, drop, migrate, or seed the database automatically. Do not execute a full-install script against a database containing data. Read-only metadata inspection of the connected `siakad_db` was completed; details and remaining limitations are documented below and in `docs/ERD.md`.

## Accounts and passwords

Sample credentials documented in the supplied SQL are `admin / admin123`, `dosen1 / dosen123`, and `mhs1 / mhs123`; these credentials are documentation only and are not hardcoded in Java. Only accounts with the `ADMIN` role can open the current main application. New password hashes use PBKDF2-HMAC-SHA256; legacy SHA-256 hashes are upgraded on successful authentication. Use these sample credentials only with the supplied sample database; change them before using a deployed instance.

## Validation status and known limitations

`mvn clean package` was successful under JDK 25; Maven reports zero tests. Read-only `SHOW TABLES`, `SHOW CREATE TABLE`, and `INFORMATION_SCHEMA` inspection succeeded against `siakad_db`: all 14 expected tables exist, and the task/grading columns used by the DAOs match the live schema, including `nilai_tugas.tanggal_kumpul` and `nilai_tugas.nilai_tugas`. Login and CRUD workflows have not been integration-tested.

The inspected ERD is documented in `docs/ERD.md`. No migration is proposed because the connected database contains all 14 expected tables and the inspected target constraints/columns match. A fresh-install SQL deliverable remains pending because the original sample-data script is not tracked here; do not reconstruct sample credential hashes from live account data or run install SQL against an existing database.
