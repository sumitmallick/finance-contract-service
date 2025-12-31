# Gradle Setup Instructions

## Initial Setup

If you don't have the `gradle-wrapper.jar` file, you can generate it by running:

```bash
# If you have Gradle installed
gradle wrapper --gradle-version 8.5

# Or download it manually
curl -L https://raw.githubusercontent.com/gradle/gradle/v8.5.0/gradle/wrapper/gradle-wrapper.jar -o gradle/wrapper/gradle-wrapper.jar
```

Alternatively, if you have Gradle installed, the wrapper will be automatically downloaded on first run.

## Using Gradle Wrapper

The project includes Gradle Wrapper scripts:
- **Unix/Mac**: `./gradlew`
- **Windows**: `gradlew.bat`

### Common Commands

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# Run tests
./gradlew test

# Clean build
./gradlew clean build

# Run with specific profile
./gradlew bootRun --args='--spring.profiles.active=dev'

# View all tasks
./gradlew tasks
```

## Troubleshooting

If you encounter issues with the wrapper:

1. **Wrapper JAR missing**: Download it manually or run `gradle wrapper`
2. **Permissions**: Make sure `gradlew` is executable: `chmod +x gradlew`
3. **Java version**: Ensure Java 17+ is installed and JAVA_HOME is set

