# feature:connectivity — Grupo DevPulse

**Responsable:** Gisela (Monitor de conectividad en tiempo real)

## Qué implementamos
El módulo de `connectivity` es responsable de monitorear en tiempo real el estado de la conexión a internet del dispositivo Android. Expone la información de conectividad mediante flujos reactivos (`Flow`) que pueden ser observados tanto por componentes de interfaz de usuario como por trabajadores en segundo plano (como el `SyncWorker` de Yuri).

### Características clave:
1. **Detección en tiempo real con `callbackFlow`**:
   - Registra un `NetworkCallback` usando `ConnectivityManager` del sistema para escuchar eventos de cambio de red de manera reactiva y segura.
2. **Exposición de Estado Inicial**:
   - Al suscribirse, el flujo emite inmediatamente el estado actual de la red consultando activamente las capacidades activas (`getNetworkCapabilities`), garantizando que los colectores no se queden sin información inicial.
3. **Multicasting con `StateFlow`**:
   - Para evitar registrar múltiples callbacks del sistema (lo cual causaría fugas de memoria y sobrecarga), el flujo se comparte usando `stateIn` con una política `SharingStarted.WhileSubscribed(5000)`.
4. **Liberación de recursos**:
   - Al cancelar la recolección del flujo, `awaitClose` asegura que el callback del sistema se remueva correctamente de manera automática.
5. **[Bonus] Detalle de Red (`NetworkStatus`)**:
   - Se implementó la interfaz sellada `NetworkStatus` con subtipos `Wifi`, `Cellular` y `Offline` para proporcionar mayor granularidad sobre el tipo de transporte utilizado.

---

## Decisiones técnicas
- **`callbackFlow` vs `LiveData`**: Se prefirió `callbackFlow` ya que está integrado de forma nativa con las corrutinas de Kotlin y no tiene dependencias de arquitectura de UI (como `LifecycleOwner`), lo cual permite su ejecución dentro de contextos sin UI (como el `SyncWorker` en background).
- **Multicasting con `WhileSubscribed`**: Usar `WhileSubscribed(5000)` permite suspender el callback de red 5 segundos después de que el último suscriptor se desconecta, ahorrando batería y CPU.
- **Compatibilidad API 26 (Android 8.0)**: Se evitó el uso de métodos deprecated como `activeNetworkInfo` (obsoleto en API 29) utilizando la combinación recomendada de `activeNetwork` y `getNetworkCapabilities`. Tampoco se usó `registerDefaultNetworkCallback` (que requiere API 28) sino `registerNetworkCallback` pasándole un filtro por capacidades de internet.

---

## Contratos
- **Consume**:
  - `ConnectivityManager` del sistema de Android.
- **Expone**:
  - `ConnectivityMonitor` (de `:core:domain`) para que el resto de la aplicación consulte el estado de la red.
  - `ConnectivityModule` (manual DI registry para proveer la instancia singleton).
  - `NetworkStatus` (estado de red con información de transporte).

---

## Cómo correr y probar (en aislado)

### Pruebas Unitarias locales (JVM):
```bash
./gradlew :feature:connectivity:test
```

Las pruebas unitarias cubren:
- Emisión inmediata del estado inicial.
- Secuencia de transición `offline` -> `online` -> `offline` verificada con **Turbine**.
- Verificación de desregistro automático de callbacks al cancelar la recolección del flujo para prevenir fugas de memoria (testeando el conteo de suscriptores).
