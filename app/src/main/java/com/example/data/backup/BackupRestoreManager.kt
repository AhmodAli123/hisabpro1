package com.example.data.backup

import com.example.data.db.entity.BudgetEntity
import com.example.data.db.entity.CategoryBudgetEntity
import com.example.data.db.entity.CategoryEntity
import com.example.data.db.entity.PaymentMethodEntity
import com.example.data.db.entity.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject

data class BackupDataPackage(
    val transactions: List<TransactionEntity>,
    val categories: List<CategoryEntity>,
    val paymentMethods: List<PaymentMethodEntity>,
    val globalBudget: BudgetEntity?,
    val categoryBudgets: List<CategoryBudgetEntity>
)

object BackupRestoreManager {

    fun exportToJson(data: BackupDataPackage): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("timestamp", System.currentTimeMillis())

        val txnsArray = JSONArray()
        data.transactions.forEach { txn ->
            val obj = JSONObject().apply {
                put("id", txn.id)
                put("title", txn.title)
                put("amount", txn.amount)
                put("type", txn.type)
                put("category", txn.category)
                put("categoryIcon", txn.categoryIcon)
                put("date", txn.date)
                put("time", txn.time)
                put("timestamp", txn.timestamp)
                put("paymentMethod", txn.paymentMethod)
                put("note", txn.note)
            }
            txnsArray.put(obj)
        }
        root.put("transactions", txnsArray)

        val catsArray = JSONArray()
        data.categories.forEach { cat ->
            val obj = JSONObject().apply {
                put("id", cat.id)
                put("name", cat.name)
                put("type", cat.type)
                put("iconEmoji", cat.iconEmoji)
                put("colorHex", cat.colorHex)
                put("isDefault", cat.isDefault)
            }
            catsArray.put(obj)
        }
        root.put("categories", catsArray)

        val pmArray = JSONArray()
        data.paymentMethods.forEach { pm ->
            val obj = JSONObject().apply {
                put("id", pm.id)
                put("name", pm.name)
                put("iconEmoji", pm.iconEmoji)
                put("isDefault", pm.isDefault)
            }
            pmArray.put(obj)
        }
        root.put("paymentMethods", pmArray)

        data.globalBudget?.let { bg ->
            val bgObj = JSONObject().apply {
                put("monthKey", bg.monthKey)
                put("budgetAmount", bg.budgetAmount)
            }
            root.put("globalBudget", bgObj)
        }

        val catBudgetsArray = JSONArray()
        data.categoryBudgets.forEach { cb ->
            val obj = JSONObject().apply {
                put("categoryName", cb.categoryName)
                put("budgetAmount", cb.budgetAmount)
            }
            catBudgetsArray.put(obj)
        }
        root.put("categoryBudgets", catBudgetsArray)

        return root.toString(2)
    }

    fun importFromJson(jsonString: String): BackupDataPackage {
        val root = JSONObject(jsonString)

        val txns = mutableListOf<TransactionEntity>()
        if (root.has("transactions")) {
            val array = root.getJSONArray("transactions")
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                txns.add(
                    TransactionEntity(
                        id = obj.optLong("id", 0),
                        title = obj.getString("title"),
                        amount = obj.getDouble("amount"),
                        type = obj.getString("type"),
                        category = obj.getString("category"),
                        categoryIcon = obj.optString("categoryIcon", "📦"),
                        date = obj.getString("date"),
                        time = obj.optString("time", "12:00"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        paymentMethod = obj.optString("paymentMethod", "Cash"),
                        note = obj.optString("note", "")
                    )
                )
            }
        }

        val categories = mutableListOf<CategoryEntity>()
        if (root.has("categories")) {
            val array = root.getJSONArray("categories")
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                categories.add(
                    CategoryEntity(
                        id = obj.optLong("id", 0),
                        name = obj.getString("name"),
                        type = obj.getString("type"),
                        iconEmoji = obj.optString("iconEmoji", "📦"),
                        colorHex = obj.optLong("colorHex", 0xFFCFD8DC),
                        isDefault = obj.optBoolean("isDefault", false)
                    )
                )
            }
        }

        val pms = mutableListOf<PaymentMethodEntity>()
        if (root.has("paymentMethods")) {
            val array = root.getJSONArray("paymentMethods")
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                pms.add(
                    PaymentMethodEntity(
                        id = obj.optLong("id", 0),
                        name = obj.getString("name"),
                        iconEmoji = obj.optString("iconEmoji", "💳"),
                        isDefault = obj.optBoolean("isDefault", false)
                    )
                )
            }
        }

        var globalBudget: BudgetEntity? = null
        if (root.has("globalBudget")) {
            val obj = root.getJSONObject("globalBudget")
            globalBudget = BudgetEntity(
                monthKey = obj.optString("monthKey", "GLOBAL"),
                budgetAmount = obj.optDouble("budgetAmount", 4000.0)
            )
        }

        val catBudgets = mutableListOf<CategoryBudgetEntity>()
        if (root.has("categoryBudgets")) {
            val array = root.getJSONArray("categoryBudgets")
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                catBudgets.add(
                    CategoryBudgetEntity(
                        categoryName = obj.getString("categoryName"),
                        budgetAmount = obj.getDouble("budgetAmount")
                    )
                )
            }
        }

        return BackupDataPackage(txns, categories, pms, globalBudget, catBudgets)
    }

    fun exportToCsv(transactions: List<TransactionEntity>, currency: String): String {
        val sb = StringBuilder()
        sb.append("ID,Date,Time,Title,Type,Category,PaymentMethod,Amount ($currency),Note\n")
        transactions.forEach { txn ->
            sb.append("${txn.id},")
            sb.append("${txn.date},")
            sb.append("${txn.time},")
            sb.append("\"${txn.title.replace("\"", "\"\"")}\",")
            sb.append("${txn.type},")
            sb.append("\"${txn.category}\",")
            sb.append("\"${txn.paymentMethod}\",")
            sb.append("${txn.amount},")
            sb.append("\"${txn.note.replace("\"", "\"\"")}\"\n")
        }
        return sb.toString()
    }
}
