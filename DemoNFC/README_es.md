# Demo NFC

Aplicación demo para validar un flujo de onboarding con el SDK de Facephi.

## Resumen

**Componentes**
- Core
- SDK
- NFC

**Qué permite**
- Lectura del chip NFC con los datos del documento introducidos a mano

Desde el SDK 4.0.0, el resultado de SelphID devuelve los datos del OCR solo como token (`tokenOcr`), por lo que ya no
se pueden usar en la aplicación para iniciar la lectura NFC. Por eso esta demo pide los datos a mano. NFC también
acepta un `maxAttempts` opcional para los reintentos tras un timeout.

## Flujo de la aplicación

1. **Términos y condiciones**: se muestra una pantalla con los términos de uso. Es necesario deslizar hasta el final para habilitar el botón **Aceptar** y continuar.
2. **Pantalla principal**: permite introducir manualmente los datos necesarios (número de soporte, fecha de nacimiento y fecha de caducidad) para la lectura del chip NFC.

## Configuración

### Repositorio Maven

Añade esto en `settings.gradle` (normalmente después de `mavenCentral()`):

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

Añade las credenciales en `local.properties`:

```
artifactory.user=TUS_CREDENCIALES_USER
artifactory.token=TUS_CREDENCIALES_TOKEN
```

### Dependencias Gradle

```
implementation (libs.facephi.sdk)
implementation (libs.facephi.nfc){
    exclude group : "org.bouncycastle", module : "bcprov-jdk15on"
    exclude group : "org.bouncycastle", module : "jetified-bcprov-jdk15on-1.68"
}
```

Para el componente NFC añade:

```
packaging {
    resources {
        pickFirsts.add("META-INF/versions/9/OSGI-INF/MANIFEST.MF")
    }
}
```

## Configuración del SDK

La clase `SdkData` almacena los datos necesarios.

**Licencia vía servicio**
```
val environmentLicensingData: EnvironmentLicensingData = EnvironmentLicensingData(
    apiKey = "....."
)
```

**Licencia como String**
```
const val LICENSE = "...." 
```

**Datos de la operación**

La licencia debe incluir `com.facephi.midapi_component` y `com.facephi.encryption_component`.
`OPERATION_ID` y `ENCRYPTION_KEY` solo son necesarios en modo integrador; `MERCHANT_REFERENCE` es opcional.
```
val OPERATION_ID: String? = null
val ENCRYPTION_KEY: String? = null
val MERCHANT_REFERENCE: String? = null
```

Si `initSdk` falla, hay que volver a llamarlo antes de `newOperation`; si no, `newOperation` devuelve `MIDAPI_NOT_ACTIVE`.

> IMPORTANTE: el `bundleId` de la aplicación debe coincidir con el solicitado en la licencia.

## Ejecutar la demo

1. En `build.gradle`, rellena `applicationId` con el id de la aplicación para la que se ha solicitado la licencia.
2. En `local.properties`, añade los usuarios de artifactory facilitados por Facephi:  
   `artifactory.user=user`  
   `artifactory.token=token`
3. En `SdkData`, añade los datos del servicio de licencias o la licencia en String.
4. Según cómo se añada la licencia, ajusta:
   `const val LICENSE_ONLINE = false`

## Enlaces

- Documentación del SDK: https://docs.facephi.com/sdks/sdk-mobile/android-sdk
