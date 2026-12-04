package com.maktab.alkhatt.ui.customers

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.model.Account
import com.maktab.alkhatt.model.Movement
import com.maktab.alkhatt.model.PaymentMethod
import com.maktab.alkhatt.model.PartyRole
import com.maktab.alkhatt.model.SavedNumber
import com.maktab.alkhatt.repository.AccountRepository
import com.maktab.alkhatt.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

class CustomersViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: Flow<String> = _searchQuery.asStateFlow()

    val customersFlow: Flow<List<Account>> = combine(
        accountRepository.getAllCustomersFlow(),
        _searchQuery
    ) { customers, query ->
        if (query.isBlank()) customers
        else customers.filter { it.name.contains(query, ignoreCase = true) || it.phone.contains(query) }
    }

    val generalCustomerFlow = accountRepository.getGeneralCustomerFlow()
    val suppliersFlow = accountRepository.getAllSuppliersFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    suspend fun addCustomer(
        name: String,
        phone: String,
        whatsapp: String,
        note: String,
        openingBalance: Long,
        debtLimit: Long
    ) = accountRepository.addCustomer(name, phone, whatsapp, note, openingBalance, debtLimit)

    suspend fun updateCustomer(account: Account) = accountRepository.updateCustomer(account)

    suspend fun deleteCustomer(id: Long) = accountRepository.deleteCustomer(id)

    suspend fun addSavedNumber(number: SavedNumber) = accountRepository.addSavedNumber(number)

    suspend fun updateSavedNumber(number: SavedNumber) = accountRepository.updateSavedNumber(number)

    suspend fun deleteSavedNumber(id: Long) = accountRepository.deleteSavedNumber(id)

    suspend fun setDefaultSavedNumber(accountId: Long, numberId: Long) = accountRepository.setDefaultSavedNumber(accountId, numberId)

    fun getCustomerStatement(accountId: Long): Flow<List<Movement>> = transactionRepository.getMovementsByAccount(accountId)

    fun getCustomerTransactions(accountId: Long): Flow<List<com.maktab.alkhatt.model.Transaction>> = transactionRepository.getTransactionsByAccount(accountId)

    suspend fun receivePayment(accountId: Long, amount: Long, note: String) = accountRepository.adjustCustomerBalance(accountId, amount)

    suspend fun payCustomer(accountId: Long, amount: Long, note: String) = accountRepository.adjustCustomerBalance(accountId, -amount)

    suspend fun canSellOnDebt(accountId: Long, amount: Long): Boolean = accountRepository.canSellOnDebt(accountId, amount)
}