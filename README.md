# Smart Traffic Management System

A Java desktop application for exploring a road network and managing simulated traffic and emergency-response workflows. The project combines Java Swing, MySQL/JDBC, and a road-network dataset for Potheri, Chennai.

## Features
- Road-network model with junctions, roads, and road geometry.
- OpenStreetMap GraphML network loading and database import utilities.
- Route calculation using Dijkstra's shortest-path algorithm.
- Traffic simulation components for vehicles and signal states.
- Incident tracking and road-status management.
- Emergency vehicle dispatch and route tracking.
- Dashboard and report views backed by MySQL.

## Technology stack
- Java 17 and Maven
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
    ├── main/java/com/traffic/
    ├── main/resources/data/potheri_chennai_network.graphml
    └── test/
```

## Prerequisites
Install JDK 17, Apache Maven, and MySQL Server 8 or a compatible version.

```bash
java -version
mvn -version
```

## Database setup
Start MySQL, then run these commands from the repository root:

```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p smart_traffic < sql/seed.sql
```

The schema creates the `smart_traffic` database and its relational tables.

## Configure database credentials securely
The application reads connection settings from environment variables. It does not store a database password in source code.

Required:
- `DB_PASSWORD`: your MySQL password

Optional defaults:
- `DB_HOST=localhost`
- `DB_PORT=3306`
- `DB_NAME=smart_traffic`
- `DB_USER=root`

**Windows PowerShell:**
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

Replace the example password locally. Never paste a real password into Java files, README files, screenshots, or commits. Do not commit a `.env` file.

## Build and run
After setting the environment variables:

```bash
mvn clean package
mvn exec:java
```

The application checks the database connection at startup. It can open in a limited offline view when MySQL is unavailable; database-backed operations require a valid connection.

## Import the bundled road network
After setting up the schema and MySQL connection, import the bundled Potheri GraphML network:

```bash
mvn compile exec:java -Dexec.mainClass=com.traffic.dao.NetworkImportTool
```

Run the importer on a fresh database. Review the import utility before repeating an import to avoid duplicate network records.

## Tests
```bash
mvn test
```

## Security note
If a password was previously committed, changing the Java file is not enough. Rotate the MySQL password immediately, then remove the exposed credential from repository history if the repository is public. Anyone with access to an old commit may have copied it.

## Data attribution
The bundled road-network data is based on OpenStreetMap. Credit: © OpenStreetMap contributors. OpenStreetMap data is available under the Open Database License (ODbL): https://www.openstreetmap.org/copyright.

## Project status
This repository contains the Java source, Maven build configuration, SQL scripts, and bundled GraphML road-network data. Build and test it in your development environment before relying on it beyond a project demonstration.
