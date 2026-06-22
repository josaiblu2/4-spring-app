---
name: spring-boot-best-practices
description: Generar y modificar proyectos Spring Boot o Spring Web con Maven, Java 25 y arquitectura por capas. Usar al crear una API REST basica o un monolito web, y al crear, agregar o modificar entidades/modelos, DTO, mappers, repositorios, servicios o controladores Spring.
---

# Spring Boot Best Practices

## Flujo

1. Inspeccionar primero el workspace y preservar codigo y configuracion existentes.
2. Para un proyecto nuevo, aplicar obligatoriamente la regla de Spring Initializr descrita abajo.
3. Leer [architecture.md](references/architecture.md) antes de generar o cambiar capas, DTO, mappers o vistas.
4. Implementar solo el alcance solicitado y seguir las convenciones del proyecto cuando sean mas especificas.
5. Ejecutar pruebas con Maven Wrapper. Corregir errores causados por el cambio antes de terminar.

## Regla obligatoria: crear con Spring Initializr

Para todo proyecto Spring Boot nuevo, usar obligatoriamente la API HTTPS oficial de Spring Initializr en `https://start.spring.io`. No crear manualmente el `pom.xml`, Maven Wrapper, clase principal ni estructura inicial, y no usar automatizacion visual del sitio.

1. Confirmar que el directorio destino esta vacio antes de descargar o extraer archivos. Si contiene cualquier archivo, abortar e informar al usuario; no sobrescribir, eliminar, mover ni fusionar contenido.
2. Consultar `https://start.spring.io/metadata/client` y seleccionar la version estable mas reciente compatible con Java 25 y no menor que 4.0.3. Excluir obligatoriamente `SNAPSHOT`, `M`, `RC` y cualquier otra version preliminar. El 22 de junio de 2026 se verifico `4.1.0.RELEASE`; volver a comprobarlo en cada creacion porque cambia con el tiempo.
3. Descargar `https://start.spring.io/starter.zip` a una ubicacion temporal usando estos parametros:
   - `type=maven-project`, `language=java`, `javaVersion=25` y `packaging=jar`.
   - `bootVersion` igual a la version estable seleccionada.
   - `groupId=com.andres.course.codex.springboot`.
   - `artifactId` y `name` iguales al nombre del directorio raiz del workspace.
   - `packageName` igual al package base Java normalizado definido en la seccion Proyecto nuevo.
   - `dependencies=web,validation,data-jpa,h2,devtools,actuator`; agregar `thymeleaf` para una interfaz web o un monolito MVC.
4. Extraer el ZIP en el directorio destino vacio y usar su contenido como unica estructura base.
5. Antes de agregar capas o codigo, confirmar que Initializr genero `pom.xml`, `.mvn/wrapper/`, `mvnw`, `mvnw.cmd` y la clase principal bajo `src/main/java`.
6. Si la consulta de metadata, descarga, extraccion o verificacion falla, detenerse e informar el bloqueo. No recurrir a la generacion manual como alternativa.

## Proyecto nuevo

- Usar Java 25, Maven, packaging `jar` y `application.properties`; no crear YAML.
- Usar `com.andres.course.codex.springboot` como `groupId`.
- Usar exactamente el nombre del directorio raiz del workspace como `artifactId`.
- Formar el package base como `com.andres.course.codex.springboot.<artifactIdJava>.app`, donde `artifactIdJava` es un unico segmento Java valido derivado del artifactId: convertir a minusculas, eliminar separadores y caracteres no alfanumericos, y anteponer `app` si empieza con un digito. Mantener el artifactId Maven sin modificar.
- Incluir Spring Web, Validation, Spring Data JPA, H2, DevTools y Actuator. Incluir Thymeleaf unicamente para una interfaz web o un monolito MVC.
- Incluir Maven Wrapper completo: `.mvn/wrapper/`, `mvnw` y `mvnw.cmd`. Conservar `mvnw` ejecutable en sistemas POSIX.
- Crear la clase principal y los packages `models`, `dtos`, `mappers`, `repositories`, `services` y `controllers` bajo el package base.
- Configurar H2 y JPA mediante `src/main/resources/application.properties` con valores apropiados para desarrollo, sin secretos.

## Comandos

- Usar el wrapper del proyecto, no un Maven global.
- En PowerShell o Windows usar `.\mvnw.cmd`; en POSIX usar `./mvnw`.
- Para iniciar localmente, preferir `./mvnw -DskipTests spring-boot:run` o su equivalente `.\mvnw.cmd -DskipTests spring-boot:run`.
- Para verificar, ejecutar `./mvnw test` o `.\mvnw.cmd test`.

## Criterios de entrega

- Mantener controladores delgados, reglas de negocio en servicios y acceso a datos en repositorios.
- No exponer entidades JPA directamente desde endpoints.
- Anadir pruebas enfocadas en el comportamiento creado o modificado.
- Informar version de Spring Boot elegida, archivos principales y comandos de verificacion ejecutados.
