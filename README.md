# PC Builder

This repository contains the source code for group B1's CS 157A project.

## Structure

- `resource` - sql files for the database
- `src` - source directory for the Java app
- `test` - tests for the Java app.

We use Maven for our project. Inside our pom.xml, you can find
a list of dependencies. You'll notice that our
mysql-connector-j dependency is version 9.5.0.

## Running Locally

To run the Java app, you'll need to have a file `app.properties` with the following variables:

- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `DB_LOCATION` - ie `127.0.0.1:3306/pcparts`
- `TUI` - `true` if you want to use the TUI, `false` otherwise

Then, assuming you have Maven installed, you can run `mvn clean compile test exec:java` to build and run the Java app.

## Running with Docker

Since not everyone has Maven installed, you can also run the Java app with Docker.

The below script both sets up the database and runs the Java app
in the current terminal.

```shell
docker network create -d bridge cs157a_net
docker run -d --name cs157a_mysql --network=cs157a_net -e MYSQL_ROOT_PASSWORD=<MYSQL_PASSWORD> -v "$(pwd)/resource/createdb.sql":/docker-entrypoint-initdb.d/createdb.sql mysql
sleep 10
docker run -it --rm --name pcpart_java -v "$(pwd)":/usr/src/mymaven -w /usr/src/mymaven  --network=cs157a_net maven:3.9-amazoncorretto-17-al2023 mvn clean compile test exec:java
```

where `<MYSQL_PASSWORD>` is the password you set in `app.properties`>
