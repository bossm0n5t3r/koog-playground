package me.bossm0n5t3r.koog.mcp

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.mcp.McpToolRegistryProvider
import ai.koog.agents.mcp.defaultStdioTransport
import ai.koog.agents.mcp.metadata.McpServerInfo
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.bossm0n5t3r.koog.Example
import me.bossm0n5t3r.koog.ExampleInfo
import org.slf4j.LoggerFactory

@ExampleInfo("Google Maps")
class GoogleMaps(
    private val openAIApiToken: String,
    private val googleMapsApiKey: String,
) : Example {
    private val log = LoggerFactory.getLogger(javaClass)

    override suspend fun run() {
        // Start the Docker container with the Google Maps MCP server
        val process =
            withContext(Dispatchers.IO) {
                ProcessBuilder(
                        "docker",
                        "run",
                        "-i",
                        "-e",
                        "GOOGLE_MAPS_API_KEY=$googleMapsApiKey",
                        "mcp/google-maps",
                    )
                    .start()
            }

        // Create the ToolRegistry with tools from the MCP server
        val toolRegistry =
            McpToolRegistryProvider.fromTransport(
                transport = McpToolRegistryProvider.defaultStdioTransport(process),
                serverInfo = McpServerInfo(command = "docker run -i mcp/google-maps"),
            )

        // Create and run the agent
        val agent =
            AIAgent(
                promptExecutor = MultiLLMPromptExecutor(OpenAILLMClient(openAIApiToken)),
                llmModel = OpenAIModels.Chat.GPT4o,
                toolRegistry = toolRegistry,
            )
        log.info(agent.run("Get elevation of the Jetbrains Office in Munich, Germany?"))
    }
}
