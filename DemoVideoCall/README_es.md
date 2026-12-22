# DEMO VIDEO CALL


## 1. Introducción

En esta demo se puede realizar un proceso de onboarding utilizando el SDK de Facephi.
Los componentes utilizados son:

- Core
- Sdk
- VideoCall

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

Desde el SDK 4.0.0, VideoCall arrastra una dependencia transitiva que solo está publicada en JitPack, por lo que hay que añadir también este repositorio junto al de Facephi:

```
maven { url = uri("https://jitpack.io") }
```

Las dependencias de las librerías se podrán importar directamente en el gradle, en este caso desde libs:

```
    implementation (libs.facephi.sdk)
    implementation (libs.facephi.videocall)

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

La clase **SdkData** almacena todos los datos necesarios en el SDK. (Apartado 2.2.5)


#### 2.2.2 Creación de una operación

Antes de lanzar los componentes hay que crear una operación con la función [SDKController.newOperation]. La operación se crea a través de MIDAPI, por lo que la licencia debe incluir los componentes `com.facephi.midapi_component` y `com.facephi.encryption_component`. Sin MIDAPI devuelve `MIDAPI_NOT_ACTIVE`.

Tiene 3 parámetros de entrada, todos opcionales:

1. encryptionKey: Llave de cifrado de la operación. Obligatoria en modo integrador; en modo síncrono la genera MIDAPI
2. operationId: Id de la operación. Obligatorio en modo integrador; en modo síncrono lo genera MIDAPI
3. merchantReference: Referencia propia del cliente para la operación

El modo de la licencia se puede consultar con `SDKController.getMidapiMode()` tras inicializar el SDK.

En esta demo el proceso se realiza en un botón:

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


#### 2.2.3 Llamada

La captura se realiza a través de VideoCallController. Desde el SDK 4.0.0, `VideoCallConfigurationData`
también acepta `customerId` y `email` para identificar al cliente y al usuario ante el backend de
vídeo; en una instalación estándar no se informan `url`/`apiKey`/`tenantId`, ya que el SDK obtiene
los datos de conexión de la licencia.
En esta demo el proceso se realiza en un botón:

```
viewModelScope.launch {
    when (val result = SDKController.launch(
        VideoCallController(SdkData.videoCallConfiguration))) {
        is SdkResult.Success -> {
            log("Video Call: OK")
            if (result.data.sharingScreen) {
                log("Video Call: Activate screen sharing")
            }
            // Nuevo en 4.0.0: si la sesión sigue activa con la app en segundo plano
            if (result.data.sessionInBackground) {
                log("Video Call: Session still active in background")
            }
        }
        is SdkResult.Error -> log("Video Call: Error - ${result.error.name}")
    }
}
```

Detener el compartir pantalla:

```
val stopVideoCallController = StopVideoCallController()
stopVideoCallController.setOutput {
    log("Screen sharing state: ${it.name}")
}

viewModelScope.launch {
    SDKController.launch(stopVideoCallController)
}
```

#### 2.2.4 Cierre de sesión

Cuando se finalice el uso del SDK se deberá cerrar sesión:

```
SDKController.closeSession()
```
#### 2.2.5 Datos necesarios para el uso del SDK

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

- Identificador del cliente, usado en la configuración del componente:
```
const val CUSTOMER_ID = "...."
```

- Datos de la operación (`OPERATION_ID` y `ENCRYPTION_KEY` solo son necesarios con una licencia MIDAPI en modo integrador; `MERCHANT_REFERENCE` es opcional):
```
val OPERATION_ID: String? = null
val ENCRYPTION_KEY: String? = null
val MERCHANT_REFERENCE: String? = null
```

- IMPORTANTE: El applicationId de la aplicación debe coincidir con el que se ha solicitado en la licencia
```
applicationId = "..."
```

### 2.3 Pasos para iniciar la demo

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
  

