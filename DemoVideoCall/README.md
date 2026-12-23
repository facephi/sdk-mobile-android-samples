# DemoVideoCall · Video call with an agent

[Versión en español](README_es.md) · [All demos](../README.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Start a video call with an agent, with optional screen sharing.

```mermaid
flowchart LR
    A["Open the app<br/>initSdk"] --> B["Create<br/>newOperation"] --> C["Launch video call"] --> D["Result and logs<br/>on screen"]
```

## Run it

|  | File | What to set |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` and `artifactory.token`, provided by Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: the one your license was issued for |
| 3 | `SdkData.kt` | Online license: `apiKey`. Offline license: `LICENSE` and `LICENSE_ONLINE = false` |
| 4 | `SdkData.kt` | Set your user in `CUSTOMER_ID` |

Then run the `app` configuration on a device. Tap **Create** to start the operation and then launch the component.

**License v4 with:** `com.facephi.videocall_component`, plus the [common components](../README.md#license).

> [!IMPORTANT]
> - The video component needs the JitPack repository. It is already in `settings.gradle.kts`: copy it to your project too.
> - **Stop** ends the screen sharing, not the call.

## Use it in your app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:videocall_component:4.0.0")
```

**VideoCall**

```kotlin
val result = SDKController.launch(
    VideoCallController(
        VideoCallConfigurationData(customerId = customerId, email = email)
    )
)

when (result) {
    is SdkResult.Success -> result.data.sharingScreen
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

**Stop screen sharing**

```kotlin
val controller = StopVideoCallController()
controller.setOutput { state -> Log.d("APP", state.name) }
SDKController.launch(controller)
```

Initialization and operation: [how the SDK works](../README.md#how-the-sdk-works).

## What you get

| Field | Content |
| --- | --- |
| `sharingScreen` | The user is sharing the screen |
| `sessionInBackground` | The call is still active in the background |

## Where to look

| File | Content |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/demovideocall/SdkData.kt) | License and operation data |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/demovideocall/MainViewModel.kt) | Calls to the SDK and results |

Something fails? Check [troubleshooting](../README.md#troubleshooting). Full reference: [SDK documentation](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
