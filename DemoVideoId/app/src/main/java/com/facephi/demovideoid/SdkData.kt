package com.facephi.demovideoid

import com.facephi.core.data.SdkApplication
import com.facephi.sdk.data.EnvironmentLicensingData
import com.facephi.sdk.data.LicensingOffline
import com.facephi.sdk.data.LicensingOnline
import com.facephi.sdk.data.SdkConfigurationData
import com.facephi.video_id_component.data.configuration.VideoIdConfigurationData
import com.facephi.video_id_component.data.configuration.VideoIdMode

object SdkData {

    // ************** LICENSE **************

    const val LICENSE_ONLINE = true

    val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
        apiKey = "..."
    )

    const val LICENSE = "..."

    // ************** DATA **************

    const val CUSTOMER_ID = "demo_videoid@email.com"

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

    fun getVideoIdConfiguration(autoFace: Boolean) = VideoIdConfigurationData(
        sectionTimeout = 20000,
        autoFaceDetection = autoFace,
        mode = VideoIdMode.FACE_DOCUMENT_FRONT_BACK,
        customerId = CUSTOMER_ID,
    )
}