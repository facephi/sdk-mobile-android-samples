# DemoSelphi · Captura facial

[English version](README.md) · [Todas las demos](../README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Hace un selfie con prueba de vida y obtiene la imagen y la plantilla facial cifradas.

```mermaid
flowchart LR
    A["Abrir la app<br/>initSdk"] --> B["Crear<br/>newOperation"] --> C["Selphi"] --> D["Resultado y logs<br/>en pantalla"]
```

## Ponla en marcha

|  | Fichero | Qué poner |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` y `artifactory.token`, facilitados por Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: el de la aplicación para la que se emitió la licencia |
| 3 | `SdkData.kt` | Licencia online: `apiKey`. Licencia offline: `LICENSE` y `LICENSE_ONLINE = false` |

Después, ejecuta la configuración `app` en un dispositivo. Pulsa **Crear** para crear la operación y después lanza el componente.

**Licencia v4 con:** `com.facephi.selphi_component`, además de los [componentes comunes](../README_es.md#licencia).

## Úsalo en tu app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:selphi_component:4.0.0")
```

```kotlin
val result = SDKController.launch(
    SelphiController(
        SelphiConfigurationData(
            livenessMode = SelphiLivenessMode.Passive,
            maxAttempts = 3,
        )
    )
)

when (result) {
    is SdkResult.Success -> result.data.tokenBestImage
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Inicialización y operación: [cómo funciona el SDK](../README_es.md#cómo-funciona-el-sdk).

## Qué obtienes

| Campo | Contenido |
| --- | --- |
| `tokenBestImage` | Mejor imagen de la cara |
| `tokenTemplateRaw` | Plantilla facial |
| `tokenIad` | Datos de IAD. `null` si la IAD está desactivada |

Los campos `token…` son `AssetData`: ver [resultados cifrados](../README_es.md#resultados-cifrados).

## Opciones en pantalla

| Opción | Campo del SDK | En la demo |
| --- | --- | --- |
| Ayuda previa, tutorial y diagnóstico | `showPreviousTip`, `showTutorial`, `showDiagnostic` | Activados |
| Cámara | `cameraPreferred` | `FRONT` |
| Prueba de vida | `livenessMode`: `Passive`, `None`, `NoneStabilized`, `Move` | `Passive` |
| Máximo de intentos | `maxAttempts` (`0` = ∞) | `3` |
| Detección de ataques de inyección (IAD) | `iadConfiguration` | Desactivada |

## Dónde mirar

| Fichero | Contenido |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/onboarding/SdkData.kt) | Licencia y datos de la operación |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/onboarding/MainViewModel.kt) | Llamadas al SDK y resultados |

¿Algo falla? Mira [solución de problemas](../README_es.md#solución-de-problemas). Referencia completa: [documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
