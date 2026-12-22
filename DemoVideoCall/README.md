# DEMO VIDEO CALL


## 1. Introduction

In this demo you can carry out an onboarding process using the Facephi SDK.
The components used are:

- Core
- Sdk
- VideoCall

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

Since SDK 4.0.0, VideoCall pulls a transitive dependency that is only published on JitPack, so this repository must also be added next to the Facephi one:

```
maven { url = uri("https://jitpack.io") }
```

The library dependencies can be imported directly into gradle (from libs):

```
    implementation (libs.facephi.sdk)
    implementation (libs.facephi.videocall)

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


#### 2.2.3 Call

Video capture is done through VideoCallController. Since SDK 4.0.0, `VideoCallConfigurationData`
also accepts `customerId` and `email` to identify the customer and the user in front of the video
backend; in a standard installation `url`/`apiKey`/`tenantId` are not set, since the SDK gets the
connection data from the license.
In this demo the process is carried out in a button:

```
viewModelScope.launch {
    when (val result = SDKController.launch(
        VideoCallController(SdkData.videoCallConfiguration))) {
        is SdkResult.Success -> {
            log("Video Call: OK")
            if (result.data.sharingScreen) {
                log("Video Call: Activate screen sharing")
            }
            // New in 4.0.0: whether the session stays active while the app is in the background
            if (result.data.sessionInBackground) {
                log("Video Call: Session still active in background")
            }
        }
        is SdkResult.Error -> log("Video Call: Error - ${result.error.name}")
    }
}
```

Stop screen sharing:

```
val stopVideoCallController = StopVideoCallController()
stopVideoCallController.setOutput {
    log("Screen sharing state: ${it.name}")
}

viewModelScope.launch {
    SDKController.launch(stopVideoCallController)
}
```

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

- Client identifier, used in the component configuration:
```
const val CUSTOMER_ID = "...."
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


