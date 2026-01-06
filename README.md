# Sistema de Gestión de Proyectos y Tareas

Este proyecto es una implementación de una API REST para gestionar proyectos y tareas, utilizando Java 21, Spring Boot 3, y Arquitectura Hexagonal.

## Tecnologías

- **Java 21**
- **Spring Boot 3.2.1**
- **Spring Security + JWT**
- **Spring Data JPA**
- **MySQL**
- **Docker & Docker Compose**
- **Swagger / OpenAPI**
- **Frontend: HTML/JS**

## Arquitectura

El proyecto sigue los principios de **Clean Architecture** y **Arquitectura Hexagonal (Ports & Adapters)**:

- **Domain**: Contiene las entidades del negocio (`Project`, `Task`, `User`) y la lógica pura. No tiene dependencias de frameworks.
- **Application**: Contiene los casos de uso (`Service`) que orquestan la lógica de negocio.
- **Infrastructure**: Contiene los adaptadores para base de datos, controladores web, seguridad, etc.

## Requisitos Previos

- Docker y Docker Compose instalados.
- Java 21 (opcional si se ejecuta con Docker).
- Maven (opcional si se ejecuta con Docker).

## Ejecución con Docker Compose

1. En la raíz del proyecto, ejecutar:
   ```bash
   ./mvnw clean package -DskipTests
   docker-compose up --build
   ```
   *Nota: Si no tienes Java instalado localmente para compilar, puedes usar un Dockerfile multi-stage, pero para este ejemplo simple se asume que se genera el JAR primero o se configura el build en el Dockerfile (el Dockerfile actual espera el JAR ya construido o se puede ajustar).*
   
   **Para simplificar, el Dockerfile actual copia el JAR. Asegúrate de ejecutar `mvn clean package` antes.**

2. La aplicación estará disponible en `http://localhost:8080`.

## Uso de la Aplicación

### Frontend
Accede a `http://localhost:8080` en tu navegador.
1. **Registro**: Ingresa username, email y password.
2. **Login**: Ingresa username y password.
3. **Proyectos**: Crea proyectos, visualízalos y actívalos.
4. **Tareas**: Agrega tareas a los proyectos y complétalas.

### Swagger UI
La documentación de la API está disponible en:
`http://localhost:8080/swagger-ui.html`

### Credenciales de Prueba
Puedes registrar cualquier usuario nuevo desde el frontend o usar Swagger.

## Decisiones Técnicas

- **JWT**: Se utiliza para la autenticación stateless. El token debe enviarse en el header `Authorization: Bearer <token>`.
- **Base de Datos**: MySQL 8.0 ejecutándose en un contenedor.
- **Testing**: Se incluyen pruebas unitarias con JUnit 5 y Mockito para los casos de uso principales.
- **Estructura de Paquetes**: Separación clara entre `domain`, `application` e `infrastructure`.

## Endpoints Principales

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/projects`
- `GET /api/projects`
- `PATCH /api/projects/{id}/activate`
- `POST /api/projects/{projectId}/tasks`
- `PATCH /api/tasks/{id}/complete`
