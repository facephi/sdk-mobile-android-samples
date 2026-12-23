# DemoSelphi · Face capture

[Versión en español](README_es.md) · [All demos](../README.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Take a selfie with liveness detection and get the encrypted image and face template.

```mermaid
flowchart LR
    A["Open the app<br/>initSdk"] --> B["Create<br/>newOperation"] --> C["Selphi"] --> D["Result and logs<br/>on screen"]
```

## Run it

|  | File | What to set |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` and `artifactory.token`, provided by Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: the one your license was issued for |
| 3 | `SdkData.kt` | Online license: `apiKey`. Offline license: `LICENSE` and `LICENSE_ONLINE = false` |

Then run the `app` configuration on a device. Tap **Create** to start the operation and then launch the component.

**License v4 with:** `com.facephi.selphi_component`, plus the [common components](../README.md#license).

## Use it in your app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:selphi_component:4.0.0")
```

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

Initialization and operation: [how the SDK works](../README.md#how-the-sdk-works).

## What you get

| Field | Content |
| --- | --- |
| `tokenBestImage` | Best image of the face |
| `tokenTemplateRaw` | Face template |
| `tokenIad` | IAD data. `null` if IAD is off |

Every `token…` field is an `AssetData`: see [encrypted results](../README.md#encrypted-results).

## Options on screen

| Option | SDK field | In the demo |
| --- | --- | --- |
| Previous tip, tutorial, diagnostic | `showPreviousTip`, `showTutorial`, `showDiagnostic` | On |
| Camera | `cameraPreferred` | `FRONT` |
| Liveness mode | `livenessMode`: `Passive`, `None`, `NoneStabilized`, `Move` | `Passive` |
| Max attempts | `maxAttempts` (`0` = ∞) | `3` |
| Injection attack detection (IAD) | `iadConfiguration` | Off |

## Where to look

| File | Content |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/onboarding/SdkData.kt) | License and operation data |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/onboarding/MainViewModel.kt) | Calls to the SDK and results |

Something fails? Check [troubleshooting](../README.md#troubleshooting). Full reference: [SDK documentation](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
