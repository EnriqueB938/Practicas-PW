<p>
<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/portada-oscuro.svg">
  <img src="docs/portada-claro.svg" alt="Refugio de animales. Aplicación web y API REST para gestionar un refugio, con Java 17, Spring Boot, Thymeleaf y MySQL." width="100%">
</picture>
</p>

Aplicación para llevar el día a día de un refugio: sus animales, las adopciones, el personal y las visitas de colegios. Se puede usar desde el navegador o conectar con otros programas mediante una API REST.

Es el proyecto de la asignatura **Programación Web** (Ingeniería Informática, Universidad de Córdoba), hecho en equipo por el grupo GM3.

**Contenido:** [Qué se puede hacer](#qué-se-puede-hacer) · [Capturas](#capturas) · [API REST](#api-rest) · [Cómo está hecho](#cómo-está-hecho) · [Ponerlo en marcha](#ponerlo-en-marcha) · [Equipo](#equipo)

## Qué se puede hacer

| Módulo | Funciones |
| :-- | :-- |
| **Animales** | Registrar llegadas, repartirlos por recintos y seguir su historial clínico y sus ingresos en el hospital |
| **Adopciones** | Registrar y consultar adopciones, y notificar el fallecimiento de un animal adoptado |
| **Trabajadores** | Gestionar administrativos, veterinarios y monitores, con los días que trabaja cada monitor |
| **Visitas escolares** | Dar de alta colegios, recibir solicitudes y asignar automáticamente un monitor disponible |

Cada trabajador entra con su DNI y accede a las secciones de su puesto:

| Puesto | Animales | Adopciones | Trabajadores | Visitas |
| :-- | :-: | :-: | :-: | :-: |
| Administrativo | ✓ | ✓ | ✓ | ✓ |
| Veterinario | ✓ | ✓ | | |
| Monitor | | | | ✓ |

## Capturas

Los datos que aparecen son inventados.

<table>
<tr>
<td width="50%"><img src="docs/animales.png" alt="Menú de gestión de animales"><br><b>Animales.</b> Menú con las tareas de la sección.</td>
<td width="50%"><img src="docs/recintos.png" alt="Tabla de recintos con su capacidad y ocupación"><br><b>Recintos.</b> Capacidad y animales alojados en cada uno.</td>
</tr>
<tr>
<td><img src="docs/trabajadores.png" alt="Listado del personal con filtro por categoría"><br><b>Trabajadores.</b> Listado con filtro por categoría.</td>
<td><img src="docs/visitas.png" alt="Solicitudes de visita pendientes y asignación de monitor"><br><b>Visitas.</b> Solicitudes pendientes y asignación de monitor.</td>
</tr>
</table>

## API REST

La segunda práctica añade 37 operaciones que intercambian datos en JSON.

| Ruta | Operaciones | Para qué |
| :-- | :-- | :-- |
| `/api/animales` | GET, POST, PUT, PATCH | Animales, historial, ingresos, tratamiento y traslados |
| `/api/recintos` | POST | Alta de recintos |
| `/api/adopciones` | GET, POST, PATCH | Adopciones y fallecimientos |
| `/api/trabajadores` | GET, POST, PATCH, DELETE | Personal, días de los monitores y bajas |
| `/api/visitas` | GET, POST, PATCH, DELETE | Colegios, solicitudes y monitores asignados |

### Ejemplo: dar de alta un animal

```http
POST /api/animales
Content-Type: application/json

{
  "codigoRegistro": "PER-00000000009",
  "especie": "Perro",
  "raza": "Beagle",
  "nombre": "Toby",
  "edad": 2,
  "estadoSalud": "SANO"
}
```

Responde `201 Created` con el animal creado.

### Ejemplo: una baja que no se puede hacer

La API comprueba las normas del refugio. Aquí se intenta dar de baja a un monitor que es el único que cubre dos días:

```http
DELETE /api/trabajadores/monitores/22222222B
```

Responde `409 Conflict` y explica la causa:

```json
{
  "mensaje": "No se puede dar de baja al monitor 22222222B",
  "causas": [
    "El LUNES no lo cubre ningún otro monitor",
    "El MARTES no lo cubre ningún otro monitor"
  ]
}
```

### Códigos de respuesta

| Código | Significado |
| :-- | :-- |
| `200`, `201`, `204` | Consulta o cambio correcto, alta correcta y borrado correcto |
| `400` | La petición está mal formada |
| `404` | El elemento no existe |
| `409` | Choca con los datos actuales, como un DNI repetido |
| `422` | Los datos se entienden, pero incumplen una norma del refugio |

## Cómo está hecho

```mermaid
flowchart LR
    N["Navegador"] --> W["Controladores web<br>y vistas Thymeleaf"]
    C["Otros programas"] --> A["Controladores REST<br>JSON"]
    W --> R["Repositorios<br>JdbcTemplate"]
    A --> R
    Q["sql.properties<br>consultas SQL"] -.-> R
    R --> D[("MySQL")]
```

- **Una sola base para la web y la API.** Ambas comparten datos y clases, así que un cambio hecho por un lado se ve en el otro.
- **SQL separado del código.** Las consultas están en `sql.properties` y se ejecutan con parámetros.
- **Bajas que conservan el historial.** Un veterinario o un monitor dado de baja queda marcado con su fecha, y sus ingresos y visitas anteriores siguen teniendo sentido.
- **Clientes de prueba.** El paquete `client` llama a la API con casos correctos y con errores esperados.

| Parte | Tecnología |
| :-- | :-- |
| Lenguaje y framework | Java 17 y Spring Boot 4 |
| Vistas | Thymeleaf, HTML y CSS, con Pico CSS como base |
| Datos | MySQL y Spring JDBC |
| Construcción | Maven |

### Organización del repositorio

```text
P1/helloworld/    Práctica 1: aplicación web
P2/helloworld/    Práctica 2: la aplicación web mejorada y la API REST
docs/             Imágenes de este README
```

Dentro de `P2/helloworld/src/main`, el código Java se reparte así:

```text
controller/       Páginas web, una clase por tarea
controller/api/   API REST
repository/       Acceso a la base de datos
model/domain/     Clases con los datos
client/           Programas que prueban la API
```

Cada práctica incluye su informe en PDF.

## Ponerlo en marcha

Necesitas Java 17 o posterior y una base de datos MySQL o MariaDB propia, vacía.

1. Entra en la práctica 2:

   ```bash
   cd P2/helloworld
   ```

2. Crea las tablas y los datos de ejemplo. El script **borra las tablas anteriores** con el mismo nombre:

   ```bash
   mysql -u TU_USUARIO -p TU_BASE < src/main/resources/db/script_bd.sql
   ```

3. Indica tu conexión con variables de entorno, que tienen prioridad sobre `application.properties`:

   ```bash
   export SPRING_DATASOURCE_URL="jdbc:mysql://127.0.0.1:3306/TU_BASE?useSSL=false&characterEncoding=utf8"
   export SPRING_DATASOURCE_USERNAME="TU_USUARIO"
   export SPRING_DATASOURCE_PASSWORD="TU_CONTRASEÑA"
   ```

4. Arranca la aplicación y abre <http://localhost:8080>:

   ```bash
   ./mvnw spring-boot:run
   ```

La contraseña de la base de datos no está en el repositorio: sin `SPRING_DATASOURCE_PASSWORD`, la aplicación no puede leer los datos. En la práctica 1 funciona igual.

Con los datos de ejemplo puedes entrar como administrativo con el DNI `11111111A` y la contraseña `1234`.

> [!NOTE]
> Es un proyecto académico. La API no pide identificación y las contraseñas de los trabajadores se guardan sin cifrar, así que habría que resolver ambas cosas antes de usarlo con datos reales.

## Equipo

Grupo GM3:

- [Enrique Báez Galeras](https://github.com/EnriqueB938)
- Esteban Aguilar Ruiz
- David Castro López
- Adrián Ledesma Muñoz
