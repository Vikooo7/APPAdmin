# RutaLog Perú · App Admin (operador y administrador)

App de la **operación** del caso 14 (proyecto final): envíos y rutas del parcial, asignación de couriers por zona y
capacidad con el **pronóstico de volumen** (ML-03), entregas fallidas, **riesgo de falla** con aviso previo al
destinatario (ML-01), liquidación a remitentes con Banco Andino, **tablero** con comparación semanal y Mi crédito.

```
App Admin (Compose · MVVM · Room) → API RutaLog (Vercel) → Neon (PostgreSQL) · Banco Andino (por la API)
```

La documentación completa está en [app/src/main/java/com/example/rutalogadmin/README.md](app/src/main/java/com/example/rutalogadmin/README.md).

## Arquitectura

Patrón **MVVM** con una sola fuente de verdad local: la pantalla observa al ViewModel, el ViewModel pide los datos al repositorio y el repositorio decide si lee de **Room** (sin conexión) o de la **API** (Retrofit). Lo que se registra sin señal queda en una cola con `uuidOperacion` y **WorkManager** lo envía al volver la conexión; el servidor no lo registra dos veces.

```mermaid
flowchart LR
  UI["ui/screens<br>(Jetpack Compose)"] --> VM["viewmodel<br>(StateFlow)"]
  VM --> REPO["data/repository"]
  REPO --> ROOM[("data/local<br>Room + cola de operaciones")]
  REPO --> API["data/remote<br>Retrofit"]
  W["worker<br>WorkManager"] --> REPO
  API -->|HTTPS + JWT| VERCEL["API RutaLog<br>(Vercel)"]
  VERCEL --> NEON[("Neon<br>PostgreSQL")]
  VERCEL --> BANCO["Banco Andino<br>/banco"]
  VERCEL -->|push| FCM["Firebase<br>Cloud Messaging"]
```

| Capa | Carpeta | Ejemplo |
|---|---|---|
| Pantallas | `ui/screens` | Inicio ("Requiere atención"), `AsignacionScreen.kt`, Riesgo de falla, Tablero, `PagosScreens.kt` (liquidaciones), `PersonalScreen.kt` |
| ViewModel | `viewmodel` | `PersonalViewModel.kt` y uno por pantalla |
| Repositorio | `data/repository` | Envíos con cola sin conexión, pagos, riesgo, personal |
| Local / Remoto | `data/local`, `data/remote` | Room y Retrofit (`ApiService.kt`) |
| Dependencias | `di/AppContainer.kt` | Creadas a mano, sin Hilt |

**Roles:** con la misma app entran el **operador** (`supervisor@`) y el **administrador** (`operador@`). Solo el administrador aprueba liquidaciones, ve Mi crédito y gestiona operadores y administradores; el operador gestiona couriers. La API vuelve a comprobar el rol en cada petición.

## Capturas

| Inicio del administrador | Asignar con pronóstico (ML-03) | Riesgo de falla (ML-01) | Tablero semanal |
|---|---|---|---|
| <img src="docs/capturas/36-admin-inicio-administrador.jpg" width="200"> | <img src="docs/capturas/55-asignar-pronostico.jpg" width="200"> | <img src="docs/capturas/51-riesgo-arriba.jpg" width="200"> | <img src="docs/capturas/58-tablero-arriba.jpg" width="200"> |

> Capturas de las pruebas en celular (18/11/2026), antes del rediseño visual final; el flujo es el mismo.

## Cómo ejecutarla

**Instalar (lo más rápido):** descargar `RutaLog-Admin.apk` desde **Releases** (columna derecha de esta página) en
un celular con Android 10 o superior, permitir "instalar apps de origen desconocido" y abrirla. Con este APK funciona
todo, incluido **Entrar con Google** (solo para cuentas que ya existen).

**O compilarla:** abrir esta carpeta en Android Studio y pulsar **Run**. Antes, copiar `app/google-services.json` (proyecto Firebase `rutalog-peru`): **no se sube a GitHub** porque contiene la clave del proyecto Firebase; se descarga en la consola de Firebase → Configuración del proyecto → Tus apps, o se pide al autor. Los APK de Releases ya lo traen, así que para instalar y probar no hace falta. En un APK compilado en otra PC, *Entrar con Google* necesita que la huella
SHA-1 de esa PC se registre en Firebase; el ingreso con correo y clave funciona siempre.

La app usa la API publicada (`https://app-api-rutalog.vercel.app`): no hace falta levantar ningún servidor.

## Cuentas de prueba

| App | Usuario | Clave | Rol |
|---|---|---|---|
| Admin | `supervisor@rutalog.pe` | `1234` | Operador |
| Admin | `operador@rutalog.pe` | `1234` | Administrador (aprueba liquidaciones, Mi crédito) |
| Cliente | `cliente@rutalog.pe`, `cliente2@rutalog.pe` | `1234` | Remitentes |
| Courier | `courier1@rutalog.pe` … `courier10@rutalog.pe` | `1234` | Couriers |
| Billetera Banco Andino | `andina`, `cliente1` | `banco2026` | Remitente y destinatario |
| Web del comité | `https://app-api-rutalog.vercel.app/banco/comite` | `comite2026` | Aprueba o rechaza Mi crédito |

## Repositorios del proyecto

`APPApi` (API, núcleo de Banco Andino, notebook de ML y Power BI) · `APPCliente` · `APPAdmin` · `AppCourier` ·
`BancoAndino` (billetera).
