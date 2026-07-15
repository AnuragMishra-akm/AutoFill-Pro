package com.example.formfiller.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Profile(
    val id: String = UUID.randomUUID().toString(),
    val profileName: String = "My Profile",
    
    // Personal Info
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val dob: String = "",
    val gender: String = "",
    
    // Address (Indian Context)
    val houseNo: String = "",
    val street: String = "",
    val city: String = "Lucknow",
    val pincode: String = "",
    val state: String = "Uttar Pradesh",
    val country: String = "India",
    
    // Education
    val degree: String = "",
    val institution: String = "",
    val graduationYear: String = "",
    
    // Job History
    val job1: String = "",
    val job2: String = "",
    
    // Sensitive (Encrypted in DB)
    val aadhaar: String = "",
    val pan: String = "",
    val bankAccount: String = "",
    val ifsc: String = "",
    
    // Custom Fields
    val customFields: List<CustomField> = emptyList()
)

@Serializable
data class CustomField(
    val label: String,
    val value: String
)
