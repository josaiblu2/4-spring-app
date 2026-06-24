# Skills disponibles

## Registro

- Nombre: `spring-boot-best-practices`.
- Ubicacion: `.agents/skills/spring-boot-best-practices/SKILL.md`.
- Proposito: crear y modificar aplicaciones Spring Boot o Spring Web aplicando las convenciones definidas por el skill.

## Reglas de uso

- Leer y aplicar `spring-boot-best-practices` antes de crear un proyecto, API REST o monolito con Spring Boot/Spring Web.
- Usar el skill al crear, agregar, revisar o modificar entidades/modelos, DTO, mappers, repositorios, servicios o controladores Spring.
- Usar el skill para configuracion Maven, dependencias, validacion, Spring Data JPA, Thymeleaf y estructura por capas.
- Considerar obligatorias las reglas del skill durante toda la tarea, salvo que una instruccion explicita del usuario indique lo contrario.

# Estado actual del proyecto

## Stack

- Java 25.
- Spring Boot 4.1.0.
- Maven Wrapper como unica forma recomendada de ejecutar Maven.
- Aplicacion MVC con Thymeleaf, Spring Web MVC, Validation, Spring Data JPA, H2, Actuator y Spring Security.
- Base de datos de desarrollo: H2 en memoria, configurada en `src/main/resources/application.properties`.

## Estructura

- Package base: `com.andres.course.codex.springboot.app4springapp.app`.
- Capas principales:
  - `models`: entidades JPA y enums.
  - `dtos`: records para formularios y filtros.
  - `mappers`: conversion entre formularios y entidades.
  - `repositories`: interfaces Spring Data JPA.
  - `services`: reglas de negocio, transacciones y alcance por usuario autenticado.
  - `controllers`: rutas MVC y delegacion a servicios.
  - `security`: configuracion y servicios de autenticacion.
- Vistas Thymeleaf:
  - Layout base: `templates/layouts/base.html`.
  - Fragmentos compartidos: `templates/fragments/`.
  - Login: `templates/auth/login.html`.
  - Transacciones: `templates/transactions/`.

## Dominio implementado

- `User` representa usuarios convencionales con:
  - `id`
  - `fullname`
  - `password`
  - `email`
  - `role`
  - `createdAt`
  - `updatedAt`
- `UserRole` contiene el rol `USER`.
- `Transaction` pertenece obligatoriamente a un `User` mediante `user_id`.
- Cada usuario autenticado ve y modifica solo sus propias transacciones.
- Las consultas, busquedas, ediciones y borrados de transacciones deben mantenerse filtradas por el usuario actual.

## Seguridad

- Login por email/password con Spring Security.
- Ruta de login: `/login`.
- Logout via `POST /logout`.
- Ruta raiz `/` redirige a `/transactions`.
- Las rutas de la aplicacion requieren rol `USER`, salvo recursos publicos y login.
- H2 console esta permitida para desarrollo.
- La autenticacion se carga desde base de datos con `DatabaseUserDetailsService`.
- El usuario actual se resuelve con `AuthenticatedUserService`.
- No exponer `password`, `createdAt` ni `updatedAt` en DTOs o vistas salvo que el usuario lo pida explicitamente y sea seguro hacerlo.

## Datos demo

- `src/main/resources/data.sql` crea usuarios y transacciones demo.
- Usuarios demo:
  - `andres@example.com` / `password`
  - `maria@example.com` / `password`
- Las contrasenas demo estan almacenadas con prefijo `{bcrypt}`.

## Comandos

- Ejecutar pruebas:

```powershell
.\mvnw.cmd test
```

- Iniciar la aplicacion:

```powershell
.\mvnw.cmd -DskipTests spring-boot:run
```

## Reglas de mantenimiento

- Mantener controladores delgados; la autorizacion por propietario debe resolverse en servicios/repositorios, no en las vistas.
- No usar repositorios directamente desde controladores.
- No exponer entidades JPA como contrato HTTP si se agregan endpoints REST.
- Al agregar operaciones sobre transacciones, incluir el usuario autenticado en la consulta o buscar por `id` y `user`.
- Al agregar formularios `POST` en Thymeleaf, considerar CSRF de Spring Security.
- Actualizar pruebas cuando se cambie seguridad, ownership de transacciones o validacion.
- Verificar con `.\mvnw.cmd test` antes de entregar cambios.
