# users-menagement-desktop-hezagonal-ddd
Ejemplo de una aplicación Desktop que hace CRUDL y control de acceso de Usuarios, escrita en Java,  arquitectura Hexagonal y enfoque DDD, usando buenas practicas y Clean code
Este es un ejemplo de Proyecto Java con hexagonal para los alumnos de UdeC

---

## Reportes de productos de investigación (Supabase / PostgreSQL)

Aplicación de consola (Java 17+, Maven) con arquitectura hexagonal. Además del CRUD de usuarios
(MySQL), incluye un módulo de **productos de investigación** que consulta una base **PostgreSQL en
Supabase** con JDBC puro, **exporta** los resultados a JSON, Excel o PDF (patrón Strategy) y
**notifica por correo** cada exportación.

Los dos módulos son independientes: **si MySQL no está configurado o no responde, la aplicación
arranca igual** y las opciones 7 a 13 funcionan solo con Supabase; las opciones de usuarios (1 a 6)
aparecen como "no disponible".

### Menú

| Opción | Acción | Requiere |
|---|---|---|
| 1 – 6 | CRUD y login de usuarios | MySQL |
| 7 | Productos: filtrar por tipo y estado | Supabase |
| 8 | Productos: filtrar por puntos mínimos | Supabase |
| 9 | Productos con autores y rol | Supabase |
| 10 | Suma de puntos por investigador | Supabase |
| 11 | Conteo de productos por tipo | Supabase |
| 12 | Exportar el último reporte (JSON, Excel, PDF) | — |
| 13 | Exportar el último reporte y notificar por correo | SMTP |
| 0 | Salir | — |

Las opciones 12 y 13 trabajan sobre la **última consulta** ejecutada (7 a 11).

---

## Variables de entorno

Las credenciales **nunca** van en el repositorio: se pasan por variables de entorno.

### Supabase / PostgreSQL (obligatorias para las opciones 7 a 11)

| Variable | Obligatoria | Por defecto | Ejemplo |
|---|---|---|---|
| `SUPABASE_DB_HOST` | sí | — | `aws-0-us-east-1.pooler.supabase.com` o `db.<ref>.supabase.co` |
| `SUPABASE_DB_PORT` | no | `5432` | `5432` (sesión) / `6543` (transacción) |
| `SUPABASE_DB_NAME` | no | `postgres` | `postgres` |
| `SUPABASE_DB_USER` | sí | — | `postgres.<ref>` (pooler) o `postgres` (conexión directa) |
| `SUPABASE_DB_PASSWORD` | sí | — | la contraseña de la base (Supabase → Project Settings → Database) |
| `SUPABASE_DB_SSLMODE` | no | `require` | `require` |

Se leen en cada consulta: si falta alguna, la consola muestra cuáles faltan y vuelve al menú.

### Correo SMTP (opción 13)

Cada clave se busca primero como **variable de entorno** y, si no existe, en
`src/main/resources/application.properties` (que en el repo solo tiene valores de ejemplo).

| Variable | Respaldo en application.properties | Ejemplo (Gmail) |
|---|---|---|
| `SMTP_HOST` | `smtp.host` | `smtp.gmail.com` |
| `SMTP_PORT` | `smtp.port` | `587` (STARTTLS) |
| `SMTP_USERNAME` | `smtp.username` | `tu_correo@gmail.com` |
| `SMTP_PASSWORD` | `smtp.password` | contraseña de aplicación de 16 caracteres |
| `SMTP_FROM_ADDRESS` | `smtp.from.address` | `tu_correo@gmail.com` |
| `SMTP_FROM_NAME` | `smtp.from.name` | `Reportes CEA` |

Con Gmail se necesita una **contraseña de aplicación** (cuenta con verificación en dos pasos); la
contraseña normal de la cuenta no funciona.

### Otras (opcionales)

| Variable | Uso |
|---|---|
| `REPORTS_OUTPUT_DIR` | Carpeta de los archivos exportados. Por defecto `reports/` relativa al directorio de ejecución (en NetBeans: la raíz del proyecto). |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | MySQL del módulo de usuarios (respaldo: `db.*` en `application.properties`). |

### Cómo definirlas en NetBeans sin subir secretos

1. Clic derecho en el proyecto → **Properties** → **Actions** → acción **Run project**.
2. En **Set Properties** agrega una línea por variable con el prefijo `Env.`:
   ```
   Env.SUPABASE_DB_HOST=aws-0-us-east-1.pooler.supabase.com
   Env.SUPABASE_DB_USER=postgres.<ref>
   Env.SUPABASE_DB_PASSWORD=********
   Env.SMTP_HOST=smtp.gmail.com
   ...
   ```
3. Si también usas **Debug project**, repite las variables en esa acción.

NetBeans guarda esto en `nbactions.xml`, que está en `.gitignore` para que las contraseñas no se
suban. Verifica con `git status` que no aparezca antes de hacer commit.

---

## Base de datos: scripts SQL (`sql/`)

| Archivo | Contenido |
|---|---|
| `sql/ddl.sql` | Crea `research_product`, `researcher` y `product_author` (con `CHECK` de tipo, estado, puntos y rol, llaves foráneas e índices). Idempotente (`IF NOT EXISTS`). |
| `sql/dml.sql` | Datos de ejemplo: 5 investigadores, 10 productos (todos los tipos y estados) y 16 autorías. Idempotente (`ON CONFLICT DO NOTHING`). |

Ejecutarlos en Supabase: **SQL Editor** → pegar `ddl.sql` → **Run**; luego lo mismo con `dml.sql`.

El detalle de las tablas está en la sección [Modelo de datos](#modelo-de-datos).

---

## Modelo de datos

Todo lo de esta sección sale de [`sql/ddl.sql`](sql/ddl.sql).

### Diagrama entidad-relación

```mermaid
erDiagram
    research_product ||--o{ product_author : "tiene autores"
    researcher ||--o{ product_author : "participa como autor"

    research_product {
        BIGINT id PK "GENERATED BY DEFAULT AS IDENTITY"
        VARCHAR name "VARCHAR(200) NOT NULL"
        VARCHAR type "VARCHAR(30) NOT NULL, CHECK ck_research_product_type"
        INTEGER points "NOT NULL, CHECK points >= 0"
        VARCHAR status "VARCHAR(20) NOT NULL DEFAULT IN_DEVELOPMENT, CHECK ck_research_product_status"
    }

    researcher {
        BIGINT id PK "GENERATED BY DEFAULT AS IDENTITY"
        VARCHAR name "VARCHAR(150) NOT NULL"
    }

    product_author {
        BIGINT product_id PK, FK "NOT NULL, references research_product.id"
        BIGINT researcher_id PK, FK "NOT NULL, references researcher.id"
        VARCHAR role "VARCHAR(20) NOT NULL, CHECK ck_product_author_role"
    }
```

**Cardinalidades:**

| Relación | Cardinalidad | Por qué |
|---|---|---|
| `research_product` → `product_author` | 1 a 0..N | Un producto puede tener cero o más filas de autoría. Ninguna restricción exige al menos un autor. |
| `researcher` → `product_author` | 1 a 0..N | Un investigador puede tener cero o más autorías. |
| `product_author` → `research_product` | N a 1 | `product_id` es `NOT NULL` y FK, así que cada autoría pertenece a exactamente un producto. |
| `product_author` → `researcher` | N a 1 | `researcher_id` es `NOT NULL` y FK, así que cada autoría pertenece a exactamente un investigador. |

Juntas forman una relación **N a M** entre productos e investigadores, con `product_author` como tabla intermedia. Por la PK compuesta, un investigador aparece como máximo una vez en cada producto, con un único rol.

### Modelo relacional

Las columnas de la PK van subrayadas con `_` y las FK llevan `#`:

```
research_product ( _id_, name, type, points, status )
researcher       ( _id_, name )
product_author   ( _#product_id_, _#researcher_id_, role )
                   #product_id    → research_product(id)
                   #researcher_id → researcher(id)
```

**research_product**
- **PK:** `id` (`BIGINT GENERATED BY DEFAULT AS IDENTITY`).
- **Columnas:**
  - `name`: `VARCHAR(200) NOT NULL`.
  - `type`: `VARCHAR(30) NOT NULL`.
  - `points`: `INTEGER NOT NULL`.
  - `status`: `VARCHAR(20) NOT NULL DEFAULT 'IN_DEVELOPMENT'`.
- **Restricciones:**
  - `ck_research_product_type`: `type IN ('ARTICLE', 'CONFERENCE_PAPER', 'BOOK', 'SOFTWARE', 'PATENT')`.
  - `ck_research_product_status`: `status IN ('IN_DEVELOPMENT', 'PUBLISHED')`.
  - `ck_research_product_points`: `points >= 0`.
- **FK:** ninguna.

**researcher**
- **PK:** `id` (`BIGINT GENERATED BY DEFAULT AS IDENTITY`).
- **Columnas:** `name`: `VARCHAR(150) NOT NULL`.
- **FK:** ninguna.

**product_author**
- **PK:** compuesta `(product_id, researcher_id)`, restricción `pk_product_author`.
- **FK:**
  - `product_id` → `research_product(id)` `ON DELETE CASCADE` (`fk_product_author_product`).
  - `researcher_id` → `researcher(id)` `ON DELETE CASCADE` (`fk_product_author_researcher`).
- **Columnas:**
  - `product_id`: `BIGINT NOT NULL`.
  - `researcher_id`: `BIGINT NOT NULL`.
  - `role`: `VARCHAR(20) NOT NULL`.
- **Restricciones:** `ck_product_author_role`: `role IN ('PRINCIPAL', 'CO_INVESTIGATOR')`.

Si se borra un producto o un investigador, `ON DELETE CASCADE` borra también sus filas de `product_author`.

**Índices** (además de los de las PK):

| Índice | Tabla y columnas |
|---|---|
| `idx_research_product_type_status` | `research_product (type, status)` |
| `idx_research_product_points` | `research_product (points)` |
| `idx_product_author_researcher` | `product_author (researcher_id)` |

---

## Las 5 consultas

Todas usan `PreparedStatement` con parámetros `?` (sin ORM) en
`ResearchProductReportRepositoryPostgres`. Las columnas `type`, `status` y `role` se comparan como
texto (`::text`) para funcionar tanto con `VARCHAR` como con tipos `ENUM` de PostgreSQL.

**1. Filtro por tipo y estado (opción 7)**
```sql
SELECT rp.id, rp.name, rp.type::text AS type, rp.points, rp.status::text AS status
FROM research_product rp
WHERE rp.type::text = ? AND rp.status::text = ?
ORDER BY rp.name ASC;
```

**2. Filtro por puntos mínimos (opción 8)**
```sql
SELECT rp.id, rp.name, rp.type::text AS type, rp.points, rp.status::text AS status
FROM research_product rp
WHERE rp.points >= ?
ORDER BY rp.points DESC, rp.name ASC;
```

**3. JOIN producto – autores – rol (opción 9)**
```sql
SELECT rp.id AS product_id, rp.name AS product_name,
       r.id AS researcher_id, r.name AS researcher_name, pa.role::text AS role
FROM research_product rp
JOIN product_author pa ON pa.product_id = rp.id
JOIN researcher r ON r.id = pa.researcher_id
ORDER BY rp.name ASC, CASE pa.role::text WHEN 'PRINCIPAL' THEN 0 ELSE 1 END, r.name ASC;
```

**4. Suma de puntos por investigador (opción 10)** — `LEFT JOIN` para incluir investigadores sin
productos (0 puntos).
```sql
SELECT r.id AS researcher_id, r.name AS researcher_name,
       COUNT(rp.id) AS product_count, COALESCE(SUM(rp.points), 0) AS total_points
FROM researcher r
LEFT JOIN product_author pa ON pa.researcher_id = r.id
LEFT JOIN research_product rp ON rp.id = pa.product_id
GROUP BY r.id, r.name
ORDER BY total_points DESC, r.name ASC;
```

**5. Conteo de productos por tipo (opción 11)**
```sql
SELECT rp.type::text AS type, COUNT(*) AS product_count
FROM research_product rp
GROUP BY rp.type
ORDER BY product_count DESC, type ASC;
```

Con los datos de `sql/dml.sql`: la consulta 1 con `ARTICLE` / `PUBLISHED` devuelve 2 filas, la 2
con mínimo 8 devuelve 4, la 3 devuelve 16, la 4 devuelve 5 (Ana Martínez 36 puntos, … , Valentina
Ríos 0) y la 5 devuelve 5 tipos.

---

## Exportación (patrón Strategy) y notificación

- **Interfaz común:** `ReportExportStrategy` (`format()` y `write(tabla, fecha, salida)`).
- **Estrategias:** `JsonReportExportStrategy` (Jackson), `ExcelReportExportStrategy` (Apache POI,
  `.xlsx`) y `PdfReportExportStrategy` (OpenPDF), cada una con una tabla simple: título, fecha,
  cantidad de registros, encabezados y filas.
- **Contexto:** `FileReportExportAdapter` elige la estrategia según el formato y escribe
  `<consulta>_<yyyyMMdd_HHmmss>.<json|xlsx|pdf>` en `REPORTS_OUTPUT_DIR` (por defecto `reports/`,
  ignorada en git). Si la escritura falla, borra el archivo incompleto.
- **Correo (opción 13):** `ReportNotificationService` reutiliza `EmailSenderPort` /
  `JavaMailEmailSenderAdapter` y envía nombre de la consulta, fecha, formato, cantidad de registros
  y nombre del archivo (plantilla `templates/report-exported.html`).

La opción 13 muestra **dos estados por separado**:

```
  [Exportación]  OK: PDF, 5 registro(s)
                 Archivo: ...\reports\conteo_de_productos_por_tipo_20261205_101530.pdf
  [Notificación] FALLÓ: No se pudo enviar el correo a '...'. Error SMTP: ...
                 El archivo exportado se conserva en: ...
```

## Manejo de errores

- **Base que no responde** (sin internet, host/puerto o credenciales incorrectas): mensaje claro con
  el detalle y vuelta al menú. Tiempo máximo de conexión: 10 s (PostgreSQL) y 5 s (MySQL).
- **Variables faltantes:** se indica exactamente cuáles faltan.
- **Correo que falla:** el archivo exportado se conserva; timeout SMTP de 15 s.
- **MySQL no disponible al iniciar:** la app arranca; solo las opciones 1 a 6 quedan deshabilitadas.

---

## Dónde está cada cosa

Paquete base: `src/main/java/com/jcaa/usersmanagement/`

| Qué | Dónde |
|---|---|
| Configuración PostgreSQL por variables de entorno | `infrastructure/config/PostgresEnvironmentConfigLoader.java`, `infrastructure/adapter/persistence/config/PostgresDatabaseConfig.java` |
| Lectura de propiedades (entorno primero, archivo de respaldo) | `infrastructure/config/AppProperties.java` |
| Armado de dependencias (MySQL opcional) | `infrastructure/config/DependencyContainer.java` |
| Puerto de salida de las consultas | `application/port/out/ResearchProductReportPort.java` |
| Caso de uso y servicio de consultas | `application/port/in/ResearchProductReportUseCase.java`, `application/service/ResearchProductReportService.java` |
| Adaptador JDBC con las 5 consultas | `infrastructure/adapter/persistence/repository/ResearchProductReportRepositoryPostgres.java` |
| Resultado tabular genérico | `application/service/dto/report/ReportTable.java` |
| Strategy de exportación | `infrastructure/adapter/export/` |
| Exportación y notificación (casos de uso) | `application/service/ExportReportService.java`, `application/service/ReportNotificationService.java` |
| Envío de correo (adaptador existente) | `infrastructure/adapter/email/JavaMailEmailSenderAdapter.java` |
| Menú y handlers de consola | `infrastructure/entrypoint/desktop/cli/` (`UserManagementCli.java`, `menu/MenuOption.java`, `handler/`) |
| Plantilla del correo | `src/main/resources/templates/report-exported.html` |
| Scripts SQL | `sql/ddl.sql`, `sql/dml.sql` |
| Pruebas | `src/test/java/...` (mismos paquetes) |

## Compilar y probar

En NetBeans: **Clean and Build** (descarga las dependencias de Maven la primera vez) y luego
**Test**. Desde terminal, si Maven está instalado: `mvn clean verify`.
