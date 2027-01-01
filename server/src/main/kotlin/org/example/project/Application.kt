package org.example.project

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import io.ktor.http.*
import io.ktor.server.html.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8081
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    PickRepository.initialize()
    install(ContentNegotiation) { json() }
    install(CORS) {
        allowHost("localhost:8080", schemes = listOf("http"))
        allowHost("127.0.0.1:8080", schemes = listOf("http"))
        allowMethod(HttpMethod.Post)
        allowHeader(HttpHeaders.ContentType)
    }
    routing {
        get("/") {
            call.respondHtml {
                warehousePage(PickRepository.all(), PickRepository.allReceivings(), PickRepository.allInventory())
            }
        }
        get("/health") {
            call.respondText("Vision warehouse API is healthy", ContentType.Text.Plain)
        }
        get("/api/picks") {
            call.respondText(Json.encodeToString(PickTasksResponse(PickRepository.all())), ContentType.Application.Json)
        }
        get("/api/receivings") {
            call.respondText(Json.encodeToString(ReceiveTasksResponse(PickRepository.allReceivings())), ContentType.Application.Json)
        }
        get("/api/inventory") {
            call.respondText(Json.encodeToString(InventoryResponse(PickRepository.allInventory())), ContentType.Application.Json)
        }
        post("/picks/{id}/complete") {
            val id = call.parameters["id"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            PickRepository.complete(id) ?: return@post call.respond(HttpStatusCode.NotFound)
            call.respondRedirect("/")
        }
        post("/api/picks/{id}/complete") {
            val id = call.parameters["id"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            call.receive<CompletePickRequest>() // associate is part of the shared API contract; audit storage can follow later.
            val task = PickRepository.complete(id) ?: return@post call.respond(HttpStatusCode.NotFound)
            call.respondText(Json.encodeToString(task), ContentType.Application.Json)
        }
        post("/receivings/{id}/complete") {
            val id = call.parameters["id"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            PickRepository.completeReceiving(id) ?: return@post call.respond(HttpStatusCode.NotFound)
            call.respondRedirect("/")
        }
        post("/api/receivings/{id}/complete") {
            val id = call.parameters["id"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            call.receive<CompletePickRequest>()
            val task = PickRepository.completeReceiving(id) ?: return@post call.respond(HttpStatusCode.NotFound)
            call.respondText(Json.encodeToString(task), ContentType.Application.Json)
        }
    }
}
