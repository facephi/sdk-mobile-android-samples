package com.facephi.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.facephi.core.data.SdkApplication
import com.facephi.core.data.SdkResult
import com.facephi.onboarding.ui.composables.LivenessModeOption
import com.facephi.onboarding.ui.composables.toSdkValue
import com.facephi.onboarding.ui.data.UIComponentResult
import com.facephi.onboarding.utils.describe
import com.facephi.sdk.SDKController
import com.facephi.selphi_component.SelphiController
import com.facephi.selphi_component.data.configuration.SelphiCamera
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
                Log.i ( "APP","*** ${formatEpochMillis(time)} - ${componentName.name} -" +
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
                            showPreviousTip = showPreviousTip,
                            showTutorial = showTutorial,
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