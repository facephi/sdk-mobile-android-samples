# DEMO CLASSIC ONBOARDING


## 1. Introducción

En esta demo se puede realizar un proceso de onboarding utilizando el SDK de Facephi.
Los componentes utilizados son:

- Core
- Sdk
- Selphi
- SelphID
- Capture (subida de ficheros)
- VideoRecording

## 2. Detalle de la aplicación demo

### 2.1 Dependencias

Se deberá incluir en el fichero settings.gradle, normalmente tras mavenCentral(), el siguiente código para descargar las librerías de Facephi:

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

Los usuarios deben ser facilitados por Facephi e incluidos en el local.properties:

```
artifactory.user=TUS_CREDENCIALES_USER
artifactory.token=TUS_CREDENCIALES_TOKEN
```

Desde el SDK 4.0.0, VideoRecording arrastra una dependencia transitiva que solo está publicada en JitPack, por lo que hay que añadir también este repositorio junto al de Facephi:

```
maven { url = uri("https://jitpack.io") }
```

Las dependencias de las librerías se podrán importar directamente en el gradle, en este caso desde libs:

```
    implementation (libs.facephi.sdk)
    implementation (libs.facephi.selphid)
    implementation (libs.facephi.selphi)
    implementation (libs.facephi.capture)
    implementation (libs.facephi.videorecording)

    // SelphID necesita una lista de extractores de documento (el SDK los distribuye como artefactos separados)
    implementation (libs.facephi.selphid.extractorv1)
    implementation (libs.facephi.selphid.extractorv3)

```


### 2.2 Uso del SDK

Documentación del SDK:

https://docs.facephi.com/sdks/sdk-mobile/android-sdk

#### 2.2.1 Inicialización del SDK

El SDK se utilizará a través del objeto [SDKController]. Este objeto necesita inicializarse una única vez. 
1. Se decide si la licencia se incluirá a través de un String o con un servicio de licenciamiento remoto.
2. Se activa el modo Debug si se quieren depurar los logs internos (IMPORTANTE: Sólo en desarrollo).
3. Si la inicialización devuelve un STATUS_OK el controlador del SDK estará listo para su uso.
4. Si `initSdk` falla, hay que volver a llamarlo antes de `newOperation`; si no, `newOperation` devuelve `MIDAPI_NOT_ACTIVE`.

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

La clase **SdkData** almacena todos los datos necesarios en el SDK. (Apartado 2.2.8)


#### 2.2.2 Creación de una operación

Antes de lanzar los componentes hay que crear una operación con la función [SDKController.newOperation]. La operación se crea a través de MIDAPI, por lo que la licencia debe incluir los componentes `com.facephi.midapi_component` y `com.facephi.encryption_component`. Sin MIDAPI devuelve `MIDAPI_NOT_ACTIVE`.

Tiene 3 parámetros de entrada, todos opcionales:

1. encryptionKey: Llave de cifrado de la operación. Obligatoria en modo integrador; en modo síncrono la genera MIDAPI
2. operationId: Id de la operación. Obligatorio en modo integrador; en modo síncrono lo genera MIDAPI
3. merchantReference: Referencia propia del cliente para la operación

El modo de la licencia se puede consultar con `SDKController.getMidapiMode()` tras inicializar el SDK.

En esta demo el proceso se realiza en un botón del Fragment:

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


#### 2.2.3 Captura facial

La captura facial se realiza a través de Selphi. 
En esta demo el proceso se realiza en un botón del Fragment:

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

#### 2.2.4 Captura del documento

La captura del documento se realiza a través de SelphID. Desde el SDK 4.0.0, `SelphIDController`
necesita además la lista de extractores de documento a utilizar (`SdkData.selphIdExtractors`).
En esta demo el proceso se realiza en un botón del Fragment:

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

#### 2.2.5 Subida de documentos

La subida de documentos (galería o escaneo de documento) se realiza a través de `FileUploaderController`, del componente Capture:

```
viewModelScope.launch {
    when (val result =
        SDKController.launch(FileUploaderController(SdkData.getFileUploaderDConfiguration(...)))) {
        is SdkResult.Success -> log("FileUploader: OK - ${result.data.capturedDocumentList.size} ficheros")
        is SdkResult.Error -> log("FileUploader: Error - ${result.error.name}")
    }
}
```

#### 2.2.6 Grabación de vídeo

La grabación de pantalla se inicia y se detiene a través de `VideoRecordingController` y `StopVideoRecordingController`, de VideoRecording:

```
viewModelScope.launch {
    when (val result = SDKController.launch(VideoRecordingController(SdkData.getVideoRecording()))) {
        is SdkResult.Success -> log("VideoRecording: OK")
        is SdkResult.Error -> log("VideoRecording: Error - ${result.error.name}")
    }
}

// Para detener la grabación:
SDKController.launch(StopVideoRecordingController())
```

#### 2.2.7 Cierre de sesión

Cuando se finalice el uso del SDK se deberá cerrar sesión:

```
SDKController.closeSession()
```
#### 2.2.8 Datos necesarios para el uso del SDK

Para que la aplicación funcione correctamente se deberán rellenar los siguientes datos.

En la clse SdkData:

- Datos necesarios si se va a utilizar un servicio para obtener las licencias:

```
val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
        apiKey = "....."
    )
```

- String de la licencia si no se va a utilizar un servicio:
```
const val LICENSE = "...." 
```

- Datos de la operación (`OPERATION_ID` y `ENCRYPTION_KEY` solo son necesarios con una licencia MIDAPI en modo integrador; `MERCHANT_REFERENCE` es opcional):
```
val OPERATION_ID: String? = null
val ENCRYPTION_KEY: String? = null
val MERCHANT_REFERENCE: String? = null
```

- Desde el SDK 4.0.0, `SelphiConfigurationData` y `SelphIDConfigurationData` se organizan en bloques
  (`uiConfiguration`/`extractionConfiguration` en Selphi, `uiConfiguration`/`extractionConfiguration`/`extractorSelectionConfiguration`
  en SelphID) en vez de una lista plana de campos. Ninguno de los dos usa ya ZIP de recursos: la
  personalización visual se hace mediante el sistema general de personalización del SDK.
- SelphID necesita además la lista de implementaciones `DocumentExtractor` a utilizar, que se pasa
  al controlador como `extractors`. Esta demo usa `selphid.extractorv1` y `selphid.extractorv3`
  (`SdkData.selphIdExtractors`), que coincide con el orden de prioridad por defecto del SDK.
- Los resultados de Selphi y SelphID ya no incluyen imágenes sin cifrar: las capturas se devuelven solo como
  tokens de MIDAPI (`AssetData`), en campos como `tokenBestImage` o `tokenImages`. La demo muestra en el log cuáles se han recibido.
- `FileUploaderData` ya no incluye el contenido del fichero: cada fichero se devuelve como token en `tokenFile`, con su `mimeType`.

- En el caso de utilizar los servicios de verificación (liveness y matching) habrá que introducir la llamada al servicio

- IMPORTANTE: El bundleId de la aplicación debe coincidir con el que se ha solicitado en la licencia

### 2.3 Servicios de verificación

Si el cliente tiene acceso a los servición de verificación podrá hacer uso del Liveness y del MatchingFacial. Para ello será necesario haber hecho un reconocimiento facial y de documento previamente. 

### 2.4 Pasos para iniciar la demo

Los pasos a seguir para iniciar la demo son:

1. El el fichero build.gradle rellenar el campo applicationId con el id de la aplicación para la que se ha solicitado la licencia.

2. En el fichero local.properties añadir los usuarios de artifactory facilitados por Facephi:
   artifactory.user=user
   artifactory.token=token
   
3. En el fichero SdkData añadir o los datos del servicio del que se va a obtener la licencia o la licencia en String:
      val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
         apiKey = "..."
      )
      
      o
      
      const val LICENSE = ""
      
4. Dependiendo de cómo se haya añadido la licencia adaptar el valor de la variable:
      const val LICENSE_ONLINE = false
  

