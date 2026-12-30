package me.bossm0n5t3r.koog.strategies

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.dsl.builder.node
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import ai.koog.prompt.message.Message
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import me.bossm0n5t3r.koog.Example
import me.bossm0n5t3r.koog.ExampleInfo
import me.bossm0n5t3r.koog.utils.executeWithTitle

@ExampleInfo("StructuredDataProcessing")
class StructuredDataProcessing(
    private val openAIApiKey: String,
) : Example {
    @Serializable
    @SerialName("SimpleWeatherForecast")
    @LLMDescription("Simple weather forecast for a location")
    data class SimpleWeatherForecast(
        @property:LLMDescription("Location name") val location: String,
        @property:LLMDescription("Temperature in Celsius") val temperature: Int,
        @property:LLMDescription("Weather conditions (e.g., sunny, cloudy, rainy)")
        val conditions: String,
    )

    @Serializable
    @SerialName("WeatherForecastList")
    @LLMDescription("List of weather forecasts")
    data class WeatherForecastList(
        @property:LLMDescription("Weather forecasts") val forecasts: List<SimpleWeatherForecast>,
    )

    override suspend fun run() {
        // Create sample forecasts
        val exampleForecasts =
            listOf(
                SimpleWeatherForecast(
                    location = "New York",
                    temperature = 25,
                    conditions = "Sunny",
                ),
                SimpleWeatherForecast(
                    location = "London",
                    temperature = 18,
                    conditions = "Cloudy",
                ),
            )

        // Define the agent strategy
        val agentStrategy =
            strategy<String, String>("weather-forecast") {
                val setup by nodeLLMRequest()

                val getStructuredForecast by
                    node<Message.Assistant, String> { _ ->
                        val structuredResponse = llm.writeSession {
                            requestLLMStructured<WeatherForecastList>(
                                examples = listOf(WeatherForecastList(exampleForecasts)),
                            )
                        }

                        Json.encodeToString(structuredResponse.getOrThrow().data.forecasts)
                    }

                edge(nodeStart forwardTo setup)
                edge(setup forwardTo getStructuredForecast)
                edge(getStructuredForecast forwardTo nodeFinish)
            }

        // Configure and run the agent
        val agentConfig =
            AIAgentConfig(
                prompt =
                    prompt("weather-forecast-prompt") {
                        system(
                            """
                            You are a weather forecasting assistant.
                            When asked for a weather forecast, provide a realistic but fictional forecast.
                            """
                                .trimIndent(),
                        )
                        user(
                            """
                            Please provide a list of 10 weather forecasts for Paris.
                            """
                                .trimIndent(),
                        )
                    },
                model = OpenAIModels.Chat.GPT4o,
                maxAgentIterations = 5,
            )

        val runner =
            AIAgent(
                promptExecutor = MultiLLMPromptExecutor(OpenAILLMClient(openAIApiKey)),
                toolRegistry = ToolRegistry.EMPTY,
                strategy = agentStrategy,
                agentConfig = agentConfig,
            )

        executeWithTitle("Structured data processing") {
            val responseString = runner.run("Get weather forecast for Paris")

            println("Raw JSON:")
            println(responseString)

            // JSON deserialization
            val forecast = Json.decodeFromString<List<SimpleWeatherForecast>>(responseString)
            println("Forecast:")
            println(forecast)
        }
    }
}
