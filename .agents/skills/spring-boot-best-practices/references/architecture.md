# Convenciones de arquitectura

## Capas

- `models`: definir entidades JPA y sus relaciones. Mantener la persistencia separada del contrato HTTP.
- `repositories`: crear interfaces que extiendan `JpaRepository<Entity, IdType>`. Agregar consultas solo cuando las operaciones heredadas no basten.
- `services`: contener reglas de negocio, transacciones, coordinacion de repositorios y conversiones entre entidades y DTO. Preferir inyeccion por constructor.
- `controllers`: exponer unicamente endpoints REST o rutas MVC, validar entradas con Bean Validation, delegar al servicio y devolver DTO o vistas. No acceder directamente a repositorios.
- `mappers`: convertir explicitamente `entity -> dto` y `dto -> entity`. No ocultar reglas de negocio en el mapper.

## DTO y mapeo

- Implementar DTO como Java `record`, no como clase mutable.
- Usar el mismo DTO para request y response cuando el contrato lo permita.
- Excluir siempre campos sensibles o internos, incluidos `password`, `created_at`, `updated_at`, `create_at`, `update_at` y sus variantes Java (`createdAt`, `updatedAt`, `createAt`, `updateAt`).
- Crear una clase `<Entity>Mapper` con metodos explicitos como `toDto(Entity entity)` y `toEntity(EntityDto dto)`.
- Para actualizaciones, preferir un metodo explicito que copie campos permitidos sobre una entidad existente; no sobrescribir identificadores ni auditoria desde el DTO.
- Aplicar anotaciones de validacion en los componentes del record y usar `@Valid` en el limite web.

## API REST

- Devolver codigos HTTP coherentes: 201 al crear, 200 al consultar o actualizar, 204 al eliminar y 404 cuando el recurso no existe.
- Centralizar errores con `@RestControllerAdvice` cuando el alcance incluya manejo de errores.
- Delimitar transacciones en servicios; usar `@Transactional(readOnly = true)` para lecturas cuando aporte claridad.

## Monolito Spring Web

- Usar Thymeleaf para plantillas y Tailwind CSS para estilos.
- Crear un layout reutilizable y fragmentos compartidos. Estructura minima:

```text
src/main/resources/templates/
|-- layouts/base.html
|-- fragments/header.html
|-- fragments/navbar.html
|-- fragments/footer.html
`-- <feature>/
```

- Componer todas las paginas desde el layout base.
- Usar HTML semantico con `header`, `main` y `footer`; incluir navbar, footer y contenido principal centrado.
- Evitar duplicar estructura, navegacion o imports de Tailwind entre vistas.

## Dependencias base

- `spring-boot-starter-web`
- `spring-boot-starter-validation`
- `spring-boot-starter-data-jpa`
- `com.h2database:h2` con scope `runtime`
- `spring-boot-devtools` con scope `runtime` y opcional
- `spring-boot-starter-actuator`
- `spring-boot-starter-thymeleaf` solo para MVC con vistas
- `spring-boot-starter-test` con scope `test`

No fijar versiones individuales administradas por el BOM de Spring Boot.
