package com.facephi.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facephi.capture_component.FileUploaderController
import com.facephi.core.data.SdkApplication
import com.facephi.core.data.SdkResult
import com.facephi.onboarding.ui.composables.CaptureModeOption
import com.facephi.onboarding.ui.composables.LivenessModeOption
import com.facephi.onboarding.ui.composables.toSdkValue
import com.facephi.onboarding.ui.data.UIComponentResult
import com.facephi.onboarding.utils.describe
import com.facephi.sdk.SDKController
import com.facephi.selphi_component.SelphiController
import com.facephi.selphi_component.data.configuration.SelphiCamera
import com.facephi.selphid_component.SelphIDController
import com.facephi.selphid_component.data.configuration.SelphIDDocumentType
import com.facephi.video_recording_component.StopVideoRecordingController
import com.facephi.video_recording_component.VideoRecordingController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class MainViewModel : ViewModel() {
    private val _logs = MutableStateFlow("")
    val logs = _logs.asStateFlow()

    fun initSdk(sdkApplication: SdkApplication) {
        viewModelScope.launch {
            SDKController.getAnalyticsEvents { time, componentName, eventType, info ->
                Log.i ("APP",  "*** ${formatEpochMillis(time)} - ${componentName.name} -" +
                        " ${eventType.name} -  ${info ?: ""} " )
            }

            if (BuildConfig.DEBUG) {
                SDKController.enableDebugMode()
            }

            val sdkConfig = SdkData.getInitConfiguration(sdkApplication)
            when (val result = SDKController.initSdk(sdkConfig)) {
                is SdkResult.Success -> log("INIT SDK OK")
                is SdkResult.Error -> log("INIT SDK ERROR: ${result.error}")
            }
        }
    }

    fun newOperation(onOperationStarted: () -> Unit) {
        viewModelScope.launch {
            val result = SDKController.newOperation(
                encryptionKey = SdkData.ENCRYPTION_KEY,
                operationId = SdkData.OPERATION_ID,
                merchantReference = SdkData.MERCHANT_REFERENCE,
            )
            when (result) {
                is SdkResult.Success -> {
                    log("NEW OPERATION: OK")
                    onOperationStarted.invoke()
                }
                is SdkResult.Error -> log("NEW OPERATION: Error - ${result.error.name}")
            }
        }
    }

    fun launchVideoRecording(onResult: (UIComponentResult) -> Unit) {
        viewModelScope.launch {
            when (val result = SDKController.launch(VideoRecordingController(SdkData.getVideoRecording()))) {
                is SdkResult.Success -> {
                    log("VideoRecording: OK")
                    onResult.invoke(UIComponentResult.OK)
                }
                is SdkResult.Error -> {
                    log("VideoRecording: Error - ${result.error.name}")
                    onResult.invoke(UIComponentResult.ERROR)
                }
            }
        }
    }

    fun launchStopVideoRecording() {
        viewModelScope.launch {
            when (val result = SDKController.launch(StopVideoRecordingController())) {
                is SdkResult.Success -> {
                    log("VideoRecording Stop: OK")
                }
                is SdkResult.Error -> {
                    log("VideoRecording Stop: Error - ${result.error.name}")
                }
            }
        }
    }

    fun launchSelphi(
        showTutorial: Boolean,
        showPreviousTip: Boolean,
        showDiagnostic: Boolean,
        cameraPreferred: SelphiCamera,
        livenessMode: LivenessModeOption,
        moveSuccessfulAttempts: Int,
        moveFailedAttempts: Int,
        maxAttempts: Int,
        iadEnabled: Boolean,
        onResult: (UIComponentResult) -> Unit
    ) {
        viewModelScope.launch {
            when (val result =
                SDKController.launch(
                    SelphiController(
                        SdkData.getSelphiConfiguration(
                            showTutorial = showTutorial,
                            showPreviousTip = showPreviousTip,
                            showDiagnostic = showDiagnostic,
                            cameraPreferred = cameraPreferred,
                            livenessMode = livenessMode.toSdkValue(moveSuccessfulAttempts, moveFailedAttempts),
                            maxAttempts = maxAttempts,
                            iadEnabled = iadEnabled,
                        )
                    )
                )) {
                is SdkResult.Success -> {
                    log("Selphi: OK")
                    log("Selphi tokenBestImage: ${result.data.tokenBestImage.describe()}")
                    log("Selphi tokenTemplateRaw: ${result.data.tokenTemplateRaw.describe()}")
                    log("Selphi tokenIad: ${result.data.tokenIad.describe()}")
                    onResult.invoke(UIComponentResult.OK)

                }

                is SdkResult.Error -> {
                    log("Selphi: Error - ${result.error.name}")
                    onResult.invoke(UIComponentResult.ERROR)
                }
            }
        }
    }

    fun launchSelphId(
        showPreviousTip: Boolean,
        showTutorial: Boolean,
        showDiagnostic: Boolean,
        showDocumentSelector: Boolean,
        showResultAfterCapture: Boolean,
        documentType: SelphIDDocumentType,
        captureMode: CaptureModeOption,
        maxAttempts: Int,
        onResult: (UIComponentResult) -> Unit
    ) {
        viewModelScope.launch {
            when (val result =
                SDKController.launch(
                    SelphIDController(
                        componentData = SdkData.getSelphIDConfiguration(
                            showTutorial = showTutorial,
                            showPreviousTip = showPreviousTip,
                            showDiagnostic = showDiagnostic,
                            showDocumentSelector = showDocumentSelector,
                            showResultAfterCapture = showResultAfterCapture,
                            documentType = documentType,
                            captureMode = captureMode.toSdkValue(),
                            maxAttempts = maxAttempts,
                        ),
                        extractors = SdkData.selphIdExtractors,
                    )
                )) {
                is SdkResult.Success -> {
                    log("SelphID: OK")
                    val images = result.data.tokenImages
                    log("SelphID tokenImages.frontDocument: ${images.frontDocument.describe()}")
                    log("SelphID tokenImages.backDocument: ${images.backDocument.describe()}")
                    log("SelphID tokenImages.face: ${images.face.describe()}")
                    log("SelphID tokenOcr: ${result.data.tokenOcr.describe()}")
                    onResult.invoke(UIComponentResult.OK)
                }

                is SdkResult.Error -> {
                    log("SelphID: Error - ${result.error.name}")
                    onResult.invoke(UIComponentResult.ERROR)
                }
            }
        }
    }

    fun launchFileUploader(
        allowGallery: Boolean,
        showPreviousTip: Boolean,
        showDiagnostic: Boolean,
        maxScannedDocs: Int,
        onResult: (UIComponentResult) -> Unit
    ) {
        viewModelScope.launch {
            when (val result =
                SDKController.launch(
                    FileUploaderController(
                        SdkData.getFileUploaderDConfiguration(
                            allowGallery = allowGallery,
                            showPreviousTip = showPreviousTip,
                            showDiagnostic = showDiagnostic,
                            maxScannedDocs = maxScannedDocs
                        )
                    )
                )) {
                is SdkResult.Success -> {
                    val files = result.data.capturedDocumentList
                    val imageCount = files.count { it.mimeType.startsWith("image/") }
                    log("FileUploader: OK - Total files: ${files.size} - Images: $imageCount - Documents: ${files.size - imageCount}")
                    files.forEach {
                        log("FileUploader tokenFile (${it.mimeType}): ${it.tokenFile.describe()}")
                    }
                    onResult.invoke(UIComponentResult.OK)
                }

                is SdkResult.Error -> {
                    log("FileUploader: Error - ${result.error.name}")
                    onResult.invoke(UIComponentResult.ERROR)
                }
            }
        }
    }

    private fun log(message: String) {
        Log.d("APP", message)
        viewModelScope.launch {
            val data = _logs.value + "\n" + message
            _logs.emit(data)
        }

    }

    fun clearLogs() {
        viewModelScope.launch {
            _logs.emit("")
        }

    }

    @OptIn(ExperimentalTime::class)
    private fun formatEpochMillis(epochMillis: Long): String {
        val instant = Instant.fromEpochMilliseconds(epochMillis)
        val localDateTime =
            instant.toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.date} ${localDateTime.time}"
    }

}