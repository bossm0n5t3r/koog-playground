package me.bossm0n5t3r.koog.strategies

import ai.koog.agents.core.agent.context.AIAgentContext
import ai.koog.agents.core.agent.session.AIAgentLLMWriteSession
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.Concept
import ai.koog.agents.core.dsl.extension.FactRetrievalHistoryCompressionStrategy
import ai.koog.agents.core.dsl.extension.FactType
import ai.koog.agents.core.dsl.extension.HistoryCompressionStrategy
import ai.koog.agents.core.dsl.extension.ReceivedToolResults
import ai.koog.agents.core.dsl.extension.nodeExecuteTools
import ai.koog.agents.core.dsl.extension.nodeLLMCompressHistory
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.dsl.extension.nodeLLMSendToolResults
import ai.koog.agents.core.dsl.extension.onTextMessage
import ai.koog.agents.core.dsl.extension.onToolCalls
import ai.koog.prompt.message.Message

object HistoryCompression {
    object HistoryCompressionInAStrategyGraph {
        // Define that the history is too long if there are more than 100 messages
        private suspend fun AIAgentContext.historyIsTooLong(): Boolean = llm.readSession {
            prompt.messages.size > 100
        }

        val strategy =
            strategy<String, String>("execute-with-history-compression") {
                val callLLM by nodeLLMRequest()
                val executeTool by nodeExecuteTools()
                val sendToolResult by nodeLLMSendToolResults()

                // Compress the LLM history and keep the current ReceivedToolResult for the next
                // node
                val compressHistory by nodeLLMCompressHistory<ReceivedToolResults>()

                edge(nodeStart forwardTo callLLM)
                edge(callLLM forwardTo nodeFinish onTextMessage { true })
                edge(callLLM forwardTo executeTool onToolCalls { true })

                // Compress history after executing any tool if the history is too long
                edge(executeTool forwardTo compressHistory onCondition { historyIsTooLong() })
                edge(compressHistory forwardTo sendToolResult)
                // Otherwise, proceed to the next LLM request
                edge(executeTool forwardTo sendToolResult onCondition { !historyIsTooLong() })

                edge(sendToolResult forwardTo executeTool onToolCalls { true })
                edge(sendToolResult forwardTo nodeFinish onTextMessage { true })
            }
    }

    object HistoryCompressionStrategies {
        val wholeHistoryStrategy =
            strategy<ReceivedToolResults, ReceivedToolResults>("whole-history-strategy") {
                val compressHistory by
                    nodeLLMCompressHistory<ReceivedToolResults>(
                        strategy = HistoryCompressionStrategy.WholeHistory,
                    )
                edge(nodeStart forwardTo compressHistory)
                edge(compressHistory forwardTo nodeFinish)
            }

        val memoryPreservationDuringCompressionStrategy =
            strategy<ReceivedToolResults, ReceivedToolResults>(
                "memory-preservation-during-compression",
            ) {
                val compressHistory by
                    nodeLLMCompressHistory<ReceivedToolResults>(
                        strategy = HistoryCompressionStrategy.WholeHistory,
                        preserveMemory = true,
                    )
                edge(nodeStart forwardTo compressHistory)
                edge(compressHistory forwardTo nodeFinish)
            }

        val fromLastNMessagesStrategy =
            strategy<ReceivedToolResults, ReceivedToolResults>("from-last-n-messages") {
                val compressHistory by
                    nodeLLMCompressHistory<ReceivedToolResults>(
                        strategy = HistoryCompressionStrategy.FromLastNMessages(100),
                    )
                edge(nodeStart forwardTo compressHistory)
                edge(compressHistory forwardTo nodeFinish)
            }

        val chunkedStrategy =
            strategy<ReceivedToolResults, ReceivedToolResults>("chunked-strategy") {
                val compressHistory by
                    nodeLLMCompressHistory<ReceivedToolResults>(
                        strategy = HistoryCompressionStrategy.Chunked(100),
                    )
                edge(nodeStart forwardTo compressHistory)
                edge(compressHistory forwardTo nodeFinish)
            }

        val retrieveFactsFromHistoryStrategy =
            strategy<ReceivedToolResults, ReceivedToolResults>("retrieve-facts-from-history") {
                val compressHistory by
                    nodeLLMCompressHistory<ReceivedToolResults>(
                        strategy =
                            FactRetrievalHistoryCompressionStrategy(
                                Concept(
                                    keyword = "user_preferences",
                                    // Description to the LLM -- what specifically to search for
                                    description =
                                        "User's preferences for the recommendation system, " +
                                            "including the preferred conversation style, theme in the application, etc.",
                                    // LLM would search for multiple relevant facts related to this
                                    // concept:
                                    factType = FactType.MULTIPLE,
                                ),
                                Concept(
                                    keyword = "product_details",
                                    // Description to the LLM -- what specifically to search for
                                    description =
                                        "Brief details about products in the catalog the user has been checking",
                                    // LLM would search for multiple relevant facts related to this
                                    // concept:
                                    factType = FactType.MULTIPLE,
                                ),
                                Concept(
                                    keyword = "issue_solved",
                                    // Description to the LLM -- what specifically to search for
                                    description = "Was the initial user's issue resolved?",
                                    // LLM would search for a single answer to the question:
                                    factType = FactType.SINGLE,
                                ),
                            ),
                    )
                edge(nodeStart forwardTo compressHistory)
                edge(compressHistory forwardTo nodeFinish)
            }
    }

    class MyCustomCompressionStrategy : HistoryCompressionStrategy() {
        override suspend fun compress(
            llmSession: AIAgentLLMWriteSession,
            memoryMessages: List<Message>,
        ) {
            // 1. Process the current history in llmSession.prompt.messages
            // 2. Create new compressed messages
            // 3. Update the prompt with the compressed messages

            // Save original messages to preserve them
            val originalMessages = llmSession.prompt.messages

            // Example implementation:
            val importantMessages =
                llmSession.prompt.messages
                    .filter {
                        // Your custom filtering logic
                        it.textContent().contains("important")
                    }
                    .filterIsInstance<Message.Assistant>()

            // Note: you can also make LLM requests using the `llmSession` and ask the LLM to do
            // some job for you using, for example, `llmSession.requestLLMWithoutTools()`
            // Or you can change the current model: `llmSession.model = AnthropicModels.Sonnet_3_7`
            // and ask some other LLM model -- but don't forget to change it back after

            // Compose the prompt with the filtered messages
            val compressedMessages =
                composeMessageHistory(
                    originalMessages,
                    importantMessages,
                    memoryMessages,
                )
            llmSession.prompt = llmSession.prompt.withMessages { compressedMessages }
        }
    }
}
