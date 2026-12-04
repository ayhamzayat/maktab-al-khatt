package com.maktab.alkhatt.ui.sale

import kotlinx.coroutines.flow.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maktab.alkhatt.model.Company
import com.maktab.alkhatt.model.OperationType
import com.maktab.alkhatt.model.PaymentMethod
import com.maktab.alkhatt.model.Transaction
import com.maktab.alkhatt.repository.AccountRepository
import com.maktab.alkhatt.repository.TransactionRepository
import com.maktab.alkhatt.repository.SettingsRepository
import com.maktab.alkhatt.utils.PhoneValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

class SaleViewModel @Inject constructor(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _selectedCompany = MutableStateFlow<Company?>(null)
    val selectedCompany: Flow<Company?> = _selectedCompany.asStateFlow()

    private val _selectedType = MutableStateFlow<OperationType?>(null)
    val selectedType: Flow<OperationType?> = _selectedType.asStateFlow()

    private val _phoneNumber = MutableStateFlow("")
    val phoneNumber: Flow<String> = _phoneNumber.asStateFlow()

    private val _amount = MutableStateFlow(0L)
    val amount: Flow<Long> = _amount.asStateFlow()

    private val _selectedDenominationId = MutableStateFlow(0L)
    val selectedDenominationId: Flow<Long> = _selectedDenominationId.asStateFlow()

    private val _selectedAccountId = MutableStateFlow(0L)
    val selectedAccountId: Flow<Long> = _selectedAccountId.asStateFlow()

    private val _paymentMethod = MutableStateFlow<PaymentMethod>(PaymentMethod.CASH)
    val paymentMethod: Flow<PaymentMethod> = _paymentMethod.asStateFlow()

    private val _denominations = MutableStateFlow<List<com.maktab.alkhatt.model.Denomination>>(emptyList())
    val denominations: Flow<List<com.maktab.alkhatt.model.Denomination>> = _denominations.asStateFlow()

    private val _accounts = MutableStateFlow<List<com.maktab.alkhatt.model.Account>>(emptyList())
    val accounts: Flow<List<com.maktab.alkhatt.model.Account>> = _accounts.asStateFlow()

    private val _validationError = MutableStateFlow<String?>(null)
    val validationError: Flow<String?> = _validationError.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: Flow<Boolean> = _isProcessing.asStateFlow()

    private val _result = MutableStateFlow<SaleResult?>(null)
    val result: Flow<SaleResult?> = _result.asStateFlow()

    fun loadInitialData() {
        viewModelScope.launch {
            accountRepository.getAllCustomersFlow().collect { customers ->
                val general = accountRepository.getGeneralCustomerFlow().first()
                _accounts.value = (general?.let { listOf(it) } ?: emptyList()) + customers
            }
        }
    }

    fun setCompany(company: Company) {
        _selectedCompany.value = company
        _selectedType.value = null
        loadDenominations()
    }

    fun setType(type: OperationType) {
        _selectedType.value = type
        loadDenominations()
    }

    private fun loadDenominations() {
        val company = _selectedCompany.value
        val type = _selectedType.value
        if (company != null && type != null) {
            viewModelScope.launch {
                transactionRepository.getDenominations(company, type).collect { dens ->
                    _denominations.value = dens
                }
            }
        }
    }

    fun setPhoneNumber(number: String) {
        _phoneNumber.value = number
        validatePhoneNumber(number)
    }

    private fun validatePhoneNumber(number: String) {
        if (number.isNotBlank()) {
            if (!PhoneValidator.isValidSyrianMobile(number)) {
                _validationError.value = "رقم غير صالح: يجب أن يكون 10 خانات ويبدأ بـ 09"
            } else {
                val identified = PhoneValidator.identifyCompany(number)
                if (identified != null && identified != _selectedCompany.value) {
                    _validationError.value = "الرقم يتبع ${identified.name}، غير الشركة المختارة (${_selectedCompany.value?.name})"
                } else {
                    _validationError.value = null
                }
            }
        } else {
            _validationError.value = null
        }
    }

    fun setAmount(amount: Long) {
        _amount.value = amount
    }

    fun setDenomination(denomination: com.maktab.alkhatt.model.Denomination) {
        _selectedDenominationId.value = denomination.id
        _amount.value = denomination.salePrice
    }

    fun setAccount(accountId: Long) {
        _selectedAccountId.value = accountId
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _paymentMethod.value = method
    }

    fun canProceed(): Boolean {
        return _selectedCompany.value != null &&
               _selectedType.value != null &&
               PhoneValidator.isValidSyrianMobile(_phoneNumber.value) &&
               _amount.value > 0 &&
               _selectedAccountId.value > 0 &&
               _validationError.value == null
    }

    suspend fun getConfirmationData(): ConfirmationData? {
        val company = _selectedCompany.value
        val type = _selectedType.value
        val account = _accounts.value.firstOrNull { it.id == _selectedAccountId.value }
        val demoMode = settingsRepository.demoMode.first()
        val commissionRate = settingsRepository.commissionRate.first()

        return if (company != null && type != null && account != null) {
            val commissionAmount = (_amount.value * commissionRate / 100).toLong()
            ConfirmationData(
                phoneNumber = _phoneNumber.value,
                company = company,
                type = type,
                amount = _amount.value,
                commissionRate = commissionRate,
                commissionAmount = commissionAmount,
                customerName = account.name,
                paymentMethod = _paymentMethod.value,
                isDemo = demoMode
            )
        } else null
    }

    fun executeSale() {
        if (!canProceed()) return

        _isProcessing.value = true
        _result.value = null

        viewModelScope.launch {
            val demoMode = settingsRepository.demoMode.first()
            val result = transactionRepository.processSale(
                accountId = _selectedAccountId.value,
                company = _selectedCompany.value!!,
                operationType = _selectedType.value!!,
                phoneNumber = _phoneNumber.value,
                denominationId = _selectedDenominationId.value,
                amount = _amount.value,
                paymentMethod = _paymentMethod.value,
                isDemo = demoMode,
                note = ""
            )

            _isProcessing.value = false
            _result.value = result.fold(
                onSuccess = { SaleResult.Success(it) },
                onFailure = { SaleResult.Error(it.message ?: "خطأ غير معروف") }
            )
        }
    }

    private val _ussdResponse = MutableStateFlow<String?>(null)
    val ussdResponse: Flow<String?> = _ussdResponse.asStateFlow()

    fun executeUssd(transactionId: Long) {
        viewModelScope.launch {
            val result = transactionRepository.executeUssd(transactionId)
            _ussdResponse.value = result.fold(onSuccess = { it }, onFailure = { it.message ?: "فشل تنفيذ الكود" })
        }
    }

    fun updateTransactionStatus(transactionId: Long, status: com.maktab.alkhatt.model.TransactionStatus, response: String) {
        viewModelScope.launch {
            transactionRepository.updateTransactionStatus(transactionId, status, response)
        }
    }

    fun reset() {
        _selectedCompany.value = null
        _selectedType.value = null
        _phoneNumber.value = ""
        _amount.value = 0L
        _selectedDenominationId.value = 0L
        _selectedAccountId.value = 0L
        _paymentMethod.value = PaymentMethod.CASH
        _validationError.value = null
        _result.value = null
    }

    data class ConfirmationData(
        val phoneNumber: String,
        val company: Company,
        val type: OperationType,
        val amount: Long,
        val commissionRate: Double,
        val commissionAmount: Long,
        val customerName: String,
        val paymentMethod: PaymentMethod,
        val isDemo: Boolean
    )

    sealed class SaleResult {
        data class Success(val transaction: Transaction) : SaleResult()
        data class Error(val message: String) : SaleResult()
    }
}