# DemoSelphID · Captura de documentos

[English version](README.md) · [Todas las demos](../README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Captura un documento de identidad y obtiene sus imágenes y sus datos, cifrados.

```mermaid
flowchart LR
    A["Abrir la app<br/>initSdk"] --> B["Crear<br/>newOperation"] --> C["SelphID"] --> D["Resultado y logs<br/>en pantalla"]
```

## Ponla en marcha

|  | Fichero | Qué poner |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` y `artifactory.token`, facilitados por Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: el de la aplicación para la que se emitió la licencia |
| 3 | `SdkData.kt` | Licencia online: `apiKey`. Licencia offline: `LICENSE` y `LICENSE_ONLINE = false` |

Después, ejecuta la configuración `app` en un dispositivo. Pulsa **Crear** para crear la operación y después lanza el componente.

**Licencia v4 con:** `com.facephi.selphid_component`, además de los [componentes comunes](../README_es.md#licencia).

> [!IMPORTANT]
> - SelphID necesita además `consumedBySDK = true` en la licencia. Si falta, devuelve `SPD_302`.
> - Los lectores de documento (**extractores**) son librerías aparte: añádelos como dependencia y pásalos en `extractors`.

## Úsalo en tu app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:selphid_component:4.0.0")
implementation("com.facephi.selphid.extractorv3:extractorv3:1.6.5")
implementation("com.facephi.selphid.extractorv1:extractorv1:1.6.1")
```

```kotlin
val result = SDKController.launch(
    SelphIDController(
        componentData = SelphIDConfigurationData(
            extractionTimeout = SelphIDTimeout.LONG.milliseconds,
            extractionConfiguration = SelphIDExtractionConfiguration(
                captureMode = SelphIDCaptureMode.Standard,
            ),
        ),
        extractors = listOf(DocumentExtractorV3(), DocumentExtractorV1()),
    )
)

when (result) {
    is SdkResult.Success -> result.data.tokenOcr
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Inicialización y operación: [cómo funciona el SDK](../README_es.md#cómo-funciona-el-sdk).

## Qué obtienes

| Campo | Contenido |
| --- | --- |
| `tokenImages` | `frontDocument`, `backDocument`, `face` y `signature` |
| `tokenOcr` | Datos leídos del documento |

Los campos `token…` son `AssetData`: ver [resultados cifrados](../README_es.md#resultados-cifrados).

## Opciones en pantalla

| Opción | Campo del SDK | En la demo |
| --- | --- | --- |
| Ayuda previa, tutorial y diagnóstico | `showPreviousTip`, `showTutorial`, `showDiagnostic` | Activados |
| Selector de documento | `documentSelector` | Activado, con `ES` preseleccionado |
| Resultado tras la captura | `showResultAfterCapture` | Activado |
| Tipo de documento | `documentTypes` | `ALL` |
| Modo de captura | `captureMode`: `Standard`, `Front`, `Mrz`, `StepSide` | `Standard` (dos caras) |
| Máximo de intentos | `maxAttempts` (`0` = ∞) | `3` |

## Dónde mirar

| Fichero | Contenido |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/onboarding/SdkData.kt) | Licencia y datos de la operación |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/onboarding/MainViewModel.kt) | Llamadas al SDK y resultados |

¿Algo falla? Mira [solución de problemas](../README_es.md#solución-de-problemas). Referencia completa: [documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
