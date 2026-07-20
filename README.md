# URL Shortener

Servicio acortador de URLs con **redirecciones rápidas cacheadas** y **analítica de clicks**. Convierte una URL larga en un código corto (`http://localhost:8086/aB9`) y, al visitarlo, redirige a la original — sirviendo los enlaces "calientes" desde memoria (Redis) sin golpear la base de datos.

Módulo 5 de una serie de proyectos de backend para portafolio. Cada módulo es un repositorio independiente enfocado en un concepto de diseño de sistemas; este se centra en **caché cache-aside** y **codificación base62**.

---

## Stack

| Componente | Tecnología |
|------------|------------|
| Lenguaje / framework | Java 17 · Spring Boot 4 (Spring MVC) |
| Persistencia | PostgreSQL 17 + Spring Data JPA |
| Caché | Redis |
| Build | Maven (Dockerfile multi-stage) |
| Orquestación | Docker Compose |

---

## Arquitectura

```mermaid
flowchart TD
    Cliente([Navegador / Cliente])

    subgraph Docker["Red interna de Docker"]
        App["url-service<br/>Spring Boot :8086"]
        Redis[("Redis<br/>caché + contadores")]
        Postgres[("PostgreSQL<br/>código → URL")]
    end

    Cliente -- "POST /shorten" --> App
    Cliente -- "GET /{codigo}" --> App
    Cliente -- "GET /{codigo}/stats" --> App

    App -- "1. ¿está cacheada?" --> Redis
    App -- "2. si MISS, leer" --> Postgres
    App -- "3. cachear (TTL 1h)" --> Redis
    App -- "INCR clicks" --> Redis
```

### Flujo de un redirect (cache-aside)

```mermaid
sequenceDiagram
    participant C as Cliente
    participant A as url-service
    participant R as Redis
    participant P as PostgreSQL

    C->>A: GET /aB9
    A->>R: GET shorturl:aB9
    alt HIT (link caliente)
        R-->>A: https://destino.com
    else MISS (primer click / TTL vencido)
        A->>P: SELECT ... WHERE id = decode(aB9)
        P-->>A: https://destino.com
        A->>R: SET shorturl:aB9 (TTL 1h)
    end
    A->>R: INCR clicks:aB9
    A-->>C: 302 Found + Location: https://destino.com
```

---

## Conceptos destacados

- **base62** — el código corto es el `id` de la base de datos codificado en base62 (`0-9a-zA-Z`, 62 símbolos). Reversible: `encode` al acortar, `decode` al redirigir. No se almacena ninguna columna extra; el código es una función pura del `id`. Con 6 caracteres caben ~56 mil millones de enlaces.
- **Cache-aside** — antes de consultar Postgres, se mira Redis. El primer click de un enlace es un MISS (va a la BD y cachea con TTL de 1h); los siguientes son HIT (se resuelven desde memoria). Los enlaces que nadie visita nunca ocupan RAM.
- **Redirect 302 (no 301)** — se usa `302 Found` a propósito: obliga a que cada click pase por el servidor, lo que permite **contar clicks** y cambiar/expirar destinos. Un `301` permanente dejaría al navegador cachear el redirect y el servidor quedaría ciego.
- **Contadores atómicos** — el conteo de clicks usa `INCR` de Redis, atómico y libre de condiciones de carrera incluso con múltiples instancias del servicio (a diferencia de un `synchronized`, que solo protege dentro de una JVM).

---

## Cómo ejecutarlo

Requisitos: Docker + Docker Compose.

```bash
docker compose up --build
```

Esto levanta los tres servicios (PostgreSQL, Redis y la app). Postgres tiene un *healthcheck* y la app espera a que esté listo (`depends_on: condition: service_healthy`) para evitar la carrera de arranque.

La app queda disponible en `http://localhost:8086`.

---

## Endpoints

### Acortar una URL

```bash
curl -X POST http://localhost:8086/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://spring.io"}'
```

```json
{ "shortUrl": "http://localhost:8086/1" }
```

### Redirigir

```bash
curl -i http://localhost:8086/1
```

```
HTTP/1.1 302
Location: https://spring.io
```

### Consultar clicks

```bash
curl http://localhost:8086/1/stats
```

```json
{ "codigo": "1", "clicks": 3 }
```

---

## Configuración

Los valores se externalizan mediante variables de entorno con valores por defecto (`${VAR:default}`), de modo que la app corre igual desde el IDE (usando `localhost`) o en Docker (usando los nombres de servicio internos).

| Variable | Por defecto | Notas |
|----------|-------------|-------|
| `DATASOURCE_URL` | `jdbc:postgresql://localhost:5435/urlshortener` | En Docker: `postgres:5432` |
| `DATASOURCE_USER` / `DATASOURCE_PASSWORD` | `postgres` / `postgres` | |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | En Docker: `redis` |
| `APP_BASE_URL` | `http://localhost:8086/` | Dominio del enlace corto — **siempre alcanzable por el navegador del usuario**, no un nombre de red interno de Docker |

---

## Puertos

| Servicio | Puerto |
|----------|--------|
| url-service | 8086 |
| PostgreSQL | 5435 (host) → 5432 (contenedor) |
| Redis | 6379 |
