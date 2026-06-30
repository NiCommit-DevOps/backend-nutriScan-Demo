# NutriScan · Backend

API REST del sistema **NutriScan** (nutrición inteligente con IA): autenticación con JWT,
gestión de usuarios/roles/permisos e historial clínico.

Construido con **Spring Boot 3.5** y **Java 21**.

---

## ✅ Requisitos previos

- **JDK 21**
- **PostgreSQL** (con una base de datos creada, p. ej. `nutriScanDB`)
- No necesitas instalar Gradle: el repo incluye el wrapper (`gradlew` / `gradlew.bat`).

---

## 🚀 Puesta en marcha

```bash
# 1. Clonar
git clone <URL_DEL_REPO_BACKEND>
cd backend-nutriScan

# 2. Configurar variables de entorno
#    Copia el ejemplo y rellena tus valores (DB, JWT, etc.)
cp .env.example .env          # Windows PowerShell: Copy-Item .env.example .env

# 3. Instalar dependencias + compilar
./gradlew build               # Windows: .\gradlew.bat build

# 4. Ejecutar
./gradlew bootRun             # Windows: .\gradlew.bat bootRun
```

La API queda disponible en **http://localhost:8080**.

> Al primer arranque se crean las tablas (`spring.jpa.hibernate.ddl-auto=update`) y un
> **administrador por defecto**:
> - Correo: `admin@nutriscan.com`
> - Contraseña: `Admin1234`

---

## 🔑 Variables de entorno

Ver [`.env.example`](.env.example). Obligatorias: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
`JWT_SECRET` (mín. 32 caracteres). Las de correo (`MAIL_*`) solo si se usará el envío de códigos.

---

## 📦 Dependencias principales

| Dependencia | Uso |
|---|---|
| spring-boot-starter-web | API REST |
| spring-boot-starter-data-jpa | Persistencia (Hibernate/JPA) |
| spring-boot-starter-security | Seguridad / JWT |
| spring-boot-starter-validation | Validación de DTOs |
| spring-boot-starter-mail | Envío de correos |
| io.jsonwebtoken:jjwt (api/impl/jackson) | JSON Web Tokens |
| org.postgresql:postgresql | Driver PostgreSQL |
| me.paulschwarz:spring-dotenv | Carga del archivo `.env` |
| org.projectlombok:lombok | Reducción de boilerplate |

---

## 🗂️ Estructura (por módulos)

```
src/main/java/com/example/nutriScan/
├── Acceso/        # Usuarios, roles, permisos, perfil, seguridad (CU01–CU03)
│   ├── controller/ dto/ entity/ mapper/ repository/ service/ security/ config/
├── Clinico/       # Catálogo de enfermedades e historial clínico (CU04–CU05)
└── common/        # Excepciones, almacenamiento de archivos, config web
```

---

## 📜 Endpoints principales

- `POST /api/auth/login` · `POST /api/auth/register` · `POST /api/auth/refresh`
- `GET/POST/PUT/DELETE /api/usuarios`, `/api/admins`, `/api/clientes`
- `GET/POST/PUT/DELETE /api/roles` · `/api/permisos`
- `GET/PUT /api/perfil` · `POST/DELETE /api/perfil/foto` · `PATCH /api/perfil/password`
- `GET/POST/PUT/DELETE /api/enfermedades` · `GET/PUT /api/historial-clinico`
- **IA:** `POST /api/red-neuronal/predecir` (detección por imagen) · `POST /api/red-neuronal/chat`

---

## 🚂 Despliegue en Railway

Este repo incluye `Dockerfile` y `railway.json` (Railway construye con Docker).
Escucha en `server.port=${PORT}`, que Railway inyecta.

1. Sube este repo a GitHub → en Railway: **New → Deploy from GitHub repo**.
2. En el mismo proyecto crea una base **PostgreSQL** (New → Database → PostgreSQL).
3. En **Variables** del servicio backend (ajusta `Postgres` al nombre real de tu BD):

   | Variable | Valor |
   |---|---|
   | `DB_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` |
   | `DB_USERNAME` | `${{Postgres.PGUSER}}` |
   | `DB_PASSWORD` | `${{Postgres.PGPASSWORD}}` |
   | `JWT_SECRET` | una cadena de **≥ 32 caracteres** |
   | `IA_SERVICE_URL` | URL pública del repo **ia** en Railway (sin `/` final, sin `/predict`) |
   | `CORS_ORIGINS` | URL pública del repo **frontend** en Railway (sin `/` final) |
   | `GROQ_API_KEY` | *(opcional)* clave de Groq para el chat IA |

4. **Settings → Generate Domain** para exponer la API.

> El esquema de la BD y el administrador inicial se crean **solos** al arrancar
> (Hibernate `ddl-auto=update` + `DataSeeder`). No hay que correr SQL.
