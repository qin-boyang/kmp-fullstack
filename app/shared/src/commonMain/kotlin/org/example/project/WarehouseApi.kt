package org.example.project

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class WarehouseApi(
    private val baseUrl: String = getPlatform().apiBaseUrl,
    private val client: HttpClient = createPlatformHttpClient(),
) {
    suspend fun getPicks(): List<PickTask> = client
        .get("$baseUrl/api/picks")
        .body<PickTasksResponse>()
        .tasks

    suspend fun completePick(id: String, associate: String): PickTask = client
        .post("$baseUrl/api/picks/$id/complete") {
            contentType(ContentType.Application.Json)
            setBody(CompletePickRequest(associate))
        }
        .body()

    suspend fun getReceivings(): List<ReceiveTask> = client
        .get("$baseUrl/api/receivings")
        .body<ReceiveTasksResponse>()
        .tasks

    suspend fun completeReceiving(id: String, associate: String): ReceiveTask = client
        .post("$baseUrl/api/receivings/$id/complete") {
            contentType(ContentType.Application.Json)
            setBody(CompletePickRequest(associate))
        }
        .body()

    suspend fun getInventory(): List<InventoryItem> = client
        .get("$baseUrl/api/inventory")
        .body<InventoryResponse>()
        .items
}
