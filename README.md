# WattShare
Splits one TNB bill fairly between housemates. Java, JavaFX, Oracle.

## Requirements
- Eclipse with JDK 17 or newer
- JavaFX SDK 17.0.21 (unzip outside the project)
- Oracle Database Free (existing install or Docker)

## 1. Get the code
Clone the repository, then in Eclipse:
File > Import > General > Existing Projects into Workspace.

## 2. JavaFX library
Window > Preferences > Java > Build Path > User Libraries > New.
Name it `JavaFX`, then add all JARs from the SDK `lib` folder.

## 3. Database
No Oracle yet? With Docker Desktop running:

    docker run -d --name wattshare-oracle -p 1521:1521 -e ORACLE_PASSWORD=AdminPass123 -e APP_USER=wattshare -e APP_USER_PASSWORD=AppPass123 gvenzl/oracle-free:23-slim-faststart

Wait until `docker logs wattshare-oracle` shows DATABASE IS READY.

Existing Oracle: run as SYSTEM in FREEPDB1:

    CREATE USER wattshare IDENTIFIED BY "AppPass123"
      DEFAULT TABLESPACE users QUOTA UNLIMITED ON users;
    GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO wattshare;

Then, as `wattshare`, run `sql/schema.sql` and `sql/seed.sql` once.

## 4. Configuration
Copy `db.properties.example` to `db.properties` and set your password.

## 5. Run
Run `wattshare.Main` as a Java Application.
If JavaFX fails, add these VM arguments with your own path:

    --module-path "C:\path\to\javafx-sdk-17.0.21\lib" --add-modules javafx.controls,javafx.fxml