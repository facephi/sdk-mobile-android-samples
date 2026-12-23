# Facephi SDK Mobile · Ejemplos para Android

[English version](README.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Aplicaciones de ejemplo para integrar el SDK de Facephi en Android. Cada carpeta es un proyecto independiente: ábrela en Android Studio, rellena tus datos y ejecútala.

## Elige tu demo

| Quiero… | Demo | Componentes |
| --- | --- | --- |
| Capturar una cara con prueba de vida | [DemoSelphi](DemoSelphi/README_es.md) | Selphi |
| Capturar un documento de identidad | [DemoSelphID](DemoSelphID/README_es.md) | SelphID |
| Hacer un onboarding: cara + documento | [DemoOnboarding](DemoOnboarding/README_es.md) | Selphi, SelphID |
| Grabar la pantalla durante el onboarding | [DemoRecordingOnboarding](DemoRecordingOnboarding/README_es.md) | Selphi, SelphID, VideoRecording |
| Añadir ficheros al onboarding | [DemoOnboardingFileUploader](DemoOnboardingFileUploader/README_es.md) | Selphi, SelphID, Capture, VideoRecording |
| Leer el chip NFC de un documento | [DemoNFC](DemoNFC/README_es.md) | NFC, Términos y condiciones |
| Capturar huellas con la cámara | [DemoPhingers](DemoPhingers/README_es.md) | Phingers |
| Grabar la voz | [DemoVoice](DemoVoice/README_es.md) | Voice |
| Hablar con un agente por videollamada | [DemoVideoCall](DemoVideoCall/README_es.md) | VideoCall |
| Identificar a un usuario por vídeo | [DemoVideoId](DemoVideoId/README_es.md) | VideoID |

## Antes de empezar

| Necesitas | Detalle |
| --- | --- |
| Android Studio | Con JDK 17. Los proyectos usan AGP 8.13.2 y Gradle 8.13 |
| Un dispositivo físico | Android 7.0 (API 24) o superior |
| Usuario y token de Artifactory | Los facilita Facephi, para descargar las librerías |
| Licencia v4 | Emitida para tu `applicationId`. Ver [Licencia](#licencia) |

### Configura una demo

**1.** Crea `local.properties` en la carpeta de la demo o, si ya existe, añade estas líneas:

```properties
artifactory.user=YOUR_USER
artifactory.token=YOUR_TOKEN
```

También puedes usar las variables de entorno `USERNAME_ARTIFACTORY` y `TOKEN_ARTIFACTORY`.

**2.** Escribe tu identificador de aplicación en `app/build.gradle.kts`:

```kotlin
applicationId = "your.application.id"
```

**3.** Añade tu licencia en `SdkData.kt`:

```kotlin
// Licencia online: la descarga el SDK
const val LICENSE_ONLINE = true
val environmentLicensingData = EnvironmentLicensingData(apiKey = "...")

// Licencia offline: la pegas como texto
const val LICENSE_ONLINE = false
const val LICENSE = "..."
```

**4.** Ejecuta la configuración `app`.

> [!CAUTION]
> No subas al repositorio tus credenciales, tu `apiKey` ni tu licencia.

### Licencia

El SDK 4.0.0 necesita una **licencia v4**: las anteriores no sirven. Pídela a Facephi indicando tu `applicationId`, los componentes que usas y el [modo de MIDAPI](#modos-de-midapi). Debe incluir:

| Para | Componente de la licencia |
| --- | --- |
| Todas las demos | `com.facephi.sdk_metadata_component`, `com.facephi.midapi_component`, `com.facephi.encryption_component`, `com.facephi.security_component` |
| Cada demo | Los que indica su README |

## Cómo funciona el SDK

Todas las demos siguen los mismos pasos:

```mermaid
flowchart LR
    A["initSdk"] -->|Success| B["newOperation"]
    A -->|Error| A
    B -->|Success| C["launch(componente)"]
    C --> D["Resultado"]
    D -->|Otro componente| C
    D -->|Fin| E["closeSession"]
```

```kotlin
// 1. Una vez, al arrancar la app
SDKController.initSdk(
    SdkConfigurationData(
        sdkApplication = SdkApplication(application),
        licensing = LicensingOnline(EnvironmentLicensingData(apiKey = "...")),
    )
)

// 2. Antes del primer componente de cada operación
SDKController.newOperation()

// 3. Uno o varios componentes
SDKController.launch(SelphiController(SelphiConfigurationData()))

// 4. Al terminar
SDKController.closeSession()
```

`initSdk`, `newOperation` y `launch` son funciones `suspend` y devuelven `SdkResult.Success` o `SdkResult.Error`.

> [!IMPORTANT]
> Un error en `initSdk` es **bloqueante**: nada más funciona hasta que termine bien. Corrige la causa y vuelve a llamarlo antes de `newOperation`. En las demos, cierra la app y vuelve a abrirla.

### Modos de MIDAPI

El modo viene en la licencia. `SDKController.getMidapiMode()` lo devuelve después de `initSdk`.

|  | Síncrono | Integrador |
| --- | --- | --- |
| Quién crea la operación | El SDK | La aplicación cliente, llamando al servicio de MIDAPI |
| `newOperation` | Sin datos | `operationId` y `encryptionKey`, los dos obligatorios |
| En `SdkData.kt` | Deja `OPERATION_ID` y `ENCRYPTION_KEY` a `null` | Rellena los dos |
| Quién envía las capturas | El SDK | La aplicación cliente. Las demos no lo hacen |

### Resultados cifrados

Selphi y SelphID solo devuelven datos cifrados. Cada captura es un `AssetData`:

| Campo | Síncrono | Integrador |
| --- | --- | --- |
| `data` | `fileKey` del asset ya subido a MIDAPI | Asset cifrado, para enviar a MIDAPI |
| `context` | Qué es, por ejemplo `TOKEN_BEST_IMAGE` | Igual |

## Solución de problemas

Las demos muestran los mensajes del SDK en pantalla y en Logcat, con la etiqueta `APP`.

| Qué ves | Qué hacer |
| --- | --- |
| Gradle no encuentra `local.properties` o las librerías `com.facephi` | Revisa el usuario y el token de Artifactory |
| `COMPONENT_LICENSE_ERROR` en `initSdk` (`SDK_002`) | La licencia no es válida. Comprueba que `applicationId` coincide y que no ha caducado |
| `LICENSING_ERROR` (`SDK_103`), `NETWORK_CONNECTION` (`SDK_104`) | No se ha descargado la licencia online. Revisa `apiKey` y la conexión |
| `LICENSE_METADATA_ERROR` (`SDK_150`) | No es una licencia v4. Pide una nueva a Facephi |
| `LICENSE_VERSION_NOT_SUPPORTED` (`SDK_151`) | La licencia exige una versión posterior del SDK. Actualiza el SDK |
| `ENCRYPTION_LICENSE_ERROR` (`SDK_155`), `SECURITY_LICENSE_ERROR` (`SDK_153`) | La licencia no incluye el cifrado o la seguridad. Pídelos a Facephi |
| `MIDAPI_NOT_ACTIVE` (`SDK_147`) | `initSdk` no ha terminado bien o la licencia no incluye MIDAPI |
| `MIDAPI_INVALID_DATA` (`SDK_154`) | Modo integrador sin `OPERATION_ID` o `ENCRYPTION_KEY` |
| `COMPONENT_LICENSE_ERROR` en un componente (`SPI_002`, `SPD_002`…) | La licencia no incluye ese componente |
| `OPERATION_NOT_CREATED` en un componente (`SPI_006`, `SPD_006`…) | No hay operación. Pulsa antes **Crear** |

## Más información

- [Documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk): toda la configuración, los resultados, los errores y la personalización.
