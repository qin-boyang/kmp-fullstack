package org.example.project

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.SqlExpressionBuilder.minus
import org.jetbrains.exposed.sql.SqlExpressionBuilder.plus
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.transactions.transaction

private object Receivings : Table("receiving_tasks") {
    val id = varchar("id", 32)
    val shipment = varchar("shipment_number", 64)
    val item = varchar("item", 200)
    val location = varchar("location", 32)
    val quantity = integer("quantity")
    val status = varchar("status", 32)
    override val primaryKey = PrimaryKey(id)
}

private object Inventory : Table("inventory") {
    val id = varchar("id", 32)
    val sku = varchar("sku", 64)
    val item = varchar("item", 200)
    val location = varchar("location", 32)
    val onHand = integer("on_hand")
    val reorderPoint = integer("reorder_point")
    override val primaryKey = PrimaryKey(id)
}

private object Picks : Table("pick_tasks") {
    val id = varchar("id", 32)
    val order = varchar("order_number", 64)
    val item = varchar("item", 200)
    val location = varchar("location", 32)
    val quantity = integer("quantity")
    val status = varchar("status", 32)
    override val primaryKey = PrimaryKey(id)
}

/** SQLite-backed repository. Set WAREHOUSE_DB to choose the database file path. */
object PickRepository {
    fun initialize(databasePath: String = System.getenv("WAREHOUSE_DB") ?: "warehouse.db") {
        Database.connect("jdbc:sqlite:$databasePath", driver = "org.sqlite.JDBC")
        transaction {
            SchemaUtils.create(Picks)
            SchemaUtils.create(Receivings)
            SchemaUtils.create(Inventory)
            if (Picks.selectAll().count() == 0L) {
                DemoPickTasks.tasks.forEach { task ->
                    Picks.insert {
                        it[id] = task.id
                        it[order] = task.order
                        it[item] = task.item
                        it[location] = task.location
                        it[quantity] = task.quantity
                        it[status] = task.status
                    }
                }
            }
            if (Receivings.selectAll().count() == 0L) {
                DemoReceiveTasks.tasks.forEach { task ->
                    Receivings.insert {
                        it[id] = task.id
                        it[shipment] = task.shipment
                        it[item] = task.item
                        it[location] = task.location
                        it[quantity] = task.quantity
                        it[status] = task.status
                    }
                }
            }
            if (Inventory.selectAll().count() == 0L) {
                DemoInventory.items.forEach { inventoryItem ->
                    Inventory.insert {
                        it[id] = inventoryItem.id
                        it[sku] = inventoryItem.sku
                        it[item] = inventoryItem.item
                        it[location] = inventoryItem.location
                        it[onHand] = inventoryItem.onHand
                        it[reorderPoint] = inventoryItem.reorderPoint
                    }
                }
            }
        }
    }

    fun all(): List<PickTask> = transaction {
        Picks.selectAll().map { row ->
            PickTask(row[Picks.id], row[Picks.order], row[Picks.item], row[Picks.location], row[Picks.quantity], row[Picks.status])
        }
    }

    fun complete(id: String): PickTask? = transaction {
        val existing = Picks.selectAll().where { Picks.id eq id }.singleOrNull() ?: return@transaction null
        if (existing[Picks.status] == "Ready") {
            Picks.update({ Picks.id eq id }) { it[status] = "Picked" }
            val stock = Inventory.selectAll()
                .where { Inventory.item eq existing[Picks.item] }
                .where { Inventory.location eq existing[Picks.location] }
                .singleOrNull()
            if (stock != null) {
                Inventory.update({ Inventory.id eq stock[Inventory.id] }) {
                    it[onHand] = Inventory.onHand - existing[Picks.quantity]
                }
            }
        }
        Picks.selectAll().where { Picks.id eq id }.single().let { row ->
            PickTask(row[Picks.id], row[Picks.order], row[Picks.item], row[Picks.location], row[Picks.quantity], row[Picks.status])
        }
    }

    fun allReceivings(): List<ReceiveTask> = transaction {
        Receivings.selectAll().map { row ->
            ReceiveTask(row[Receivings.id], row[Receivings.shipment], row[Receivings.item], row[Receivings.location], row[Receivings.quantity], row[Receivings.status])
        }
    }

    fun completeReceiving(id: String): ReceiveTask? = transaction {
        val existing = Receivings.selectAll().where { Receivings.id eq id }.singleOrNull() ?: return@transaction null
        if (existing[Receivings.status] == "Expected") {
            Receivings.update({ Receivings.id eq id }) { it[status] = "Received" }
            val stock = Inventory.selectAll()
                .where { Inventory.item eq existing[Receivings.item] }
                .where { Inventory.location eq existing[Receivings.location] }
                .singleOrNull()
            if (stock != null) {
                Inventory.update({ Inventory.id eq stock[Inventory.id] }) {
                    it[onHand] = Inventory.onHand + existing[Receivings.quantity]
                }
            }
        }
        Receivings.selectAll().where { Receivings.id eq id }.single().let { row ->
            ReceiveTask(row[Receivings.id], row[Receivings.shipment], row[Receivings.item], row[Receivings.location], row[Receivings.quantity], row[Receivings.status])
        }
    }

    fun allInventory(): List<InventoryItem> = transaction {
        Inventory.selectAll().map { row ->
            InventoryItem(row[Inventory.id], row[Inventory.sku], row[Inventory.item], row[Inventory.location], row[Inventory.onHand], row[Inventory.reorderPoint])
        }
    }
}
