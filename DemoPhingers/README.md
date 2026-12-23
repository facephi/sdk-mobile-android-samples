# DemoPhingers · Fingerprint capture

[Versión en español](README_es.md) · [All demos](../README.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Capture fingerprints with the camera, without contact.

```mermaid
flowchart LR
    A["Open the app<br/>initSdk"] --> B["Create<br/>newOperation"] --> C["Phingers"] --> D["Result and logs<br/>on screen"]
```

## Run it

|  | File | What to set |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` and `artifactory.token`, provided by Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: the one your license was issued for |
| 3 | `SdkData.kt` | Online license: `apiKey`. Offline license: `LICENSE` and `LICENSE_ONLINE = false` |

Then run the `app` configuration on a device. Tap **Create** to start the operation and then launch the component.

**License v4 with:** `com.facephi.phingers_component`, plus the [common components](../README.md#license).

> [!IMPORTANT]
> Copy the `pickFirsts` rule for `libc++_shared.so` from `app/build.gradle.kts` to your project.

## Use it in your app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:phingers_tf_component:4.0.0")
```

```kotlin
val result = SDKController.launch(
    PhingersTFController(
        PhingersConfigurationData(
            reticleOrientation = ReticleOrientation.LEFT,
            fingerFilter = FingerFilter.SLAP,
            useLiveness = true,
        )
    )
)

when (result) {
    is SdkResult.Success -> result.data.fingers
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Initialization and operation: [how the SDK works](../README.md#how-the-sdk-works).

## What you get

| Field | Content |
| --- | --- |
| `fingers` | One item per finger, with its image, template and `tokenDisplayImage` (encrypted, `AssetData`) |
| `slapImages` | Images of the full hand |
| `livenessScore` | Liveness score |

## Options on screen

| Option | SDK field | In the demo |
| --- | --- | --- |
| Previous tip, diagnostic | `showPreviousTip`, `showDiagnostic` | On |
| Show selection screen | `showPreviousFingerSelector` | Off |
| Liveness | `useLiveness` | On |
| Choose hand | `reticleOrientation`: `LEFT`, `RIGHT` | `LEFT` |
| Select filter | `fingerFilter`: `SLAP`, one by one or a single finger | `SLAP` |

## Where to look

| File | Content |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/demophingers/SdkData.kt) | License and operation data |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/demophingers/MainViewModel.kt) | Calls to the SDK and results |

Something fails? Check [troubleshooting](../README.md#troubleshooting). Full reference: [SDK documentation](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
