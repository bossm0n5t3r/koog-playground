package me.bossm0n5t3r.koog.a2a

import ai.koog.a2a.consts.A2AVersions
import ai.koog.a2a.model.AgentCapabilities
import ai.koog.a2a.model.AgentCard
import ai.koog.a2a.model.AgentInterface
import ai.koog.a2a.model.AgentSkill
import ai.koog.a2a.model.TransportProtocol
import ai.koog.a2a.server.A2AServer
import ai.koog.a2a.transport.jsonrpc.JsonRpcServerTransport
import ai.koog.a2a.transport.server.jsonrpc.http.a2aAgentCardRoute
import ai.koog.a2a.transport.server.jsonrpc.http.a2aJsonRpcTransportRoute
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.routing.routing
import io.ktor.server.sse.SSE

const val PORT = 9999
const val ECHO_AGENT_PATH = "/agent"
const val ECHO_AGENT_CARD_PATH = "$ECHO_AGENT_PATH/agent-card.json"

class SimpleA2AServer {
    val agentCard =
        AgentCard(
            name = "IO Assistant",
            description = "AI agent specialized in input modification",
            version = "2.1.0",
            supportedInterfaces =
                listOf(
                    AgentInterface(
                        url = "http://localhost:$PORT$ECHO_AGENT_PATH",
                        protocolBinding = TransportProtocol.JSONRPC,
                        protocolVersion = A2AVersions.CURRENT_VERSION,
                    ),
                ),
            // Capabilities Declaration
            capabilities =
                AgentCapabilities(
                    streaming = true, // Support real-time responses
                    pushNotifications = true, // Send async notifications
                ),
            // Content Type Support
            defaultInputModes = listOf("text/plain", "text/markdown", "image/jpeg"),
            defaultOutputModes = listOf("text/plain", "text/markdown", "application/json"),
            // Skills/Capabilities
            skills =
                listOf(
                    AgentSkill(
                        id = "echo",
                        name = "echo",
                        description = "Echoes back user messages",
                        tags = listOf("io"),
                    ),
                ),
        )

    val server =
        A2AServer(
            agentExecutor = EchoAgentExecutor(),
            agentCard = agentCard,
        )
}

fun main() {
    val server = SimpleA2AServer()
    val transport = JsonRpcServerTransport(server.server)

    embeddedServer(CIO, port = PORT) {
            install(SSE)
            routing {
                a2aJsonRpcTransportRoute(ECHO_AGENT_PATH, transport)
                a2aAgentCardRoute(ECHO_AGENT_CARD_PATH, server.agentCard)
            }
        }
        .start(wait = true)
}
