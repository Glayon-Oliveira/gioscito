# 1. Overview

Gioscito uses schemas to define the structure and behavior of data in a collection. From these definitions, it organizes processing and the operations of data creation, query, update, and deletion.

## 1.1. Schema preparation

Operation begins with the schema definition, which describes collections, structs, resources, and their respective components.

The schema goes through two stages:

1. **Interpretation:** declarations are interpreted and converted into the corresponding components.
2. **Post-processing:** the schema can be validated and transformed, including the resolution of references between structures.

In the end, the schema provides the definitions used by operations on data.

### 1.2. Pipeline definition

Once the schema has been interpreted and processed, it is used to create the pipelines that define how incoming requests are handled.

A pipeline represents a configured execution flow. It consists of an input, an ordered sequence of steps, and an output. Each pipeline is identified by the required `command` and `method` properties.

The input defines the request data made available to the pipeline, while the output controls how the final result is delivered.

Steps provide the pipeline's functionality. Each step is configured through a template, which supplies its behavior and defines the available configuration. The combination of these steps determines the processing performed by the pipeline.

### 1.3. Pipeline execution

When a request is received, the corresponding pipeline prepares its execution context and input according to its configuration. This includes making command variables and query information available, checking required request parameters and headers, and applying the configured input processing, including filters and input interceptors.

Once input processing is complete, the pipeline executes its steps in order. Each step receives the result produced by the preceding step and generates an output that may be empty.

During execution, steps can work with two types of content: regular content, represented as a map of values, and update content, represented as a map of update operators. However, the pipeline output can only produce regular content.


# 2. Schema definition and preparation

The schema defines the collections, reusable structures, resources, and pipeline configurations that Gioscito will use. Its preparation comprises the interpretation of declarations and a subsequent stage of validation and transformation.

### Example

```yaml
collections:
  users:
    name: string
    tags:
      type: array:string
      constraints:
        nullable: false
    age:
      type: integer
      required: true
      constraints:
        nullable: true
    address: struct:Address
    
    created_at:
      type: datetime:timestamp
      readonly: PRESERVE
      default: auto::now
      constraint:
        nullable: false

structs:
  Address:
    street: string
    number: integer

  SearchCriteria:
    title: string
    age: integer

application_settings:
  timeout: 30
  enabled: true

pipe:
  search_users:
    command:
      - users
      - ${id}
      - search
    method: POST
    input:
      collection: users
      body:
        type: NORMAL
        ignore_fields:
          - tags
      param:
        minimum_age:
          field: age
          required: true
      header:
        - Authorization
      query:
        - name
        - age
    
    output:
      limit:
        max: 100
        default: 20

    steps:
      - normalize_search:
          use: NORMALIZE_SEARCH
          input:
            struct: SearchCriteria
            body: NORMAL
            binding:
              title: name
            type: UNI

      - find_users:
          use: CRUD
          collection: users
          operation: FIND
          by: query

  service_status:
    command:
      - status
    method: GET
    output: {}
    steps:
      - status_response:
          use: STATUS
          status: 200

# **Note:** This example is intended to illustrate the general schema structure and should not be used as a reference for determining which resources, properties, or configurations are supported.
```

## 2.1. Schema structure

A YAML schema has three high-level reserved properties:

- `collections`: defines collections and their respective fields.
- `structs`: defines reusable structures, also composed of fields.
- `pipe`: defines pipeline configurations.

In addition to these properties, user-defined names can represent resources.

Fields of collections and structs can declare a type directly or use a map to specify the type, constraints, and additional properties. The `default` property specifies a default value for a field, while `nullable` is a constraint that determines whether the field can hold a null value.

The `array` and `struct` types allow representing composite structures. Arrays are one-dimensional, while fields of type `struct` reference structures declared in the schema.

### Pipeline configuration

The `pipe` property defines the pipelines available in the schema. Each pipeline is identified by its required `command` and `method` properties.

The `command` property represents a sequence of URI segments, which can be fixed or variable. Each segment must follow the applicable URI segment rules. Variable segments are declared using braces and must reference fields in the data structure associated with the pipeline. The `id` variable is also permitted when the referenced structure is a collection.

Defining variables in `command` requires an input configuration, since the input establishes the data structure used to validate those references.

The `method` property specifies the HTTP method associated with the pipeline. Supported methods are `GET`, `POST`, `PUT`, `PATCH`, and `DELETE`.

#### Input configuration

The input configuration is optional. When defined, it must reference either a collection or a reusable structure through the `collection` or `struct` property, respectively.

Additional properties configure how request data is made available to the pipeline:

- `body`: Defines the expected body content type. It accepts `NORMAL` or `UPDATE`, or a map containing a `type` property and an optional `ignore_fields` collection. The latter specifies fields to be removed from the incoming body.
- `param`: Defines a mapping between request parameter names and fields in the referenced data structure. Each entry can directly specify the field name or use a map containing `field` and an optional `required` property. The latter indicates whether the parameter is mandatory and defaults to `false`.
- `header`: Defines a collection of request headers that must be present.
- `query`: Defines whether query processing is enabled or specifies which fields can be considered when building queries. It accepts a boolean or a collection of strings or maps. `true` enables query processing, while `false` disables it. String entries identify the fields considered, while map entries associate field names with the `ignore` directive. A collection must use one of these two forms and cannot mix strings and maps.

#### Steps

A pipeline contains an ordered collection of steps. Each step is represented by a map containing a single entry, whose value is a configuration map. The `use` property identifies the template that supplies the step's behavior and determines its available configuration options.

Depending on the template, a step can define an input configuration containing the following properties:

- `collection` or `struct`: References a collection or reusable structure, following the same rules as the pipeline input.
- `body`: Defines the expected body content type, accepting `NORMAL` or `UPDATE`.
- `binding`: Maps input body fields to fields in the step's referenced structure. Each map key identifies a destination field, while its value identifies the corresponding source field. This is useful when the source and destination structures use different field names.
- `type`: Specifies the expected input cardinality. `UNI` represents a single value, `MULTI` represents a stream of values, and `EITHER` accepts either form.

Each step has input and output contracts that describe the content it receives and produces. These contracts can be configured directly in the step declaration, but templates can also define or control them, potentially reducing or eliminating the need for explicit configuration.

Templates may impose requirements on their configuration and on the content handled by their steps. Their selection and configuration must therefore account for the requirements of other steps to avoid incompatibilities throughout the pipeline.

#### Output configuration

The output configuration controls the final result produced by the pipeline.

The `limit` property accepts a map containing `max`, `default`, or both, with numeric values. `max` defines the maximum accepted limit, while `default` specifies the limit used when none is provided. These values are applied when initializing the query associated with the pipeline.

## 2.2. Schema interpretation

The schema declared in YAML is interpreted to produce its internal representation. During this stage, declarations are converted into the corresponding components, including types, constraints, and properties of fields, as well as properties of resources.

Interpretation depends on the components that Gioscito recognizes. When a declaration contains a key for which there is no corresponding parser, an interpretation error occurs.

References to structures declared by fields of type `struct` are initially represented as references, without yet incorporating the corresponding structure.

## 2.3. Post-processing

After interpretation, the schema undergoes a post-processing stage, in which its components can be validated and transformed.

Transformations can modify the representation of components and add attributes to collections. These attributes are not defined directly in YAML and can be introduced during this stage.

Post-processing also resolves references to structs. Each reference is associated with the corresponding structure, producing a `StructType`. If the referenced structure does not exist, processing throws an exception.

### Pipeline validation

Pipeline definitions are validated during this stage to ensure that their references, configurations, and execution contracts are consistent.

**References and declarations**

The validation checks whether variable segments in `command` correspond to fields in the referenced data structure. The `id` variable is always accepted when the referenced structure is a collection.

Fields referenced by input parameters must also exist in the associated structure.

The referenced collections and structures must exist. Bindings configured for step inputs are also checked to ensure that their source and destination fields are valid.

**Pipeline equivalence**

Pipelines are checked for equivalence to prevent conflicting definitions. This check considers:

- The number of segments in `command` and the corresponding fixed segment names. Variable segments in the same position are considered equivalent, regardless of their names.
- The `method` property.
- Required parameters, excluding optional parameters.
- All declared headers.

**Input and output compatibility**

The validation checks the relationship between the pipeline input and its first step, as well as between successive steps.

The first step must accept the content provided by the pipeline input. For example, if the step requires a body but the pipeline input does not define one, validation fails. Bindings between the pipeline input and the first step are also checked.

For successive steps, each input must be compatible with the preceding output. If a step requires a body but the preceding output does not provide one, validation fails. When an output uses `SAME`, the validation looks for the most recent preceding body, which may also come from the pipeline input. If no such body exists, validation fails.

The compatibility of input and output cardinality is also verified. Step inputs can accept `UNI`, `MULTI`, or `EITHER`, while outputs can produce `UNI`, `STREAM`, `EITHER`, or `SAME`. The `SAME` output type uses the most recent preceding output type, following the same lookup approach used for body compatibility.

An output of type `EITHER` is accepted by the following step even when its input accepts only one cardinality. The pipeline input always provides `UNI`, so its first step must accept that type.

At the end of this stage, the schema is prepared for pipeline creation and execution.


# 3. Content processing

Content processing applies schema definitions to both regular content and update content, interpreting values, validating them, and performing the corresponding transformations.

## 3.1. Field processing

Processing begins with parsing field values. Next, each field goes through transformation and validation stages.

The sequence of these stages is:

1. Transformations that must occur before validation.
2. Validation of constraints and properties that have validators.
3. Other transformations.

Array-type fields that have a null value are converted into empty arrays.

Constraints are validated before properties that have corresponding validators.

Although properties can define both validations and transformations, constraints are preferable for independent validations. A property can perform validations when behavior depends on a property with more complex operation.

### 3.2. Default values and nullability

Fields can define a `default` property and a `nullable` constraint.

The `nullable` constraint determines whether a field can hold a null value. When set to `false`, a null value causes a validation error. However, when a default value is defined, this constraint does not reject the null value.

The `default` property specifies a value compatible with the field's type. During transformation, the default value is assigned to the field, preventing any further transformations from being applied to it.

## 3.3. Attribute processing

In addition to fields, content may have attributes that participate in its processing.

Attribute processing can consider the complete content and use one or more related attributes to perform validations and transformations.

Attributes can be introduced during schema post-processing, not being limited to declarations made directly in YAML.

## 3.4. Nested structures

Arrays and structs allow content to have nested structures. The processing of these structures considers their inner elements and fields, allowing the application of parsing, validations, and transformations at different levels.

Behavior can act on the internal values of a structure, on the array or struct itself, or on both, according to the scope defined for processing.

# 4. Pipeline execution

Pipelines define how incoming requests are processed, from input preparation to final output. Their execution involves preparing the execution context, processing the request input, executing the configured steps, and controlling the resulting output.

This section describes the mechanisms involved in pipeline execution and how their different stages interact.

## 4.1. Execution flow

Pipeline execution begins with the preparation of the information required by its steps. The request input is processed according to the pipeline configuration before execution enters the configured step sequence.

Each step receives the result of the preceding step and produces an output that can be used by subsequent steps. The execution continues through the configured steps until the pipeline output controls the final result delivered to the client.

The following sections describe the mechanisms involved in these stages and their respective behaviors.

### 4.2. Command variables

Variables declared in the pipeline command are extracted from the request and added to the execution context under their respective names. Their values are parsed according to the corresponding fields in the data structure referenced by the pipeline input. Parsing errors are reported during input preparation.

## 4.4. Parameters and headers

Pipelines can receive, in addition to the main content, input metadata containing parameters and headers.

Configured parameters are associated with fields in the referenced data structure. Their values are parsed according to the corresponding field types, and any parsing errors are reported. Required parameters and headers that are absent also cause an error.

Parameters are mainly used to provide additional information to the pipeline, such as filtering, pagination, and sorting criteria. When query processing is enabled, these parameters are interpreted to build a `PsQuery`, according to the rules described in the next section. The resulting query is made available in the execution context under the `query` key.

Headers are provided separately from parameters. They are not converted into query criteria and can be used by components participating in pipeline execution.

On output, metadata can contain headers that will be forwarded along with the result. Thus, input and output metadata allow transporting complementary information without incorporating it directly into the processed content.

## 4.4. Conversion of parameters into queries

When query processing is enabled, input parameters are used to build a `PsQuery`. This process recognizes filtering, pagination, and sorting parameters and converts their values according to the rules of each category.

The resulting `PsQuery` is stored in the execution context under the `query` key.

### 4.4.1. Filters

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

### 4.4.2. Pagination

Pagination uses the limit and start parameters.

- limit defines the number of records per page. Its default value is -1, indicating no limit.
- start defines the query start. Its default value is 0.

The pipeline output can configure a maximum (max) and a default (default) for limit. When max is configured, the requested limit cannot exceed it. If limit is not provided, the configured default is used, if any.

When limit is provided, start represents the page number, starting at zero. When limit is not provided, start represents the offset from which records will be retrieved.

### 4.4.3. Sorting

Sorting is defined by the sort parameter, which provides the fields used to sort the results.

The direction can be indicated individually per field: the - prefix indicates descending order (DESC), while the absence of this prefix indicates ascending order (ASC). When a direction is provided globally at the end of the specification, it is applied to all fields.

### 4.4.4. Query field validation

After query construction, the fields used in filtering and sorting criteria are verified against the collection schema.

Therefore, paths provided in parameters must correspond to fields declared in the schema. Value conversion does not replace this verification: it ensures value interpretation, while subsequent validation checks the compatibility of used fields with the collection structure.

Fields marked as ignored in the query configuration are treated as unknown fields. If a parameter with one of these names is provided, it causes an error, just like any other unknown field.

## 4.5. Input filters

The request passes through the configured input filter chain before the remaining input processing takes place. This occurs before ignored body fields are removed, input interceptors are executed, and content processing is performed.

## 4.6. Ignored body fields

The pipeline input can configure fields to be ignored in the request body. These fields are removed before input interceptors and content processing are executed, so they are not included in the subsequent processing stages.

## 4.7. Input interceptors

Input interceptors are executed in two groups, around the content processing stage.

Interceptors implementing `PreContentProcessing` are executed first, before content processing. The remaining input interceptors are executed afterward.

Input interceptors are associated with the data structure referenced by the pipeline input and are available only when an input is configured. When no body is configured, no content processing takes place between the two groups, but their execution order remains the same.

## 4.8. Content processing

Content processing is performed when a body is configured in the pipeline input. Since the body relies on the input's referenced data structure, content processing requires an input to be defined.

The body can be processed as regular content (`NORMAL`) or update content (`UPDATE`). In either case, the corresponding schema definitions are applied according to the content processing rules described in the previous chapter.

## 4.8. Step execution

Pipeline steps are executed in their configured order. The first step receives the flow produced during input preparation, while each subsequent step receives the output of the preceding one.

For each step, the incoming content is first processed according to its configured bindings, if any. It then passes through the step's input interceptors before the step is executed. After execution, its output passes through the output interceptors and becomes the incoming flow for the next step, if one exists. This process is repeated until all configured steps have been invoked.

The incoming flow must be compatible with the step's expected input type. An incompatible flow produces an error.

An error reported by a step does not prevent subsequent steps from being invoked. After all steps have been executed, if no status has been defined, the pipeline uses `200` as the default status.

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
      
## 5.5. Resources

Resources are named definitions declared in the schema. Each resource type defines its own configuration structure and behavior.

### 5.5.1. CRUD

The `CRUD` resource generates pipelines for the four CRUD operations, using the `CRUD` template.

```yaml
CRUD:
  create:
    CREATE: tasks
  update:
    UPDATE: tasks
  find:
    FIND: tasks
  delete:
    DELETE: tasks
```

Each operation accepts a map where each key defines a pipeline name (`pipeName`) and its value identifies the collection (`collectionName`).

- `create`: generates one pipeline using the `CREATE` operation.
- `update`: generates two pipelines, one using `query` and another using `id`.
- `find`: generates two pipelines, one using `query` and another using `id`.
- `delete`: generates two pipelines, one using `query` and another using `id`.

For `update`, `find`, and `delete`, the pipeline using `id` receives the `_BY_ID` suffix in its name. Its generated step uses `by: id` and `not_found_error: true`.

The generated steps follow the configuration and behavior described for the `CRUD` template.

## 5.6. Templates

Templates define the behavior provided by pipeline steps. Each template has its own configuration properties.

### 5.6.1. CRUD

The `CRUD` template provides steps for creating, finding, updating, and deleting records from a collection.

```yaml
steps:
  - <step-name>:
      use: CRUD
      collection: tasks
      operation: FIND
      by: id
      not_found_error: false
```

- `use`: identifies the template used by the step.
- `collection`: identifies the collection used as the structural type for the generated step.
- `operation`: operation to execute. Accepted values are:
  - `CREATE`: creates a record.
  - `FIND`: retrieves records.
  - `UPDATE`: updates records.
  - `DELETE`: deletes records.
- `by`: determines how records are selected. Accepted values are `id` and `query`. This property is only available for `FIND`, `UPDATE`, and `DELETE`.
- `not_found_error`: determines whether an error is raised when no record matching the specified identifier is found. It is only available when `by` is set to `id`. When omitted or set to `false`, a missing record produces an empty result instead of an error.

**Notes:**
- The template automatically configures the generated step's input and output using the specified collection as its structural type. Therefore, no separate input and output configuration is required for the step.
- When `by` is set to `id`, the identifier must be available in the execution context under the `id` key. Defining it as a command variable is recommended.

**Generated step behavior**

| Operation | Input Body | Output body | Flow type | Status |
|---|---|---|---|---|
| `CREATE` | NORMAL | NORMAL | `UNI` | `201` |
| `FIND` (`id`) | No content | | NORMAL | `UNI` | `200` |
| `FIND` (`query`) | No content | No content | — | `200` |
| `UPDATE` | UPDATE | NORMAL, except when `by` is `query` | `EITHER` | `200` |
| `DELETE` | No content | No content | `UNI` | `204` |

### 5.6.2. STATUS

The `STATUS` template defines the status associated with a step's output.

```yaml
steps:
  - <step-name>:
      use: STATUS
      status: 204
      empty_status: 204
      error_status: 200
```

- `use`: identifies the template used by the step.
- `status`: status assigned to the resulting flow.
- `empty_status`: status assigned when the incoming flow is empty.
- `error_status`: status used when an error occurs. The original error is rethrown with the specified status.

**Generated step behavior**

The generated step declares `SAME` for both its input and output flow types, as well as for its body. It does not modify the incoming flow or its content; it only changes the associated status.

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

## Context

| `GioscitoContext` | Configuration context for Gioscito, bringing together registries, registrations, and the repository. |
| `BaseContext` | Base context shared by the context components. |
| `SchemaParserContext` | Holds the registries of schema parsers and schema processing components. |
| `ContentBuilderContext` | Holds the factory registries for content processing components. |
| `FlowBuilderContext` | Holds the factory registries for components that make up the execution flow. |
| `WithBaseContext` | Contract for setting a `BaseContext`. Applicable to all components in registries known to `GioscitoContext`. |
| `WithSchemaParserContext` | Contract for setting a `SchemaParserContext`. Applicable to components in registries known to `SchemaParserContext`. |
| `WithContentBuilderContext` | Contract for setting a `ContentBuilderContext`. Applicable to components in registries known to `ContentBuilderContext`, schema processing components, and components in registries related to the `default` property. |
| `WithFlowBuilderContext` | Contract for setting a `FlowBuilderContext`. Applicable to components in registries known to `FlowBuilderContext`. |

## 2. Registries

| Resource | Description |
|---|---|
| `CloseableRegistry` | Registry of multiple collections, with entity insertion, removal, and sorting operations. When closed, prevents further modifications and initiates sorting. Provides collection views, which must only be traversed after closing. |
| `Registration` | Contract for registration specifications. Declares required classes through `requires()` and defines the registration process. |
| `AbstractRegistration` | Base class for modules that implement one or more `Registration`. Provides dependency storage and helper methods to control the registration process. |

## 3. Schema

The schema model, its elements, and interpretation mechanisms are defined by the following resources.

| Resource | Description |
|---|---|
| `SchemaLoader` | Contract for loading the raw representation of a schema. |
| `FullSchema` | Brings together the definitions of collections, structs, and resources. |
| `CollectionSchema` | Represents the definition of a collection. |
| `StructSchema` | Represents the definition of a reusable structure. |
| `ResourceSchema` | Represents the definition of a resource. |
| `PipeSchema` | Represents the definition of a pipe. |
| `FieldSchema` | Represents the definition of a field, including type, constraints, and properties. |
| `FieldType` | Contract for field types. |
| `ArrayType` | Represents a field type composed of array elements. |
| `StructReferenceType` | Intermediate representation of a structure reference during schema interpretation. |
| `StructType` | Represents the field type based on a structure. |
| `FieldConstraint` | Contract for field constraints. |
| `FieldProperty` | Contract for field properties. |
| `ResourceProperty` | Contract for resource properties. |
| `PipeInput` | Defines the pipe input configuration. |
| `PipeOutput` | Defines the pipe output configuration. |
| `PipeStep` | Contract for a pipe step. |
| `PipeStepInput` | Defines the input configuration of a pipe step. |
| `PipeStepOutput` | Defines the output configuration of a pipe step. |
| `PipeStepProperty` | Contract for a pipe step property. |
| `StepTemplate` | Contract for a template that creates a pipe step. |
| `StepTemplateRegistry` | Receives `StepTemplate` |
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
| `PipeSchemaValidator` | Validates pipe schema components before pipeline validation. |
| `PreValidator` | Annotation that identifies transformers executed before component validation. |
| `ComponentTransformerRegistry` | Receives `ComponentTransformer`. |
| `ComponentValidatorRegistry` | Receives `ComponentValidator`. |
| `ComponentTransformerRegistration` | `Registration` that requires `ComponentTransformerRegistry`. |
| `ComponentValidatorRegistration` | `Registration` that requires `ComponentValidatorRegistry`. |

## 4. Content processing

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

## 5. System fields

| Resource | Description |
|---|---|
| `SystemField` | Contract for defining reserved system fields. |
| `IDField` | `SystemField` implementation that reserves the `id` field. |

## 6. Execution flow

Resources related to operation execution, interception, filtering, data validation, and hook execution.

| Resource | Description |
|---|---|
| `Context` | Context associated with execution, used to transport information between flow components. |
| `InputMetadata` | Input metadata, containing parameters and headers. |
| `OutputMetadata` | Output metadata, containing headers. |
| `ReactiveSingler` | Reactive contract to represent a single result. |
| `ReactiveStream` | Reactive contract to represent a sequence of results. |
| `PipeExecutor` | Responsible for executing a pipeline. |
| `PipeStepChain` | Responsible for executing the step chain. |
| `PipeStepExecutor` | Contract for creating the executor associated with a step. |
| `PipeStepExecutorFactory` | Contract for creating a step executor. |
| `PipeStepExecutorFactoryRegistry` | Receives `PipeStepExecutorFactory`. |
| `CRUDRepository` | Contract for implementing persistence operations. |
| `CRUDService` | Generic service for persistence operations. |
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
