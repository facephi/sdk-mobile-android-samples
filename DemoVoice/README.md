# DEMO VOICE


## 1. Introduction

In this demo you can carry out an onboarding process using the Facephi SDK.
The components used are:

- Core
- Sdk
- Voice

## 2. Demo application

### 2.1 Dependencies

The following code must be included in the settings.gradle file, normally after mavenCentral(), to download the Facephi libraries:

```
maven {
   Properties props = new Properties()
   def propsFile = new File('local.properties')
   if(propsFile.exists()){
       props.load(new FileInputStream(propsFile))
   }
   name = "external"
   url = uri("https://facephicorp.jfrog.io/artifactory/maven-pro-fphi")
   credentials {
        username = props["artifactory.user"] 
        password = props["artifactory.token"] 
    }
}

```

Users must be provided by Facephi and included in the local.properties:

```
artifactory.user=TUS_CREDENCIALES_USER
artifactory.token=TUS_CREDENCIALES_TOKEN
```

The library dependencies can be imported directly into gradle (from libs):

```
    implementation (libs.facephi.sdk)
    implementation (libs.facephi.voice)

```


### 2.2 SDK use

The SDK documentation:

https://docs.facephi.com/sdks/sdk-mobile/android-sdk

#### 2.2.1 SDK initialization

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

The **SdkData** class stores all the necessary data in the SDK. (Section 2.2.5)


#### 2.2.2 Creating an operation

Before launching the components, an operation must be created with the function [SDKController.newOperation]. The operation is created through MIDAPI, so the license must include the `com.facephi.midapi_component` and `com.facephi.encryption_component` components. Without MIDAPI it returns `MIDAPI_NOT_ACTIVE`.

It has 3 input parameters, all of them optional:

1. encryptionKey: Encryption key of the operation. Required in integrator mode; in synchronous mode MIDAPI generates it
2. operationId: Operation ID. Required in integrator mode; in synchronous mode MIDAPI generates it
3. merchantReference: Your own reference for the operation

The license mode can be checked with `SDKController.getMidapiMode()` after initializing the SDK.

In this demo the process is carried out in a button:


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


#### 2.2.3 Voice capture

Voice capture is done through VoiceController. Since SDK 4.0.0, `VoiceConfigurationData` also accepts
an optional `maxAttempts` (default 3, `0` for unlimited retries after a timeout).
In this demo the process is carried out in a button:

```
viewModelScope.launch {
    val voiceConfig = VoiceConfigurationData(
        phrases = phrases,
        showTutorial = showTutorial,
        showPreviousTip = showPreviousTip,
        showDiagnostic = showDiagnostic,
        maxAttempts = maxAttempts,
    )
    when (val result =
        SDKController.launch(VoiceController(voiceConfig))) {
        is SdkResult.Success -> {
            log("Voice Auth: OK")
        }
        is SdkResult.Error -> log("Voice Auth: Error - ${result.error.name}")
    }
}
```

The recorded audios are returned only as MIDAPI tokens, in `result.data.tokenAudios` (`AssetData`); the unencrypted
audio is no longer available, so the demo cannot play it back.

#### 2.2.4 Log out

When you finish using the SDK, you must log out:

```
SDKController.closeSession()
```
#### 2.2.5 Data necessary for the use of the SDK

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

- IMPORTANT: The applicationId of the application must match the one requested in the license
```
applicationId = "..."
```

### 2.3 Steps to start the demo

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

