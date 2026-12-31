package org.example.project

import kotlinx.serialization.Serializable

/** Shared request and response shapes used by the app and Ktor server. */
@Serializable data class PickTask(
    val id: String,
    val order: String,
    val item: String,
    val location: String,
    val quantity: Int,
    val status: String = "Ready",
)

@Serializable data class PickTasksResponse(val tasks: List<PickTask>)
@Serializable data class CompletePickRequest(val associate: String)

object DemoPickTasks {
    val tasks = listOf(
        PickTask("PK-1042", "Order #80421", "Blue nitrile gloves · M", "A-03-14", 2),
        PickTask("PK-1043", "Order #80422", "Packing tape · 48 mm", "B-11-02", 1),
        PickTask("PK-1044", "Order #80427", "Shipping carton · 12×10", "C-02-08", 4),
    )
}
