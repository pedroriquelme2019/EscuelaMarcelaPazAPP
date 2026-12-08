#!/bin/sh
# Levanta los 2 microservicios (Mac / Linux). Ctrl+C apaga los dos.
cd "$(dirname "$0")" || exit 1
(cd ms-usuarios && ./mvnw spring-boot:run) &
(cd ms-academico && ./mvnw spring-boot:run) &
trap 'kill 0' INT TERM
wait
