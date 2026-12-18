# AD07_TareaEvaluativa_JPA

API REST desarrollada con **Spring Boot**, **Spring Data JPA** y **Oracle XE** para gestionar recetas y sus pasos. El proyecto reutiliza las entidades relacionadas `Receta` y `Paso` de la tarea AD05 y permite realizar operaciones CRUD mediante endpoints REST.

## Tecnologías

- Java 21
- Spring Boot 3.5.7
- Spring Web
- Spring Data JPA
- Oracle XE
- Maven
- Postman para las pruebas

## Requisitos previos

- Java 21 instalado.
- Maven (o el Maven Wrapper incluido en el proyecto).
- Oracle XE en ejecución.
- Una base de datos Oracle accesible mediante el servicio `XEPDB1`.

## Configuración de la conexión a Oracle

1. Copia el archivo `src/main/resources/application.properties.example` y crea una copia llamada `application.properties` en la misma carpeta.
2. Abre `application.properties` y configura los datos de conexión de tu instalación local. Por ejemplo:

```properties
spring.application.name=AD07_TareaEvaluativa_JPA
spring.datasource.url=jdbc:oracle:thin:@localhost:1521/XEPDB1
spring.datasource.username=TU_USUARIO_ORACLE
spring.datasource.password=TU_CONTRASENA_ORACLE
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.OracleDialect

server.port=8086
```

Sustituye `TU_USUARIO_ORACLE` y `TU_CONTRASENA_ORACLE` por las credenciales de tu base de datos. **No publiques ni compartas el archivo `application.properties` con credenciales reales.** Este archivo está excluido del repositorio mediante `.gitignore`; el repositorio incluye únicamente la plantilla `application.properties.example`.

La configuración anterior usa una contraseña escrita localmente en `application.properties`; no necesita configurar la variable de entorno `DB_PASSWORD`.

## Compilar y ejecutar

Desde la carpeta raíz del proyecto, ejecuta:

```bash
mvn clean package
```

Para iniciar la aplicación desde Eclipse, selecciona el proyecto y utiliza **Run As → Spring Boot App**. También se puede ejecutar con Maven:

```bash
mvn spring-boot:run
```

La aplicación se inicia en:

```text
http://localhost:8086
```

## Endpoints REST

### Recetas

| Método | Endpoint | Descripción | Respuesta esperada |
|---|---|---|---|
| GET | `/api/recetas` | Lista todas las recetas. | `200 OK` |
| GET | `/api/recetas/{id}` | Consulta una receta por su identificador. | `200 OK` o `404 Not Found` |
| POST | `/api/recetas` | Crea una receta. | `201 Created` |
| PUT | `/api/recetas/{id}` | Modifica una receta existente. | `200 OK` o `404 Not Found` |
| DELETE | `/api/recetas/{id}` | Elimina una receta. | `204 No Content` o `404 Not Found` |

### Pasos

| Método | Endpoint | Descripción | Respuesta esperada |
|---|---|---|---|
| GET | `/api/pasos` | Lista todos los pasos. | `200 OK` |
| GET | `/api/pasos/{id}` | Consulta un paso por su identificador. | `200 OK` o `404 Not Found` |
| POST | `/api/pasos` | Crea un paso asociado a una receta existente. | `201 Created` o `400 Bad Request` |
| PUT | `/api/pasos/{id}` | Modifica un paso y comprueba la receta asociada. | `200 OK`, `400 Bad Request` o `404 Not Found` |
| DELETE | `/api/pasos/{id}` | Elimina un paso individual. | `204 No Content` o `404 Not Found` |

Todas las rutas se prueban con el servidor local en el puerto `8086`. Por ejemplo:

```text
GET http://localhost:8086/api/recetas
GET http://localhost:8086/api/pasos
```

## Relación entre entidades y borrado en cascada

Una receta puede tener varios pasos. Cada paso pertenece a una receta. La relación está configurada en las entidades JPA para que, al eliminar una receta, también se eliminen sus pasos asociados. En cambio, al eliminar un paso individual, la receta y los demás pasos permanecen.

## Pruebas

Las operaciones se han comprobado mediante Postman, incluyendo:

- Operaciones GET, POST, PUT y DELETE para recetas y pasos.
- Consulta de identificadores inexistentes para comprobar respuestas `404 Not Found`.
- Creación de un paso asociado a una receta inexistente para comprobar la respuesta `400 Bad Request`.
- Eliminación individual de un paso y comprobación de que la receta sigue existiendo.
- Eliminación de una receta y comprobación del borrado en cascada de sus pasos.

## Estructura general

```text
src/main/java/ad07tareaevaluativa/
├── controller/
│   ├── RecetaRestController.java
│   └── PasoRestController.java
├── dto/
│   ├── RecetaDTO.java
│   └── PasoDTO.java
├── model/
│   ├── Receta.java
│   └── Paso.java
└── repository/
    ├── RecetaRepository.java
    └── PasoRepository.java
```