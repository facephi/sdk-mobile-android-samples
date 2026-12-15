package com.facephi.onboarding

import com.facephi.capture_component.data.configuration.FileUploaderConfigurationData
import com.facephi.core.data.SdkApplication
import com.facephi.sdk.data.EnvironmentLicensingData
import com.facephi.sdk.data.LicensingOffline
import com.facephi.sdk.data.LicensingOnline
import com.facephi.sdk.data.SdkConfigurationData
import com.facephi.selphi_component.data.configuration.SelphiCamera
import com.facephi.selphi_component.data.configuration.SelphiCameraConfiguration
import com.facephi.selphi_component.data.configuration.SelphiConfigurationData
import com.facephi.selphi_component.data.configuration.SelphiFacialConfiguration
import com.facephi.selphi_component.data.configuration.SelphiFaceLivenessMode
import com.facephi.selphi_component.data.configuration.SelphiIadConfigurationData
import com.facephi.selphid.extractorcore.DocumentExtractor
import com.facephi.selphid.extractorv1.DocumentExtractorV1
import com.facephi.selphid.extractorv3.DocumentExtractorV3
import com.facephi.selphid_component.data.configuration.SelphIDCaptureMode
import com.facephi.selphid_component.data.configuration.SelphIDConfigurationData
import com.facephi.selphid_component.data.configuration.SelphIDDocumentType
import com.facephi.selphid_component.data.configuration.SelphIDExtractionConfiguration
import com.facephi.selphid_component.data.configuration.SelphIDTimeout
import com.facephi.selphid_component.data.configuration.SelphIDUIConfiguration
import com.facephi.video_recording_component.data.configuration.VideoRecordingConfigurationData

object SdkData {

    // ************** LICENSE **************

    const val LICENSE_ONLINE = true

    val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
        apiKey = "..."
    )

    const val LICENSE = "..."

    // ************** DATA **************

    // Only needed when the MIDAPI license is in integrator mode (both are required).
    // In synchronous mode leave them as null: MIDAPI generates them.
    val OPERATION_ID: String? = null
    val ENCRYPTION_KEY: String? = null

    // Optional: your own reference for the operation
    val MERCHANT_REFERENCE: String? = null

    // SelphID extractors: defaults match SelphIDExtractorSelectionConfiguration's preferredVendors (V3, V1)
    val selphIdExtractors: List<DocumentExtractor> = listOf(DocumentExtractorV3(), DocumentExtractorV1())

    fun getInitConfiguration(sdkApplication: SdkApplication) = SdkConfigurationData(
        sdkApplication = sdkApplication,
        licensing = if (LICENSE_ONLINE) {
            LicensingOnline(environmentLicensingData)
        } else {
            LicensingOffline(LICENSE)
        },
    )

    // VideoRecording DATA
    fun getVideoRecording() = VideoRecordingConfigurationData()

    // SELPHI DATA
    fun getSelphiConfiguration(
        showTutorial: Boolean,
        showPreviousTip: Boolean,
        showDiagnostic: Boolean,
        cameraPreferred: SelphiCamera,
        livenessMode: SelphiFaceLivenessMode,
        maxAttempts: Int,
        iadEnabled: Boolean,
    ) = SelphiConfigurationData(
        livenessMode = livenessMode,
        maxAttempts = maxAttempts,
        facialConfiguration = SelphiFacialConfiguration(
            selphiCameraConfiguration = SelphiCameraConfiguration(
                cameraPreferred = cameraPreferred,
                showTutorial = showTutorial,
                showPreviousTip = showPreviousTip,
                showDiagnostic = showDiagnostic,
            )
        ),
        iadConfiguration = SelphiIadConfigurationData(enabled = iadEnabled)
    )

    // SELPHID DATA
    fun getSelphIDConfiguration(
        showTutorial: Boolean,
        showPreviousTip: Boolean,
        showDiagnostic: Boolean,
        showDocumentSelector: Boolean,
        showResultAfterCapture: Boolean,
        documentType: SelphIDDocumentType,
        captureMode: SelphIDCaptureMode,
        generateRawImages: Boolean,
        maxAttempts: Int,
    ) = SelphIDConfigurationData(
        timeout = SelphIDTimeout.LONG.milliseconds,
        maxAttempts = maxAttempts,
        uiConfiguration = SelphIDUIConfiguration(
            showTutorial = showTutorial,
            showPreviousTip = showPreviousTip,
            showDiagnostic = showDiagnostic,
            showAfterCapture = showResultAfterCapture,
            showDocumentSelector = showDocumentSelector,
            // required so the selector's continue button isn't stuck disabled, see migration-selphid.md 2.4
            defaultCountry = "ES",
            defaultDocumentType = documentType,
        ),
        extractionConfiguration = SelphIDExtractionConfiguration(
            captureMode = captureMode,
            documentTypes = listOf(documentType),
            generateRawImages = generateRawImages,
        ),
    )

    // FILE UPLOADER DATA
    fun getFileUploaderDConfiguration(
        allowGallery: Boolean,
        showPreviousTip: Boolean,
        showDiagnostic: Boolean,
        maxScannedDocs: Int,
    ) = FileUploaderConfigurationData(
        allowGallery = allowGallery,
        showPreviousTip = showPreviousTip,
        showDiagnostic = showDiagnostic,
        maxScannedDocs = maxScannedDocs
    )
}