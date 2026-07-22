package com.example.formfiller.util

import android.view.accessibility.AccessibilityNodeInfo
import com.example.formfiller.domain.model.Profile

object FieldMatcher {

    enum class FieldType {
        NAME, FIRST_NAME, LAST_NAME, EMAIL, PHONE, ADDRESS, PINCODE, CITY, STATE, COUNTRY, UNKNOWN
    }

    fun match(node: AccessibilityNodeInfo): FieldType {
        val viewId = node.viewIdResourceName?.lowercase() ?: ""
        
        // Critical: Never match browser URL bars or search bars
        if (viewId.contains("url") || viewId.contains("location") || viewId.contains("address_bar") || viewId.contains("search_src_text")) {
            return FieldType.UNKNOWN
        }

        val hint = node.hintText?.toString()?.lowercase() ?: ""
        val contentDesc = node.contentDescription?.toString()?.lowercase() ?: ""
        val text = node.text?.toString()?.lowercase() ?: ""
        
        val identifier = "$hint | $contentDesc | $viewId | $text".lowercase()
        
        return when {
            // Priority 1: Email
            identifier.contains("email") || identifier.contains("e-mail") || identifier.contains("mail") -> FieldType.EMAIL
            
            // Priority 2: First/Last Name
            identifier.contains("first name") || identifier.contains("firstname") || identifier.contains("fname") || identifier.contains("given name") -> FieldType.FIRST_NAME
            identifier.contains("last name") || identifier.contains("lastname") || identifier.contains("lname") || identifier.contains("surname") || identifier.contains("family name") -> FieldType.LAST_NAME
            
            // Priority 3: Phone
            identifier.contains("phone") || identifier.contains("mobile") || identifier.contains("contact") || identifier.contains("tel") || identifier.contains("cell") -> FieldType.PHONE
            
            // Priority 4: Pincode
            identifier.contains("pincode") || identifier.contains("zip") || identifier.contains("postal") -> FieldType.PINCODE
            
            // Priority 5: City/State/Country
            identifier.contains("city") || identifier.contains("town") || identifier.contains("locality") -> FieldType.CITY
            identifier.contains("state") || identifier.contains("province") || identifier.contains("region") -> FieldType.STATE
            identifier.contains("country") -> FieldType.COUNTRY
            
            // Priority 6: Address
            identifier.contains("address") || identifier.contains("street") || identifier.contains("house") || identifier.contains("flat") || identifier.contains("landmark") -> FieldType.ADDRESS

            // Priority 7: Full Name (Fallback)
            (identifier.contains("name") || identifier.contains("fullname")) && 
                !identifier.contains("user") && !identifier.contains("login") && 
                !identifier.contains("password") && !identifier.contains("search") &&
                !identifier.contains("city") && !identifier.contains("state") -> FieldType.NAME
            
            else -> FieldType.UNKNOWN
        }
    }

    fun getValueForType(profile: Profile, type: FieldType): String? {
        val fullNameParts = profile.fullName.trim().split("\\s+".toRegex())
        
        val value = when (type) {
            FieldType.NAME -> profile.fullName
            FieldType.FIRST_NAME -> fullNameParts.firstOrNull() ?: profile.fullName
            FieldType.LAST_NAME -> if (fullNameParts.size > 1) fullNameParts.last() else ""
            FieldType.EMAIL -> profile.email
            FieldType.PHONE -> profile.phone
            FieldType.ADDRESS -> listOfNotNull(profile.houseNo, profile.street).joinToString(", ").takeIf { it.isNotBlank() } ?: ""
            FieldType.PINCODE -> profile.pincode
            FieldType.CITY -> profile.city
            FieldType.STATE -> profile.state
            FieldType.COUNTRY -> profile.country
            FieldType.UNKNOWN -> null
        }
        return value?.takeIf { it.isNotBlank() }
    }
}
