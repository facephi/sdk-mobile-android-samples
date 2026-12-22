# DEMO CLASSIC ONBOARDING


## 1. Introduction

In this demo you can carry out an onboarding process using the Facephi SDK.
The components used are:

- Core
- Sdk
- Selphi
- SelphID
- Capture (file uploader)
- VideoRecording

## 2. Demo App Detail

### 2.1 Dependencies

The following code must be included in the settings.gradle file, normally after mavenCentral(), to download the Facephi libraries:

```
 var user = System.getenv("USERNAME_ARTIFACTORY")
    var token = System.getenv("TOKEN_ARTIFACTORY")
    if (user.isNullOrEmpty() || token.isNullOrEmpty()) {
        val properties = File(rootDir, "local.properties").inputStream().use {
            java.util.Properties().apply { load(it) }
        }
        user = properties.getValue("artifactory.user") as String
        token = properties.getValue("artifactory.token") as String
    }

...

 maven {
            url = uri("https://facephicorp.jfrog.io/artifactory/maven-pro-fphi")
            credentials {
                username = user
                password = token
            }
        }


```

Users must be provided by Facephi and included in the local.properties:

```
artifactory.user=TUS_CREDENCIALES_USER
artifactory.token=TUS_CREDENCIALES_TOKEN
```

Since SDK 4.0.0, VideoRecording pulls a transitive dependency that is only published on JitPack, so this repository must also be added next to the Facephi one:

```
maven { url = uri("https://jitpack.io") }
```

The library dependencies can be imported directly into gradle (from libs):

```
    implementation (libs.facephi.sdk)
    implementation (libs.facephi.selphid)
    implementation (libs.facephi.selphi)
    implementation (libs.facephi.capture)
    implementation (libs.facephi.videorecording)

    // SelphID needs a list of document extractors (the SDK ships them as separate artifacts)
    implementation (libs.facephi.selphid.extractorv1)
    implementation (libs.facephi.selphid.extractorv3)

```


### 2.2 Using the SDK

The SDK documentation:

https://docs.facephi.com/sdks/sdk-mobile/android-sdk

#### 2.2.1 SDK Initialization

The SDK will be used through the [SDKController] object. This object needs to be initialized only once.
1. It is decided whether the license will be included through a String or with a remote licensing service.
2. Debug mode is activated if you want to debug the internal logs (IMPORTANT: Only in development).
3. If the initialization returns a STATUS_OK the SDK driver will be ready for use.
4. If `initSdk` fails, call it again before `newOperation`; otherwise `newOperation` returns `MIDAPI_NOT_ACTIVE`.

```
viewModelScope.launch {
    SDKController.enableDebugMode()

    val sdkConfig = SdkData.getInitConfiguration(sdkApplication)
    when (val result = SDKController.initSdk(sdkConfig)) {
         is SdkResult.Success -> log("INIT SDK OK")
         is SdkResult.Error -> log("INIT SDK ERROR: ${result.error}")
    }
}
        
```
 
The **SdkData** class stores all the necessary data in the SDK. (Section 2.2.8)


#### 2.2.2 Creating an operation

Before launching the components, an operation must be created with the function [SDKController.newOperation]. The operation is created through MIDAPI, so the license must include the `com.facephi.midapi_component` and `com.facephi.encryption_component` components. Without MIDAPI it returns `MIDAPI_NOT_ACTIVE`.

It has 3 input parameters, all of them optional:

1. encryptionKey: Encryption key of the operation. Required in integrator mode; in synchronous mode MIDAPI generates it
2. operationId: Operation ID. Required in integrator mode; in synchronous mode MIDAPI generates it
3. merchantReference: Your own reference for the operation

The license mode can be checked with `SDKController.getMidapiMode()` after initializing the SDK.

In this demo the process is carried out in a Fragment button:

```
viewModelScope.launch {
    val result = SDKController.newOperation(
        encryptionKey = SdkData.ENCRYPTION_KEY,
        operationId = SdkData.OPERATION_ID,
        merchantReference = SdkData.MERCHANT_REFERENCE,
    )
    when (result) {
        is SdkResult.Success -> log("NEW OPERATION: OK")
        is SdkResult.Error -> log("NEW OPERATION: Error - ${result.error.name}")
    }
}
```


#### 2.2.3 Face capture

Facial capture is done through Selfi.
In this demo the process is carried out in a Fragment button:

```
viewModelScope.launch {
    when (val result =
        SDKController.launch(SelphiController(SdkData.getSelphiConfiguration(...)))) {
        is SdkResult.Success -> {
            log("Selphi: OK")
        }
        is SdkResult.Error -> log("Selphi: Error - ${result.error.name}")
    }
}
```

#### 2.2.4 Document Capture

Document capture is done through SelphID. Since SDK 4.0.0, `SelphIDController` also needs the list of
document extractors to use (`SdkData.selphIdExtractors`).
In this demo the process is carried out in a Fragment button:

```
viewModelScope.launch {
    when (val result =
        SDKController.launch(
            SelphIDController(
                componentData = SdkData.getSelphIDConfiguration(...),
                extractors = SdkData.selphIdExtractors,
            )
        )) {
        is SdkResult.Success -> {
            log("SelphID: OK")
        }
        is SdkResult.Error -> log("SelphID: Error - ${result.error.name}")
    }
}
```

#### 2.2.5 Document upload

Document upload (gallery or document scan) is done through the Capture component's `FileUploaderController`:

```
viewModelScope.launch {
    when (val result =
        SDKController.launch(FileUploaderController(SdkData.getFileUploaderDConfiguration(...)))) {
        is SdkResult.Success -> log("FileUploader: OK - ${result.data.capturedDocumentList.size} files")
        is SdkResult.Error -> log("FileUploader: Error - ${result.error.name}")
    }
}
```

#### 2.2.6 Video recording

Screen recording is started and stopped through VideoRecording's `VideoRecordingController` and `StopVideoRecordingController`:

```
viewModelScope.launch {
    when (val result = SDKController.launch(VideoRecordingController(SdkData.getVideoRecording()))) {
        is SdkResult.Success -> log("VideoRecording: OK")
        is SdkResult.Error -> log("VideoRecording: Error - ${result.error.name}")
    }
}

// Later, to stop the recording:
SDKController.launch(StopVideoRecordingController())
```

#### 2.2.7 Log out

When you finish using the SDK, you must log out:

```
SDKController.closeSession()
```
#### 2.2.8 Data necessary for the use of the SDK

For the application to work correctly, the following information must be filled out.

In the SdkData class:

- Necessary data if a service is going to be used to obtain licenses:

```
val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
        apiKey = "....."
    )
```

- License string if a service is not going to be used:
```
const val LICENSE = "...." 
```

- Operation data (`OPERATION_ID` and `ENCRYPTION_KEY` are only needed with a MIDAPI license in integrator mode; `MERCHANT_REFERENCE` is optional):
```
val OPERATION_ID: String? = null
val ENCRYPTION_KEY: String? = null
val MERCHANT_REFERENCE: String? = null
```

- Since SDK 4.0.0, `SelphiConfigurationData` and `SelphIDConfigurationData` are grouped in blocks
  (`uiConfiguration`/`extractionConfiguration` for Selphi, `uiConfiguration`/`extractionConfiguration`/`extractorSelectionConfiguration`
  for SelphID) instead of a flat list of fields. Neither uses a resources ZIP anymore: visual
  customization is done through the SDK's general personalization system.
- SelphID also needs the list of `DocumentExtractor` implementations to use, passed to the controller
  as `extractors`. This demo uses `selphid.extractorv1` and `selphid.extractorv3` (`SdkData.selphIdExtractors`),
  matching the SDK's default vendor priority.
- Selphi and SelphID results no longer include unencrypted images: the captures are returned only as MIDAPI
  tokens (`AssetData`), in fields such as `tokenBestImage` or `tokenImages`. The demo logs which ones were received.
- `FileUploaderData` no longer includes the file content: each file is returned as a token in `tokenFile`, with its `mimeType`.

- In the case of using the verification services (liveness and matching), the call to the service must be entered

- IMPORTANT: The bundleId of the application must match the one requested in the license

### 2.3 Verification services

If the client has access to the verification service, they can use Liveness and MatchingFacial. To do this, it will be necessary to have previously done facial and document recognition.


### 2.4 Steps to start the demo

The steps to follow to start the demo are:

1. In the build.gradle file, fill in the applicationId field with the id of the application for which the license has been requested.

2. In the local.properties file add the artifactory users provided by Facephi:
   artifactory.user=user
   artifactory.token=token

3. In the SdkData file add either the data of the service from which the license is to be obtained or the license in String:
      val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
         apiKey = "..."
      )
      
      o
      
      const val LICENSE = ""

4. Depending on how the license was added, adapt the value of the variable:
   const val LICENSE_ONLINE = false

   And verify that the POSTs of the repository are correct.

