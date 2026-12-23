# Facephi SDK Mobile · Android samples

[Versión en español](README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Sample apps to integrate the Facephi Android SDK. Each folder is an independent project: open it in Android Studio, fill in your data and run it.

## Choose your demo

| I want to… | Demo | Components |
| --- | --- | --- |
| Capture a face with liveness | [DemoSelphi](DemoSelphi/README.md) | Selphi |
| Capture an ID document | [DemoSelphID](DemoSelphID/README.md) | SelphID |
| Do an onboarding: face + document | [DemoOnboarding](DemoOnboarding/README.md) | Selphi, SelphID |
| Record the screen during the onboarding | [DemoRecordingOnboarding](DemoRecordingOnboarding/README.md) | Selphi, SelphID, VideoRecording |
| Add files to the onboarding | [DemoOnboardingFileUploader](DemoOnboardingFileUploader/README.md) | Selphi, SelphID, Capture, VideoRecording |
| Read the NFC chip of a document | [DemoNFC](DemoNFC/README.md) | NFC, Terms and conditions |
| Capture fingerprints with the camera | [DemoPhingers](DemoPhingers/README.md) | Phingers |
| Record the voice | [DemoVoice](DemoVoice/README.md) | Voice |
| Talk to an agent by video call | [DemoVideoCall](DemoVideoCall/README.md) | VideoCall |
| Identify a user by video | [DemoVideoId](DemoVideoId/README.md) | VideoID |

## Before you start

| You need | Details |
| --- | --- |
| Android Studio | With JDK 17. The projects use AGP 8.13.2 and Gradle 8.13 |
| A physical device | Android 7.0 (API 24) or later |
| Artifactory user and token | Provided by Facephi, to download the libraries |
| License v4 | Issued for your `applicationId`. See [License](#license) |

### Set up a demo

**1.** Create `local.properties` in the demo folder, or add these lines if it exists:

```properties
artifactory.user=YOUR_USER
artifactory.token=YOUR_TOKEN
```

You can also use the environment variables `USERNAME_ARTIFACTORY` and `TOKEN_ARTIFACTORY`.

**2.** Set your application ID in `app/build.gradle.kts`:

```kotlin
applicationId = "your.application.id"
```

**3.** Add your license in `SdkData.kt`:

```kotlin
// Online license: the SDK downloads it
const val LICENSE_ONLINE = true
val environmentLicensingData = EnvironmentLicensingData(apiKey = "...")

// Offline license: you paste it as text
const val LICENSE_ONLINE = false
const val LICENSE = "..."
```

**4.** Run the `app` configuration.

> [!CAUTION]
> Do not commit your credentials, `apiKey` or license.

### License

SDK 4.0.0 needs a **v4 license**: earlier ones are not valid. Ask Facephi for it with your `applicationId`, the components you use and the [MIDAPI mode](#midapi-modes). It must include:

| For | License component |
| --- | --- |
| All demos | `com.facephi.sdk_metadata_component`, `com.facephi.midapi_component`, `com.facephi.encryption_component`, `com.facephi.security_component` |
| Each demo | The ones listed in its README |

## How the SDK works

All demos follow the same steps:

```mermaid
flowchart LR
    A["initSdk"] -->|Success| B["newOperation"]
    A -->|Error| A
    B -->|Success| C["launch(component)"]
    C --> D["Result"]
    D -->|Next component| C
    D -->|Finished| E["closeSession"]
```

```kotlin
// 1. Once, when the app starts
SDKController.initSdk(
    SdkConfigurationData(
        sdkApplication = SdkApplication(application),
        licensing = LicensingOnline(EnvironmentLicensingData(apiKey = "...")),
    )
)

// 2. Before the first component of each operation
SDKController.newOperation()

// 3. One or more components
SDKController.launch(SelphiController(SelphiConfigurationData()))

// 4. When you finish
SDKController.closeSession()
```

`initSdk`, `newOperation` and `launch` are `suspend` functions and return `SdkResult.Success` or `SdkResult.Error`.

> [!IMPORTANT]
> An error in `initSdk` is **blocking**: nothing else works until it succeeds. Fix the cause and call it again before `newOperation`. In the demos, close the app and open it again.

### MIDAPI modes

The mode comes in the license. `SDKController.getMidapiMode()` returns it after `initSdk`.

|  | Synchronous | Integrator |
| --- | --- | --- |
| Who creates the operation | The SDK | Your client app, by calling the MIDAPI service |
| `newOperation` | No data needed | `operationId` and `encryptionKey`, both required |
| In `SdkData.kt` | Leave `OPERATION_ID` and `ENCRYPTION_KEY` as `null` | Fill in both |
| Who sends the captures | The SDK | Your client app. The demos do not do it |

### Encrypted results

Selphi and SelphID only return encrypted data. Each capture is an `AssetData`:

| Field | Synchronous | Integrator |
| --- | --- | --- |
| `data` | `fileKey` of the asset already uploaded to MIDAPI | Encrypted asset, to send to MIDAPI |
| `context` | What it is, for example `TOKEN_BEST_IMAGE` | Same |

## Troubleshooting

The demos show the SDK messages on screen and in Logcat, with the tag `APP`.

| What you see | What to do |
| --- | --- |
| Gradle cannot find `local.properties` or the `com.facephi` libraries | Check the Artifactory user and token |
| `COMPONENT_LICENSE_ERROR` in `initSdk` (`SDK_002`) | The license is not valid. Check that `applicationId` matches it and that it has not expired |
| `LICENSING_ERROR` (`SDK_103`), `NETWORK_CONNECTION` (`SDK_104`) | The online license was not downloaded. Check `apiKey` and the connection |
| `LICENSE_METADATA_ERROR` (`SDK_150`) | It is not a v4 license. Ask Facephi for a new one |
| `LICENSE_VERSION_NOT_SUPPORTED` (`SDK_151`) | The license requires a later SDK version. Update the SDK |
| `ENCRYPTION_LICENSE_ERROR` (`SDK_155`), `SECURITY_LICENSE_ERROR` (`SDK_153`) | The license does not include encryption or security. Ask Facephi for them |
| `MIDAPI_NOT_ACTIVE` (`SDK_147`) | `initSdk` has not succeeded, or the license does not include MIDAPI |
| `MIDAPI_INVALID_DATA` (`SDK_154`) | Integrator mode without `OPERATION_ID` or `ENCRYPTION_KEY` |
| `COMPONENT_LICENSE_ERROR` in a component (`SPI_002`, `SPD_002`…) | The license does not include that component |
| `OPERATION_NOT_CREATED` in a component (`SPI_006`, `SPD_006`…) | There is no operation. Tap **Create** first |

## More information

- [SDK documentation](https://docs.facephi.com/sdks/sdk-mobile/android-sdk): full configuration, results, errors and customization.
