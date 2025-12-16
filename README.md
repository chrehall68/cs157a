# PC Builder

This repository contains the source code for group B1's CS 157A project.

## Structure

- `resource` - sql files for the database
- `src` - source directory for the Java app
- `test` - tests for the Java app.

We use Maven for our project. Inside our pom.xml, you can find
a list of dependencies. You'll notice that our
mysql-connector-j dependency is version 9.5.0.

Since we have a large project, we called our equivalent of a
`Main.java` file `App.java`. You can find it in `src/main/java/org/example/App.java`.

## Running Locally

To run the Java app, you'll need to have a file `app.properties` with the following variables:

- `MYSQL_USERNAME` - ie `root`
- `MYSQL_PASSWORD` - ie `password`
- `DB_LOCATION` - ie `127.0.0.1:3306/pcparts` (WITHOUT the `mysql://` prefix)
- `TUI` - `true` if you want to use the TUI. If you don't include
  this value, or you set it to something else, the app will use a
  Scanner app instead of a TUI.

Then, you can run the mysql createdb.sql file to set up the database.

```shell
mysql -u <MYSQL_USERNAME> -p <MYSQL_PASSWORD> < resource/createdb.sql
```

Then, assuming you have Maven installed, you can run `mvn clean compile exec:java` to build and run the Java app.

## Running with Docker

Since not everyone has Maven installed, you can also run the Java app with Docker.

The below script both sets up the database and runs the Java app
in the current terminal.

```shell
echo "MYSQL_USERNAME=root\nMYSQL_PASSWORD=password\nDB_LOCATION=cs157a_mysql:3306/pcparts" > app.properties
docker network create -d bridge cs157a_net
docker run -d --name cs157a_mysql --network=cs157a_net -e MYSQL_ROOT_PASSWORD=password -v "$(pwd)/resource/createdb.sql":/docker-entrypoint-initdb.d/createdb.sql mysql:9
sleep 20  # wait for mysql to start
docker run -it --rm --name pcpart_java -v "$(pwd)":/usr/src/mymaven -w /usr/src/mymaven  --network=cs157a_net maven:3.9-amazoncorretto-17-al2023 mvn clean compile exec:java
```
