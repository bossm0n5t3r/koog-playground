package me.bossm0n5t3r.koog.a2a

import ai.koog.a2a.model.Message
import ai.koog.a2a.model.Role
import ai.koog.a2a.model.SendMessageRequest
import ai.koog.a2a.model.TextPart
import ai.koog.a2a.server.agent.AgentExecutor
import ai.koog.a2a.server.turn.RequestContext
import ai.koog.a2a.server.turn.TurnEventProcessor
import kotlin.uuid.Uuid

class EchoAgentExecutor : AgentExecutor {
    override suspend fun execute(
        context: RequestContext<SendMessageRequest>,
        eventProcessor: TurnEventProcessor,
    ) {
        val userMessage = context.params.message
        val userText = userMessage.parts.filterIsInstance<TextPart>().joinToString(" ") { it.text }

        // Echo the user's message back
        val response =
            Message(
                messageId = Uuid.generateV7().toHexString(),
                role = Role.ROLE_AGENT,
                parts = listOf(TextPart("You said: $userText")),
                contextId = context.contextId,
                // A direct message reply is not part of a task
                taskId = null,
            )

        eventProcessor.sendMessage(response)
    }
}
