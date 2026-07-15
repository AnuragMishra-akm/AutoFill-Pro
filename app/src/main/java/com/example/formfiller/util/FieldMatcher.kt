package com.example.formfiller.util

import android.view.accessibility.AccessibilityNodeInfo
import com.example.formfiller.domain.model.Profile

object FieldMatcher {

    enum class FieldType {
        NAME, EMAIL, PHONE, ADDRESS, PINCODE, CITY, STATE, COUNTRY, UNKNOWN
    }

    fun match(node: AccessibilityNodeInfo): FieldType {
        val identifier = (node.hintText?.toString() ?: "") + 
                         (node.contentDescription?.toString() ?: "") + 
                         (node.viewIdResourceName ?: "")
        
        val idLower = identifier.lowercase()
        
        return when {
            idLower.contains("email") || idLower.contains("e-mail") -> FieldType.EMAIL
            idLower.contains("full name") || idLower.contains("fullname") || (idLower.contains("name") && !idLower.contains("user")) -> FieldType.NAME
            idLower.contains("phone") || idLower.contains("mobile") || idLower.contains("contact") -> FieldType.PHONE
            idLower.contains("address") || idLower.contains("street") || idLower.contains("house") -> FieldType.ADDRESS
            idLower.contains("pincode") || idLower.contains("zip") || idLower.contains("postal") -> FieldType.PINCODE
            idLower.contains("city") -> FieldType.CITY
            idLower.contains("state") -> FieldType.STATE
            idLower.contains("country") -> FieldType.COUNTRY
            else -> FieldType.UNKNOWN
        }
    }

    fun getValueForType(profile: Profile, type: FieldType): String? {
        return when (type) {
            FieldType.NAME -> profile.fullName
            FieldType.EMAIL -> profile.email
            FieldType.PHONE -> profile.phone
            FieldType.ADDRESS -> "${profile.houseNo}, ${profile.street}"
            FieldType.PINCODE -> profile.pincode
            FieldType.CITY -> profile.city
            FieldType.STATE -> profile.state
            FieldType.COUNTRY -> profile.country
            FieldType.UNKNOWN -> null
        }
    }
}
