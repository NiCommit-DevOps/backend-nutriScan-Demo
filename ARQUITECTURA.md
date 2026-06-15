# Arquitectura del Backend · NutriScan

Guía para desarrollar un módulo nuevo (ej. **Alimentario**) siguiendo el mismo patrón
que los módulos **Acceso** y **Clínico**.

Stack: **Spring Boot 3.5 + Java 21 + JPA/Hibernate + PostgreSQL + Spring Security (JWT) + Lombok**.

---

## 1. Organización por módulos

Cada módulo es un paquete bajo `com.example.nutriScan` con las **mismas carpetas**:

```
com/example/nutriScan/
├── Acceso/        # (ejemplo) usuarios, roles, permisos, perfil
├── Clinico/       # (ejemplo) enfermedades, historial clínico
├── Alimentario/   # <-- el que vas a crear
│   ├── controller/     # Endpoints REST (capa HTTP)
│   ├── dto/            # Objetos que entran/salen por la API
│   │   └── <recurso>/  #   agrupados por recurso (ej. producto/)
│   ├── entity/         # Entidades JPA (tablas)
│   ├── mappers/        # Conversión Entity <-> DTO
│   ├── repository/     # Acceso a datos (JpaRepository)
│   └── service/        # Lógica de negocio (interface + Impl)
│       └── <recurso>/
└── common/        # Compartido: excepciones, almacenamiento de archivos, config
```

> Regla de oro: **el flujo siempre es**
> `Controller → Service → Repository`, y para convertir datos
> `Entity ↔ Mapper ↔ DTO`. Las entidades **nunca** salen directo por el controller.

---

## 2. Responsabilidad de cada capa

### 🗃️ Entity — "Cómo es la tabla"
Representa una tabla de la BD. Solo estructura y relaciones, **sin lógica de negocio**.

- Anotaciones JPA: `@Entity`, `@Table(name=..., schema="public")`, `@Id`, `@GeneratedValue`, `@Column`, `@ManyToOne`, `@OneToMany`...
- Lombok: `@Data @NoArgsConstructor @AllArgsConstructor @Builder`.
- Validaciones de columna con Jakarta (`@NotBlank`, `@Column(length=...)`) como respaldo.

```java
@Entity
@Table(name = "enfermedad", schema = "public")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Enfermedad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idEnfermedad;

    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "nivel_riesgo", length = 20)
    private String nivelRiesgo;
}
```

### 📦 DTO — "Lo que viaja por la API"
Objetos planos para **entrada y salida**. Se usan `record` de Java. Aíslan la API de la BD
(no exponen la entidad ni relaciones internas). Se suelen separar en:

- `XxxCreate` / `XxxRequest` → datos para **crear**.
- `XxxUpdate` → datos para **editar** (campos opcionales).
- `XxxResponse` → datos que **devuelve** la API.

Aquí van las **validaciones de entrada** (`@NotBlank`, `@Size`, `@Pattern`, `@Email`, `@NotNull`).

```java
@Builder
public record EnfermedadCreate(
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 100) String nombre,
        String descripcion,
        @Pattern(regexp = "Bajo|Medio|Alto") String nivelRiesgo) {}
```

### 🔄 Mapper — "Traductor Entity ↔ DTO"
Convierte entre entidades y DTOs. Es un `@Component` (se inyecta). Sin lógica de negocio,
solo "copiar campos".

- `toEntity(dto)` → crea la entidad desde un Create.
- `toResponse(entity)` → arma el Response desde la entidad.
- `updateEntity(entity, dto)` → aplica cambios de un Update sobre una entidad existente.

```java
@Component
public class EnfermedadMapper {
    public Enfermedad toEntity(EnfermedadCreate dto) {
        return Enfermedad.builder()
                .nombre(dto.nombre())
                .nivelRiesgo(dto.nivelRiesgo())
                .build();
    }
    public EnfermedadResponse toResponse(Enfermedad e) {
        return EnfermedadResponse.builder()
                .idEnfermedad(e.getIdEnfermedad())
                .nombre(e.getNombre())
                .nivelRiesgo(e.getNivelRiesgo())
                .build();
    }
}
```

### 🔌 Repository — "Acceso a la base de datos"
Interface que extiende `JpaRepository<Entidad, TipoDeId>`. Spring genera la implementación.
Solo consultas, **sin lógica**.

- Métodos CRUD ya vienen (`save`, `findById`, `findAll`, `delete`...).
- Consultas derivadas por nombre: `existsByNombre`, `findByClienteIdCliente`...
- Consultas complejas con `@Query` (JPQL) y `@Modifying` para update/delete.

```java
@Repository
public interface EnfermedadRepository extends JpaRepository<Enfermedad, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
}
```

### ⚙️ Service — "La lógica de negocio" (interface + Impl)
El **corazón**. Aquí van validaciones, reglas, orquestación de repositorios y mappers.
Se hace una **interface** (`EnfermedadService`) y su **implementación** (`EnfermedadServiceImpl`).

- `@Service` + `@RequiredArgsConstructor` (inyección por constructor con Lombok).
- `@Transactional` en métodos que escriben; `@Transactional(readOnly = true)` en lecturas.
- Lanza excepciones de `common/exception` cuando algo falla (no devuelve null).
- Recibe/devuelve **DTOs** (convierte con el mapper); por dentro trabaja con entidades.

```java
@Service
@RequiredArgsConstructor
public class EnfermedadServiceImpl implements EnfermedadService {
    private final EnfermedadRepository repo;
    private final EnfermedadMapper mapper;

    @Override @Transactional
    public EnfermedadResponse crear(EnfermedadCreate dto) {
        if (repo.existsByNombreIgnoreCase(dto.nombre()))
            throw new ConflictoException("Ya existe: " + dto.nombre());
        return mapper.toResponse(repo.save(mapper.toEntity(dto)));
    }
}
```

### 🌐 Controller — "La puerta HTTP"
Expone los endpoints REST. **No tiene lógica**: recibe la petición, llama al service y
devuelve la respuesta.

- `@RestController` + `@RequestMapping("/api/...")` + `@RequiredArgsConstructor`.
- Métodos con `@GetMapping/@PostMapping/@PutMapping/@DeleteMapping`.
- `@Valid @RequestBody` para validar los DTOs de entrada.
- Devuelve `ResponseEntity<DTO>` con el código HTTP correcto (201 crear, 200 ok, 204 sin contenido).
- Seguridad por rol con `@PreAuthorize("hasRole('ADMIN')")` cuando aplique.
- Para saber quién está logueado: `@AuthenticationPrincipal CustomUserDetails principal`
  (`principal.getIdUsuario()`).

```java
@RestController
@RequestMapping("/api/enfermedades")
@RequiredArgsConstructor
public class EnfermedadController {
    private final EnfermedadService service;

    @GetMapping
    public ResponseEntity<List<EnfermedadResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EnfermedadResponse> crear(@Valid @RequestBody EnfermedadCreate dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }
}
```

---

## 3. Cómo encaja todo (flujo de una petición)

```
Cliente HTTP
   │  POST /api/enfermedades   { nombre, nivelRiesgo }
   ▼
[Controller]  valida @Valid, extrae el DTO
   ▼
[Service]     reglas de negocio (¿ya existe?), usa el Mapper
   ▼  toEntity()
[Repository]  repo.save(entidad)  → INSERT en PostgreSQL
   ▲  toResponse()
[Service]     devuelve un DTO Response
   ▲
[Controller]  ResponseEntity 201 + JSON
```

---

## 4. Cosas transversales que ya existen (reutilízalas)

- **Excepciones** (`common/exception`): lanza estas y el `GlobalExceptionHandler` las
  convierte en JSON con el código correcto:
  - `RecursoNoEncontradoException` → 404
  - `ConflictoException` → 409 (ej. nombre duplicado)
  - `SolicitudInvalidaException` → 400 (regla de negocio)
- **Seguridad**: todo endpoint requiere token JWT **salvo** `/api/auth/**` y `/uploads/**`.
  Para restringir por rol usa `@PreAuthorize("hasRole('ADMIN')")` o `hasRole('CLIENTE')`.
- **Usuario autenticado**: `@AuthenticationPrincipal CustomUserDetails principal`.
- **Subida de archivos/imágenes**: ya hay `common/storage/FileStorageService`
  (`guardarImagen(file)` valida JPG/PNG/WEBP, máx 2 MB y devuelve la URL pública).
  Útil si los productos llevan foto.
- **Relación con otros módulos**: para apuntar a un `Cliente`/`Usuario`, importa la entidad
  de `Acceso.entity` y usa `@ManyToOne` (como hace `Clinico.ClienteEnfermedad`).

---

## 5. Receta para crear el módulo Alimentario (paso a paso)

Supongamos un recurso **Producto** (alimento del catálogo). Para CADA recurso:

1. **Entity** → `Alimentario/entity/Producto.java` (mapea tu tabla `producto`).
2. **Repository** → `Alimentario/repository/ProductoRepository.java`
   (`extends JpaRepository<Producto, Long>`).
3. **DTOs** → `Alimentario/dto/producto/`:
   `ProductoCreate`, `ProductoUpdate`, `ProductoResponse` (records + validaciones).
4. **Mapper** → `Alimentario/mappers/ProductoMapper.java` (`@Component`):
   `toEntity`, `toResponse`, `updateEntity`.
5. **Service** → `Alimentario/service/producto/`:
   `ProductoService` (interface) + `ProductoServiceImpl` (`@Service`, `@Transactional`,
   reglas de negocio).
6. **Controller** → `Alimentario/controller/ProductoController.java`
   (`@RestController`, `/api/productos`, seguridad por rol).

Orden recomendado de implementación: **Entity → Repository → DTOs → Mapper → Service → Controller**
(de la BD hacia afuera). Compila seguido con `./gradlew compileJava`.

### Checklist por recurso
- [ ] Entity con `@Table(name=...)` y columnas que coincidan con la tabla real.
- [ ] Repository con los métodos de búsqueda que necesites.
- [ ] DTOs Create/Update/Response con validaciones de entrada.
- [ ] Mapper con toEntity / toResponse / updateEntity.
- [ ] Service interface + Impl con `@Transactional` y excepciones de `common`.
- [ ] Controller con endpoints REST, `@Valid` y `@PreAuthorize` donde toque.
- [ ] Probar con el admin (`admin@nutriscan.com` / `Admin1234`).

> Tip: copia un recurso ya hecho (p. ej. **Enfermedad** del módulo Clínico) y renómbralo;
> es el ejemplo más parecido a un CRUD de catálogo.
