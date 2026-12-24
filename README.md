# MetaFija

Aplicación móvil Android minimalista en modo oscuro para controlar metas de ahorro y compra de artículos o proyectos, construida con **Kotlin**, **Jetpack Compose** y **Room (SQLite)**.

## Características principales
- **2 pantallas minimalistas en modo oscuro** (`#0E0F12`, `#181A20`, `#2DD4BF`).
- **Metas individuales y compuestas (sub-metas):** agrupa varios artículos dentro de una meta principal con cálculo automático del progreso y faltante.
- **Monedas soportadas:** `USD`, `USDT` y `BCV`.
- **Tasa BCV manual editable** almacenada localmente en Room sin depender de internet.
- **Prioridad y filtros combinables:** filtra por categoría (`Electrónica`, `Informática`, `Carro`, `Casa`, `Otros`) y prioridad (`Alta`, `Media`, `Baja`).
- **Tiempo límite opcional:** fecha objetivo con contador de días restantes o modo *Sin límite*.
- **Foto o ícono minimalista:** soporta imágenes desde la galería local o íconos vectoriales por categoría.
- **Abono rápido (`+ Abonar`):** suma dinero a cualquier meta o sub-meta y guarda el registro en `contributions`.

## Stack técnico
- **Lenguaje:** Kotlin 2.0
- **UI:** Jetpack Compose + Material 3 + Navigation Compose
- **Arquitectura:** MVVM (`ViewModel` + `StateFlow`) + Repositorio
- **Persistencia:** Room (SQLite) con KSP (`goals`, `sub_goals`, `contributions`, `app_settings`)
- **Imágenes:** Coil Compose

## Compilar localmente
```bash
gradle assembleDebug testDebugUnitTest
```
El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.
