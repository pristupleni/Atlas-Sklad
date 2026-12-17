package com.atlassklad.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.atlassklad.app.data.db.AppRepository
import com.atlassklad.app.data.model.*
import com.atlassklad.app.util.BackupUtil
import java.util.UUID

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val repository = AppRepository(application)

    // State Variables
    var profiles by mutableStateOf<List<Profile>>(emptyList())
        private set

    var activeProfile by mutableStateOf(Profile("guest", "Гость", "guest@atlassklad.app", isGuest = true, activeRole = "Владелец"))
        private set

    var isDarkTheme by mutableStateOf(false)
        private set

    var activeCurrency by mutableStateOf("KGS")
        private set

    var demoDataEnabled by mutableStateOf(true)
        private set

    // Dialog & UI Visibility States
    var showCalculator by mutableStateOf(false)
    var showHistoryLog by mutableStateOf(false)
    var showQrScanner by mutableStateOf(false)
    var showRoleSwitchDialog by mutableStateOf(false)
    var showLogoutDialog by mutableStateOf(false)
    var scannedQrCodeResult by mutableStateOf<String?>(null)

    // Domain Data Lists
    var products by mutableStateOf<List<Product>>(emptyList())
        private set

    var sales by mutableStateOf<List<Sale>>(emptyList())
        private set

    var expenses by mutableStateOf<List<Expense>>(emptyList())
        private set

    var debts by mutableStateOf<List<Debt>>(emptyList())
        private set

    var goals by mutableStateOf<List<Goal>>(emptyList())
        private set

    var contacts by mutableStateOf<List<Contact>>(emptyList())
        private set

    var documents by mutableStateOf<List<Document>>(emptyList())
        private set

    var revisions by mutableStateOf<List<Revision>>(emptyList())
        private set

    var operationLogs by mutableStateOf<List<OperationLog>>(emptyList())
        private set

    init {
        refreshAll()
    }

    fun refreshAll() {
        profiles = repository.getProfiles()
        activeProfile = repository.getActiveProfile()
        isDarkTheme = repository.isDarkTheme()
        activeCurrency = repository.getActiveCurrency()
        demoDataEnabled = repository.isDemoDataEnabled(activeProfile.id)

        loadProfileData()
    }

    fun loadProfileData() {
        val pid = activeProfile.id
        products = repository.getProducts(pid)
        sales = repository.getSales(pid)
        expenses = repository.getExpenses(pid)
        debts = repository.getDebts(pid)
        goals = repository.getGoals(pid)
        contacts = repository.getContacts(pid)
        documents = repository.getDocuments(pid)
        revisions = repository.getRevisions(pid)
        operationLogs = repository.getOperationLogs(pid)
    }

    // --- PROFILE & LOGIN MANAGEMENT ---
    fun loginWithGmail(nameOrStore: String, email: String) {
        val cleanEmail = email.trim().lowercase()
        val id = "user_" + cleanEmail.replace(Regex("[^a-z0-9]"), "_")
        val existing = profiles.find { it.id == id }
        val newProfile = existing?.copy(name = nameOrStore, email = cleanEmail)
            ?: Profile(id = id, name = nameOrStore, email = cleanEmail, isGuest = false, activeRole = "Владелец")

        repository.saveProfile(newProfile)
        switchProfile(newProfile.id)
    }

    fun loginAsGuest() {
        var guest = profiles.find { it.isGuest }
        if (guest == null) {
            guest = Profile(id = "guest", name = "Гость", email = "guest@atlassklad.app", isGuest = true, activeRole = "Владелец")
            repository.saveProfile(guest)
        }
        switchProfile(guest.id)
    }

    fun switchProfile(profileId: String) {
        repository.setActiveProfileId(profileId)
        refreshAll()
    }

    fun setRole(role: String) {
        val updated = activeProfile.copy(activeRole = role)
        repository.saveProfile(updated)
        activeProfile = updated
        repository.addOperationLog(activeProfile.id, "Смена роли", "Активная роль изменена на: $role")
        operationLogs = repository.getOperationLogs(activeProfile.id)
    }

    fun toggleTheme() {
        val newTheme = !isDarkTheme
        repository.setDarkTheme(newTheme)
        isDarkTheme = newTheme
    }

    fun setCurrency(currency: String) {
        repository.setActiveCurrency(currency)
        activeCurrency = currency
    }

    fun toggleDemoData(enabled: Boolean) {
        repository.setDemoDataEnabled(activeProfile.id, enabled)
        demoDataEnabled = enabled
        loadProfileData()
    }

    // --- ACTIONS & CRUD ---
    fun saveProduct(product: Product) {
        repository.saveProduct(activeProfile.id, product)
        loadProfileData()
    }

    fun deleteProduct(productId: String) {
        repository.deleteProduct(activeProfile.id, productId)
        loadProfileData()
    }

    fun addSale(sale: Sale) {
        repository.addSale(activeProfile.id, sale)
        loadProfileData()
    }

    fun returnSale(saleId: String) {
        repository.returnSale(activeProfile.id, saleId)
        loadProfileData()
    }

    fun addExpense(expense: Expense) {
        repository.addExpense(activeProfile.id, expense)
        loadProfileData()
    }

    fun addDebt(debt: Debt) {
        repository.addDebt(activeProfile.id, debt)
        loadProfileData()
    }

    fun payDebt(debtId: String, amount: Double) {
        repository.payDebtPartially(activeProfile.id, debtId, amount)
        loadProfileData()
    }

    fun saveGoal(goal: Goal) {
        repository.saveGoal(activeProfile.id, goal)
        loadProfileData()
    }

    fun depositGoal(goalId: String, amount: Double) {
        repository.depositToGoal(activeProfile.id, goalId, amount)
        loadProfileData()
    }

    fun deleteGoal(goalId: String) {
        repository.deleteGoal(activeProfile.id, goalId)
        loadProfileData()
    }

    fun saveContact(contact: Contact) {
        repository.saveContact(activeProfile.id, contact)
        loadProfileData()
    }

    fun getChatMessages(contactId: String): List<ChatMessage> {
        return repository.getChatMessages(activeProfile.id, contactId)
    }

    fun sendChatMessage(contactId: String, text: String, imageUri: String = "", voiceUri: String = "") {
        val msg = ChatMessage(
            id = UUID.randomUUID().toString(),
            profileId = activeProfile.id,
            contactId = contactId,
            sender = "me",
            text = text,
            imageUri = imageUri,
            voiceUri = voiceUri
        )
        repository.addChatMessage(activeProfile.id, msg)
    }

    fun addDocument(doc: Document) {
        repository.addDocument(activeProfile.id, doc)
        loadProfileData()
    }

    fun addRevision(revision: Revision) {
        repository.addRevision(activeProfile.id, revision)
        loadProfileData()
    }

    fun clearAllProfileData() {
        repository.clearAllData(activeProfile.id)
        refreshAll()
    }

    fun importBackupCode(code: String): Boolean {
        val res = BackupUtil.importBase64TransferCode(repository, activeProfile.id, code)
        if (res) loadProfileData()
        return res
    }

    // Role Permissions Check
    fun canManageProducts(): Boolean = activeProfile.activeRole in listOf("Владелец", "Кладовщик", "Продавец")
    fun canManageSales(): Boolean = activeProfile.activeRole in listOf("Владелец", "Продавец")
    fun canViewFinancials(): Boolean = activeProfile.activeRole in listOf("Владелец", "Бухгалтер")
    fun canEditSettings(): Boolean = activeProfile.activeRole == "Владелец"
}
