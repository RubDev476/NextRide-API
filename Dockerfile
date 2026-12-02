# ==============================================================================
# Dockerfile multi-etapa (multi-stage build) para construir y ejecutar NextRide API.
# Usar dos etapas reduce drásticamente el tamaño final de la imagen: la primera
# tiene Maven y el JDK completo para compilar; la segunda solo incluye el JRE.
# ==============================================================================

# Etapa 1 (compilación): parte de una imagen oficial con Maven 3.9 y JDK 25 (Eclipse Temurin)
# y la nombra "builder" para poder copiar archivos desde ella en la siguiente etapa.
FROM maven:3.9-eclipse-temurin-25 AS builder
# Establece /app como directorio de trabajo dentro del contenedor de compilación.
WORKDIR /app

# Copia únicamente el archivo pom.xml al directorio actual (/app) antes del código fuente.
# Esto aprovecha la caché de capas de Docker: si pom.xml no cambia, las dependencias no se descargan de nuevo.
COPY pom.xml .
# Descarga todas las dependencias de Maven (-B modo batch sin interacción, -q modo silencioso)
# para dejarlas cacheadas en esta capa de la imagen.
RUN mvn -B -q dependency:go-offline

# Copia todo el código fuente del proyecto (carpeta src) hacia /app/src en el contenedor.
COPY src ./src
# Compila y empaqueta la aplicación en un archivo .jar ejecutable dentro de /app/target/,
# omitiendo la ejecución de tests (-DskipTests) para acelerar el build de la imagen.
RUN mvn -B -q clean package -DskipTests

# Etapa 2 (ejecución): parte de una imagen ligera que solo contiene el entorno de ejecución (JRE 25),
# sin herramientas de compilación ni Maven, lo que mejora la seguridad y reduce el peso.
FROM eclipse-temurin:25-jre
# Establece /app como directorio de trabajo en la imagen final.
WORKDIR /app

# Crea un grupo de sistema (appgroup) y un usuario sin privilegios de root (appuser)
# para ejecutar la aplicación siguiendo buenas prácticas de seguridad en contenedores.
RUN groupadd --system appgroup && useradd --system --gid appgroup appuser

# Copia el archivo .jar generado en la etapa "builder" hacia /app/app.jar en la imagen final.
COPY --from=builder /app/target/*.jar app.jar
# Cambia el propietario del archivo app.jar al usuario y grupo sin privilegios recién creados.
RUN chown appuser:appgroup app.jar

# Indica a Docker que todos los comandos posteriores (incluido el arranque) se ejecuten como appuser y no como root.
USER appuser

# Documenta que el contenedor escuchará conexiones en el puerto TCP 8080 (puerto por defecto de Spring Boot).
EXPOSE 8080

# Comando principal que arranca el contenedor: ejecuta la JVM con soporte para límites de memoria de contenedores
# (-XX:+UseContainerSupport), asigna hasta el 75% de la RAM disponible del contenedor al heap (-XX:MaxRAMPercentage=75.0)
# y lanza el archivo ejecutable /app/app.jar.
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
