package org.example.project

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.update
import org.jetbrains.exposed.sql.transactions.transaction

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
        }
    }

    fun all(): List<PickTask> = transaction {
        Picks.selectAll().map { row ->
            PickTask(row[Picks.id], row[Picks.order], row[Picks.item], row[Picks.location], row[Picks.quantity], row[Picks.status])
        }
    }

    fun complete(id: String): PickTask? = transaction {
        val changed = Picks.update({ Picks.id eq id }) { it[status] = "Picked" }
        if (changed == 0) null else Picks.selectAll().where { Picks.id eq id }.single().let { row ->
            PickTask(row[Picks.id], row[Picks.order], row[Picks.item], row[Picks.location], row[Picks.quantity], row[Picks.status])
        }
    }
}
