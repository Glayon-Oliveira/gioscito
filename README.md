# Gioscito

Gioscito is a declarative CMS/framework developed in Java, based on the definition of schemas to structure data and provide CRUD operations. Its goal is to allow the definition of data structures through schemas, reducing the need to manually implement the components corresponding to each structure.

The project was designed to keep the framework independent of the runtime. Currently, its runtime implementation uses Spring and MongoDB.

> **Project status:** prototype under development. Its architecture and features may still undergo changes, and the project should not be considered ready for production use.

## Overview

Gioscito uses schemas to define the data structures handled by the application. From these definitions, the framework provides validation, transformation, and processing mechanisms used in executing CRUD operations.

Its architecture separates the framework's core contracts and mechanisms from default implementations and the runtime responsible for running the application.

## Architecture

The project is organized into five modules:

- **core:** contains the framework's core components, including the structures and contracts used in defining and processing schemas.
- **core-flow:** contains the contracts and mechanisms related to operation processing flows.
- **extension:** provides default implementations and features that complement the framework, including types, constraints, and properties.
- **flow-extension:** provides default implementations and features that complement processing flows.
- **spring:** implements the Spring-based runtime, integrating the framework and its default implementations to run the application. This module uses MongoDB as the database.

The `core` and `core-flow` modules constitute the framework itself. The `extension` and `flow-extension` modules provide implementations that extend its features, while `spring` provides the runtime currently used by the project.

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

When using the scripts directly, it is necessary to configure the environment variables required by the runtime, including MongoDB connection information.

Configuration example in Shell:

```sh
export GIOSCITO_MONGODB_HOST=localhost
export GIOSCITO_MONGODB_PORT=27017
export GIOSCITO_MONGODB_USER=root
export GIOSCITO_MONGODB_PASSWORD=root
export GIOSCITO_MONGODB_DATABASE=gioscito
export GIOSCITO_MONGODB_AUTHENTICATION_DATABASE=admin
```

The presented values are examples for a local environment and must be adjusted according to the MongoDB configuration. This list does not necessarily cover all variables required by the runtime.

The `application.yaml` file of the `spring` module and the `docker-compose` file can also be consulted as references to identify available configurations and values defined for execution.

For detailed information about environment variables and configuration options, consult the gioscito manual.

## Documentation

The Gioscito guide presents the fundamental concepts of the framework, schema definition, available features, extension points, and guidelines for configuration and usage.

**Guide:** [Gioscito Guide](./docs/guide.md).

## License

This project is licensed under the [MIT License](LICENSE).
