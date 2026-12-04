package com.maktab.alkhatt.model

enum class Company(val displayName: String, val color: Long, val ussdPrefix: String) {
    SYRIATEL("سيرياتيل", 0xFF00A651, "*111*"),
    MTN("MTN", 0xFFFFC107, "*123*")
}

enum class OperationType(val displayName: String, val requiresAmount: Boolean, val requiresDenomination: Boolean) {
    UNITS("وحدات", false, true),
    CASH("كاش", true, false),
    BILL("فاتورة", true, false)
}

enum class PaymentMethod(val displayName: String) {
    CASH("نقدي"),
    DEBT("دين")
}

enum class TransactionStatus(val displayName: String) {
    SUCCESS("ناجحة"),
    FAILED("فاشلة"),
    UNKNOWN("غير معروفة"),
    DEMO("تجريبية")
}

enum class MovementType(val displayName: String) {
    PURCHASE_CREDIT("شراء آجل"),
    SALE_CREDIT("مبيع آجل"),
    PURCHASE_CASH("شراء نقدي"),
    SALE_CASH("مبيع نقدي"),
    PAYMENT("دفع"),
    RECEIPT("قبض")
}

enum class AccountType(val displayName: String) {
    MAIN("رئيسي"),
    SUB("فرعي")
}

enum class PartyRole(val displayName: String) {
    SUPPLIER("المورد"),
    CUSTOMER("زبون"),
    CASHBOX("الصندوق"),
    GENERAL_CUSTOMER("زبون عام")
}