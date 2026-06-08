# feature:vehicle — Grupo DevPulse

**Responsable:** Wash (Confirmación de vehículo + lógica de sesión)

## Qué implementamos
El módulo de `vehicle` es responsable de mostrar la pantalla de confirmación del camión activo asignado al chofer tras iniciar sesión. Permite verificar la patente y la categoría del vehículo, asociar el camión confirmado a la sesión del viaje activo, o bien cerrar la sesión si la información es incorrecta.

### Características clave:
1. **Lógica de Estado Robusta (`VehicleUiState`)**:
   - `Loading`: Pantalla de carga mientras se obtienen los datos de la sesión.
   - `Content`: Muestra la patente del camión, su tipo/categoría, e indica si existe un viaje en progreso.
   - `Error`: Pantalla de error cuando no se encuentra información del vehículo (los campos del camión están vacíos o la sesión es nula).
2. **Asociación del Camión al Viaje Activo (`TripRepository.associateTruck`)**:
   - Para no alterar los contratos del módulo `:core`, implementamos la asociación mediante una función de extensión sobre `TripRepository` y un registro en memoria thread-safe (`AssociatedTruckRegistry`).
3. **Prevención de Doble Navegación**:
   - Bloqueo por bandera (`isConfirming`) que deshabilita el botón de confirmación en la UI mientras se procesa la asociación del vehículo para evitar múltiples clicks.
4. **Diseño de Interfaz Premium (Material 3)**:
   - Uso de un círculo con degradado para el icono del camión.
   - Representación visual realista e inmersiva de la placa de patente (tarjeta amarilla con marco negro y tipografía monoespaciada en negrita con espaciado amplio).
   - Botón de confirmación prominente de 56dp de alto apto para operaciones rápidas o uso con guantes.

---

## Decisiones técnicas
- **Diseño Desacoplado**: Se consumen las interfaces de `:core:domain` y `:core:model` de manera estricta. Ningún módulo externo es referenciado directamente.
- **Mecanismo de Extensión de Repositorio**: Debido a la restricción de no modificar el módulo `:core:domain`, la asociación de camiones se diseñó como una función de extensión Kotlin delegada a un registro estático en memoria. Esto asegura un desacoplamiento perfecto y permite escribir pruebas unitarias robustas en aislamiento.
- **Higiene de UI**: Toda la lógica de negocio y mapeo de estados fluye a través del `VehicleViewModel`. La UI (`VehicleScreen`) es puramente declarativa y reactiva al `StateFlow<VehicleUiState>`.

---

## Contratos
- **Consume**:
  - `SessionRepository` (de `:core:domain`) para leer y observar la sesión activa del conductor.
  - `TripRepository` (de `:core:domain`) para validar si hay un viaje activo y guardar la confirmación del vehículo.
- **Expone**:
  - `VehicleScreen` (Composable principal expuesto al cargador de navegación).
  - `VehicleModule` (para el registro de inyección de dependencias manual).

---

## Cómo correr y probar (en aislado)

### Pruebas Unitarias locales (JVM):
```bash
./gradlew :feature:vehicle:test
```

### Previsualización en Compose (Previews):
El archivo `VehicleScreen.kt` incluye dos previews en Compose configuradas con `AppTheme` y datos simulados de ejemplo (`SampleData`), lo que permite renderizar y depurar la interfaz gráfica en modo aislado directamente en Android Studio:
- `VehicleContentPreview`: Visualiza la pantalla con datos de un vehículo válido.
- `VehicleErrorPreview`: Visualiza el estado de error cuando no hay información del vehículo.
