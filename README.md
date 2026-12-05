# Smart Traffic Management System

A Java desktop application for exploring a road network and managing simulated traffic and emergency-response workflows. The project combines Java Swing, MySQL/JDBC, and a road-network dataset for Potheri, Chennai.

## Features

- Road-network data model with junctions, roads, and road geometry.
- OpenStreetMap GraphML network loading and database import utilities.
- Route calculation using Dijkstra's shortest-path algorithm.
- Traffic simulation components for vehicles and signal states.
- Incident tracking and road-status management.
- Emergency vehicle dispatch and route tracking.
- Dashboard and report views backed by MySQL.

## Technology stack

- Java 17
- Maven
- Java Swing
- MySQL 8+ and MySQL Connector/J
- JDBC
- OpenStreetMap GraphML road-network data

## Repository layout

```text
.
├── pom.xml
├── sql/
│   ├── schema.sql
│   └── seed.sql
└── src/
    ├── main/
    │   ├── java/com/traffic/
    │   └── resources/data/potheri_chennai_network.graphml
    └── test/
```

## Prerequisites

Install:

1. JDK 17
2. Apache Maven
3. MySQL Server 8 or a compatible version

Confirm the tools are available:

```bash
java -version
mvn -version
```

## Database setup

1. Start MySQL.
2. Run the schema and seed scripts from the repository root:

```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p smart_traffic < sql/seed.sql
```

The schema creates the `smart_traffic` database and the application's relational tables.

### Configure credentials securely

The application does not contain a database password. Configure the connection using environment variables before launching it.

Required:

- `DB_PASSWORD`: your MySQL password

Optional (defaults shown):

- `DB_HOST`: `localhost`
- `DB_PORT`: `3306`
- `DB_NAME`: `smart_traffic`
- `DB_USER`: `root`

**Windows PowerShell (current terminal session):**

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "3306"
$env:DB_NAME = "smart_traffic"
$env:DB_USER = "root"
$env:DB_PASSWORD = "YOUR_NEW_MYSQL_PASSWORD"
```

**macOS / Linux:**

```bash
export DB_HOST="localhost"
export DB_PORT="3306"
export DB_NAME="smart_traffic"
export DB_USER="root"
export DB_PASSWORD="YOUR_NEW_MYSQL_PASSWORD"
```

Replace the example value locally. Do not paste a real password into source files, README files, screenshots, or commits. Do not commit a `.env` file.

## Build and run

From the repository root:

```bash
mvn clean package
mvn exec:java
```

The application checks the database connection at startup. It can open in a limited offline view when MySQL is unavailable; database-backed operations require a valid connection.

## Import the bundled road network

After the database schema has been created and the database credentials are configured, import the bundled Potheri GraphML network:

```bash
mvn compile exec:java -Dexec.mainClass=com.traffic.dao.NetworkImportTool
```

Run the importer once for a fresh database, or consult the import utility before repeating an import to avoid duplicate network records.

## Tests

Run the automated tests with:

```bash
mvn test
```

## Security note

Database credentials must remain outside version control. If a password was previously committed, changing the Java file is not enough: rotate the MySQL password, then remove the exposed credential from repository history if the repository is public. Anyone with access to the old commit may have copied it.

## Data attribution

The bundled road-network data is based on OpenStreetMap. OpenStreetMap data is available under the Open Database License (ODbL). Credit: © OpenStreetMap contributors. See https://www.openstreetmap.org/copyright.

## Project status

This repository contains the Java source, Maven build configuration, SQL scripts, and bundled GraphML road-network data. Run the build and tests in your own development environment before relying on the application in a live setting.
