package com.atlassklad.app.data.db

import android.content.Context
import android.content.SharedPreferences
import com.atlassklad.app.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class AppRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("atlas_sklad_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Key Constants
    private companion object {
        const val KEY_PROFILES = "profiles_list"
        const val KEY_ACTIVE_PROFILE_ID = "active_profile_id"
        const val KEY_THEME_DARK = "theme_dark"
        const val KEY_CURRENCY = "active_currency"
    }

    init {
        // Ensure default profiles exist if first run
        if (getProfiles().isEmpty()) {
            val guestProfile = Profile(id = "guest", name = "Гость", email = "guest@atlassklad.app", isGuest = true, activeRole = "Владелец")
            saveProfile(guestProfile)
            setActiveProfileId("guest")
        }
    }

    // --- PROFILES ---
    fun getProfiles(): List<Profile> {
        val json = prefs.getString(KEY_PROFILES, null) ?: return emptyList()
        val type = object : TypeToken<List<Profile>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun saveProfile(profile: Profile) {
        val current = getProfiles().toMutableList()
        val index = current.indexOfFirst { it.id == profile.id }
        if (index >= 0) {
            current[index] = profile
        } else {
            current.add(profile)
        }
        prefs.edit().putString(KEY_PROFILES, gson.toJson(current)).apply()
    }

    fun getActiveProfileId(): String {
        return prefs.getString(KEY_ACTIVE_PROFILE_ID, "guest") ?: "guest"
    }

    fun setActiveProfileId(profileId: String) {
        prefs.edit().putString(KEY_ACTIVE_PROFILE_ID, profileId).apply()
    }

    fun getActiveProfile(): Profile {
        val activeId = getActiveProfileId()
        return getProfiles().find { it.id == activeId } ?: Profile("guest", "Гость", "guest@atlassklad.app", isGuest = true, activeRole = "Владелец")
    }

    // --- SETTINGS ---
    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_THEME_DARK, false)
    fun setDarkTheme(isDark: Boolean) = prefs.edit().putBoolean(KEY_THEME_DARK, isDark).apply()

    fun getActiveCurrency(): String = prefs.getString(KEY_CURRENCY, "KGS") ?: "KGS"
    fun setActiveCurrency(currency: String) = prefs.edit().putString(KEY_CURRENCY, currency).apply()

    fun isDemoDataEnabled(profileId: String): Boolean {
        return prefs.getBoolean("demo_enabled_$profileId", true)
    }

    fun setDemoDataEnabled(profileId: String, enabled: Boolean) {
        prefs.edit().putBoolean("demo_enabled_$profileId", enabled).apply()
    }

    fun hasRealData(profileId: String): Boolean {
        return prefs.getBoolean("has_real_data_$profileId", false)
    }

    private fun markHasRealData(profileId: String) {
        prefs.edit().putBoolean("has_real_data_$profileId", true).apply()
        // Auto-disable demo data when real data added
        setDemoDataEnabled(profileId, false)
    }

    // --- GENERIC STORAGE PER PROFILE ---
    private fun <T> getList(profileId: String, keySuffix: String, typeToken: TypeToken<List<T>>): List<T> {
        val json = prefs.getString("${keySuffix}_$profileId", null) ?: return emptyList()
        return try {
            gson.fromJson(json, typeToken.type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun <T> saveList(profileId: String, keySuffix: String, list: List<T>) {
        prefs.edit().putString("${keySuffix}_$profileId", gson.toJson(list)).apply()
    }

    // --- PRODUCTS ---
    fun getProducts(profileId: String): List<Product> {
        val realList = getList<Product>(profileId, "products", object : TypeToken<List<Product>>() {})
        if (realList.isNotEmpty() || hasRealData(profileId) || !isDemoDataEnabled(profileId)) {
            return realList
        }
        return getSampleProducts(profileId)
    }

    fun saveProduct(profileId: String, product: Product) {
        markHasRealData(profileId)
        val list = getProducts(profileId).toMutableList()
            .filterNot { it.id.startsWith("demo_") } // Strip demo items when real item is saved
            .toMutableList()

        val idx = list.indexOfFirst { it.id == product.id }
        if (idx >= 0) list[idx] = product else list.add(0, product)
        saveList(profileId, "products", list)
        addOperationLog(profileId, "Товар сохранен", "Товар ${product.name} (${product.quantity} ${product.unit})")
    }

    fun deleteProduct(profileId: String, productId: String) {
        markHasRealData(profileId)
        val list = getProducts(profileId).filterNot { it.id == productId }
        saveList(profileId, "products", list)
    }

    // --- SALES ---
    fun getSales(profileId: String): List<Sale> {
        val realList = getList<Sale>(profileId, "sales", object : TypeToken<List<Sale>>() {})
        if (realList.isNotEmpty() || hasRealData(profileId) || !isDemoDataEnabled(profileId)) {
            return realList
        }
        return getSampleSales(profileId)
    }

    fun addSale(profileId: String, sale: Sale) {
        markHasRealData(profileId)
        val list = getSales(profileId).filterNot { it.id.startsWith("demo_") }.toMutableList()
        list.add(0, sale)
        saveList(profileId, "sales", list)

        // Deduct inventory
        val products = getProducts(profileId).toMutableList()
        sale.items.forEach { item ->
            val pIdx = products.indexOfFirst { it.id == item.productId }
            if (pIdx >= 0) {
                val p = products[pIdx]
                val newQty = (p.quantity - item.quantity).coerceAtLeast(0.0)
                products[pIdx] = p.copy(quantity = newQty)
            }
        }
        saveList(profileId, "products", products)

        // If debt payment method, automatically add debt record
        if (sale.paymentMethod == "В долг") {
            val debt = Debt(
                id = UUID.randomUUID().toString(),
                profileId = profileId,
                personName = sale.customerName,
                amount = sale.finalAmount,
                paidAmount = 0.0,
                isOwedToMe = true,
                dueDate = getNextMonthDate(),
                description = "Чек на сумму ${sale.finalAmount}",
                date = getCurrentDate()
            )
            addDebt(profileId, debt)
        }

        // Add auto Document
        val doc = Document(
            id = UUID.randomUUID().toString(),
            profileId = profileId,
            title = "Накладная №${sale.id.takeLast(6)}",
            type = "Накладная",
            content = "Покупатель: ${sale.customerName}\nСумма: ${sale.finalAmount} KGS\nТовары: ${sale.items.joinToString { "${it.productName} (${it.quantity} ${it.unit})" }}",
            date = getCurrentDate()
        )
        addDocument(profileId, doc)

        addOperationLog(profileId, "Новая продажа", "Чек №${sale.id.takeLast(6)} на сумму ${sale.finalAmount} KGS (${sale.paymentMethod})")
    }

    fun returnSale(profileId: String, saleId: String) {
        val list = getSales(profileId).toMutableList()
        val sIdx = list.indexOfFirst { it.id == saleId }
        if (sIdx >= 0) {
            val sale = list[sIdx]
            list[sIdx] = sale.copy(isReturned = true)
            saveList(profileId, "sales", list)

            // Restock items
            val products = getProducts(profileId).toMutableList()
            sale.items.forEach { item ->
                val pIdx = products.indexOfFirst { it.id == item.productId }
                if (pIdx >= 0) {
                    val p = products[pIdx]
                    products[pIdx] = p.copy(quantity = p.quantity + item.quantity)
                }
            }
            saveList(profileId, "products", products)
            addOperationLog(profileId, "Возврат чека", "Возвращен чек №${sale.id.takeLast(6)} на сумму ${sale.finalAmount} KGS")
        }
    }

    // --- EXPENSES ---
    fun getExpenses(profileId: String): List<Expense> {
        val realList = getList<Expense>(profileId, "expenses", object : TypeToken<List<Expense>>() {})
        if (realList.isNotEmpty() || hasRealData(profileId) || !isDemoDataEnabled(profileId)) {
            return realList
        }
        return getSampleExpenses(profileId)
    }

    fun addExpense(profileId: String, expense: Expense) {
        markHasRealData(profileId)
        val list = getExpenses(profileId).filterNot { it.id.startsWith("demo_") }.toMutableList()
        list.add(0, expense)
        saveList(profileId, "expenses", list)
        addOperationLog(profileId, "Новый расход", "${expense.category}: ${expense.amount} KGS (${expense.description})")
    }

    // --- DEBTS ---
    fun getDebts(profileId: String): List<Debt> {
        val realList = getList<Debt>(profileId, "debts", object : TypeToken<List<Debt>>() {})
        if (realList.isNotEmpty() || hasRealData(profileId) || !isDemoDataEnabled(profileId)) {
            return realList
        }
        return getSampleDebts(profileId)
    }

    fun addDebt(profileId: String, debt: Debt) {
        markHasRealData(profileId)
        val list = getDebts(profileId).filterNot { it.id.startsWith("demo_") }.toMutableList()
        val idx = list.indexOfFirst { it.id == debt.id }
        if (idx >= 0) list[idx] = debt else list.add(0, debt)
        saveList(profileId, "debts", list)
        addOperationLog(profileId, "Запись долга", "${if (debt.isOwedToMe) "Мне должен" else "Я должен"}: ${debt.personName} - ${debt.amount} KGS")
    }

    fun payDebtPartially(profileId: String, debtId: String, amountPaid: Double) {
        val list = getDebts(profileId).toMutableList()
        val idx = list.indexOfFirst { it.id == debtId }
        if (idx >= 0) {
            val d = list[idx]
            val newPaid = (d.paidAmount + amountPaid).coerceAtMost(d.amount)
            list[idx] = d.copy(paidAmount = newPaid)
            saveList(profileId, "debts", list)
            addOperationLog(profileId, "Погашение долга", "${d.personName}: внесено ${amountPaid} KGS (Всего: $newPaid / ${d.amount})")
        }
    }

    // --- GOALS ---
    fun getGoals(profileId: String): List<Goal> {
        val realList = getList<Goal>(profileId, "goals", object : TypeToken<List<Goal>>() {})
        if (realList.isNotEmpty() || hasRealData(profileId) || !isDemoDataEnabled(profileId)) {
            return realList
        }
        return getSampleGoals(profileId)
    }

    fun saveGoal(profileId: String, goal: Goal) {
        markHasRealData(profileId)
        val list = getGoals(profileId).filterNot { it.id.startsWith("demo_") }.toMutableList()
        val idx = list.indexOfFirst { it.id == goal.id }
        if (idx >= 0) list[idx] = goal else list.add(0, goal)
        saveList(profileId, "goals", list)
        addOperationLog(profileId, "Финансовая цель", "Цель: ${goal.title} (${goal.currentAmount} / ${goal.targetAmount})")
    }

    fun deleteGoal(profileId: String, goalId: String) {
        markHasRealData(profileId)
        val list = getGoals(profileId).filterNot { it.id == goalId }
        saveList(profileId, "goals", list)
    }

    fun depositToGoal(profileId: String, goalId: String, amount: Double) {
        val list = getGoals(profileId).toMutableList()
        val idx = list.indexOfFirst { it.id == goalId }
        if (idx >= 0) {
            val g = list[idx]
            val newCur = (g.currentAmount + amount).coerceAtLeast(0.0)
            val history = g.history.toMutableList()
            history.add(0, GoalHistoryItem(UUID.randomUUID().toString(), amount, isDeposit = true, date = getCurrentDate()))
            list[idx] = g.copy(currentAmount = newCur, history = history)
            saveList(profileId, "goals", list)
            addOperationLog(profileId, "Пополнение цели", "${g.title}: +$amount KGS")
        }
    }

    // --- CONTACTS ---
    fun getContacts(profileId: String): List<Contact> {
        val realList = getList<Contact>(profileId, "contacts", object : TypeToken<List<Contact>>() {})
        if (realList.isNotEmpty() || hasRealData(profileId) || !isDemoDataEnabled(profileId)) {
            return realList
        }
        return getSampleContacts(profileId)
    }

    fun saveContact(profileId: String, contact: Contact) {
        markHasRealData(profileId)
        val list = getContacts(profileId).filterNot { it.id.startsWith("demo_") }.toMutableList()
        val idx = list.indexOfFirst { it.id == contact.id }
        if (idx >= 0) list[idx] = contact else list.add(0, contact)
        saveList(profileId, "contacts", list)
        addOperationLog(profileId, "Контакт добавлен", "${contact.name} (${contact.type})")
    }

    // --- CHATS & MESSAGES ---
    fun getChatMessages(profileId: String, contactId: String): List<ChatMessage> {
        val allMessages = getList<ChatMessage>(profileId, "chat_messages", object : TypeToken<List<ChatMessage>>() {})
        return allMessages.filter { it.contactId == contactId }
    }

    fun addChatMessage(profileId: String, message: ChatMessage) {
        val allMessages = getList<ChatMessage>(profileId, "chat_messages", object : TypeToken<List<ChatMessage>>() {}).toMutableList()
        allMessages.add(message)
        saveList(profileId, "chat_messages", allMessages)
    }

    // --- DOCUMENTS ---
    fun getDocuments(profileId: String): List<Document> {
        val realList = getList<Document>(profileId, "documents", object : TypeToken<List<Document>>() {})
        if (realList.isNotEmpty() || hasRealData(profileId) || !isDemoDataEnabled(profileId)) {
            return realList
        }
        return getSampleDocuments(profileId)
    }

    fun addDocument(profileId: String, doc: Document) {
        markHasRealData(profileId)
        val list = getDocuments(profileId).filterNot { it.id.startsWith("demo_") }.toMutableList()
        list.add(0, doc)
        saveList(profileId, "documents", list)
    }

    // --- REVISIONS ---
    fun getRevisions(profileId: String): List<Revision> {
        return getList(profileId, "revisions", object : TypeToken<List<Revision>>() {})
    }

    fun addRevision(profileId: String, revision: Revision) {
        val list = getRevisions(profileId).toMutableList()
        list.add(0, revision)
        saveList(profileId, "revisions", list)
        addOperationLog(profileId, "Акт ревизии", "Ревизия зоны ${revision.zone}: расхождений ${revision.discrepancyCount}")
    }

    // --- LOGS ---
    fun getOperationLogs(profileId: String): List<OperationLog> {
        val list = getList<OperationLog>(profileId, "operation_logs", object : TypeToken<List<OperationLog>>() {})
        if (list.isEmpty()) {
            return listOf(
                OperationLog("l1", profileId, "Запуск системы", "Система АтласСклад успешно активирована", System.currentTimeMillis() - 3600000),
                OperationLog("l2", profileId, "Синхронизация", "Локальная база обновлена", System.currentTimeMillis() - 1800000)
            )
        }
        return list
    }

    fun addOperationLog(profileId: String, action: String, details: String) {
        val list = getList<OperationLog>(profileId, "operation_logs", object : TypeToken<List<OperationLog>>() {}).toMutableList()
        list.add(0, OperationLog(UUID.randomUUID().toString(), profileId, action, details, System.currentTimeMillis()))
        if (list.size > 100) list.removeAt(list.lastIndex) // Keep last 100
        saveList(profileId, "operation_logs", list)
    }

    fun clearAllData(profileId: String) {
        prefs.edit()
            .remove("products_$profileId")
            .remove("sales_$profileId")
            .remove("expenses_$profileId")
            .remove("debts_$profileId")
            .remove("goals_$profileId")
            .remove("contacts_$profileId")
            .remove("chat_messages_$profileId")
            .remove("documents_$profileId")
            .remove("revisions_$profileId")
            .remove("operation_logs_$profileId")
            .remove("has_real_data_$profileId")
            .apply()
        setDemoDataEnabled(profileId, true)
    }

    // --- DEMO SAMPLE SEEDERS ---
    private fun getSampleProducts(profileId: String) = listOf(
        Product("demo_p1", profileId, "Футболка Oversize Black", 42.0, "шт", 1200.0, "SKU-1001", 650.0, 10.0, 3.0, "ОсОО ТекстильСнаб", "Зона А (Основной склад)", "QR-1001", "Хлопок 100%, размер L/XL", "15.11.2025"),
        Product("demo_p2", profileId, "Джинсы Classic Blue", 18.0, "шт", 2800.0, "SKU-1002", 1500.0, 5.0, 2.0, "ОсОО ДжинсИмпорт", "Зона B (Одежда)", "QR-1002", "Плотный деним, размеры 30-36", "20.11.2025"),
        Product("demo_p3", profileId, "Кроссовки Sport Runner", 4.0, "пар", 4500.0, "SKU-1003", 2600.0, 8.0, 2.0, "ИП Адилов (Обувь)", "Зона C (Обувь)", "QR-1003", "Амортизирующая подошва", "Срочно (Запас истощен!)"),
        Product("demo_p4", profileId, "Куртка Зимняя Alaska", 12.0, "шт", 7900.0, "SKU-1004", 4200.0, 4.0, 1.0, "ОсОО ТекстильСнаб", "Зона А (Основной склад)", "QR-1004", "Утеплитель холлофайбер", "01.12.2025"),
        Product("demo_p5", profileId, "Рюкзак City Waterproof", 25.0, "шт", 1950.0, "SKU-1005", 1100.0, 6.0, 1.5, "ООО Аксессуары", "Зона D (Аксессуары)", "QR-1005", "Водонепроницаемый нейлон", "28.11.2025")
    )

    private fun getSampleSales(profileId: String) = listOf(
        Sale("demo_s1", profileId, "demo_c1", "Алексей Иванов", listOf(SaleItem("demo_p1", "Футболка Oversize Black", 2.0, 1200.0, "шт")), 2400.0, 0.0, 2400.0, "Наличные", System.currentTimeMillis() - 86400000),
        Sale("demo_s2", profileId, "demo_c2", "Магазин Стиль", listOf(SaleItem("demo_p2", "Джинсы Classic Blue", 5.0, 2800.0, "шт")), 14000.0, 5.0, 13300.0, "Перевод", System.currentTimeMillis() - 172800000),
        Sale("demo_s3", profileId, "demo_c1", "Алексей Иванов", listOf(SaleItem("demo_p3", "Кроссовки Sport Runner", 1.0, 4500.0, "пар")), 4500.0, 0.0, 4500.0, "В долг", System.currentTimeMillis() - 259200000)
    )

    private fun getSampleExpenses(profileId: String) = listOf(
        Expense("demo_e1", profileId, "Аренда", 35000.0, "Оплата склада за текущий месяц", getCurrentDate(), System.currentTimeMillis() - 604800000),
        Expense("demo_e2", profileId, "Логистика", 4800.0, "Доставка партии из Бишкека", getCurrentDate(), System.currentTimeMillis() - 345600000),
        Expense("demo_e3", profileId, "Зарплата", 25000.0, "Аванс кладовщика", getCurrentDate(), System.currentTimeMillis() - 172800000)
    )

    private fun getSampleDebts(profileId: String) = listOf(
        Debt("demo_d1", profileId, "Алексей Иванов", "+996 555 123456", 4500.0, 1500.0, isOwedToMe = true, getNextMonthDate(), "Покупка кроссовок в долг", getCurrentDate()),
        Debt("demo_d2", profileId, "ОсОО ТекстильСнаб", "+996 700 987654", 18500.0, 0.0, isOwedToMe = false, getNextMonthDate(), "Остаток за партию курток", getCurrentDate())
    )

    private fun getSampleGoals(profileId: String) = listOf(
        Goal("demo_g1", profileId, "Закупка весенней коллекции", "Закупка", 200000.0, 85000.0, "15.03.2026", listOf(GoalHistoryItem("gh1", 50000.0, true, getCurrentDate()), GoalHistoryItem("gh2", 35000.0, true, getCurrentDate()))),
        Goal("demo_g2", profileId, "Новое складское оборудование", "Оборудование", 50000.0, 20000.0, "01.02.2026", listOf(GoalHistoryItem("gh3", 20000.0, true, getCurrentDate())))
    )

    private fun getSampleContacts(profileId: String) = listOf(
        Contact("demo_c1", profileId, "Алексей Иванов", "+996 555 123456", "Покупатель", "alexey_shop", "+996555123456"),
        Contact("demo_c2", profileId, "ОсОО ТекстильСнаб", "+996 700 987654", "Поставщик", "textile_opt", "+996700987654"),
        Contact("demo_c3", profileId, "Партнер Логистик", "+996 772 112233", "Партнер", "logistics_kg", "+996772112233")
    )

    private fun getSampleDocuments(profileId: String) = listOf(
        Document("demo_doc1", profileId, "Накладная №001024", "Накладная", "Продавец: АтласСклад\nПокупатель: Алексей Иванов\nСумма: 2,400 KGS\nСтатус: Оплачено", getCurrentDate()),
        Document("demo_doc2", profileId, "Расписка об обязательстве", "Расписка", "Я, Алексей Иванов, обязуюсь вернуть сумму 4,500 KGS до 15 декабря 2025 г.", getCurrentDate()),
        Document("demo_doc3", profileId, "Заявка на автозакуп №12", "Заявка", "Поставщик: ИП Адилов (Обувь)\nПозиция: Кроссовки Sport Runner (8 пар)\nСумма: 20,800 KGS", getCurrentDate())
    )

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getNextMonthDate(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, 1)
        val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        return sdf.format(cal.time)
    }
}
