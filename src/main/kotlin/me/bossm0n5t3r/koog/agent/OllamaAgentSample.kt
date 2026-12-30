package me.bossm0n5t3r.koog.agent

import ai.koog.agents.core.agent.AIAgent
import ai.koog.prompt.executor.llms.MultiLLMPromptExecutor
import ai.koog.prompt.executor.ollama.client.OllamaClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import me.bossm0n5t3r.koog.Example
import me.bossm0n5t3r.koog.ExampleInfo
import me.bossm0n5t3r.koog.utils.LLModels.QWEN_3_5_0_8B
import org.slf4j.LoggerFactory

@ExampleInfo("OllamaAgent (qwen3.5:0.8b)")
class OllamaAgentSample : Example {
    private val log = LoggerFactory.getLogger(javaClass)

    override suspend fun run() {
        log.info("Starting OllamaAgentSample with qwen3.5:0.8b model using Ollama native API...")

        val agent =
            AIAgent(
                // Use Ollama's native API at http://localhost:11434
                promptExecutor = MultiLLMPromptExecutor(OllamaClient()),
                systemPrompt =
                    "You are a helpful assistant. Answer user questions concisely in Korean.",
                llmModel = QWEN_3_5_0_8B,
            )

        println("Ollama (qwen3.5:0.8b) 에이전트에게 질문을 입력하세요 (종료하려면 'exit' 입력):")

        while (true) {
            print("User: ")
            val userInput = readlnOrNull() ?: break
            if (userInput.lowercase() == "exit") break
            if (userInput.isBlank()) continue

            try {
                val result = agent.run(userInput)
                println("\nAgent: $result\n")
            } catch (e: Exception) {
                if (e is CancellationException) {
                    currentCoroutineContext().ensureActive()
                }
                log.error("Ollama 에이전트 실행 중 오류 발생: ${e.message}")
                println("오류가 발생했습니다. Ollama가 로컬에서 실행 중인지, qwen3.5:0.8b 모델이 다운로드되어 있는지 확인해주세요.")
                break
            }
        }
    }
}
