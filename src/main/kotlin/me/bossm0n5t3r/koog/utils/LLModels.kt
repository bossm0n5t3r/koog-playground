package me.bossm0n5t3r.koog.utils

import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel

object LLModels {
    val QWEN_3_5_0_8B =
        LLModel(
            provider = LLMProvider.Ollama,
            id = "qwen3.5:0.8b",
            capabilities =
                listOf(
                    LLMCapability.Temperature,
                    LLMCapability.Schema.JSON.Basic,
                    LLMCapability.Tools,
                ),
            contextLength = 262_144,
        )
}
