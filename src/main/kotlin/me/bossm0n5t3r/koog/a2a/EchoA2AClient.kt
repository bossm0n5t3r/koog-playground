package me.bossm0n5t3r.koog.a2a

import ai.koog.a2a.client.A2AClient
import ai.koog.a2a.client.UrlAgentCardResolver
import ai.koog.a2a.model.Message
import ai.koog.a2a.model.Role
import ai.koog.a2a.model.SendMessageRequest
import ai.koog.a2a.model.Task
import ai.koog.a2a.model.TextPart
import ai.koog.a2a.model.TransportProtocol
import ai.koog.a2a.transport.client.jsonrpc.http.HttpJsonRpcClientTransport
import ai.koog.a2a.validation.hasMajorVersion
import kotlin.uuid.Uuid

class SimpleA2AClient {
    suspend fun createClient(): A2AClient {
        // Discover the agent
        val agentCard =
            UrlAgentCardResolver(
                    baseUrl = "http://localhost:$PORT",
                    path = ECHO_AGENT_CARD_PATH,
                )
                .use { it.resolve() }

        // Pick the first JSON-RPC interface of protocol version 1.x
        val agentInterface =
            agentCard.supportedInterfaces.first { (val protocolBinding, val protocolVersion) ->
                protocolBinding == TransportProtocol.JSONRPC &&
                    hasMajorVersion(protocolVersion, major = 1)
            }

        // HTTP JSON-RPC transport
        val transport = HttpJsonRpcClientTransport(agentInterface)

        // Create client
        return A2AClient(agentCard, transport)
    }
}

suspend fun main() {
    SimpleA2AClient().createClient().use { client ->
        (val name, val capabilities) = client.card

        println("Connected to: $name")
        println("Supports streaming: ${capabilities.streaming}")

        val message =
            Message(
                messageId = Uuid.generateV7().toHexString(),
                role = Role.ROLE_USER,
                parts = listOf(TextPart("Hello, agent!")),
                contextId = "conversation-1",
            )

        val request = SendMessageRequest(message = message)
        // Handle response
        when (val response = client.sendMessage(request)) {
            is Message -> {
                val text = response.parts.filterIsInstance<TextPart>().joinToString { it.text }
                println(text)
            }

            is Task -> {
                println("Task completed: ${response.status.state}")
            }
        }
    }
}
