# Aplic_Movil_Didact · App Android de MPAZ PRO 2°

Proyecto Android Studio de la app (Kotlin + Jetpack Compose + MVVM). La documentación completa (funcionalidades, endpoints, arquitectura, firma y pruebas) está en el [README principal](../README.md).

## Atajos

<<<<<<< HEAD
| Comando | Qué hace |
|---|---|
| `./gradlew assembleDebug` | Compilar |
| `./gradlew testDebugUnitTest` | Pruebas unitarias |
| `./gradlew jacocoTestReport` | Pruebas + reporte de cobertura (`app/build/reports/jacoco/...`) |
| `./gradlew jacocoCoverageVerification` | Falla si la cobertura de la lógica baja de 80 % |
| `./gradlew assembleRelease` | APK firmado (`app/build/outputs/apk/release/`) |
=======
```bash
./gradlew assembleDebug                 # compilar
./gradlew testDebugUnitTest             # pruebas unitarias
./gradlew jacocoTestReport              # pruebas + reporte de cobertura (app/build/reports/jacoco/...)
./gradlew jacocoCoverageVerification    # falla si la cobertura de la lógica baja de 80%
./gradlew assembleRelease               # APK firmado (app/build/outputs/apk/release/)
```
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

En Windows se usa `gradlew.bat` en vez de `./gradlew`.

Antes de correr la app conviene levantar los microservicios (`../microservicios/iniciar-microservicios.bat`). Sin ellos la app igual funciona con los datos guardados en el teléfono.
