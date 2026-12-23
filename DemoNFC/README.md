# DemoNFC · NFC chip reading

[Versión en español](README_es.md) · [All demos](../README.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Accept the terms and conditions, enter the document data and read its NFC chip.

```mermaid
flowchart LR
    A["Open the app<br/>initSdk + newOperation"] --> B["Accept terms"] --> C["Enter document data"] --> D["Read chip"] --> E["Result and logs<br/>on screen"]
```

## Run it

|  | File | What to set |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` and `artifactory.token`, provided by Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: the one your license was issued for |
| 3 | `SdkData.kt` | Online license: `apiKey`. Offline license: `LICENSE` and `LICENSE_ONLINE = false` |

Then run the `app` configuration on a device. The SDK starts and creates the operation when the app opens.

**License v4 with:** `com.facephi.nfc_component`, plus the [common components](../README.md#license).

> [!IMPORTANT]
> - You need a **physical device with NFC** and a document with a chip.
> - The number and the dates are the key to the chip: if they do not match the document, the reading fails.
> - Copy the `bouncycastle` exclusions and the `pickFirsts` rule from `app/build.gradle.kts` to your project.

## Use it in your app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:nfc_component:4.0.0")
implementation("com.facephi.androidsdk:terms_conditions_component:4.0.0")
```

```kotlin
val result = SDKController.launch(
    NfcController(
        componentData = NfcConfigurationData(
            documentNumber = documentNumber,
            birthDate = "01/01/1990",      // dd/MM/yyyy
            expirationDate = "01/01/2030", // dd/MM/yyyy
        ),
        state = { state -> Log.d("APP", state.name) },
    )
)

when (result) {
    is SdkResult.Success -> result.data.nfcPersonalInformation
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Initialization and operation: [how the SDK works](../README.md#how-the-sdk-works).

## What you get

| Field | Content |
| --- | --- |
| `nfcPersonalInformation` | Personal data |
| `nfcDocumentInformation` | Document data |
| `nfcImages` | Face and signature |
| `nfcValidations` | Chip security checks |
| `tokenOcr` | Document data, encrypted (`AssetData`) |

Every `token…` field is an `AssetData`: see [encrypted results](../README.md#encrypted-results).

## Options on screen

| Option | SDK field | In the demo |
| --- | --- | --- |
| Document type | `documentType`: `ID_CARD`, `PASSPORT`, `FOREIGN_CARD` | `ID_CARD` |
| Previous tip, tutorial, diagnostic | `showPreviousTip`, `showTutorial`, `showDiagnostic` | On |
| Extract face and signature | `extractFacialImage`, `extractSignatureImage` | On |
| Progress view | `readingProgressStyle`: `DOTS`, `PERCENTAGE` | `DOTS` |
| Max attempts | `maxAttempts` (`0` = ∞) | `3` |

## Where to look

| File | Content |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/demonfc/SdkData.kt) | License and operation data |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/demonfc/MainViewModel.kt) | Calls to the SDK and results |

Something fails? Check [troubleshooting](../README.md#troubleshooting). Full reference: [SDK documentation](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
