package org.example.project

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import io.ktor.http.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    PickRepository.initialize()
    install(ContentNegotiation) { json() }
    routing {
        get("/") {
            call.respondText("Vision warehouse API · try GET /api/picks", ContentType.Text.Plain)
        }
        get("/api/picks") {
            call.respondText(Json.encodeToString(PickTasksResponse(PickRepository.all())), ContentType.Application.Json)
        }
        post("/api/picks/{id}/complete") {
            val id = call.parameters["id"] ?: return@post call.respond(HttpStatusCode.BadRequest)
            call.receive<CompletePickRequest>() // associate is part of the shared API contract; audit storage can follow later.
            val task = PickRepository.complete(id) ?: return@post call.respond(HttpStatusCode.NotFound)
            call.respondText(Json.encodeToString(task), ContentType.Application.Json)
        }
    }
}
