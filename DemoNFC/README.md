# Demo NFC

Demo app to validate an onboarding flow using the Facephi SDK.

## Overview

**Components**
- Core
- SDK
- NFC

**What you can do**
- Read the NFC chip using manually entered document data

Since SDK 4.0.0, the SelphID result returns the OCR data only as a token (`tokenOcr`), so it can no longer be
used in the app to start the NFC reading. That is why this demo asks for the data manually. NFC also accepts an
optional `maxAttempts` for retries after a timeout.

## App flow

1. **Terms and conditions**: a screen shows the terms of use. You must scroll to the end to enable the **Accept** button and proceed.
2. **Main screen**: allows manually entering the required data (support number, birth date and expiration date) to read the NFC chip.

## Setup

### Maven repository

Add this to `settings.gradle` (usually after `mavenCentral()`):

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

Add credentials in `local.properties`:

```
artifactory.user=TUS_CREDENCIALES_USER
artifactory.token=TUS_CREDENCIALES_TOKEN
```

### Gradle dependencies

```
implementation (libs.facephi.sdk)
implementation (libs.facephi.nfc){
    exclude group : "org.bouncycastle", module : "bcprov-jdk15on"
    exclude group : "org.bouncycastle", module : "jetified-bcprov-jdk15on-1.68"
}
```

For the NFC component add:

```
packaging {
    resources {
        pickFirsts.add("META-INF/versions/9/OSGI-INF/MANIFEST.MF")
    }
}
```

## SDK configuration

The `SdkData` class stores all the necessary data.

**License via service**
```
val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
    apiKey = "....."
)
```

**License as String**
```
const val LICENSE = "...." 
```

**Operation data**

The license must include `com.facephi.midapi_component` and `com.facephi.encryption_component`.
`OPERATION_ID` and `ENCRYPTION_KEY` are only needed in integrator mode; `MERCHANT_REFERENCE` is optional.
```
val OPERATION_ID: String? = null
val ENCRYPTION_KEY: String? = null
val MERCHANT_REFERENCE: String? = null
```

If `initSdk` fails, call it again before `newOperation`; otherwise `newOperation` returns `MIDAPI_NOT_ACTIVE`.

> IMPORTANT: the `bundleId` of the application must match the one requested in the license.

## Run the demo

1. In `build.gradle`, set `applicationId` to the app id requested in the license.
2. In `local.properties`, add the artifactory users provided by Facephi:
   `artifactory.user=user`  
   `artifactory.token=token`
3. In `SdkData`, add either licensing service data or a license String.
4. Depending on how the license was added, set:
   `const val LICENSE_ONLINE = false`

## Links

- SDK docs: https://docs.facephi.com/sdks/sdk-mobile/android-sdk