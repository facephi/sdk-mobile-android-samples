# DemoOnboarding · Onboarding: face + document

[Versión en español](README_es.md) · [All demos](../README.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Capture the face and the ID document in the same operation.

```mermaid
flowchart LR
    A["Open the app<br/>initSdk"] --> B["Create<br/>newOperation"] --> C["Selphi"] --> D["SelphID"] --> E["Result and logs<br/>on screen"]
```

## Run it

|  | File | What to set |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` and `artifactory.token`, provided by Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: the one your license was issued for |
| 3 | `SdkData.kt` | Online license: `apiKey`. Offline license: `LICENSE` and `LICENSE_ONLINE = false` |

Then run the `app` configuration on a device. Tap **Create** to start the operation. Launch the components in any order, with the same operation.

**License v4 with:** `com.facephi.selphi_component`, `com.facephi.selphid_component`, plus the [common components](../README.md#license).

> [!IMPORTANT]
> SelphID also needs `consumedBySDK = true` in the license. Without it, it returns `SPD_302`.

## Use it in your app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:selphi_component:4.0.0")
implementation("com.facephi.androidsdk:selphid_component:4.0.0")
implementation("com.facephi.selphid.extractorv3:extractorv3:1.6.5")
implementation("com.facephi.selphid.extractorv1:extractorv1:1.6.1")
```

**Selphi**

```kotlin
val result = SDKController.launch(
    SelphiController(
        SelphiConfigurationData(
            livenessMode = SelphiLivenessMode.Passive,
            maxAttempts = 3,
        )
    )
)

when (result) {
    is SdkResult.Success -> result.data.tokenBestImage
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

**SelphID**

```kotlin
val result = SDKController.launch(
    SelphIDController(
        componentData = SelphIDConfigurationData(
            extractionTimeout = SelphIDTimeout.LONG.milliseconds,
            extractionConfiguration = SelphIDExtractionConfiguration(
                captureMode = SelphIDCaptureMode.Standard,
            ),
        ),
        extractors = listOf(DocumentExtractorV3(), DocumentExtractorV1()),
    )
)

when (result) {
    is SdkResult.Success -> result.data.tokenOcr
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Initialization and operation: [how the SDK works](../README.md#how-the-sdk-works).

## What you get

**Selphi**

| Field | Content |
| --- | --- |
| `tokenBestImage` | Best image of the face |
| `tokenTemplateRaw` | Face template |
| `tokenIad` | IAD data. `null` if IAD is off |

**SelphID**

| Field | Content |
| --- | --- |
| `tokenImages` | `frontDocument`, `backDocument`, `face` and `signature` |
| `tokenOcr` | Data read from the document |

Every `token…` field is an `AssetData`: see [encrypted results](../README.md#encrypted-results).

## Options on screen

**Selphi**

| Option | SDK field | In the demo |
| --- | --- | --- |
| Previous tip, tutorial, diagnostic | `showPreviousTip`, `showTutorial`, `showDiagnostic` | On |
| Camera | `cameraPreferred` | `FRONT` |
| Liveness mode | `livenessMode`: `Passive`, `None`, `NoneStabilized`, `Move` | `Passive` |
| Max attempts | `maxAttempts` (`0` = ∞) | `3` |
| Injection attack detection (IAD) | `iadConfiguration` | Off |

**SelphID**

| Option | SDK field | In the demo |
| --- | --- | --- |
| Previous tip, tutorial, diagnostic | `showPreviousTip`, `showTutorial`, `showDiagnostic` | On |
| Document selector | `documentSelector` | On, with `ES` preselected |
| Result after capture | `showResultAfterCapture` | On |
| Document type | `documentTypes` | `ALL` |
| Capture mode | `captureMode`: `Standard`, `Front`, `Mrz`, `StepSide` | `Standard` (both sides) |
| Max attempts | `maxAttempts` (`0` = ∞) | `3` |

## Where to look

| File | Content |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/onboarding/SdkData.kt) | License and operation data |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/onboarding/MainViewModel.kt) | Calls to the SDK and results |

Something fails? Check [troubleshooting](../README.md#troubleshooting). Full reference: [SDK documentation](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
