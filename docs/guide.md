# 1. Overview

Gioscito uses schemas to define the structure and behavior of data in a collection. From these definitions, it organizes processing and the operations of data creation, query, update, and deletion.

## 1.1. Schema preparation

Operation begins with the schema definition, which describes collections, structs, resources, and their respective components.

The schema goes through two stages:

1. **Interpretation:** declarations are interpreted and converted into the corresponding components.
2. **Post-processing:** the schema can be validated and transformed, including the resolution of references between structures.

In the end, the schema provides the definitions used by operations on data.

## 1.2. Operations on data

CRUD operations are responsible for conducting requests received for a collection. Each operation has its own flow, which organizes the necessary steps before and after interaction with the repository.

Requests may involve content for creation or update, query parameters, or identifiers, depending on the operation.

When an operation involves `Content`, its data undergoes parsing, transformations, and validations according to the collection schema. Collection data validations are also performed.

In query-based operations, the received parameters are converted into a structured representation of the query, used by the repository.

## 1.3. Repository and output

After the previous stages, the flow executes the corresponding operation on the repository, which is responsible for accessing or modifying the stored data.

The result returned by the repository continues through the flow, passing through behaviors subsequent to the operation, including hooks and output interceptors, until it is delivered as the result of the request.

The stages and components involved vary according to the operation. Therefore, not all operations go through the same input and data processing procedures.


# 2. Schema definition and preparation

The schema defines the collections, reusable structures, and resources that Gioscito will use during data processing. Its preparation comprises the interpretation of declarations and a subsequent stage of validation and transformation.

## 2.1. Schema structure

A YAML schema has two high-level reserved properties:

- `collections`: defines collections and their respective fields.
- `structs`: defines reusable structures, also composed of fields.

In addition to these properties, user-defined names can represent resources.

Fields of collections and structs can declare a type directly or use a map to specify the type, constraints, and additional properties.

The `array` and `struct` types allow representing composite structures. Arrays are one-dimensional, while fields of type `struct` reference structures declared in the schema.

### Example
		
    collections:
      users:
        name: string
        tags: array:string
        age:
          type: integer
          required: true
          constraints:
            not_null: true
        address: struct:Address

    structs:
      Address:
        street: string
        number: integer

    application_settings:
      timeout: 30
      enabled: true

## 2.2. Schema interpretation

The schema declared in YAML is interpreted to produce its internal representation. During this stage, declarations are converted into the corresponding components, including types, constraints, and properties of fields, as well as properties of resources.

Interpretation depends on the components that Gioscito recognizes. When a declaration contains a key for which there is no corresponding parser, an interpretation error occurs.

References to structures declared by fields of type `struct` are initially represented as references, without yet incorporating the corresponding structure.

## 2.3. Post-processing

After interpretation, the schema undergoes a post-processing stage, in which its components can be validated and transformed.

Transformations can modify the representation of components and add attributes to collections. These attributes are not defined directly in YAML and can be introduced during this stage.

Post-processing also resolves references to structs. Each reference is associated with the corresponding structure, producing a `StructType`. If the referenced structure does not exist, processing throws an exception.

At the end of this stage, the schema is prepared to be used by Gioscito's operations and data processing mechanisms.


# 3. Content processing

Contnet processing applies schema definitions to collection content, interpreting values, validating them, and performing the corresponding transformations.

## 3.1. Field processing

Processing begins with parsing field values. Next, each field goes through transformation and validation stages.

The sequence of these stages is:

1. Transformations that must occur before validation.
2. Validation of constraints and properties that have validators.
3. Other transformations.

Array-type fields that have a null value are converted into empty arrays.

Constraints are validated before properties that have corresponding validators.

Although properties can define both validations and transformations, constraints are preferable for independent validations. A property can perform validations when behavior depends on a property with more complex operation.

## 3.2. Attribute processing

In addition to fields, content may have attributes that participate in its processing.

Attribute processing can consider the complete content and use one or more related attributes to perform validations and transformations.

Attributes can be introduced during schema post-processing, not being limited to declarations made directly in YAML.

## 3.3. Nested structures

Arrays and structs allow content to have nested structures. The processing of these structures considers their inner elements and fields, allowing the application of parsing, validations, and transformations at different levels.

Behavior can act on the internal values of a structure, on the array or struct itself, or on both, according to the scope defined for processing.

# 4. CRUD operations

CRUD operations conduct requests for data creation, query, update, and deletion. Each operation has its own flow, which organizes input handling, necessary checks, interaction with the repository, and result handling.

## 4.1. Flow organization

An operation begins with the preparation of information necessary for its execution. In addition to the main content, the request may provide parameters and headers, provided as input metadata. Parameters can be used to define query, pagination, and sorting criteria, while headers remain available to the components involved in processing.

Each operation uses this information according to its purpose. Operations that work with specific records can use an identifier, while query and update operations can use query criteria to determine which records will be considered.

The query is built from input parameters, following its own conversion and interpretation rules.

After preparing the information, the request passes through the filter chain and corresponding checks. Execution is then forwarded to the operation-specific handling.

During this process, the context allows sharing information between stages. The operation result in the repository can also undergo additional processing before being delivered.

## 4.2. Parameters and headers

Operations can receive, in addition to the main content, input metadata containing parameters and headers.

Parameters (params) are mainly used to provide additional information to the operation, such as filtering, pagination, and sorting criteria. In the query operation, these parameters are interpreted to build a PsQuery, according to the rules described in the next section.

Headers are provided separately from parameters. They are not converted into query criteria and can be used by components participating in operation processing.

On output, metadata can contain headers that will be forwarded along with the result. Thus, input and output metadata allow transporting complementary information without incorporating it directly into the processed content.

## 4.3. Conversion of parameters into queries

In the query operation, input parameters are used to build a PsQuery. This process recognizes filtering, pagination, and sorting parameters and converts their values according to the rules of each category.

### 4.3.1. Filters

Filtering parameters follow the format:

[and.|or.]path.operator=value

- and. and or. define the logical operator used to combine the criterion with the other filters. When neither is provided, and is used.
- path indicates the path of the field to which the filter will be applied.
- operator defines the comparison operation.
- value provides the value used in the criterion.

The available operators are:

- eq: checks whether the field value is equal to the provided value.
- gt: checks whether the field value is greater than the provided value.
- gte: checks whether the field value is greater than or equal to the provided value.
- lt: checks whether the field value is less than the provided value.
- lte: checks whether the field value is less than or equal to the provided value.
- in: checks whether the field value corresponds to any of the provided values.
- nin: checks whether the field value does not correspond to any of the provided values.
- exists: checks field existence.
- regex: checks whether the field value matches the provided regular expression.

Values for eq, gt, gte, lt, and lte are converted according to the type declared for the field in the schema. This means that the provided value must be compatible with the field type.

For in and nin, values must be provided separated by commas. Each value is converted individually according to the field type.

The exists operator expects a boolean value (true or false), while regex receives the regular expression directly, without converting it by the type declared for the field.

Examples:

status.eq=ACTIVE
age.gte=18
or.balance.gt=100
category.in=FOOD,TRANSPORT
deleted.exists=false
name.regex=^Jo.*

### 4.3.2. Pagination

Pagination uses the limit and start parameters.

- limit defines the number of records per page. Its default value is -1, indicating no limit.
- start defines the query start. Its default value is 0.

When limit is provided, start represents the page number, starting at zero. When limit is not provided, start represents the offset from which records will be retrieved.

### 4.3.3. Sorting

Sorting is defined by the sort parameter, which provides the fields used to sort the results.

The direction can be indicated individually per field: the - prefix indicates descending order (DESC), while the absence of this prefix indicates ascending order (ASC). When a direction is provided globally at the end of the specification, it is applied to all fields.

### 4.3.4. Query field validation

After query construction, the fields used in filtering and sorting criteria are verified against the collection schema.

Therefore, paths provided in parameters must correspond to fields declared in the schema. Value conversion does not replace this verification: it ensures value interpretation, while subsequent validation checks the compatibility of used fields with the collection structure.

## 4.4. Comparison of flows

The table presents the main stages of each operation and allows identifying their differences.

| Stage | Create | Find | Find by id | Update | Update by id | Delete | Delete by id |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Input | Content | Parameters | Identifier | Changes and parameters | Changes and identifier | Parameters | Identifier |
| Query preparation | — | Yes | — | Yes | — | Yes | — |
| Filter chain | Yes | Yes | Yes | Yes | Yes | Yes | Yes |
| Field verification | Content | Query | — | Content and query | Content | Query | — |
| Input interceptors | Two groups | No division | No division | Two groups | Two groups | No division | No division |
| Content processing | Yes | — | — | Yes | Yes | — | — |
| Data validation | Yes | — | — | Yes | Yes | — | — |
| Repository operation | Creation | Query | Query | Update | Update | Deletion | Deletion |
| Hook | Creation | Query | Query | Update | Update | Deletion | Deletion |
| Output interceptors | Yes | Yes | Yes | Yes | Yes | Yes | Yes |

In operations that use query criteria, received parameters are interpreted and converted into a query. Used fields are verified against the collection.

In operations that receive content or changes, provided fields are also verified. The content undergoes data processing and validation before being forwarded to the repository.

## 4.5. Create

Creation receives the content to be stored in a collection.

After initial checks, the content passes through two groups of input interceptors, with data processing and validation between them.

Next, the operation is performed on the repository. The result passes through the creation hook and output interceptors before being delivered.

## 4.6. Find

Querying can be performed by criteria or directly by identifier.

In the first form, received parameters are used to determine which records will be queried. In the second, the identifier is provided directly.

Both forms pass through the filter chain and input interceptors before querying the repository. After the query, the result passes through the hook and output interceptors.

## 4.7. Update

Updating receives instructions describing the changes to be performed and can occur by criteria or by identifier.

In update by criteria, parameters determine which records will be affected. In update by identifier, the record is determined directly by ID.

In both forms, changes undergo data processing and validation before the repository operation. The result passes through the update hook and output interceptors.

## 4.7.1. Update instructions

Changes are represented by definition (setters) and removal (unsetters) instructions. These instructions allow defining values, adding items to arrays, or removing fields and items.

The paths used in instructions allow reaching fields at different depth levels. When defining a nested field, only the indicated field is modified, preserving the other fields of its ancestors. To replace an entire field, simply direct the instruction to the field itself, including when the new value is null.

Definition instructions can perform the following operations:

- Define or replace a field value.
- **INDEX**: Entirely replace an array item at a specific position.
- **APPEND**: Add an item to the end of an array.

Removal instructions allow:

- Removing a field.
- Removing an array item at a specific position.

When different instructions affect related fields, conflicts may occur. For example, defining a field and simultaneously removing one of its descendants represents incompatible instructions.

Operations on arrays follow certain compatibility rules. The complete replacement of an array prevails over changes directed at its items, as these cease to have effect on the replaced content. Likewise, adding an item to the end of the array does not replace existing items, but modifies the array itself.

In these cases, definition instructions take precedence over removal instructions. Thus, when a setter conflicts with an unsetter, the removal instruction is discarded, preserving the definition. This resolution also considers hierarchical paths, not just instructions directed at the exact same field.

## 4.8. Delete

Deletion can be performed by criteria or directly by identifier.

In deletion by criteria, parameters determine which records will be removed. In deletion by identifier, the ID directly determines the record.

Unlike creation and update operations, there is no content to process or collection data to validate. After input interceptors, the operation is performed on the repository, followed by the deletion hook and output interceptors.

## 4.9. Complementary behaviors

Filters, interceptors, and hooks allow adding behaviors to operation flows.

Filters participate in the filter chain, executed during operation preparation.

Input interceptors act before the repository operation. In creation and update operations, they are divided according to their position relative to content processing.

Hooks allow executing behaviors associated with the performed operation. Each operation has its own hook, executed after interaction with the repository.

Output interceptors act after the hook. Some can receive execution priority over other output interceptors.

# 5. Features of default extensions

Default extensions expand the features available in schemas, offering data types, constraints, and properties to define field characteristics, restrictions, and behaviors.

## 5.1. Data types

| Type | Description and usage |
| --- | --- |
| `string` | Represents text. |
| `integer` | Represents 64-bit signed integers. |
| `decimal` | Represents decimal numbers. Also allows specifying precision and scale in the format `decimal:precision;scale`. When both are provided, precision must be at most 999 and scale must be less than precision. |
| `bool` / `boolean` | Represents boolean values (`true` and `false`). |
| `enum:value1,value2,...` | Defines a closed set of allowed values, separated by commas. Must contain at least one value, without repetitions or empty values. Alphanumeric characters and underscores are accepted, but values cannot start with numbers. Quotes can be used to delimit values. |
| `time` | Represents a time in `HH:mm` or `HH:mm:ss` format. Also accepts an offset, such as in `14:30:00-03:00`, but this information is discarded. |
| `date` | Represents a date in ISO `yyyy-MM-dd` format, such as `2026-11-02`. |
| `datetime` / `date_time` | Represents date and time in ISO `yyyy-MM-dd'T'HH:mm[:ss]` format. Uses `LOCAL` mode by default. |
| `datetime:LOCAL` / `date_time:LOCAL` | Interprets date and time without preserving time zone or offset information. If an offset is provided, it will be discarded. |
| `datetime:OFFSET` / `date_time:OFFSET` | Interprets date and time preserving the provided offset, such as `2026-11-02T14:30:00-03:00`. |
| `datetime:TIMESTAMP` / `date_time:TIMESTAMP` | Represents an absolute instant in time. The value must identify the time zone or offset, such as `2026-11-02T17:30:00Z`. |
| `time_zone` | Represents a time zone. Accepts identifiers such as `UTC`, `Europe/London`, and `America/Sao_Paulo`, as well as fixed offsets, such as `-03:00`. |
| `email` | Represents an email address and requires a valid format, such as `email@example.com`. |
| `url` | Represents a valid URL address, such as `https://example.com`. |
| `uuid` | Represents a UUID identifier in `xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx` format. |
| `collection:collection_name` | Represents a reference to another collection, stored as a string containing the record identifier. The referenced collection must exist in the schema. Its existence is verified during post-processing, and the field participates in data validation in operations that process content. It cannot be declared inside a struct. In updates by identifier, its value cannot be equal to the identifier of the record itself. |

Temporal formats follow the ISO interpretation of the respective value types. Dates use year, month, and day; times use the 24-hour format, with optional minutes and seconds; dates and times combine these representations using `T` as a separator.

In `LOCAL` modes, any offsets provided do not alter the resulting time. `OFFSET` mode preserves the difference relative to UTC, while `TIMESTAMP` represents an instant independent of the time zone used to express it.

## 5.2. Constraints

| Constraint | Value | Applicable types | Description and usage |
| --- | --- | --- | --- |
| `min` | Number | `integer`, `decimal` | Defines the minimum allowed value. |
| `max` | Number | `integer`, `decimal` | Defines the maximum allowed value. |
| `not_null` | Boolean or omitted | All | Prevents the field from receiving a null value. When omitted, the default is `true`. |
| `not_blank` | Boolean or omitted | `string` | Prevents empty values or values composed only of whitespace. When omitted, the default is `true`. |
| `size` | Map | `string` | Restricts text size. The map accepts `min`, with the minimum size, and `max`, with the maximum size. Both receive numeric values. |
| `regex` | String or map | `string` | Validates text using a regular expression. In map form, it receives `value`, containing the regular expression, and `message`, containing the error message. Both are strings. |
| `past` | String or omitted | `date`, `datetime` | Requires the value to be earlier than the provided date or time. When omitted, uses the current moment as reference. |
| `future` | String or omitted | `date`, `datetime` | Requires the value to be later than the provided date or time. When omitted, uses the current moment as reference. |
| `unique` | No value | All, except `array` and `struct` | Requires the field value to be unique. |

The regular expression used by `regex` follows Java regular expression syntax. The complete reference is available in the [official Java regular expression documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/regex/Pattern.html).

For `past` and `future`, when a value is provided, it must follow the accepted formats for dates or dates and times: `yyyy-MM-dd` or `yyyy-MM-dd'T'HH:mm[:ss]`. The comparison considers the field and constraint values in their equivalent representations in UTC.

## 5.3. Properties

| Property | Value | Applicable types | Description and usage |
| --- | --- | --- | --- |
| `distinct` | Boolean or omitted | `array` | Requires array elements to be distinct. When omitted, the default is `true`. Acts on the received array, not on partial modifications of its elements. |
| `required` | No value | All | Ensures field presence. Missing fields are created with a null value, regardless of depth, including their ancestors. In updates, removal operations do not eliminate their presence. |
| `readonly` | `PRESERVE` or `ENSURE` | All, except `array` and `struct` | Defines how the protected field reacts to creation and update operations. On creation, the field is created if missing and its value is converted to null, regardless of the received value. In updates, `PRESERVE` removes operations that directly or indirectly affect the field; `ENSURE` ensures that the field remains null when an operation reaches its level or any level below it. In both modes, the field remains present even in the face of removal operations. Does not act on array items, except during item creation through addition, replacement by index, or replacement of the complete array. |
| `updated` | Boolean | All | When set to `false`, prevents operations that modify the field directly or indirectly. An attempt to modify causes an error. |
| `snapshots` | Array of maps | Fields of type `collection` | Allows retrieving values from referenced records and making them available via aliases. Each map receives `path`, a string indicating the path of the value in the referenced record, and `alias`, a string defining the path through which the value will be made available. When `alias` is omitted, the last segment of `path` is used. In arrays of references, snapshots are created for each item, preserving order and using the array field as the first segment of the alias. Conflicting aliases in the field itself or in the collection cause an error during schema post-processing. |
| `cascade_delete_allow` | Boolean | Fields of type `collection` | Allows configuring cascade deletion between related collections. When enabled, deletion of related records is executed after the main operation, through a hook. |

## 5.4. Default values

The `default` property allows defining an initial value directly or using automatic expressions. Accepts values compatible with the field type, but cannot be used in arrays or structs.

| Value | Applicable types | Description |
| --- | --- | --- |
| Declared value | All, except `array` and `struct` | Directly uses the provided value as the field default. |
| `auto::now` | `date`, `time`, `datetime` | Uses the current moment. |
| `auto::random_integer` | `integer` | Generates a random integer within the range of -9223372036854775808 to 9223372036854775807. |
| `auto::uuid` | `uuid` | Generates a UUID identifier automatically. |

Automatic expressions are identified by the `auto::` prefix.

Examples:

    status:
      type: string
      default: pending

    created_at:
      type: datetime
      default: auto::now

    identifier:
      type: uuid
      default: auto::uuid

# 6. Spring runtime

## 6.1. Configuration

The Spring runtime provides environment variables to customize application execution. The variables can be used to configure application identification, the HTTP server, processing limits, logs, and schema location.

| Variable | Type / accepted values | Default |
|---|---|---|
| `GIOSCITO_APPLICATION_NAME` | String | `gioscito` |
| `GIOSCITO_WEB_BASE_PATH` | String | empty |
| `SPRING_CODEC_MAX_MEMORY_SIZE` | Memory size (e.g.: `1MB`, `512KB`) | `1MB` |
| `GIOSCITO_SERVER_PORT` | Integer | `8080` |
| `SERVER_COMPRESSION_ENABLED` | Boolean (`true` or `false`) | `true` |
| `GIOSCITO_LOG_LEVEL_ROOT` | Log level (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`, `FATAL`, `OFF`) | `INFO` |
| `GIOSCITO_LOG_LEVEL_SPRING` | Log level (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`, `FATAL`, `OFF`) | `WARN` |
| `GIOSCITO_SCHEMA_LOCATION` | Resource location (e.g.: `classpath:schema/schema.yaml`) | `classpath:schema/schema.yaml` |


### MongoDB

MongoDB connection can be configured by the following variables:

| Variable | Type / expected values | Default |
|---|---|---|
| `GIOSCITO_MONGODB_HOST` | Hostname or IP address | — |
| `GIOSCITO_MONGODB_PORT` | Integer (port) | `27017` |
| `GIOSCITO_MONGODB_DATABASE` | String (database name) | `gioscito` |
| `GIOSCITO_MONGODB_USER` | String (user) | — |
| `GIOSCITO_MONGODB_PASSWORD` | String (password) | — |
| `GIOSCITO_MONGODB_AUTHENTICATION_DATABASE` | String (authentication database name) | `admin` |

### CORS

The variables below allow configuring cross-origin resource sharing:

| Variable | Type / expected values | Default |
|---|---|---|
| `CORS_ALLOWED_ORIGINS` | Comma-separated list of allowed origins | — |
| `CORS_ALLOWED_METHODS` | Comma-separated list of HTTP methods | — |
| `CORS_ALLOWED_HEADERS` | Comma-separated list of allowed headers | — |
| `CORS_EXPOSED_HEADERS` | Comma-separated list of exposed headers | — |
| `CORS_ALLOW_CREDENTIALS` | Boolean (`true` or `false`) | `false` |
| `CORS_MAX_AGE` | Integer (seconds) | `3600` |

## 6.2. Format of updates

Update operations receive a JSON object that describes the changes. The object uses `$setter` to define values and `$unsetter` to remove fields or array items.

### Setter

`$setter` allows modifying fields directly or accessing nested fields through objects. For arrays, `$index` entirely replaces an item by the indicated position, while `$append` adds a new item to the end.

Example:

```json
{
  "$setter": {
    "name": "New name",
    "address": {
      "city": "New city"
    },
    "contacts": {
      "$index": 0,
      "$value": {
        "type": "email",
        "value": "new@example.com"
      }
    },
    "tags": {
      "$append": "featured"
    }
  }
}
```

### Unsetter

`$unsetter` follows the same field access structure, but uses the boolean value `true` to indicate removal. It also allows removing array items by position. Unlike `$setter`, it does not have an item addition operation.

Example:

```json
{
  "$unsetter": {
    "address": {
      "city": true
    },
    "contacts": {
      "$index": 1,
      "$value": true
    },
    "obsoleteField": true
  }
}
```

# Reference

## 1. Registries

| Resource | Description |
|---|---|
| `CloseableRegistry` | Registry of multiple collections, with entity insertion, removal, and sorting operations. When closed, prevents further modifications and initiates sorting. Provides collection views, which must only be traversed after closing. |
| `Registration` | Contract for registration specifications. Declares required classes through `requires()` and defines the registration process. |
| `AbstractRegistration` | Base class for modules that implement one or more `Registration`. Provides dependency storage and helper methods to control the registration process. |

## 2. Schema

The schema model, its elements, and interpretation mechanisms are defined by the following resources.

| Resource | Description |
|---|---|
| `SchemaLoader` | Contract for loading the raw representation of a schema. |
| `FullSchema` | Brings together the definitions of collections, structs, and resources. |
| `CollectionSchema` | Represents the definition of a collection. |
| `StructSchema` | Represents the definition of a reusable structure. |
| `ResourceSchema` | Represents the definition of a resource. |
| `FieldSchema` | Represents the definition of a field, including type, constraints, and properties. |
| `FieldType` | Contract for field types. |
| `ArrayType` | Represents a field type composed of array elements. |
| `StructReferenceType` | Intermediate representation of a structure reference during schema interpretation. |
| `StructType` | Represents the field type based on a structure. |
| `FieldConstraint` | Contract for field constraints. |
| `FieldProperty` | Contract for field properties. |
| `ResourceProperty` | Contract for resource properties. |
| `FieldTypeParser` | Contract for interpreting and creating `FieldType`. |
| `FieldConstraintParser` | Contract for interpreting and creating `FieldConstraint`. |
| `FieldPropertyParser` | Contract for interpreting and creating `FieldProperty`. |
| `ResourceComponentParser` | Contract for interpreting and creating `ResourceProperty`. |
| `ArrayTypeParser` | Interprets and creates `ArrayType`. |
| `StructTypeParser` | Interprets and creates `StructReferenceType`. |
| `FieldParserRegistry` | Receives `FieldTypeParser`, `FieldConstraintParser`, and `FieldPropertyParser`. |
| `ResourceComponentParserRegistry` | Receives `ResourceComponentParser`. |
| `FieldParserRegistration` | `Registration` that requires `FieldParserRegistry`. |
| `ResourceComponentParserRegistration` | `Registration` that requires `ResourceComponentParserRegistry`. |
| `ComponentTransformer` | Contract for schema component transformers. |
| `ComponentValidator` | Contract for schema component validators. |
| `PreValidator` | Annotation that identifies transformers executed before component validation. |
| `ComponentTransformerRegistry` | Receives `ComponentTransformer`. |
| `ComponentValidatorRegistry` | Receives `ComponentValidator`. |
| `ComponentTransformerRegistration` | `Registration` that requires `ComponentTransformerRegistry`. |
| `ComponentValidatorRegistration` | `Registration` that requires `ComponentValidatorRegistry`. |

## 3. Content processing

Content processing components are organized around `Content`, collection processors, and entities responsible for parsing, validation, and transformation.

| Resource | Description |
|---|---|
| `Content` | Represents immutable content. `rebuild` allows building a new instance from existing content. |
| `CollectionContentProcessor` | Collection content processor. |
| `FieldContentParser` | Interprets the content of a field. |
| `FieldConstraintContentValidator` | Validates a field value according to a `FieldConstraint`. |
| `FieldPropertyContentValidator` | Validates a field value according to a `FieldProperty`. |
| `FieldPropertyContentTransformer` | Transforms a field value according to a `FieldProperty`. |
| `FieldContentParserFactory` | Contract to produce a `FieldContentParser`. |
| `ConstraintContentValidatorFactory` | Contract to produce a `FieldConstraintContentValidator`. |
| `PropertyContentValidatorFactory` | Contract to produce a `FieldPropertyContentValidator`. |
| `PropertyContentTransformerFactory` | Contract to produce a `FieldPropertyContentTransformer`. |
| `FieldContentParserFactoryRegistry` | Receives `FieldContentParserFactory`. |
| `FieldContentValidatorFactoryRegistry` | Receives `ConstraintContentValidatorFactory` and `PropertyContentValidatorFactory`. |
| `FieldContentTransformerFactoryRegistry` | Receives `PropertyContentTransformerFactory`. |
| `FieldContentParserRegistration` | `Registration` that requires `FieldContentParserFactoryRegistry`. |
| `FieldContentValidatorRegistration` | `Registration` that requires `FieldContentValidatorFactoryRegistry`. |
| `FieldContentTransformerRegistration` | `Registration` that requires `FieldContentTransformerFactoryRegistry`. |
| `AttributeContentValidator` | Validates collection content according to its attributes. |
| `AttributeContentTransformer` | Transforms collection content according to its attributes. |
| `AttributeContentValidatorFactory` | Contract to produce an `AttributeContentValidator`. |
| `AttributeContentTransformerFactory` | Contract to produce an `AttributeContentTransformer`. |
| `AttributeContentFactoryRegistry` | Receives `AttributeContentValidatorFactory` and `AttributeContentTransformerFactory`. |
| `AttributeContentRegistration` | `Registration` that requires `AttributeContentFactoryRegistry`. |

## 4. System fields

| Resource | Description |
|---|---|
| `SystemField` | Contract for defining reserved system fields. |
| `IDField` | `SystemField` implementation that reserves the `id` field. |

## 5. Execution flow

Resources related to operation execution, interception, filtering, data validation, and hook execution.

| Resource | Description |
|---|---|
| `Context` | Context associated with execution, used to transport information between flow components. |
| `InputMetadata` | Input metadata, containing parameters and headers. |
| `OutputMetadata` | Output metadata, containing headers. |
| `ReactiveSingler` | Reactive contract to represent a single result. |
| `ReactiveStream` | Reactive contract to represent a sequence of results. |
| `CollectionOperationExecutor` | Executor of operations on collections. |
| `CRUDRepository` | Contract for implementing persistence operations. |
| `InputInterceptor` | Contract for input interceptors. |
| `OutputInterceptor` | Contract for output interceptors. |
| `TopOutputInterceptor` | Output interceptor specification with elevated priority. |
| `PreContentProcessing` | Annotation that identifies input interceptors executed before content processing. |
| `InputInterceptorFactory` | Contract to produce an `InputInterceptor`. |
| `OutputInterceptorFactory` | Contract to produce an `OutputInterceptor`. |
| `InterceptorFactoryRegistry` | Receives `InputInterceptorFactory` and `OutputInterceptorFactory`. |
| `InterceptorRegistration` | `Registration` that requires `InterceptorFactoryRegistry` and `CRUDRepository`. |
| `Filter` | Contract for individual execution flow filters. |
| `TopFilterChain` | Contract for the individual chain executed before individual filters. |
| `FilterFactory` | Contract to produce a `Filter`. |
| `TopFilterChainFactory` | Contract to produce a `TopFilterChain`. |
| `FilterFactoryRegistry` | Receives `Filter` and `TopFilterChain` factories. |
| `FilterRegistration` | `Registration` that requires `FilterFactoryRegistry` and `CRUDRepository`. |
| `DataValidator` | Contract for data validation. |
| `DataValidatorFactory` | Contract to produce a `DataValidator`. |
| `DataValidatorFactoryRegistry` | Receives `DataValidatorFactory`. |
| `DataValidatorRegistration` | `Registration` that requires `DataValidatorFactoryRegistry` and `CRUDRepository`. |
| `OnCreate` | Contract for creation hooks. |
| `OnUpdate` | Contract for update hooks. |
| `OnDelete` | Contract for deletion hooks. |
| `OnFind` | Contract for query hooks. |
| `OnCreateFactory` | Contract to produce an `OnCreate`. |
| `OnUpdateFactory` | Contract to produce an `OnUpdate`. |
| `OnDeleteFactory` | Contract to produce an `OnDelete`. |
| `OnFindFactory` | Contract to produce an `OnFind`. |
| `HookFactoryRegistry` | Receives factories for the four types of hooks. |
| `HookRegistration` | `Registration` that requires `HookFactoryRegistry`. |
