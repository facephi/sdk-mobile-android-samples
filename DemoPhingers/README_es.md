# DemoPhingers · Captura de huellas

[English version](README.md) · [Todas las demos](../README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Captura las huellas con la cámara, sin contacto.

```mermaid
flowchart LR
    A["Abrir la app<br/>initSdk"] --> B["Crear<br/>newOperation"] --> C["Phingers"] --> D["Resultado y logs<br/>en pantalla"]
```

## Ponla en marcha

|  | Fichero | Qué poner |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` y `artifactory.token`, facilitados por Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: el de la aplicación para la que se emitió la licencia |
| 3 | `SdkData.kt` | Licencia online: `apiKey`. Licencia offline: `LICENSE` y `LICENSE_ONLINE = false` |

Después, ejecuta la configuración `app` en un dispositivo. Pulsa **Crear** para crear la operación y después lanza el componente.

**Licencia v4 con:** `com.facephi.phingers_component`, además de los [componentes comunes](../README_es.md#licencia).

> [!IMPORTANT]
> Copia en tu proyecto la regla `pickFirsts` de `libc++_shared.so` de `app/build.gradle.kts`.

## Úsalo en tu app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:phingers_tf_component:4.0.0")
```

```kotlin
val result = SDKController.launch(
    PhingersTFController(
        PhingersConfigurationData(
            reticleOrientation = ReticleOrientation.LEFT,
            fingerFilter = FingerFilter.SLAP,
            useLiveness = true,
        )
    )
)

when (result) {
    is SdkResult.Success -> result.data.fingers
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Inicialización y operación: [cómo funciona el SDK](../README_es.md#cómo-funciona-el-sdk).

## Qué obtienes

| Campo | Contenido |
| --- | --- |
| `fingers` | Un elemento por dedo, con su imagen, su plantilla y `tokenDisplayImage` (cifrada, `AssetData`) |
| `slapImages` | Imágenes de la mano completa |
| `livenessScore` | Puntuación de la prueba de vida |

## Opciones en pantalla

| Opción | Campo del SDK | En la demo |
| --- | --- | --- |
| Ayuda previa y diagnóstico | `showPreviousTip`, `showDiagnostic` | Activados |
| Pantalla de selección de dedos | `showPreviousFingerSelector` | Desactivada |
| Liveness | `useLiveness` | Activada |
| Mano | `reticleOrientation`: `LEFT`, `RIGHT` | `LEFT` |
| Dedos a capturar | `fingerFilter`: `SLAP`, uno a uno o un solo dedo | `SLAP` |

## Dónde mirar

| Fichero | Contenido |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/demophingers/SdkData.kt) | Licencia y datos de la operación |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/demophingers/MainViewModel.kt) | Llamadas al SDK y resultados |

¿Algo falla? Mira [solución de problemas](../README_es.md#solución-de-problemas). Referencia completa: [documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
