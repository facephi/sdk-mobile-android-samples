package com.facephi.demonfc

import com.facephi.core.data.SdkApplication
import com.facephi.demonfc.model.DocumentType
import com.facephi.nfc_component.data.configuration.NfcConfigurationData
import com.facephi.nfc_component.data.configuration.NfcDocumentType
import com.facephi.nfc_component.data.configuration.ReadingProgressStyle
import com.facephi.sdk.data.EnvironmentLicensingData
import com.facephi.sdk.data.LicensingOffline
import com.facephi.sdk.data.LicensingOnline
import com.facephi.sdk.data.SdkConfigurationData


object SdkData {

    // ************** LICENSE **************
    const val LICENSE_ONLINE = true

    val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
        apiKey = "..."
    )

    const val LICENSE = ""

    // ************** DATA **************

    // Only needed when the MIDAPI license is in integrator mode (both are required).
    // In synchronous mode leave them as null: MIDAPI generates them.
    val OPERATION_ID: String? = null
    val ENCRYPTION_KEY: String? = null

    // Optional: your own reference for the operation
    val MERCHANT_REFERENCE: String? = null

    fun getInitConfiguration(sdkApplication: SdkApplication) = SdkConfigurationData(
        sdkApplication = sdkApplication,
        licensing = if (LICENSE_ONLINE) {
            LicensingOnline(environmentLicensingData)
        } else {
            LicensingOffline(LICENSE)
        },
    )

    fun getNfcDocType(docType: DocumentType): NfcDocumentType {
        return when (docType) {
            DocumentType.ID_CARD -> NfcDocumentType.ID_CARD
            DocumentType.PASSPORT -> NfcDocumentType.PASSPORT
            DocumentType.FOREIGN_CARD -> NfcDocumentType.FOREIGN_CARD
        }
    }

    fun getNfcConfig(support: String,
                     birthDate: String,
                     expirationDate: String,
                     showPreviousTip: Boolean,
                     showTutorial: Boolean,
                     showDiagnostic: Boolean,
                     skipPACE: Boolean,
                     extractFace: Boolean,
                     extractSignature: Boolean,
                     docType: DocumentType,
                     readingProgressStyle: ReadingProgressStyle,
                     maxAttempts: Int = 3,
    ): NfcConfigurationData {
        return NfcConfigurationData(
            documentNumber = support, // Num soport.
            birthDate = birthDate, // "dd/MM/yyyy"
            expirationDate = expirationDate, // "dd/MM/yyyy",
            skipPACE = skipPACE,
            showTutorial = showTutorial,
            showDiagnostic = showDiagnostic,
            showPreviousTip = showPreviousTip,
            extractSignatureImage = extractSignature,
            extractFacialImage = extractFace,
            documentType = getNfcDocType(docType),
            readingProgressStyle = readingProgressStyle,
            maxAttempts = maxAttempts,
        )
    }

}