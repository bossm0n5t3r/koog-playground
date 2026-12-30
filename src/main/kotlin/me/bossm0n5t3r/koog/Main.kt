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
import org.koin.core.Koin
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.slf4j.LoggerFactory

suspend fun main() = Application.run()

object Application {
    private val log = LoggerFactory.getLogger(javaClass)

    private inline fun <reified T : Example> lazyExample(koin: Koin): Pair<String, Lazy<Example>> {
        val title =
            T::class.java.getAnnotation(ExampleInfo::class.java)?.title
                ?: error("${T::class.simpleName} is missing @ExampleInfo")
        return title to lazy { koin.get<T>() }
    }

    suspend fun run() {
        log.info("Hello, Kotlin!")

        // Start Koin
        startKoin {
            modules(appModule)
        }

        val koin = GlobalContext.get()
        val examples: Map<String, Lazy<Example>> =
            mapOf(
                lazyExample<PromptApi>(koin),
                lazyExample<SingleApi>(koin),
                lazyExample<AIAgentSample>(koin),
                lazyExample<OllamaAgentSample>(koin),
                lazyExample<AgentWithWeatherToolSet>(koin),
                lazyExample<StructuredDataProcessing>(koin),
                lazyExample<GoogleMaps>(koin),
                lazyExample<Playwright>(koin),
            )

        while (true) {
            log.info("Please select the example to run:")
            val exampleKeys = examples.keys.sorted()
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
                    val example = examples.getValue(selectedKey).value
                    log.info("\n--- Running $selectedKey ---")
                    example.run()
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
