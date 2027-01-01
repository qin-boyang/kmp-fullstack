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

@Serializable data class ReceiveTask(
    val id: String,
    val shipment: String,
    val item: String,
    val location: String,
    val quantity: Int,
    val status: String = "Expected",
)

@Serializable data class ReceiveTasksResponse(val tasks: List<ReceiveTask>)

object DemoPickTasks {
    val tasks = listOf(
        PickTask("PK-1042", "Order #80421", "Blue nitrile gloves · M", "A-03-14", 2),
        PickTask("PK-1043", "Order #80422", "Packing tape · 48 mm", "B-11-02", 1),
        PickTask("PK-1044", "Order #80427", "Shipping carton · 12×10", "C-02-08", 4),
    )
}

object DemoReceiveTasks {
    val tasks = listOf(
        ReceiveTask("RC-2081", "ASN #55018", "Copy paper · Letter", "D-04-11", 24),
        ReceiveTask("RC-2082", "ASN #55021", "Blue nitrile gloves · M", "A-03-14", 12),
        ReceiveTask("RC-2083", "ASN #55024", "Shipping carton · 12×10", "C-02-08", 40),
    )
}
