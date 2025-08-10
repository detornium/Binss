# (DRAFT)
# **Binss: Structured Binary Serialization/Deserialization for Java**

**Binss** is a Java library for serializing and deserializing structured data to and from binary streams using annotations and customizable strategies. Designed for flexibility and readability, it supports rich features including conditionally serialized fields, dynamic type mapping, offset handling, and more.

---

## Features

- **Annotation-Driven Serialization:** Declaratively define field behavior using annotations like `@Order`, `@NumberType`, and `@Condition`.

- **Custom Serializers:** Plug in custom logic using `@SerializedBy`.
- **Offset and Reference Support:** Manage position-dependent data via `@Offset` and `@RefPlaceholder`.
- **Conditional Fields:** Include/exclude fields based on evaluated expressions.
- **Collection and Map Support:** Handle lists, arrays, and maps with length-based or computed strategies.
- **Dynamic Typing:** Deserialize into type variants at runtime using `@DynamicType`.
- **Enum and Raw Data Serialization:** Built-in strategies for enums and raw byte arrays.
- **Type Conversion:** Register value converters for non-trivial type mappings.
- **Robust Error Handling:** Detects mismatches, invalid conditions, and unsupported constructs.

---

## Core Annotations

| Annotation                  | Description                                                     |
| --------------------------- | --------------------------------------------------------------- |
| `@Order`                    | Specifies the read/write order of fields.                       |
| `@NumberType`               | Defines the number format (e.g., signed/unsigned, bit width).   |
| `@NullTerminatedStringType` | Reads/writes null-terminated strings of fixed max length.       |
| `@RawData`                  | Used for raw byte arrays. Length may be fixed or referenced.    |
| `@RefPlaceholder`           | Declares reference placeholders to be used in later fields.     |
| `@Condition`                | Makes field serialization conditional.                          |
| `@SequenceLength`           | Controls how many items are read into a sequence.               |
| `@DynamicType`              | Provides runtime type resolution via condition evaluation.      |
| `@ImplementedBy`            | Specifies concrete implementation for interfaces (e.g., `Map`). |
| `@SerializedBy`             | Registers custom serializer class.                              |
| `@Offset`                   | Marks field as an offset placeholder.                           |

---

## Number Serialization

Use the `@NumberType` annotation to specify the format of a number.

```Java
@Order(0)
@NumberType(Type.UNSIGNED_BYTE)
private int smallValue;

@Order(1)
@NumberType(Type.SIGNED_SHORT)
private short shortValue;

@Order(2)
@NumberType(Type.UNSIGNED_INT)
private long largeValue;
```
###  Supported `Type` Enum Values

| Type             | Description                    | Byte Size | Precision / Notes         |
| ---------------- | ------------------------------ | --------- | ------------------------- |
| `SIGNED_BYTE`    | 8-bit signed integer           | 1 byte    | Range: -128 to 127        |
| `UNSIGNED_BYTE`  | 8-bit unsigned integer         | 1 byte    | Range: 0 to 255           |
| `SIGNED_SHORT`   | 16-bit signed integer          | 2 bytes   | Range: -32,768 to 32,767  |
| `UNSIGNED_SHORT` | 16-bit unsigned integer        | 2 bytes   | Range: 0 to 65,535        |
| `SIGNED_INT`     | 32-bit signed integer          | 4 bytes   | Range: ±2.1 billion       |
| `UNSIGNED_INT`   | 32-bit unsigned integer        | 4 bytes   | Range: 0 to ~4.29 billion |
| `SIGNED_LONG`    | 64-bit signed integer          | 8 bytes   | Range: ±9.22 quintillion  |
| `FLOAT`          | 32-bit IEEE 754 floating point | 4 bytes   | ~7 decimal digits         |
| `DOUBLE`         | 64-bit IEEE 754 floating point | 8 bytes   | ~15–16 decimal digits     |

> ⚠️ `UNSIGNED_LONG` is **not supported** because Java does not provide an unsigned 64-bit type. Use `SIGNED_LONG` with caution or implement a custom serializer if unsigned semantics are required.

---

## String Serialization

Binss uses null-terminated strings to support fixed-length string fields. The annotation `@NullTerminatedStringType(maxLength)` indicates the maximum size in bytes of the field, including the null terminator.

```Java
@Order(0)
@NullTerminatedStringType(10)
private String name;
```

> This field will be serialized using at most 10 bytes, where the string is null-terminated. If the string is shorter, remaining bytes will be set to `0x00`. If it's longer, an exception will be thrown during serialization.

---

## Enum Serialization

Binss provides robust support for serializing enums to binary using multiple strategies. You can serialize enums by their ordinal, name, or a custom value using field-level or enum-declared annotations.

The `@EnumType` annotation configures how enum values are serialized and deserialized.

```Java
@EnumType(
    valueRetrieval = EnumType.ValueRetrieval.LOOKUP,
    valueRetrievalMethod = "getCode",
    lookupMethod = "fromCode",
    value = Type.UNSIGNED_BYTE
)
```

| Parameter              | Description                                                                                                                      |
| ---------------------- | -------------------------------------------------------------------------------------------------------------------------------- |
| `valueRetrieval`       | Strategy to extract the enum value. One of: `ORDINAL`, `NAME`, `LOOKUP`.                                                         |
| `valueRetrievalMethod` | (Used with `LOOKUP`) Method name to extract the value for serialization. Can be replaced by `@EnumType.Value`.                   |
| `lookupMethod`         | Method to resolve enum from a value. Can be replaced by `@EnumType.Lookup`. If omitted, Binss builds a lookup map automatically. |
| `value`                | Required. Specifies how the enum value is represented in the binary stream (e.g., `Type.UNSIGNED_BYTE`).                         |
| `length`               | Applies only when using `Type.STRING`. Specifies the maximum byte length of the null-terminated string.                          |
### Value retrieval modes

#### 1. `ORDINAL` (Default)

Serializes using the enum's ordinal (position).
```Java
@Order(0)
@EnumType(Type.UNSIGNED_BYTE)
private MyEnum value;
```
> Uses `enum.ordinal()` for serialization, and `values()[index]` for deserialization.

---
#### 2. `NAME`

Serializes the enum’s name as a null-terminated string.
```Java
@Order(0)
@EnumType(valueRetrieval = EnumType.ValueRetrieval.NAME, value = Type.UNSIGNED_BYTE, length = 12)
private MyEnum value;
```
> Uses `enum.name()` for serialization. Deserialization is done via `Enum.valueOf()`.

---
#### 3. `LOOKUP`

Serializes an enum using a custom value (e.g., `int`, `byte`, `String`). You must provide a method that returns the value, either by name or via `@EnumType.Value`.

```Java
@EnumType(
    valueRetrieval = LOOKUP,
    valueRetrievalMethod = "getCode",       // OR use @EnumType.Value
    lookupMethod = "fromCode",              // OR use @EnumType.Lookup
    value = Type.UNSIGNED_BYTE
)
private MyEnum value;
```
Example:
```Java
public enum Status {
    OK(1), FAIL(2), UNKNOWN(255);

    private final int code;

    Status(int code) { this.code = code; }

    @EnumType.Value
    public int getCode() { return code; }

    @EnumType.Lookup
    public static Status fromCode(int code) {
        return switch (code) {
            case 1 -> OK;
            case 2 -> FAIL;
            case 255 -> UNKNOWN;
            default -> throw new IllegalArgumentException("Invalid code: " + code);
        };
    }
}

```

> If `lookupMethod` is omitted and `@EnumType.Lookup` is not used, Binss generates a map automatically using the method specified in `valueRetrievalMethod` or via `@EnumType.Lookup` annotation.

---
## References

Binss supports **references** to share values between fields, control serialization order, and allow conditional or dynamic behavior based on previously read values.

The `@RefPlaceholder` annotation marks a field whose value will be **stored in the reference context** during serialization/deserialization. Other fields can then **use this stored value** by referring to it by name.

#### Syntax

```Java
@RefPlaceholder("name")
private int myValue;
```

| Parameter | Description                                                                                                                                                                                                                                                                    |
| --------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `value`   | Name of the placeholder under which the value will be stored.                                                                                                                                                                                                                  |
| `type`    | Determines when and how the placeholder is provided: `RefPlaceholder.Type.VALUE` stores the field’s **value** immediately after it is read/written; `RefPlaceholder.Type.REFERENCE` declares a **deferred reference** (space reserved, filled later). Defaults to `REFERENCE`. |

#### Example: Using a Reference for Length

```Java
@Order(0)
@RefPlaceholder("listSize")
@NumberType(Type.UNSIGNED_SHORT)
private int size;

@Order(1)
@SequenceLength(ref = "listSize")
private List<@NumberType(Type.UNSIGNED_BYTE) Integer> values;
```

> **During read** – `@RefPlaceholder` stores the read `size` value immediately, and `@SequenceLength` retrieves it to determine how many elements to read.
>
> **During write** – because `type` defaults to `REFERENCE`, Binss reserves space for the `size` field (deferred write). When the list is serialized, it calculates the element count, provides it to the placeholder, and writes it back into the reserved space.

#### Example: Using a Reference for Conditions

```Java
@Order(0)
@NumberType(Type.UNSIGNED_BYTE)
@RefPlaceholder(value = "version", type = RefPlaceholder.Type.VALUE)
private int version;

@Order(1)
@Condition("version >= 2")
@NullTerminatedStringType(20)
private String name;
```

> **During read** – `@RefPlaceholder` stores the `version` value immediately (`Type.VALUE` mode), making it available for the `@Condition` check before deciding whether to read `name`.
>
> **During write** – `version` is written directly to the stream, and `@Condition` evaluates whether `name` should be written. No deferred write is used here.

#### Example: Using a Reference for Offsets

```Java
@Order(0)
@RefPlaceholder("dataOffset")
@NumberType(Type.UNSIGNED_INT)
private long offset;

@Order(1)
@Offset(ref = "dataOffset")
private byte[] data;
```

> **During read** – `@RefPlaceholder` stores the `offset` value immediately, so `@Offset` can seek to that absolute position in the stream to read `data`.
>
> **During write** – by default (`REFERENCE`), Binss reserves space for the `offset` value. When `data` is written later, the actual byte position is calculated and provided to the placeholder, which fills in the reserved space with the correct offset.

---

## Conditional Serialization

Binss allows fields to be conditionally serialized and deserialized using the `@Condition` annotation. This enables schema evolution, versioning, and compact representation by omitting fields when conditions are not met.

Use the `@Condition` annotation to specify an expression that determines whether a field is included during serialization/deserialization.

```Java
@Order(0)  
@NumberType(Type.UNSIGNED_BYTE)  
@RefPlaceholder(value = "version", type = RefPlaceholder.Type.VALUE)  
private Integer version;  
  
@Order(1)  
@Condition("version >= 1")  
@NullTerminatedStringType(10)  
private String name;  
  
@Order(2)  
@Condition("version > 1")  
@NullTerminatedStringType(20)  
private String description;
```

> If `version == 0`: only `version` is read/written.    
> If `version == 1`: `name` is included.
> If `version > 1`: both `name` and `description` are included.

---

## Offsets

The `@Offset` annotation in **Binss** allows you to control **where** in the binary stream a value should be read from or written to. It defines an **absolute offset** — either constant or referenced dynamically — **relative to the beginning of the stream**.

This is particularly useful when binary data is not stored linearly, such as in:

- File headers with pointers to later sections
- Offset tables

#### Syntax

```Java
@Offset(value = 128)
private String text;
```

or

```Java
@Offset(ref = "textOffset")
private String text;
```

| Parameter | Description                                                          |
| --------- | -------------------------------------------------------------------- |
| `value`   | Absolute offset (constant). Default is `0`. Ignored if `ref` is set. |
| `ref`     | Name of a `@RefPlaceholder` whose value will be used as the offset.  |
- The field annotated with `@Offset` will be read from or written to the specified position.
- The offset is always **absolute** (from the start of the stream).

#### Example 1: Constant Offset

```Java
@Order(1)
@Offset(value = 128)
@NullTerminatedStringType(20)
private String footer;
```

#### Example 2: Offset from Placeholder

```Java
@Order(0)
@RefPlaceholder("textOffset")
@NumberType(Type.UNSIGNED_INT)
private int offset;

@Order(1)
@Offset(ref = "textOffset")
@NullTerminatedStringType(100)
private String text;
```

---

## Sequences

Binss supports serialization and deserialization of ordered containers such as **lists**, **arrays**, and **maps** using the `@SequenceLength` annotation. This annotation controls how many items are read from or written to the binary stream.

#### Supported Sequence Targets

Binss automatically assigns the appropriate serializer based on the Java type:

| Java Type         | Binss Serializer       | Notes                                    |
| ----------------- | ---------------------- | ---------------------------------------- |
| `T[]` (any array) | `ArraySerializer`      | Supports all primitive and object arrays |
| `Collection<T>`   | `CollectionSerializer` | Supports `List`, `Set`, etc.             |
| `Map<K, V>`       | `MapSerializer`        | Supports any `Map` type                  |

The number of elements must be either:

- Fixed by constant,
- Referenced from a field (`@RefPlaceholder`),
- Computed via expression, or
- Omitted (in which case the parser consumes elements until stream end or container-specific rules apply).

#### Fixed-Length List

```Java
@Order(0)  
@SequenceLength(10)  
private List<@NumberType(Type.UNSIGNED_BYTE) Integer> testList;
```

> Always reads/writes 10 items.

#### Length via Reference Field

```Java
@Order(0)  
@RefPlaceholder("listSize")  
@NumberType(Type.UNSIGNED_SHORT)  
private Integer listSize;  
  
@Order(1)  
@SequenceLength(ref = "listSize")  
private List<@NumberType(Type.UNSIGNED_BYTE) Integer> testList;
```

> Reads/writes `listSize` first, then that many items in the list.

#### Computed length via Expression

```Java
@Order(0)  
@RefPlaceholder(value = "n", type = RefPlaceholder.Type.VALUE)  
private @NumberType(Type.UNSIGNED_SHORT) int n;  
  
@Order(1)  
@RefPlaceholder(value = "j", type = RefPlaceholder.Type.VALUE)  
private @NumberType(Type.UNSIGNED_SHORT) int j;  
  
@Order(2)  
@SequenceLength(expression = "n * j")  
private List<@NumberType(Type.UNSIGNED_BYTE) Integer> testList;
```

> Computes the length using the formula `"n * j"` based on previously captured values.

#### Implicit Length (stream until EOF)

```Java
@Order(0)  
private List<@NumberType(Type.SIGNED_INT) Integer> testList;
```

#### Array sequences

```Java
@Order(0)  
private @NumberType(Type.UNSIGNED_INT) long @SequenceLength(3) [] longArray;
```

> Applies `@SequenceLength` directly to the array type.

#### Map Sequences

```Java
@Order(0)  
@RefPlaceholder("size")  
@NumberType(Type.SIGNED_INT)  
private Integer size;  
  
@Order(1)  
@SequenceLength(ref = "size")  
private Map<@NullTerminatedStringType(20) String, @NumberType(Type.SIGNED_INT) Integer> map;
```

---

## Dynamic Type Serialization

Binss supports dynamic, condition-based polymorphic serialization using the `@DynamicType` annotation. This enables a field or an element in a collection to be deserialized into different types based on runtime expressions.

---
#### Basic Syntax

```Java
@DynamicType({
    @DynamicType.Selector(condition = @Condition("..."), type = SomeClass.class),
    ...
})
```

Each `@Selector` maps a condition to a target type. Binss evaluates the conditions in order during deserialization and uses the first match.

---
#### Where You Can Use `@DynamicType`

You can apply `@DynamicType`:

- On **fields** of type `Object` or superclass/interface.
- On **map values** in annotated maps.
- On **list elements** (`List<@DynamicType(...) Object>`)
- On **set elements** (`Set<@DynamicType(...) Object>`)
- On **array elements** (`Object @DynamicType(...) []`)

> ✅ Dynamic typing is supported on **any serializable type**, not just top-level fields or maps.

---

#### Example 1: Single Object Dispatch

```Java
@Order(0)
@RefPlaceholder(value = "type", type = RefPlaceholder.Type.VALUE)
@NullTerminatedString(10)
private String type;

@Order(1)
@DynamicType({
    @DynamicType.Selector(condition = @Condition("type == 'A'"), type = AData.class),
    @DynamicType.Selector(condition = @Condition("type == 'B'"), type = BData.class),
    @DynamicType.Selector(condition = @Condition("type == 'C'"), type = CData.class)
})
private Data data;
```

---

#### Example 2: Map with Dynamic Values

```Java
@Order(1)
@SequenceLength(ref = "elementsCount")
@ImplementedBy(LinkedHashMap.class)
private Map<
    @RefPlaceholder(value = "type", type = RefPlaceholder.Type.VALUE) @NullTerminatedString(10) String,
    @DynamicType({
        @DynamicType.Selector(condition = @Condition("type == 'A'"), type = AData.class),
        @DynamicType.Selector(condition = @Condition("type == 'B'"), type = BData.class),
        ...
    }) Object
> dataMap;
```

---

## Raw Data Serialization

Binss supports efficient serialization and deserialization of raw binary data using the `@RawData` annotation. This is particularly useful for working with custom binary formats, blobs, or opaque sections of a stream where structured decoding isn't needed.

The raw data must be stored in a `byte[]` array. You can specify its length in one of the following ways:

---
#### 1. Fixed-Length Raw Data

Use the `length` attribute to specify a constant number of bytes to read/write.

```Java
@Order(0)
@RawData(length = 100)
private byte[] rawBytes;
```

> This reads exactly 100 bytes from the stream and writes exactly 100 bytes during serialization.

---

#### 2. Variable-Length Raw Data (via Field Reference)

Declare a reference field annotated with `@RefPlaceholder`, and reference it in `@RawData` using `lengthRef`.

```Java
@Order(0)
@RefPlaceholder("length")
@NumberType(Type.UNSIGNED_SHORT)
private int length;

@Order(1)
@RawData(lengthRef = "length")
private byte[] rawBytes;
```

>Here, `length` determines how many bytes are read for `rawBytes`.

---

## Defining Concrete Types for Abstract Declarations

The `@ImplementedBy` annotation tells Binss which **concrete implementation class** should be used when deserializing interfaces or abstract classes.

#### Annotation Definition

```Java
@Target(TYPE_USE)
@Retention(RUNTIME)
public @interface ImplementedBy {
    Class<?> value();
}
```

| Parameter | Description                                                                                                               |
| --------- | ------------------------------------------------------------------------------------------------------------------------- |
| `value`   | The concrete class to instantiate when the annotated type is deserialized. Must be instantiable via a no-arg constructor. |

#### Usage

```Java
@Order(0)
@ImplementedBy(LinkedHashMap.class)
@SequenceLength(ref = "size")
private Map<String, Integer> data;
```

> In this example:
> **Declared type:** `Map<String, Integer>` (interface)
> **Implementation:** `LinkedHashMap` (specified by `@ImplementedBy`)
> When deserializing, Binss will create a `LinkedHashMap` instance to hold the values.

## Custom Serializers

Binss lets you plug in your own (de)serialization logic using the `@SerializedBy` annotation. You can place it on **fields**, **types/classes**, **annotation types**, and **TYPE_USE** positions (e.g., collection element types). When used on a collection/array element type, it configures the serializer for **each element**.

```Java
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE, ElementType.TYPE_USE})
public @interface SerializedBy {
    Class<? extends Serializer> value();
}
```

### Usage examples

#### Field-level: override only this field

```Java
@Data
public class Example {
  @Order(0)
  @SerializedBy(CustomEnumSerializer.class)
  private TestEnum status;
}
```

> **When to use:** You want a one-off override for a single field, without affecting other `TestEnum` fields anywhere else.

#### Type-level: apply everywhere this type is used

```Java
@SerializedBy(CustomEnumSerializer.class)
public enum TestEnum { 
  A, B, C
}
```

> **When to use:** You want a single canonical encoding/decoding strategy for a type across the project.

#### Composed annotation: make a reusable policy

```Java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@SerializedBy(EnumSerializer.class)
public @interface EnumType {
  // Optional attributes that EnumSerializer can use
}
```

> **When to use:** You want a clean, reusable “shortcut” annotation instead of repeating `@SerializedBy(...)` everywhere, possibly with extra attributes that the serializer reads (e.g., number width, string length, lookup settings).

### Writing a Serializer

A custom serializer must implement Binss’s `Serializer` interface (or extend a base serializer):

```Java
public class CustomEnumSerializer<T extends Enum<T>> extends AbstractSerializer<T> {
    @Override
    public T read(DeserializationContext c, BinaryInputStream is) throws IOException {
        return getObjectClass().getEnumConstants()[is.readByte()];
    }
    
    @Override
    public void write(SerializationContext c, BinaryOutputStream os, T value) throws IOException {
        os.writeByte((byte) value.ordinal());
    }
}
```