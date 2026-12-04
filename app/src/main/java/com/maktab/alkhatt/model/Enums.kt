package com.maktab.alkhatt.model

enum class Company(val name: String, val color: Int, val ussdPrefix: String) {
    SYRIATEL("سيرياتيل", 0xFF00A651, "*111*"),
    MTN("MTN", 0xFFFFC107, "*123*")
}

enum class OperationType(val name: String, val requiresAmount: Boolean, val requiresDenomination: Boolean) {
    UNITS("وحدات", false, true),
    CASH("كاش", true, false),
    BILL("فاتورة", true, false)
}

enum class PaymentMethod(val name: String) {
    CASH("نقدي"),
    DEBT("دين")
}

enum class TransactionStatus(val name: String) {
    SUCCESS("ناجحة"),
    FAILED("فاشلة"),
    UNKNOWN("غير معروفة"),
    DEMO("تجريبية")
}

enum class MovementType(val name: String) {
    PURCHASE_CREDIT("شراء آجل"),
    SALE_CREDIT("مبيع آجل"),
    PURCHASE_CASH("شراء نقدي"),
    SALE_CASH("مبيع نقدي"),
    PAYMENT("دفع"),
    RECEIPT("قبض")
}

enum class AccountType(val name: String) {
    MAIN("رئيسي"),
    SUB("فرعي")
}

enum class PartyRole(val name: String) {
    SUPPLIER("المورد"),
    CUSTOMER("زبون"),
    CASHBOX("الصندوق"),
    GENERAL_CUSTOMER("زبون عام")
}