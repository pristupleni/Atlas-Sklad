package com.atlassklad.app.util

import android.util.Base64
import com.atlassklad.app.data.db.AppRepository
import com.google.gson.Gson
import java.nio.charset.StandardCharsets

data class BackupPayload(
    val version: Int = 1,
    val timestamp: Long = System.currentTimeMillis(),
    val profileName: String,
    val productsJson: String,
    val salesJson: String,
    val expensesJson: String,
    val debtsJson: String,
    val goalsJson: String,
    val contactsJson: String
)

object BackupUtil {
    private val gson = Gson()

    fun exportBackupJson(repository: AppRepository, profileId: String): String {
        val profile = repository.getActiveProfile()
        val products = repository.getProducts(profileId)
        val sales = repository.getSales(profileId)
        val expenses = repository.getExpenses(profileId)
        val debts = repository.getDebts(profileId)
        val goals = repository.getGoals(profileId)
        val contacts = repository.getContacts(profileId)

        val payload = BackupPayload(
            profileName = profile.name,
            productsJson = gson.toJson(products),
            salesJson = gson.toJson(sales),
            expensesJson = gson.toJson(expenses),
            debtsJson = gson.toJson(debts),
            goalsJson = gson.toJson(goals),
            contactsJson = gson.toJson(contacts)
        )
        return gson.toJson(payload)
    }

    fun exportBase64TransferCode(repository: AppRepository, profileId: String): String {
        val json = exportBackupJson(repository, profileId)
        return Base64.encodeToString(json.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)
    }

    fun importBase64TransferCode(repository: AppRepository, profileId: String, base64Code: String): Boolean {
        return try {
            val bytes = Base64.decode(base64Code.trim(), Base64.NO_WRAP)
            val json = String(bytes, StandardCharsets.UTF_8)
            importBackupJson(repository, profileId, json)
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun importBackupJson(repository: AppRepository, profileId: String, json: String): Boolean {
        return try {
            val payload = gson.fromJson(json, BackupPayload::class.java) ?: return false

            // Restore products
            val products: List<com.atlassklad.app.data.model.Product> = gson.fromJson(
                payload.productsJson,
                object : com.google.gson.reflect.TypeToken<List<com.atlassklad.app.data.model.Product>>() {}.type
            )
            products.forEach { repository.saveProduct(profileId, it) }

            // Restore contacts
            val contacts: List<com.atlassklad.app.data.model.Contact> = gson.fromJson(
                payload.contactsJson,
                object : com.google.gson.reflect.TypeToken<List<com.atlassklad.app.data.model.Contact>>() {}.type
            )
            contacts.forEach { repository.saveContact(profileId, it) }

            // Restore sales
            val sales: List<com.atlassklad.app.data.model.Sale> = gson.fromJson(
                payload.salesJson,
                object : com.google.gson.reflect.TypeToken<List<com.atlassklad.app.data.model.Sale>>() {}.type
            )
            sales.forEach { repository.addSale(profileId, it) }

            // Restore expenses
            val expenses: List<com.atlassklad.app.data.model.Expense> = gson.fromJson(
                payload.expensesJson,
                object : com.google.gson.reflect.TypeToken<List<com.atlassklad.app.data.model.Expense>>() {}.type
            )
            expenses.forEach { repository.addExpense(profileId, it) }

            // Restore debts
            val debts: List<com.atlassklad.app.data.model.Debt> = gson.fromJson(
                payload.debtsJson,
                object : com.google.gson.reflect.TypeToken<List<com.atlassklad.app.data.model.Debt>>() {}.type
            )
            debts.forEach { repository.addDebt(profileId, it) }

            // Restore goals
            val goals: List<com.atlassklad.app.data.model.Goal> = gson.fromJson(
                payload.goalsJson,
                object : com.google.gson.reflect.TypeToken<List<com.atlassklad.app.data.model.Goal>>() {}.type
            )
            goals.forEach { repository.saveGoal(profileId, it) }

            repository.addOperationLog(profileId, "Бэкап восстановлен", "Успешно импортированы данные из резервной копии")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
