# Usar una imagen base ligera con Java 21 (JRE es suficiente para ejecutar, no necesitamos el JDK completo)
FROM eclipse-temurin:21-jre-alpine

# Establecer el directorio de trabajo dentro del contenedor
WORKDIR /app

# Crear un usuario no root por motivos de seguridad
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copiar el archivo JAR compilado al contenedor
COPY target/*.jar app.jar

# Exponer el puerto definido en application.properties
EXPOSE 8080

# Comando para ejecutar el microservicio
ENTRYPOINT ["java", "-jar", "app.jar"]
