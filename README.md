# Koog Playground

![Kotlin Koog](https://img.shields.io/badge/Kotlin%20Koog%20v1.5.0-7F52FF?style=for-the-badge&logo=Kotlin&logoColor=white)

This repository contains examples and utilities for working with
the [Koog AI agent framework](https://github.com/JetBrains/koog).

## Overview

Koog Playground demonstrates various capabilities of the Koog framework for building AI agents, including:

- **AI Agents**: Implementations of autonomous agents.
- **Strategy Patterns**: Custom graphs, history compression, and structured data processing.
- **MCP (Model Context Protocol)**: Integrations with Google Maps and Playwright.
- **Tool Sets**: Extending agent capabilities with weather tools and diagnostics.
- **Observability**: OpenTelemetry and Langfuse tracing integration.

## Requirements

- **JDK 25** or higher (configured in `libs.versions.toml`)
- **Gradle** (wrapper included)
- **Docker** (optional, for Langfuse tracing)

## Project Structure

```text
.
├── build.gradle.kts          # Project build configuration
├── gradle/libs.versions.toml # Dependency and version management
├── src
│   ├── main/kotlin
│   │   └── me/bossm0n5t3r/koog
│   │       ├── Main.kt           # Interactive menu entry point
│   │       ├── Example.kt        # Example interface & @ExampleInfo annotation
│   │       ├── QuickstartExample.kt
│   │       ├── a2a/              # Agent-to-Agent examples
│   │       ├── agent/            # Agent implementations
│   │       ├── api/              # LLM API examples
│   │       ├── di/               # Koin dependency injection
│   │       ├── mcp/              # Model Context Protocol tools
│   │       ├── opentelemetry/    # Tracing and observability
│   │       ├── strategies/       # AI interaction strategies
│   │       ├── tools/            # Agent tool sets
│   │       └── utils/            # General utilities
│   └── test/kotlin               # Unit tests
└── LICENSE
```

## Setup & Run

### 1. Environment Variables

You can use the provided setup script to create your `.env` file:

```bash
./setup-env.sh
```

The script will:

- Check if environment variables (like `OPENAI_API_KEY`) are already set in your terminal and suggest them as default
  values.
- Allow you to use shell variables by entering them with a `$` prefix (e.g., `$MY_KEY_VAR`).
- Use default values from `.env.example` if no environment variable or user input is provided.

Alternatively, you can manually create a `.env` file in the project root by copying from `.env.example`:

```bash
cp .env.example .env
```

Then edit `.env` and fill in your API keys:

```text
OPENAI_API_KEY=your_openai_api_key_here
GOOGLE_AI_STUDIO_API_KEY=your_google_ai_studio_api_key_here
GOOGLE_MAPS_API_KEY=your_google_maps_api_key_here
```

The project uses a simple custom `.env` loader (`DotenvLoader`) to load these variables.

### 2. Build

```bash
./gradlew build
```

### 3. Run

The project provides an interactive menu to explore different examples:

```bash
./gradlew run
```

Examples that are not part of the menu can be run from your IDE via their own `main` function (e.g.,
`QuickstartExample.kt`).

## Available Examples

Each example implements the `Example` interface (`suspend fun run()`) and declares its menu title with
`@ExampleInfo("...")`.

Examples are registered in Koin (`appModule`) via `bind Example::class` and are instantiated lazily only when selected
from the menu.

When running the application, you can choose from (menu is sorted alphabetically):

1. **AIAgent**: Core agent functionality with a custom strategy and calculator tool.
2. **AgentWithWeatherToolSet**: Agent using external weather tools.
3. **Google Maps**: MCP integration for location data.
4. **OllamaAgent (qwen3.5:0.8b)**: Interactive local chat agent using Ollama.
   1. Start the local Ollama server with `ollama serve` if it is not already running.
   2. In another terminal, run `ollama pull qwen3.5:0.8b` to download the model before selecting the example.
5. **Playwright**: MCP integration for browser automation.
6. **PromptApi**: High-level prompt API usage (OpenAI & Google AI Studio).
7. **SingleApi**: Direct LLM API calls and tool configuration.
8. **StructuredDataProcessing**: Extracting structured info using AI.

### Adding a New Example

1. Implement `Example` and annotate the class with `@ExampleInfo("Display Name")`.
2. Register it in `appModule` with `factory { ... } bind Example::class`.
3. Add `lazyExample<YourExample>(koin)` to the menu map in `Main.kt`.

### Tracing with Langfuse

To try the Langfuse tracing example:

1. Navigate to `src/main/kotlin/me/bossm0n5t3r/koog/opentelemetry/langfuse/`.
2. Start Langfuse using Docker:
   ```bash
   docker-compose up -d
   ```
3. Configure the `.env` file in that directory with your Langfuse credentials.
4. Run `AgentWithLangfuseTracing.kt`.

## Scripts

- `./setup-env.sh`: Create or update the `.env` file interactively.
- `./gradlew run`: Start the interactive menu.
- `./gradlew test`: Run all tests.
- `./gradlew ktfmtCheck`: Check code style.
- `./gradlew ktfmtFormat`: Auto-format code.

## Testing

Tests are written using JUnit 5 and MockK.

```bash
./gradlew test
```

## Koog Links

- [Official Repository](https://github.com/JetBrains/koog)
- [Documentation](https://docs.koog.ai/)

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
