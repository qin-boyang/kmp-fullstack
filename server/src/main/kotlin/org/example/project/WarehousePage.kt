package org.example.project

import kotlinx.html.*

internal fun HTML.warehousePage(tasks: List<PickTask>, receivings: List<ReceiveTask>, inventory: List<InventoryItem>) {
    attributes["lang"] = "en"
    head {
        meta { charset = "utf-8" }
        meta {
            name = "viewport"
            content = "width=device-width, initial-scale=1"
        }
        title { +"OTTO Cap Vision · Warehouse" }
        style {
            unsafe {
                +"""
                    :root {
                        color-scheme: light;
                        font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
                        color: #17263d;
                        background: #f4f5f7;
                    }
                    * { box-sizing: border-box; }
                    body { margin: 0; min-width: 320px; }
                    a { color: inherit; text-decoration: none; }
                    .shell { display: grid; grid-template-columns: 236px minmax(0, 1fr); min-height: 100vh; }
                    .sidebar { display: flex; flex-direction: column; background: #17263d; color: #fff; padding: 28px 22px; }
                    .brand { font-size: 22px; font-weight: 750; letter-spacing: .04em; }
                    .brand-subtitle { margin: 5px 0 42px; color: #b9c6d8; font-size: 11px; letter-spacing: .12em; }
                    .nav-label { margin: 0 0 12px; color: #94a6bf; font-size: 11px; font-weight: 700; letter-spacing: .1em; }
                    .sidebar-nav { display: flex; flex-direction: column; gap: 4px; }
                    .nav-item { display: flex; align-items: center; width: 100%; padding: 11px 12px; border-radius: 9px; color: #d7deea; white-space: nowrap; }
                    .nav-item.active { background: #2a3d59; color: #fff; font-weight: 650; }
                    .workspace-panel { display: none; }
                    .workspace-panel.selected { display: block; }
                    .sidebar-note { margin-top: auto; color: #a9b7ca; font-size: 12px; line-height: 1.5; }
                    .main { width: min(100%, 1440px); margin: 0 auto; padding: 42px clamp(22px, 5vw, 72px); }
                    .page-heading { display: flex; align-items: flex-start; justify-content: space-between; gap: 20px; }
                    .eyebrow { margin: 0 0 7px; color: #66748a; font-size: 12px; font-weight: 700; letter-spacing: .08em; text-transform: uppercase; }
                    h1 { margin: 0; font-size: clamp(27px, 3vw, 38px); letter-spacing: -.03em; }
                    .subtitle { margin: 8px 0 0; color: #667085; }
                    .server-pill { flex: none; padding: 8px 12px; border: 1px solid #c6e8d7; border-radius: 999px; background: #effaf4; color: #157347; font-size: 12px; font-weight: 650; }
                    .stats { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 14px; margin: 30px 0 34px; }
                    .metric { min-height: 100px; padding: 18px 20px; border: 1px solid #e7e9ee; border-radius: 14px; background: #fff; }
                    .metric-label { display: block; color: #667085; font-size: 11px; font-weight: 700; letter-spacing: .06em; }
                    .metric-value { display: block; margin-top: 8px; font-size: 25px; font-weight: 650; }
                    .queue-heading { display: flex; align-items: flex-end; justify-content: space-between; gap: 16px; margin-bottom: 14px; }
                    h2 { margin: 0; font-size: 23px; letter-spacing: -.02em; }
                    .queue-caption { margin: 6px 0 0; color: #667085; }
                    .task-list { display: grid; gap: 12px; }
                    .task-card { display: flex; align-items: center; justify-content: space-between; gap: 24px; padding: 19px 20px; border: 1px solid #e7e9ee; border-radius: 14px; background: #fff; }
                    .task-id { margin: 0 0 5px; color: #667085; font-size: 12px; font-weight: 650; }
                    .task-name { margin: 0; font-size: 17px; font-weight: 650; }
                    .task-detail { display: flex; flex-wrap: wrap; gap: 8px 20px; margin-top: 9px; color: #667085; font-size: 13px; }
                    .task-detail strong { color: #344054; font-weight: 600; }
                    .confirm-button { min-height: 42px; padding: 0 17px; border: 0; border-radius: 9px; background: #556aa1; color: #fff; font: inherit; font-size: 14px; font-weight: 650; cursor: pointer; }
                    .confirm-button:hover { background: #425786; }
                    .picked-pill { padding: 8px 12px; border-radius: 999px; background: #effaf4; color: #157347; font-size: 13px; font-weight: 650; }
                    .low-stock-pill { padding: 8px 12px; border-radius: 999px; background: #fff1f0; color: #b42318; font-size: 13px; font-weight: 650; }
                    .empty-state { padding: 24px; border: 1px dashed #cfd5df; border-radius: 14px; color: #667085; background: #fff; }
                    @media (max-width: 720px) {
                        .shell { grid-template-columns: 1fr; }
                        .sidebar { flex-direction: column; align-items: stretch; gap: 12px; padding: 15px 18px; }
                        .brand-subtitle, .sidebar-note { display: none; }
                        .sidebar-nav { flex-direction: row; flex-wrap: wrap; }
                        .nav-label { display: none; }
                        .nav-item { flex: 1; justify-content: center; width: auto; padding: 10px 8px; }
                        .main { padding: 25px 17px; }
                        .page-heading { display: block; }
                        .server-pill { display: inline-block; margin-top: 16px; }
                        .stats { grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px; margin: 22px 0 28px; }
                        .metric { min-height: 86px; padding: 15px; }
                        .metric.warehouse { grid-column: 1 / -1; }
                        .queue-heading { align-items: flex-start; flex-direction: column; }
                        .task-card { align-items: stretch; flex-direction: column; gap: 15px; padding: 16px; }
                        .confirm-button { width: 100%; }
                    }
                """.trimIndent()
            }
        }
    }
    body {
        div("shell") {
            aside("sidebar") {
                div {
                    div("brand") { +"OTTO Cap" }
                    p("brand-subtitle") { +"VISION  /  WAREHOUSE" }
                    nav("sidebar-nav") {
                        p("nav-label") { +"OPERATIONS" }
                        a(href = "#pick-queue", classes = "nav-item active") {
                            attributes["data-tab"] = "pick-queue"
                            +"▣  Picking"
                        }
                        a(href = "#receiving-queue", classes = "nav-item") {
                            attributes["data-tab"] = "receiving-queue"
                            +"□  Receiving"
                        }
                        a(href = "#inventory", classes = "nav-item") {
                            attributes["data-tab"] = "inventory"
                            +"▤  Inventory"
                        }
                    }
                }
                p("sidebar-note") { +"Warehouse operations · Reno DC 04" }
            }
            main("main") {
                header {
                    div("page-heading") {
                        div {
                            p("eyebrow") { +"Warehouse operations" }
                            h1 { +"Good morning, Alex" }
                            p("subtitle") { +"Here’s what needs your attention today." }
                        }
                        span("server-pill") { +"●  Live from Ktor" }
                    }
                }
                section("stats") {
                    metricCard("OPEN PICKS", tasks.count { it.status == "Ready" }.toString())
                    metricCard("COMPLETED", tasks.count { it.status == "Picked" }.toString())
                    metricCard("WAREHOUSE", "Reno · DC 04", "warehouse")
                }
                section("workspace-panel selected") {
                    attributes["id"] = "pick-queue"
                    div("queue-heading") {
                        div {
                            h2 { +"Pick queue" }
                            p("queue-caption") { +"Confirm a pick to save it to SQLite." }
                        }
                    }
                    if (tasks.isEmpty()) {
                        div("empty-state") { +"No pick tasks found." }
                    } else {
                        div("task-list") {
                            tasks.forEach { task -> pickCard(task) }
                        }
                    }
                }
                section("workspace-panel") {
                    attributes["id"] = "receiving-queue"
                    div("queue-heading") {
                        div {
                            h2 { +"Receiving queue" }
                            p("queue-caption") { +"Confirm deliveries as they arrive." }
                        }
                    }
                    if (receivings.isEmpty()) div("empty-state") { +"No receiving tasks found." }
                    else div("task-list") { receivings.forEach { receivingCard(it) } }
                }
                section("workspace-panel") {
                    attributes["id"] = "inventory"
                    div("queue-heading") {
                        div {
                            h2 { +"Inventory" }
                            p("queue-caption") { +"On-hand stock by SKU and warehouse location." }
                        }
                    }
                    if (inventory.isEmpty()) div("empty-state") { +"No inventory found." }
                    else div("task-list") { inventory.forEach { inventoryCard(it) } }
                }
            }
        }
        script {
            unsafe {
                +"""
                    (() => {
                      const tabs = Array.from(document.querySelectorAll('[data-tab]'));
                      const panels = Array.from(document.querySelectorAll('.workspace-panel'));
                      const selectTab = (id) => {
                        if (!panels.some((panel) => panel.id === id)) return;
                        panels.forEach((panel) => panel.classList.toggle('selected', panel.id === id));
                        tabs.forEach((tab) => tab.classList.toggle('active', tab.dataset.tab === id));
                        if (window.location.hash !== '#' + id) history.replaceState(null, '', '#' + id);
                      };
                      tabs.forEach((tab) => tab.addEventListener('click', (event) => {
                        event.preventDefault();
                        selectTab(tab.dataset.tab);
                      }));
                      selectTab(window.location.hash.slice(1) || 'pick-queue');
                    })();
                """.trimIndent()
            }
        }
    }
}

private fun FlowContent.inventoryCard(item: InventoryItem) {
    article("task-card") {
        div {
            p("task-id") { +"${item.id}  ·  ${item.sku}" }
            h2("task-name") { +item.item }
            div("task-detail") {
                span { +"Location "; strong { +item.location } }
                span { +"On hand "; strong { +item.onHand.toString() } }
                span { +"Reorder point "; strong { +item.reorderPoint.toString() } }
            }
        }
        if (item.onHand <= item.reorderPoint) span("low-stock-pill") { +"Low stock" }
        else span("picked-pill") { +"In stock" }
    }
}

private fun FlowContent.receivingCard(task: ReceiveTask) {
    article("task-card") {
        div {
            p("task-id") { +"${task.id}  ·  ${task.shipment}" }
            h2("task-name") { +task.item }
            div("task-detail") {
                span { +"Putaway location "; strong { +task.location } }
                span { +"Expected quantity "; strong { +task.quantity.toString() } }
            }
        }
        if (task.status == "Expected") {
            form(action = "/receivings/${task.id}/complete", method = FormMethod.post) {
                button(type = ButtonType.submit, classes = "confirm-button") { +"Confirm receipt" }
            }
        } else span("picked-pill") { +"✓ Received" }
    }
}

private fun FlowContent.metricCard(label: String, value: String, extraClass: String = "") {
    div(classes = listOf("metric", extraClass).filter { it.isNotBlank() }.joinToString(" ")) {
        span("metric-label") { +label }
        span("metric-value") { +value }
    }
}

private fun FlowContent.pickCard(task: PickTask) {
    article("task-card") {
        div {
            p("task-id") { +"${task.id}  ·  ${task.order}" }
            h2("task-name") { +task.item }
            div("task-detail") {
                span { +"Location "; strong { +task.location } }
                span { +"Quantity "; strong { +task.quantity.toString() } }
            }
        }
        if (task.status == "Ready") {
            form(action = "/picks/${task.id}/complete", method = FormMethod.post) {
                button(type = ButtonType.submit, classes = "confirm-button") { +"Confirm pick" }
            }
        } else {
            span("picked-pill") { +"✓ Picked" }
        }
    }
}
