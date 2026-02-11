# Servidor Web HTTP/1.0 en Java

Servidor web multi-hilo implementado en Java que atiende solicitudes HTTP/1.0 GET, capaz de servir archivos HTML e imágenes (JPG y GIF).

## Características

- Servidor TCP multi-hilo que acepta conexiones concurrentes
- Implementación completa del protocolo HTTP/1.0 (método GET)
- Detección automática de tipos MIME (HTML, JPG, GIF)
- Manejo de errores 404 con página personalizada
- Puerto configurable (>1024)
- Logging detallado de requests y headers en consola

## Prerequisitos

- **Java 21** o superior (JDK)

> **Nota:** No es necesario instalar Maven. El proyecto incluye Maven Wrapper (`mvnw`) que descarga Maven automáticamente.

## Estructura del Proyecto

```
WebServer/
├── src/main/
│   ├── java/jetbrains/
│   │   ├── WebServer.java      # Clase principal - escucha conexiones TCP
│   │   └── HttpRequest.java    # Procesa solicitudes HTTP en hilos independientes
│   └── resources/              # Archivos servidos por el servidor
│       ├── index.html          # Página principal
│       ├── 404.html            # Página de error 404
│       ├── img/
│       │   └── foto.jpeg       # Imagen de prueba (JPG)
│       └── gif/
│           └── gatsby.gif      # Imagen de prueba (GIF)
├── .gitignore                  # Archivos ignorados por Git
├── pom.xml                     # Configuración de Maven
├── mvnw                        # Maven Wrapper (Linux/Mac)
├── mvnw.cmd                    # Maven Wrapper (Windows)
└── README.md
```

## Instalación y Compilación

Desde la raíz del proyecto:

```bash

cd WebServer
# Linux/Mac
./mvnw clean compile

# Windows
mvnw.cmd clean compile
```

## Ejecución

### Opción 1: Puerto por defecto (9010)

```bash
# Linux/Mac
./mvnw exec:java

# Windows
mvnw.cmd exec:java
```

### Opción 2: Puerto personalizado

```bash
# Linux/Mac
./mvnw exec:java -Dexec.args="3000"

# Windows
mvnw.cmd exec:java -Dexec.args="3000"
```

> **Importante:** El puerto debe ser mayor a 1024. Si se proporciona un puerto inválido, el servidor usará el puerto 9010 por defecto.

Una vez iniciado, acceda al servidor en su navegador:

```
http://localhost:<puerto>/index.html
```

O simplemente:

```
http://localhost:<puerto>/
```

El servidor redirige automáticamente la raíz (`/`) a `index.html`.

## Pruebas

### Pruebas desde el navegador

1. Accede a `http://localhost:9010/` para ver la página principal
2. Accede a `http://localhost:9010/img/foto.jpeg` para ver una imagen JPG
3. Accede a `http://localhost:9010/gif/gatsby.gif` para ver una imagen GIF
4. Accede a `http://localhost:9010/noexiste.html` para ver la página de error 404

### Pruebas con curl

```bash
# Obtener página principal
curl http://localhost:9010/index.html

# Verificar headers y tipo MIME de imagen JPG
curl -I http://localhost:9010/img/foto.jpeg

# Verificar headers y tipo MIME de imagen GIF
curl -I http://localhost:9010/gif/gatsby.gif

# Verificar respuesta 404
curl -I http://localhost:9010/noexiste.html

# Ver el contenido completo de la página 404
curl http://localhost:9010/noexiste.html
```

### Salida esperada en consola

Cada solicitud HTTP recibida genera un log detallado en la consola:

```
--- Nueva solicitud ---
Línea de solicitud: GET /index.html HTTP/1.1
Headers:
  Host: localhost:9010
  User-Agent: curl/8.4.0
  Accept: */*
--- Fin de headers ---
```

## Arquitectura Técnica

### WebServer.java

- Crea un `ServerSocket` que escucha en el puerto configurado
- Acepta conexiones entrantes en un bucle infinito (`while(true)`)
- Por cada conexión, instancia un objeto `HttpRequest` y lo ejecuta en un hilo independiente
- Permite atender múltiples solicitudes concurrentemente

### HttpRequest.java

- Implementa la interfaz `Runnable` para ejecución multi-hilo
- Lee la línea de solicitud HTTP y los headers
- Extrae el recurso solicitado usando `StringTokenizer`
- Determina el tipo MIME basándose en la extensión del archivo
- Construye y envía respuestas HTTP válidas con formato:
  - Línea de estado (ej: `HTTP/1.0 200 OK`)
  - Headers (ej: `Content-type: text/html`)
  - Línea en blanco (CRLF)
  - Cuerpo del mensaje
- Maneja errores 404 sirviendo un archivo HTML personalizado
- Cierra todos los recursos (streams y sockets) correctamente

## Requisitos del Proyecto

| # | Requisito | Implementación |
|---|-----------|----------------|
| 1 | Escuchar TCP en puerto configurable > 1024, operación continua |  `WebServer.java:10-30` — Puerto configurable por argumento CLI (defecto 9010), validación de puerto, bucle `while(true)` |
| 2 | Multi-hilos, un hilo por solicitud |  `WebServer.java:35-41` — Cada solicitud crea un `Thread` nuevo con `HttpRequest` implementando `Runnable` |
| 3 | Interpretar HTTP/1.0 GET y extraer recurso | `HttpRequest.java:58-60` — `StringTokenizer` parsea la línea de solicitud y extrae método y archivo |
| 4 | Mostrar por consola solicitud y headers |  `HttpRequest.java:44-55` — Imprime línea de solicitud y todos los headers recibidos |
| 5 | Respuesta HTTP válida con CRLF | `HttpRequest.java:9,84-98` — Línea de estado + headers + cuerpo, separados con `\r\n` (CRLF) |
| 6 | Servir HTML, JPG y GIF con tipo MIME correcto |  `HttpRequest.java:138-149` — `contentType()` determina: `text/html`, `image/jpeg`, `image/gif` |
| 7 | Manejar 404 con archivo de error |  `HttpRequest.java:87-118` — Responde HTTP 404 y sirve `404.html` personalizado |
| 8 | Cerrar sockets y streams correctamente |  `HttpRequest.java:103,110,122-124` — Cierra `FileInputStream`, `DataOutputStream`, `BufferedReader` y `Socket` |

## Tipos MIME Soportados

| Extensión | Content-Type |
|-----------|--------------|
| `.html`, `.htm` | `text/html` |
| `.jpeg`, `.jpg` | `image/jpeg` |
| `.gif` | `image/gif` |
| Otros | `application/octet-stream` |

## Notas Técnicas

- **Protocolo:** HTTP/1.0
- **Método soportado:** GET
- **Codificación de líneas:** CRLF (`\r\n`)
- **Buffer de lectura:** 1024 bytes
- **Directorio de recursos:** `src/main/resources/`
- **Manejo de errores:** Cierre graceful de recursos incluso en caso de excepciones

## Autor

**Juan David Calderón**
Universidad Icesi
Computación en Internet II — Semestre 2025-2
