# Explicación del Funcionamiento de la Aplicación

## Descripción general

**ConvertidorApp** es una aplicación móvil para Android desarrollada en **Kotlin** con
**Jetpack Compose**, que permite convertir una cantidad en dólares estadounidenses (USD)
a cuatro monedas de la región centroamericana y México:

- Quetzal guatemalteco (GTQ)
- Lempira hondureño (HNL)
- Córdoba nicaragüense (NIO)
- Peso mexicano (MXN)

La aplicación obtiene el tipo de cambio **en tiempo real** consultando una API en internet,
por lo que los resultados reflejan las tasas actualizadas del día.

## API utilizada

Se utiliza **ExchangeRate-API**, a través de su endpoint gratuito y sin clave de acceso:

```
https://open.er-api.com/v6/latest/USD
```

Esta API devuelve, en formato JSON, las tasas de cambio de todas las monedas tomando el
dólar (USD) como base. La aplicación toma de esa respuesta únicamente la tasa de la moneda
seleccionada por el usuario.

## Cómo funciona, paso a paso

1. **Ingreso del monto:** el usuario escribe la cantidad en dólares en un campo de texto
   con teclado numérico.
2. **Selección de moneda:** mediante un menú desplegable elige la moneda destino
   (GTQ, HNL, NIO o MXN).
3. **Conversión:** al pulsar el botón **"Convertir"**, la aplicación:
   - **Valida** que el campo no esté vacío y que el valor sea un número válido mayor que cero.
   - Muestra un **indicador de carga** mientras consulta la API.
   - Realiza la petición HTTP a ExchangeRate-API usando **Retrofit**.
   - Calcula el resultado con la fórmula `monto en USD × tasa de la moneda`.
   - Muestra el resultado en pantalla con el símbolo correspondiente (ej. `Q 778.00`).
4. **Manejo de errores:** si no hay conexión a internet se muestra *"Sin conexión a
   internet"*; si la API no responde correctamente se muestra *"Error al obtener el tipo
   de cambio"*; y si el monto es inválido se indica al usuario que corrija el dato.

## Arquitectura y tecnologías

La app sigue el patrón **MVVM (Model–View–ViewModel)**, que separa la lógica de la interfaz:

- **Interfaz (View):** construida 100% con **Jetpack Compose** y componentes de
  **Material 3** (`OutlinedTextField`, `ExposedDropdownMenuBox`, `Button`, `Card`).
- **Lógica de estado (ViewModel):** un `ConverterViewModel` administra el estado de la
  pantalla con **StateFlow**. La UI observa ese estado y se redibuja automáticamente ante
  cualquier cambio (monto, moneda, resultado, carga o error).
- **Capa de datos (Model):** clases que definen la conexión a la API:
  - `ExchangeApi` — interfaz Retrofit con el endpoint.
  - `RetrofitClient` — cliente de red configurado con la URL base y el conversor JSON (Gson).
  - `ExchangeResponse` — modelo de datos que representa la respuesta de la API.
  - `Currency` — enumeración con las cuatro monedas disponibles.

**Tecnologías principales:** Kotlin, Jetpack Compose, Material 3, Retrofit + Gson
(consumo de API), Coroutines (peticiones asíncronas) y ViewModel + StateFlow (manejo de estado).

## Estructura del proyecto

```
app/src/main/java/com/turnoapp/convertidorapp/
├── MainActivity.kt                 # Punto de entrada; muestra ConverterScreen
├── data/
│   ├── Currency.kt                 # Enum de monedas destino (código, nombre, símbolo)
│   ├── api/
│   │   ├── ExchangeApi.kt          # Interfaz Retrofit (endpoint GET v6/latest/USD)
│   │   └── RetrofitClient.kt       # Cliente Retrofit (URL base + Gson)
│   └── model/
│       └── ExchangeResponse.kt     # Modelo de la respuesta JSON de la API
└── ui/
    ├── ConverterViewModel.kt       # Estado, validación y lógica de conversión
    └── ConverterScreen.kt          # Interfaz en Jetpack Compose
```
