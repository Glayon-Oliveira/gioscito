# Gioscito

Gioscito is a declarative CMS/framework developed in Java, based on schema definitions to structure data and configure its processing. Its goal is to allow the definition of data structures and processing workflows through schemas, reducing the need to manually implement the components responsible for handling each structure.

The project was designed to keep the framework independent of the runtime. Currently, its runtime implementation uses Spring and MongoDB.

> **Project status:** prototype under development. Its architecture and features may still undergo changes, and the project should not be considered ready for production use.

## Overview

Gioscito uses schemas to define the data structures handled by the application. Based on these definitions, the framework provides validation, transformation, and processing mechanisms, which can be composed into pipelines to define how data is handled.

Its architecture separates the framework's core contracts and mechanisms from default implementations and the runtime responsible for executing pipelines.

## Architecture

The project is organized into five modules:

- **core:** contains the framework's core components, including the structures and contracts used in defining and processing schemas and and mechanisms related to operation processing flows.
- **common:** provides default implementations and features that complement the framework, including types, constraints, properties and templates.
- **spring:** implements the Spring-based runtime, integrating the framework and its default implementations to run the application. This module uses MongoDB as the database.

## Requirements

Running the current runtime requires:

- Java 17+.
- An accessible and configured MongoDB instance.
- Docker and Docker Compose, if container execution is used.

## Execution

The project provides a `Dockerfile`, a `docker-compose`, and scripts to start the application in Linux and Windows environments.

### Docker Compose

Docker Compose configures most of the environment variables required to run the runtime.

Use the `docker-compose` file provided in the project to start the environment. Refer to its configuration to verify the services and parameters used.

### Scripts

The project provides two execution scripts:

- `gioscito`: for Shell environments.
- `gioscito.cmd`: for Windows environments.

Both scripts use the `inMemoryData` Spring profile by default, allowing the application to run without configuring an external database.

The scripts support the following options:

| Option | Description |
|---|---|
| `-b` | Forces a new build before starting the application. |
| `-t` | Runs tests during the build. Only takes effect when a build is performed. |

By default, the scripts look for the executable JAR at `spring/target/gioscito.jar`. If it is not found, a build is automatically performed without running tests.

Therefore:

- With no options, an existing JAR is executed; otherwise, a build without tests is performed.
- With `-b`, a new build is performed without tests.
- With `-t`, tests are only run if a build is necessary.
- With `-b -t`, a new build is performed with tests.

Additional arguments are forwarded to the application.

For alternative runtime configurations, environment variables and other settings may be required. The `application.yaml` file of the `spring` module and the `docker-compose` file can be consulted as references for available configurations.

For detailed information about runtime environment variables and configuration options, consult the Gioscito manual.

## Documentation

The Gioscito guide presents the fundamental concepts of the framework, schema definition, available features, extension points, and guidelines for configuration and usage.

**Guide:** [Gioscito Guide](./docs/guide.md).

## License

This project is licensed under the [MIT License](LICENSE).
