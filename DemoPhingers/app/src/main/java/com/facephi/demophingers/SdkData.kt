package com.facephi.demophingers


import com.facephi.core.data.SdkApplication
import com.facephi.phingers_tf_component.data.configuration.CaptureOrientation
import com.facephi.phingers_tf_component.data.configuration.FingerFilter
import com.facephi.phingers_tf_component.data.configuration.PhingersConfigurationData
import com.facephi.phingers_tf_component.data.configuration.ReticleOrientation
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

    fun getConfiguration(
        showPreviousTip: Boolean,
        showDiagnostic: Boolean,
        liveness: Boolean,
        captureOrientation: ReticleOrientation,
        fingerFilter: FingerFilter,
        showPreviousFingerSelector: Boolean
    ) = PhingersConfigurationData(
        showPreviousTip = showPreviousTip,
        showPreviousFingerSelector = showPreviousFingerSelector,
        useLiveness = liveness,
        showDiagnostic = showDiagnostic,
        reticleOrientation = captureOrientation,
        fingerFilter = fingerFilter
    )

}