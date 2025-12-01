# Spring Data Redis 4.0.0 Jackson 3 Serialization Test

This project demonstrates a serialization issue and its solution when using Spring Data Redis 4.0.0 with Jackson 3.0.2.

## Problem Description

When using `JacksonJsonRedisSerializer` with Jackson 3.0.x in Spring Data Redis 4.0.0, passing a DTO class directly to the serializer causes deserialization to fail. All fields in the target object are deserialized as `null`.

## Solution

Use `TypeFactory.constructType()` instead of passing the class directly to `JacksonJsonRedisSerializer`.

### ❌ Does NOT work (returns null fields):

```java
redisTemplate.setValueSerializer(
    new JacksonJsonRedisSerializer<>(initMapper(), SessionToken.class)
);
```

### ✅ WORKS correctly:

```java
redisTemplate.setValueSerializer(
    new JacksonJsonRedisSerializer<>(initMapper(),
        TypeFactory.createDefaultInstance().constructType(SessionToken.class))
);
```

## Dependencies

- **Spring Boot**: 4.0.0
- **Spring Data Redis**: 4.0.0
- **Jackson**: 3.0.2
- **Jedis**: 7.1.0
- **Java**: 17+

## Prerequisites

- Java 17 or higher
- Redis server running on `localhost:6379`

## Running the Project

### Using Gradle Wrapper (recommended):

**Windows:**
```bash
gradlew.bat run
```

**Linux/Mac:**
```bash
./gradlew run
```

### Using Gradle directly:

```bash
gradle run
```

## What the Test Does

1. **Prepares test data**: Stores a `SessionToken` object in Redis using Jedis with JSON serialization
2. **Tests jacksonRedisTemplate1**: Attempts to retrieve the data using the problematic configuration (fails - returns null fields)
3. **Tests jacksonRedisTemplate2**: Retrieves the data using the correct configuration (succeeds - returns actual values)

## Expected Output

```
userUuid from jacksonRedisTemplate1: null
userUuid from jacksonRedisTemplate2: user-test
```

## Project Structure

```
sdr4test/
├── src/main/java/com/duyvhh/sdr4test/
│   ├── Main.java          # Spring Boot application with test execution
│   └── Config.java        # Redis configuration with both working and non-working examples
├── build.gradle           # Gradle build configuration
└── settings.gradle        # Project settings
```

## Key Files

- **Config.java**: Contains two `RedisTemplate` bean configurations demonstrating the issue and solution
- **Main.java**: CommandLineRunner that executes the test and prints results

## Notes

This is a minimal reproducible example created to test and document the Jackson 3 serialization behavior with Spring Data Redis 4.0.0. The issue appears to be related to how Jackson 3 handles type information compared to Jackson 2.x.

## License

This is a test project for demonstration purposes.

