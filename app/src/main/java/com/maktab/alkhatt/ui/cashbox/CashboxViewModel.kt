package com.maktab.alkhatt.ui.cashbox

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.model.Account
import com.maktab.alkhatt.model.Movement
import com.maktab.alkhatt.model.MovementType
import com.maktab.alkhatt.model.PartyRole
import com.maktab.alkhatt.repository.AccountRepository
import com.maktab.alkhatt.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

class CashboxViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(Instant.now())
    val selectedDate: Flow<Instant> = _selectedDate.asStateFlow()

    val cashboxFlow = transactionRepository.getCashboxFlow()
    val movementsFlow: Flow<List<Movement>> = combine(
        transactionRepository.getMovementsByDateRange(
            LocalDate.ofInstant(_selectedDate.value, ZoneId.systemDefault()).atStartOfDay(ZoneId.systemDefault()).toInstant(),
            LocalDate.ofInstant(_selectedDate.value, ZoneId.systemDefault()).atStartOfDay(ZoneId.systemDefault()).plusDays(1).toInstant()
        ),
        _selectedDate
    ) { movements, _ -> movements }

    val customersFlow = accountRepository.getAllCustomersFlow()
    val suppliersFlow = accountRepository.getAllSuppliersFlow()
    val cashboxAccountFlow = accountRepository.getCashboxFlow()

    fun setSelectedDate(date: Instant) {
        _selectedDate.value = date
    }

    suspend fun addMovement(
        accountId: Long,
        movementType: MovementType,
        amount: Long,
        isCash: Boolean,
        note: String
    ) = transactionRepository.addMovement(
        accountId = accountId,
        movementType = movementType,
        amount = amount,
        isCash = isCash,
        note = note
    )

    suspend fun addDeposit(
        party: PartyRole,
        partyId: Long,
        amount: Long,
        note: String,
        isCash: Boolean
    ) {
        val movementType = when {
            party == PartyRole.CUSTOMER && isCash -> MovementType.RECEIPT
            party == PartyRole.SUPPLIER && isCash -> MovementType.PAYMENT
            party == PartyRole.CASHBOX && isCash -> MovementType.RECEIPT
            else -> MovementType.RECEIPT
        }

        transactionRepository.addMovement(
            accountId = partyId,
            movementType = movementType,
            amount = amount,
            isCash = isCash,
            note = note
        )
    }

    suspend fun addPayment(
        party: PartyRole,
        partyId: Long,
        amount: Long,
        note: String,
        isCash: Boolean
    ) {
        val movementType = when {
            party == PartyRole.CUSTOMER && isCash -> MovementType.PAYMENT
            party == PartyRole.SUPPLIER && isCash -> MovementType.RECEIPT
            party == PartyRole.CASHBOX && isCash -> MovementType.PAYMENT
            else -> MovementType.PAYMENT
        }

        transactionRepository.addMovement(
            accountId = partyId,
            movementType = movementType,
            amount = amount,
            isCash = isCash,
            note = note
        )
    }
}