package me.bossm0n5t3r.koog.api

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import me.bossm0n5t3r.koog.Example
import me.bossm0n5t3r.koog.ExampleInfo
import me.bossm0n5t3r.koog.tools.SayToUser
import me.bossm0n5t3r.koog.utils.executeWithTitle

@ExampleInfo("SingleApi")
class SingleApi(
    private val openAIApiKey: String,
) : Example {
    override suspend fun run() {
        executeWithTitle("Create a single-run agent and run it") {
            createSingleRunAgentAndRun()
        }

        executeWithTitle("Configure an agent using tools") {
            configureAgentUsingTools()
        }
    }

    suspend fun createSingleRunAgentAndRun() {
        val agent =
            AIAgent(
                promptExecutor = MultiLLMPromptExecutor(OpenAILLMClient(openAIApiKey)),
                systemPrompt = "You are a code assistant. Provide concise code examples.",
                llmModel = OpenAIModels.Chat.GPT4o,
            )

        agent.run("Write a Kotlin function to calculate factorial")
    }

    suspend fun configureAgentUsingTools() {
        val toolRegistry = ToolRegistry {
            tools(
                listOf(SayToUser),
            )
        }

        val agent =
            AIAgent(
                promptExecutor = MultiLLMPromptExecutor(OpenAILLMClient(openAIApiKey)),
                toolRegistry = toolRegistry,
                systemPrompt = "You are a helpful assistant. Answer user questions concisely.",
                llmModel = OpenAIModels.Chat.GPT4o,
            )
        agent.run("Hello, how can you help me?")
    }
}
