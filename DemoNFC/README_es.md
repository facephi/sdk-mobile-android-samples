# DemoNFC · Lectura del chip NFC

[English version](README.md) · [Todas las demos](../README_es.md)

![SDK 4.0.0](https://img.shields.io/badge/Facephi_SDK-4.0.0-3167FC) ![minSdk 24](https://img.shields.io/badge/minSdk-24-0F8837) ![compileSdk 36](https://img.shields.io/badge/compileSdk-36-0F8837)

Acepta los términos y condiciones, introduce los datos del documento y lee su chip NFC.

```mermaid
flowchart LR
    A["Abrir la app<br/>initSdk + newOperation"] --> B["Aceptar términos"] --> C["Introducir datos"] --> D["Leer chip"] --> E["Resultado y logs<br/>en pantalla"]
```

## Ponla en marcha

|  | Fichero | Qué poner |
| --- | --- | --- |
| 1 | `local.properties` | `artifactory.user` y `artifactory.token`, facilitados por Facephi |
| 2 | `app/build.gradle.kts` | `applicationId`: el de la aplicación para la que se emitió la licencia |
| 3 | `SdkData.kt` | Licencia online: `apiKey`. Licencia offline: `LICENSE` y `LICENSE_ONLINE = false` |

Después, ejecuta la configuración `app` en un dispositivo. El SDK se inicializa y crea la operación al abrir la app.

**Licencia v4 con:** `com.facephi.nfc_component`, además de los [componentes comunes](../README_es.md#licencia).

> [!IMPORTANT]
> - Necesitas un **dispositivo físico con NFC** y un documento con chip.
> - El número y las fechas son la clave del chip: si no coinciden con los del documento, la lectura falla.
> - Copia en tu proyecto las exclusiones de `bouncycastle` y la regla `pickFirsts` de `app/build.gradle.kts`.

## Úsalo en tu app

```kotlin
implementation("com.facephi.androidsdk:sdk:4.0.0")
implementation("com.facephi.androidsdk:nfc_component:4.0.0")
implementation("com.facephi.androidsdk:terms_conditions_component:4.0.0")
```

```kotlin
val result = SDKController.launch(
    NfcController(
        componentData = NfcConfigurationData(
            documentNumber = documentNumber,
            birthDate = "01/01/1990",      // dd/MM/yyyy
            expirationDate = "01/01/2030", // dd/MM/yyyy
        ),
        state = { state -> Log.d("APP", state.name) },
    )
)

when (result) {
    is SdkResult.Success -> result.data.nfcPersonalInformation
    is SdkResult.Error -> Log.e("APP", "${result.error.code} ${result.error.reason}")
}
```

Inicialización y operación: [cómo funciona el SDK](../README_es.md#cómo-funciona-el-sdk).

## Qué obtienes

| Campo | Contenido |
| --- | --- |
| `nfcPersonalInformation` | Datos personales |
| `nfcDocumentInformation` | Datos del documento |
| `nfcImages` | Cara y firma |
| `nfcValidations` | Validaciones de seguridad del chip |
| `tokenOcr` | Datos del documento, cifrados (`AssetData`) |

Los campos `token…` son `AssetData`: ver [resultados cifrados](../README_es.md#resultados-cifrados).

## Opciones en pantalla

| Opción | Campo del SDK | En la demo |
| --- | --- | --- |
| Tipo de documento | `documentType`: `ID_CARD`, `PASSPORT`, `FOREIGN_CARD` | `ID_CARD` |
| Ayuda previa, tutorial y diagnóstico | `showPreviousTip`, `showTutorial`, `showDiagnostic` | Activados |
| Extraer cara y firma | `extractFacialImage`, `extractSignatureImage` | Activados |
| Vista de progreso | `readingProgressStyle`: `DOTS`, `PERCENTAGE` | `DOTS` |
| Máximo de intentos | `maxAttempts` (`0` = ∞) | `3` |

## Dónde mirar

| Fichero | Contenido |
| --- | --- |
| [`SdkData.kt`](app/src/main/java/com/facephi/demonfc/SdkData.kt) | Licencia y datos de la operación |
| [`MainViewModel.kt`](app/src/main/java/com/facephi/demonfc/MainViewModel.kt) | Llamadas al SDK y resultados |

¿Algo falla? Mira [solución de problemas](../README_es.md#solución-de-problemas). Referencia completa: [documentación del SDK](https://docs.facephi.com/sdks/sdk-mobile/android-sdk).
