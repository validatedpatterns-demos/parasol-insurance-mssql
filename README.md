# Parasol Insurance demo

![By default the app will assume there is a chat model on https://localhost:8000/v1 that exposes an OpenAI endpoint!](https://img.shields.io/badge/LLM-OpenAI--endpoint%20on%20localhost-blue)

## Image build & publish (GitHub Actions)

`.github/workflows/build-push.yaml` builds the app and the container image and
pushes to **quay.io/validatedpatterns/parasol-mssql** on every push to
`main` (`latest` + short-SHA tags) and on `v*` tags (tag name added). It
requires repository secrets `QUAY_USERNAME` and `QUAY_PASSWORD`. The build
always uses `--platform linux/amd64` since the target OpenShift nodes are
x86_64.

To deploy the app on bare VMs instead of OpenShift, use the Ansible collection
`rhvp.parasol_mssql_demo` from the
[validatedpatterns-demos](https://github.com/validatedpatterns-demos) org — it
runs this image as a podman quadlet on RHEL and deploys SQL Server 2022 on
Windows Server via Chocolatey.

## Testing on a local laptop with Podman

These steps run the app and SQL Server as local Podman containers.

1. Build the application and local test image:

   ```bash
   ./mvnw clean package -DskipTests
   podman build --platform linux/amd64 \
     -t quay.io/validatedpatterns/parasol-mssql:local-test \
     -f Containerfile .
   ```

2. Start SQL Server 2022 and create the `parasol` database:

   ```bash
   podman run -d --name parasol-mssql --restart=always \
     -e ACCEPT_EULA=Y \
     -e MSSQL_SA_PASSWORD='P@rasol-2026-Sql' \
     -p 1433:1433 \
     mcr.microsoft.com/mssql/server:2022-latest

   podman exec parasol-mssql \
     /opt/mssql-tools18/bin/sqlcmd \
     -S localhost -U sa -P 'P@rasol-2026-Sql' -C \
     -Q "IF DB_ID('parasol') IS NULL CREATE DATABASE parasol"
   ```

3. Start the app against the local database:

   ```bash
   podman run -d --name parasol-app --restart=always \
     -p 8080:8080 \
     -e MSSQL_HOST=host.containers.internal \
     -e MSSQL_USER=sa \
     -e MSSQL_PASSWORD='P@rasol-2026-Sql' \
     -e MSSQL_DATABASE=parasol \
     quay.io/validatedpatterns/parasol-mssql:local-test
   ```

4. Verify the app:

   ```bash
   curl -fsS http://localhost:8080/q/health/ready
   curl -fsS http://localhost:8080/api/claims
   ```

   Open `http://localhost:8080/` in a browser.

5. The first app startup creates and seeds the schema. To preserve that data
   across later app restarts, add the following environment variables:

   ```bash
   -e QUARKUS_HIBERNATE_ORM_DATABASE_GENERATION=none
   -e QUARKUS_HIBERNATE_ORM_SQL_LOAD_SCRIPT=no-file
   ```

6. Clean up the local test containers:

   ```bash
   podman rm -f parasol-app parasol-mssql
   ```


# Using Ollama

If you would like to use [Ollama](https://ollama.com/) instead, first install/run Ollama on your machine. Then do one of the following:

## Building the app
When building the app, run `./mvnw clean package -DskipTests -Pollama` (or `quarkus build --clean --no-tests -Dollama`)

## Running dev mode
When running dev mode, run `./mvnw quarkus:dev -Pollama` (or `quarkus dev -Dollama`).

## Running tests
When running tests, run `./mvnw verify -Pollama` (or `quarkus build --tests -Dollama`)

## Running the app outside dev mode
If you want to run the app outside dev mode, first build the app as described above, then run `java -Dquarkus.profile=ollama,prod -jar target/quarkus-app/quarkus-run.jar`

# Using Jlama

[Jlama](https://github.com/tjake/Jlama) is a pure Java inference engine. Using it the LLM inference will be executed directly embedded in the same JVM running the Quarkus application.

## Building the app
When building the app, run `./mvnw clean package -DskipTests -Pjlama` (or `quarkus build --clean --no-tests -Djlama`)

## Running dev mode
When running dev mode, run `./mvnw quarkus:dev -Pjlama` (or `quarkus dev -Djlama`).

## Running tests
When running tests, run `./mvnw verify -Pjlama` (or `quarkus build --tests -Djlama`)

## Running the app
To run the app outside dev mode first run the app as described above, then run `java --enable-preview --enable-native-access=ALL-UNNAMED --add-modules jdk.incubator.vector -Dquarkus.profile=jlama,prod -jar target/quarkus-app/quarkus-run.jar`. This command launching the JVM enabling the Vector API that are required by Jlama, but still only a preview feature.
