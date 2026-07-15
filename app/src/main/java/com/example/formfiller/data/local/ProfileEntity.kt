package com.example.formfiller.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.formfiller.domain.model.CustomField
import com.example.formfiller.domain.model.Profile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val profileName: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val dob: String,
    val gender: String,
    val houseNo: String,
    val street: String,
    val city: String,
    val pincode: String,
    val state: String,
    val country: String,
    val degree: String,
    val institution: String,
    val graduationYear: String,
    val job1: String,
    val job2: String,
    val aadhaar: String,
    val pan: String,
    val bankAccount: String,
    val ifsc: String,
    val customFields: List<CustomField>
) {
    fun toDomain() = Profile(
        id = id,
        profileName = profileName,
        fullName = fullName,
        email = email,
        phone = phone,
        dob = dob,
        gender = gender,
        houseNo = houseNo,
        street = street,
        city = city,
        pincode = pincode,
        state = state,
        country = country,
        degree = degree,
        institution = institution,
        graduationYear = graduationYear,
        job1 = job1,
        job2 = job2,
        aadhaar = aadhaar,
        pan = pan,
        bankAccount = bankAccount,
        ifsc = ifsc,
        customFields = customFields
    )

    companion object {
        fun fromDomain(profile: Profile) = ProfileEntity(
            id = profile.id,
            profileName = profile.profileName,
            fullName = profile.fullName,
            email = profile.email,
            phone = profile.phone,
            dob = profile.dob,
            gender = profile.gender,
            houseNo = profile.houseNo,
            street = profile.street,
            city = profile.city,
            pincode = profile.pincode,
            state = profile.state,
            country = profile.country,
            degree = profile.degree,
            institution = profile.institution,
            graduationYear = profile.graduationYear,
            job1 = profile.job1,
            job2 = profile.job2,
            aadhaar = profile.aadhaar,
            pan = profile.pan,
            bankAccount = profile.bankAccount,
            ifsc = profile.ifsc,
            customFields = profile.customFields
        )
    }
}

class Converters {
    @TypeConverter
    fun fromCustomFieldList(value: List<CustomField>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toCustomFieldList(value: String): List<CustomField> {
        return Json.decodeFromString(value)
    }
}
