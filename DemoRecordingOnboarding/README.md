# DemoRecordingOnboarding · Onboarding + screen recording

[Versión en español](README_es.md) · [All demos](../README.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Record the screen while the user captures the face and the document.

```mermaid
flowchart LR
    A["Open the app<br/>initSdk"] --> B["Create<br/>newOperation"] --> C["Start recording"] --> D["Selphi"] --> E["SelphID"] --> F["Stop recording"] --> G["Result and logs<br/>on screen"]
```

## Run it

|  | File | What to set |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` and `artifactory.token`, provided by Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: the one your license was issued for |
| 3 | `SdkData.kt` | Online license: `apiKey`. Offline license: `LICENSE` and `LICENSE_ONLINE = false` |

Then run the `app` configuration on a device. Tap **Create** to start the operation. Start the recording, launch the other components and stop the recording at the end.

**License v4 with:** `com.facephi.selphi_component`, `com.facephi.selphid_component`, `com.facephi.video_recording_component`, plus the [common components](../README.md#license).

> [!IMPORTANT]
> - The video component needs the JitPack repository. It is already in `settings.gradle.kts`: copy it to your project too.
> - SelphID also needs `consumedBySDK = true` in the license. Without it, it returns `SPD_302`.

## Use it in your app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:selphi_component:4.0.0")
implementation("com.facephi.androidsdk:selphid_component:4.0.0")
implementation("com.facephi.selphid.extractorv3:extractorv3:1.6.5")
implementation("com.facephi.selphid.extractorv1:extractorv1:1.6.1")
implementation("com.facephi.androidsdk:video_recording_component:4.0.0")
```

Selphi and SelphID are launched as in [DemoOnboarding](../DemoOnboarding/README.md).

```kotlin
// Start
SDKController.launch(VideoRecordingController(VideoRecordingConfigurationData()))

// Stop
SDKController.launch(StopVideoRecordingController())
```

Initialization and operation: [how the SDK works](../README.md#how-the-sdk-works).

## What you get

| Field | Content |
| --- | --- |
| `state` | `SHARING` or `FINISH` |

## Where to look

| File | Content |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/onboarding/SdkData.kt) | License and operation data |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/onboarding/MainViewModel.kt) | Calls to the SDK and results |

Something fails? Check [troubleshooting](../README.md#troubleshooting). Full reference: [SDK documentation](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
