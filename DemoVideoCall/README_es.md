# DemoVideoCall · Videollamada con un agente

[English version](README.md) · [Todas las demos](../README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Inicia una videollamada con un agente, con opción de compartir pantalla.

```mermaid
flowchart LR
    A["Abrir la app<br/>initSdk"] --> B["Crear<br/>newOperation"] --> C["Lanzar videollamada"] --> D["Resultado y logs<br/>en pantalla"]
```

## Ponla en marcha

|  | Fichero | Qué poner |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` y `artifactory.token`, facilitados por Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: el de la aplicación para la que se emitió la licencia |
| 3 | `SdkData.kt` | Licencia online: `apiKey`. Licencia offline: `LICENSE` y `LICENSE_ONLINE = false` |
| 4 | `SdkData.kt` | Escribe tu usuario en `CUSTOMER_ID` |

Después, ejecuta la configuración `app` en un dispositivo. Pulsa **Crear** para crear la operación y después lanza el componente.

**Licencia v4 con:** `com.facephi.videocall_component`, además de los [componentes comunes](../README_es.md#licencia).

> [!IMPORTANT]
> - El componente de vídeo necesita el repositorio JitPack. Ya está en `settings.gradle.kts`: cópialo también en tu proyecto.
> - **Stop** termina la pantalla compartida, no la llamada.

## Úsalo en tu app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:videocall_component:4.0.0")
```

**VideoCall**

```kotlin
val result = SDKController.launch(
    VideoCallController(
        VideoCallConfigurationData(customerId = customerId, email = email)
    )
)

when (result) {
    is SdkResult.Success -> result.data.sharingScreen
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

**Dejar de compartir pantalla**

```kotlin
val controller = StopVideoCallController()
controller.setOutput { state -> Log.d("APP", state.name) }
SDKController.launch(controller)
```

Inicialización y operación: [cómo funciona el SDK](../README_es.md#cómo-funciona-el-sdk).

## Qué obtienes

| Campo | Contenido |
| --- | --- |
| `sharingScreen` | El usuario está compartiendo la pantalla |
| `sessionInBackground` | La llamada sigue activa en segundo plano |

## Dónde mirar

| Fichero | Contenido |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/demovideocall/SdkData.kt) | Licencia y datos de la operación |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/demovideocall/MainViewModel.kt) | Llamadas al SDK y resultados |

¿Algo falla? Mira [solución de problemas](../README_es.md#solución-de-problemas). Referencia completa: [documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
