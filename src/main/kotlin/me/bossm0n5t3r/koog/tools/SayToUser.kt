package me.bossm0n5t3r.koog.tools

import ai.koog.agents.core.tools.SimpleTool
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.serialization.typeToken
import kotlinx.serialization.Serializable

/** Allows the agent to say something to the output (via `println`). */
object SayToUser :
    SimpleTool<SayToUser.Args>(
        argsType = typeToken<Args>(),
        name = "say_to_user",
        description = "Service tool, used by the agent to talk.",
    ) {
    @Serializable
    data class Args(
        @property:LLMDescription("Message from the agent") val message: String,
    )

    override suspend fun execute(args: Args): String {
        println("Agent says: ${args.message}")
        return "DONE"
    }
}
