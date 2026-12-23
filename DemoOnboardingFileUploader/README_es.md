# DemoOnboardingFileUploader · Onboarding + subida de ficheros

[English version](README.md) · [Todas las demos](../README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Onboarding completo: cara, documento, ficheros adicionales (cámara o galería) y grabación de pantalla.

```mermaid
flowchart LR
    A["Abrir la app<br/>initSdk"] --> B["Crear<br/>newOperation"] --> C["Iniciar grabación"] --> D["Selphi"] --> E["SelphID"] --> F["FileUploader"] --> G["Parar grabación"] --> H["Resultado y logs<br/>en pantalla"]
```

## Ponla en marcha

|  | Fichero | Qué poner |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` y `artifactory.token`, facilitados por Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: el de la aplicación para la que se emitió la licencia |
| 3 | `SdkData.kt` | Licencia online: `apiKey`. Licencia offline: `LICENSE` y `LICENSE_ONLINE = false` |

Después, ejecuta la configuración `app` en un dispositivo. Pulsa **Crear** para crear la operación. Inicia la grabación, lanza los demás componentes y para la grabación al final.

**Licencia v4 con:** `com.facephi.selphi_component`, `com.facephi.selphid_component`, `com.facephi.capture_component`, `com.facephi.video_recording_component`, además de los [componentes comunes](../README_es.md#licencia).

> [!IMPORTANT]
> - El componente de vídeo necesita el repositorio JitPack. Ya está en `settings.gradle.kts`: cópialo también en tu proyecto.
> - SelphID necesita además `consumedBySDK = true` en la licencia. Si falta, devuelve `SPD_302`.

## Úsalo en tu app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:selphi_component:4.0.0")
implementation("com.facephi.androidsdk:selphid_component:4.0.0")
implementation("com.facephi.selphid.extractorv3:extractorv3:1.6.5")
implementation("com.facephi.selphid.extractorv1:extractorv1:1.6.1")
implementation("com.facephi.androidsdk:capture_component:4.0.0")
implementation("com.facephi.androidsdk:video_recording_component:4.0.0")
```

Selphi y SelphID se lanzan como en [DemoOnboarding](../DemoOnboarding/README_es.md).

**FileUploader**

```kotlin
val result = SDKController.launch(
    FileUploaderController(
        FileUploaderConfigurationData(allowGallery = true, maxScannedDocs = 2)
    )
)

when (result) {
    is SdkResult.Success -> result.data.capturedDocumentList
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

**VideoRecording**

```kotlin
// Iniciar
SDKController.launch(VideoRecordingController(VideoRecordingConfigurationData()))

// Parar
SDKController.launch(StopVideoRecordingController())
```

Inicialización y operación: [cómo funciona el SDK](../README_es.md#cómo-funciona-el-sdk).

## Qué obtienes

**FileUploader: `capturedDocumentList`**

| Campo | Contenido |
| --- | --- |
| `mimeType` | Tipo de fichero |
| `source` | `CAMERA` o `GALLERY` |
| `tokenFile` | Fichero cifrado (`AssetData`) |

Los campos `token…` son `AssetData`: ver [resultados cifrados](../README_es.md#resultados-cifrados).

## Opciones en pantalla

| Opción | Campo del SDK | En la demo |
| --- | --- | --- |
| Ayuda previa y diagnóstico | `showPreviousTip`, `showDiagnostic` | Activados |
| Permitir galería | `allowGallery` | Activado |
| Documentos a capturar | `maxScannedDocs` | `2` |

## Dónde mirar

| Fichero | Contenido |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/onboarding/SdkData.kt) | Licencia y datos de la operación |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/onboarding/MainViewModel.kt) | Llamadas al SDK y resultados |

¿Algo falla? Mira [solución de problemas](../README_es.md#solución-de-problemas). Referencia completa: [documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
