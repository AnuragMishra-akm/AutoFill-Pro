package com.example.formfiller.util

import android.view.View
import android.view.autofill.AutofillId
import android.view.autofill.AutofillValue
import android.view.contentcapture.ContentCaptureSession
import android.view.contentcapture.DataRemovalRequest
import android.view.contentcapture.DataShareRequest
import android.view.translation.ViewTranslationRequest
import android.view.translation.ViewTranslationResponse
import androidx.annotation.RequiresApi

object AutofillUtils {
    // Standard hints
    const val HINT_NAME = View.AUTOFILL_HINT_NAME
    const val HINT_EMAIL = View.AUTOFILL_HINT_EMAIL_ADDRESS
    const val HINT_PHONE = View.AUTOFILL_HINT_PHONE
    const val HINT_POSTAL_ADDRESS = View.AUTOFILL_HINT_POSTAL_ADDRESS
    const val HINT_POSTAL_CODE = View.AUTOFILL_HINT_POSTAL_CODE
    const val HINT_BIRTH_DATE = "birthDate"
}
