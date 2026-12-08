@echo off
REM Levanta los 2 microservicios en ventanas separadas (necesita Java 17 o superior).
REM La primera vez se demora unos minutos porque Maven descarga las dependencias.
cd /d "%~dp0"

REM Si no hay JAVA_HOME se usa el Java que trae Android Studio
if "%JAVA_HOME%"=="" if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
if "%JAVA_HOME%"=="" (
    echo No se encontro Java. Instala el JDK 17 o configura JAVA_HOME. Revisa microservicios\README.md
    pause
    exit /b 1
)
echo Usando Java de: %JAVA_HOME%

start "ms-usuarios (8081)" cmd /k "cd /d ms-usuarios && mvnw.cmd spring-boot:run"
start "ms-academico (8082)" cmd /k "cd /d ms-academico && mvnw.cmd spring-boot:run"

echo.
echo Se abrieron 2 ventanas. Cuando digan "Started ..." ya estan listos:
echo   ms-usuarios  -^> http://localhost:8081/swagger-ui.html
echo   ms-academico -^> http://localhost:8082/swagger-ui.html
echo Para apagarlos cierra esas ventanas (o Ctrl+C en cada una).
pause
