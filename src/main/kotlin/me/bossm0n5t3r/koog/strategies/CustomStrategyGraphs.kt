package me.bossm0n5t3r.koog.strategies

import ai.koog.agents.core.agent.context.AIAgentContext
import ai.koog.agents.core.agent.entity.AIAgentGraphStrategy
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.ReceivedToolResults
import ai.koog.agents.core.dsl.extension.nodeExecuteTools
import ai.koog.agents.core.dsl.extension.nodeLLMCompressHistory
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.dsl.extension.nodeLLMSendToolResults
import ai.koog.agents.core.dsl.extension.onTextMessage
import ai.koog.agents.core.dsl.extension.onToolCalls
import ai.koog.agents.core.tools.ToolRegistry

class CustomStrategyGraphs {
    val myStrategy =
        strategy("my-strategy") {
            val callLLM by nodeLLMRequest()
            val executeToolCall by nodeExecuteTools()
            val sendToolResult by nodeLLMSendToolResults()

            edge(nodeStart forwardTo callLLM)
            edge(callLLM forwardTo nodeFinish onTextMessage { true })
            edge(callLLM forwardTo executeToolCall onToolCalls { true })
            edge(executeToolCall forwardTo sendToolResult)
            edge(sendToolResult forwardTo nodeFinish onTextMessage { true })
            edge(sendToolResult forwardTo executeToolCall onToolCalls { true })
        }

    private suspend fun AIAgentContext.historyIsTooLong(): Boolean = llm.readSession {
        prompt.messages.size > 100
    }

    fun toneStrategy(
        name: String,
        toolRegistry: ToolRegistry,
    ): AIAgentGraphStrategy<String, String> =
        strategy(name) {
            val callLLM by nodeLLMRequest()
            val executeTool by nodeExecuteTools()
            val sendToolResult by nodeLLMSendToolResults()
            val compressHistory by nodeLLMCompressHistory<ReceivedToolResults>()

            // Define the flow of the agent
            edge(nodeStart forwardTo callLLM)

            // If the LLM responds with a message, finish
            edge((callLLM forwardTo nodeFinish) onTextMessage { true })

            // If the LLM calls a tool, execute it
            edge((callLLM forwardTo executeTool) onToolCalls { true })

            // If the history gets too large, compress it
            edge(executeTool forwardTo compressHistory onCondition { historyIsTooLong() })

            edge(compressHistory forwardTo sendToolResult)

            // Otherwise, send the tool result directly
            edge((executeTool forwardTo sendToolResult) onCondition { !historyIsTooLong() })

            // If the LLM calls another tool, execute it
            edge(
                (sendToolResult forwardTo executeTool) onToolCalls { true },
            )

            // If the LLM responds with a message, finish
            edge(
                (sendToolResult forwardTo nodeFinish) onTextMessage { true },
            )
        }
}
