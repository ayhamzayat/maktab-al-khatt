package com.maktab.alkhatt.utils

import com.maktab.alkhatt.model.Company

object PhoneValidator {

    private val SYRIATEL_PREFIXES = setOf("093", "094", "095", "096", "098", "099")
    private val MTN_PREFIXES = setOf("091", "092", "097")

    fun isValidSyrianMobile(phone: String): Boolean {
        return phone.length == 10 && phone.startsWith("09") && phone.all { it.isDigit() }
    }

    fun identifyCompany(phone: String): Company? {
        if (!isValidSyrianMobile(phone)) return null
        val prefix = phone.substring(0, 3)
        return when {
            prefix in SYRIATEL_PREFIXES -> Company.SYRIATEL
            prefix in MTN_PREFIXES -> Company.MTN
            else -> null
        }
    }

    fun formatPhone(phone: String): String {
        if (phone.length == 10) {
            return "+963 ${phone.substring(1, 3)} ${phone.substring(3, 6)} ${phone.substring(6)}"
        }
        return phone
    }

    fun getCompanyName(phone: String): String {
        return identifyCompany(phone)?.name ?: "غير معروف"
    }
}