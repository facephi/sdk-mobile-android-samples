# DemoVideoId · Video-identificación

[English version](README.md) · [Todas las demos](../README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Graba un vídeo del usuario mostrando la cara y las dos caras del documento.

```mermaid
flowchart LR
    A["Abrir la app<br/>initSdk"] --> B["Crear<br/>newOperation"] --> C["VideoID"] --> D["Resultado y logs<br/>en pantalla"]
```

## Ponla en marcha

|  | Fichero | Qué poner |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` y `artifactory.token`, facilitados por Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: el de la aplicación para la que se emitió la licencia |
| 3 | `SdkData.kt` | Licencia online: `apiKey`. Licencia offline: `LICENSE` y `LICENSE_ONLINE = false` |
| 4 | `SdkData.kt` | Escribe tu usuario en `CUSTOMER_ID` |

Después, ejecuta la configuración `app` en un dispositivo. Pulsa **Crear** para crear la operación y después lanza el componente.

**Licencia v4 con:** `com.facephi.video_id_component`, además de los [componentes comunes](../README_es.md#licencia).

> [!IMPORTANT]
> El componente de vídeo necesita el repositorio JitPack. Ya está en `settings.gradle.kts`: cópialo también en tu proyecto.

## Úsalo en tu app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:video_id_component:4.0.0")
```

```kotlin
val result = SDKController.launch(
    VideoIdController(
        VideoIdConfigurationData(
            mode = VideoIdMode.FACE_DOCUMENT_FRONT_BACK,
            customerId = customerId,
            sectionTimeout = 20000,
        )
    )
)

when (result) {
    is SdkResult.Success -> result.data.personalData
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Inicialización y operación: [cómo funciona el SDK](../README_es.md#cómo-funciona-el-sdk).

## Qué obtienes

| Campo | Contenido |
| --- | --- |
| `personalData`, `ocrMap` | Datos leídos del documento |
| `faceImage` | Imagen de la cara |
| `frontDocumentData`, `backDocumentData` | Datos de cada cara del documento |
| `operationId`, `status` | Operación de vídeo y su estado final |

## Opciones en pantalla

| Opción | Campo del SDK | En la demo |
| --- | --- | --- |
| Detección automática de la cara | `autoFaceDetection` | Activada |

## Dónde mirar

| Fichero | Contenido |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/demovideoid/SdkData.kt) | Licencia y datos de la operación |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/demovideoid/MainViewModel.kt) | Llamadas al SDK y resultados |

¿Algo falla? Mira [solución de problemas](../README_es.md#solución-de-problemas). Referencia completa: [documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
