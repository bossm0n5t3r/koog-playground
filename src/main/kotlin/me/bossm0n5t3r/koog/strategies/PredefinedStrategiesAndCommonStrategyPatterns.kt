package me.bossm0n5t3r.koog.strategies

import ai.koog.agents.core.agent.entity.AIAgentGraphStrategy
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeExecuteTools
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.dsl.extension.nodeLLMSendToolResults
import ai.koog.agents.core.dsl.extension.onTextMessage
import ai.koog.agents.core.dsl.extension.onToolCalls
import ai.koog.agents.core.tools.ToolRegistry

class PredefinedStrategiesAndCommonStrategyPatterns {
    fun singleRunStrategy(): AIAgentGraphStrategy<String, String> =
        strategy("single_run") {
            val nodeCallLLM by nodeLLMRequest("sendInput")
            val nodeExecuteTool by nodeExecuteTools("nodeExecuteTool")
            val nodeSendToolResult by nodeLLMSendToolResults("nodeSendToolResult")

            edge(nodeStart forwardTo nodeCallLLM)
            edge(nodeCallLLM forwardTo nodeExecuteTool onToolCalls { true })
            edge(nodeCallLLM forwardTo nodeFinish onTextMessage { true })
            edge(nodeExecuteTool forwardTo nodeSendToolResult)
            edge(nodeSendToolResult forwardTo nodeFinish onTextMessage { true })
            edge(nodeSendToolResult forwardTo nodeExecuteTool onToolCalls { true })
        }

    fun toolBasedStrategy(
        name: String,
        toolRegistry: ToolRegistry,
    ): AIAgentGraphStrategy<String, String> =
        strategy(name) {
            val nodeSendInput by nodeLLMRequest()
            val nodeExecuteTool by nodeExecuteTools()
            val nodeSendToolResult by nodeLLMSendToolResults()

            // Define the flow of the agent
            edge(nodeStart forwardTo nodeSendInput)

            // If the LLM responds with a message, finish
            edge(
                (nodeSendInput forwardTo nodeFinish) onTextMessage { true },
            )

            // If the LLM calls a tool, execute it
            edge(
                (nodeSendInput forwardTo nodeExecuteTool) onToolCalls { true },
            )

            // Send the tool result back to the LLM
            edge(nodeExecuteTool forwardTo nodeSendToolResult)

            // If the LLM calls another tool, execute it
            edge(
                (nodeSendToolResult forwardTo nodeExecuteTool) onToolCalls { true },
            )

            // If the LLM responds with a message, finish
            edge(
                (nodeSendToolResult forwardTo nodeFinish) onTextMessage { true },
            )
        }
}
