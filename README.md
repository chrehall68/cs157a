# PC Builder

This repository contains the source code for group B1's CS 157A project.

## Structure
- `resource` - sql files for the database
- `src` - source directory for the Java app
- `test` - tests for the Java app.

## Running Locally
To run the Java app, you'll need to set the following environment variables:
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `DB_LOCATION` - ie `127.0.0.1:3306/pcparts`

If you're using IntelliJ, you can press the 3 dots near the run button,
press "Edit" underneath "Configuration", and then set the environment variables
from the menu that pops up.

## Running with Docker

```shell
docker network create -d bridge cs157a_net
docker run -d --name cs157a_mysql --network=cs157a_net -e MYSQL_ROOT_PASSWORD=$MYSQL_PASSWORD -v "$(pwd)/resource/createdb.sql":/docker-entrypoint-initdb.d/createdb.sql mysql
sleep 10
docker run -it --rm --name pcpart_java -v "$(pwd)":/usr/src/mymaven -w /usr/src/mymaven -e MYSQL_USERNAME=$MYSQL_USERNAME -e MYSQL_PASSWORD=$MYSQL_PASSWORD -e DB_LOCATION=$DB_LOCATION --network=cs157a_net maven:3.9-amazoncorretto-17-al2023 mvn clean compile test exec:java
```