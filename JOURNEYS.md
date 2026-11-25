# Journeys · RutaLog Admin

Pruebas de interfaz en lenguaje natural para **Journeys de Android Studio** (Gemini). El agente las ejecuta en el emulador o en el celular y dice si pasan o fallan.

**Cómo crear cada una:** clic derecho en el módulo `app` → **New → Journey Test**, ponle el nombre del journey y copia los pasos y las verificaciones. Android Studio guarda el archivo `.journey.xml` en `app/src/journeysTest/`. Ejecútalas otra vez después de cada cambio grande.

Usan las cuentas de prueba del README contra la API publicada.

## Revisar el riesgo de falla

1. Abre la app y espera que termine el splash.
2. Escribe supervisor@rutalog.pe en Correo electrónico y 1234 en Contraseña.
3. Toca Ingresar.
4. Toca la tarjeta Riesgo de falla.

**Verificar:**

- Se abre la pantalla Riesgo de falla con entregas marcadas como riesgo alto, medio o bajo.
- Cada entrega muestra su probabilidad en porcentaje.

## Abrir el tablero

1. Inicia sesión con supervisor@rutalog.pe y la contraseña 1234.
2. Toca la tarjeta Tablero.
3. Toca la flecha de la izquierda para ver la semana anterior.

**Verificar:**

- El encabezado cambia a la semana anterior.
- Se muestran las tarjetas Entregas a tiempo, Entregas fallidas y Km por entrega.

