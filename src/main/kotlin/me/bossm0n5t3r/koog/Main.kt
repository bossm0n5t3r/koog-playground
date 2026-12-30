package me.bossm0n5t3r.koog

import me.bossm0n5t3r.koog.agent.AIAgentSample
import me.bossm0n5t3r.koog.agent.OllamaAgentSample
import me.bossm0n5t3r.koog.api.PromptApi
import me.bossm0n5t3r.koog.api.SingleApi
import me.bossm0n5t3r.koog.di.appModule
import me.bossm0n5t3r.koog.mcp.GoogleMaps
import me.bossm0n5t3r.koog.mcp.Playwright
import me.bossm0n5t3r.koog.strategies.StructuredDataProcessing
import me.bossm0n5t3r.koog.tools.AgentWithWeatherToolSet
import org.koin.core.context.startKoin
import org.koin.java.KoinJavaComponent.inject
import org.slf4j.LoggerFactory

suspend fun main() = Application.run()

object Application {
    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun run() {
        log.info("Hello, Kotlin!")

        // Start Koin
        startKoin {
            modules(appModule)
        }

        // 실행할 예제들을 맵으로 관리
        val examples =
            mapOf<String, suspend () -> Unit>(
                "PromptApi" to
                    {
                        val api: PromptApi by inject(PromptApi::class.java)
                        api.run()
                    },
                "SingleApi" to
                    {
                        val api: SingleApi by inject(SingleApi::class.java)
                        api.run()
                    },
                "AIAgent" to
                    {
                        val agent: AIAgentSample by inject(AIAgentSample::class.java)
                        agent.main()
                    },
                "OllamaAgent (qwen3.5:0.8b)" to
                    {
                        val agent: OllamaAgentSample by inject(OllamaAgentSample::class.java)
                        agent.run()
                    },
                "AgentWithWeatherToolSet" to
                    {
                        val agent: AgentWithWeatherToolSet by
                            inject(AgentWithWeatherToolSet::class.java)
                        agent.run()
                    },
                "StructuredDataProcessing" to
                    {
                        val processor: StructuredDataProcessing by
                            inject(StructuredDataProcessing::class.java)
                        processor.main()
                    },
                "Google Maps" to
                    {
                        val googleMaps: GoogleMaps by inject(GoogleMaps::class.java)
                        googleMaps.run()
                    },
                "Playwright" to
                    {
                        val playwright: Playwright by inject(Playwright::class.java)
                        playwright.run()
                    },
            )

        while (true) {
            log.info("Please select the example to run:")
            val exampleKeys = examples.keys.toList()
            exampleKeys.forEachIndexed { index, name ->
                log.info("${index + 1}. $name")
            }
            log.info("0. Exit")

            print("Enter your choice: ")
            when (val choice = readlnOrNull()?.toIntOrNull()) {
                null -> {
                    log.info("Invalid input. Please enter a number.")
                }

                in 1..exampleKeys.size -> {
                    val selectedKey = exampleKeys[choice - 1]
                    log.info("\n--- Running $selectedKey ---")
                    examples[selectedKey]?.invoke()
                    log.info("--- $selectedKey finished ---\n")
                }

                0 -> {
                    log.info("Exiting.")
                    return // main 함수 종료
                }

                else -> {
                    log.info("Invalid choice. Please try again.")
                }
            }
        }
    }
}
