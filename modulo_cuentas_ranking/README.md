# monster_days – Módulo Cuentas con login y Ranking (web)
Evidencia GA7-220501096-AA3-EV01 · SENA – Análisis y Desarrollo de Software

Aplicación web con **Jakarta EE 10** (Servlet 6 + JSP/JSTL + Filter) y **JDBC + MySQL**. Los jugadores
crean una cuenta con contraseña, inician sesión, registran sus puntajes y consultan el ranking de
mejores tiempos por **mapa, misión y dificultad**.

## Framework y herramientas
- Framework: Jakarta EE (Servlets, JSP, JSTL, Filter) sobre Apache Tomcat 10.1.
- Almacenamiento de datos: MySQL 8 / MariaDB 10.4+ mediante JDBC (`PreparedStatement`).
- Construcción: Maven (`pom.xml`). Pruebas unitarias: JUnit 5.
- Versionamiento: Git + GitHub (ver `ENLACE_REPOSITORIO.txt` y `docs/COMANDOS_GIT.txt`).

## Requisitos
JDK 21 · Maven 3.9+ · Apache Tomcat 10.1 · MySQL 8 / MariaDB 10.4+ (XAMPP sirve)

## Puesta en marcha
1. Base de datos (en este orden):
   `mysql -u root -p < ../modulo_jugadores/sql/monster_days_bd.sql`
   `mysql -u root -p < sql/cuentas_ranking.sql`
   (Si ya ejecutó `tienda.sql`, el orden entre este y `tienda.sql` no importa; ambos agregan columnas distintas a `jugador`.)
2. Clave de MySQL: defina la variable de entorno `MONSTER_DB_CLAVE` (o edite `src/main/resources/db.properties` solo en su equipo; no suba la clave real).
3. Compilar y probar: `mvn clean package` → ejecuta las pruebas y genera `target/cuentas.war`
4. Copiar `cuentas.war` a `TOMCAT/webapps/` e iniciar Tomcat.
5. Abrir `http://localhost:8080/cuentas/` (o el puerto que use su Tomcat, p. ej. `http://localhost:8081/cuentas/`).

## Arquitectura por capas
```
vista (JSP) ← servlet (controlador) → dao (acceso a datos) → conexion (JDBC) → MySQL
                  ↑ filtro (sesión)        ↑ modelo (validaciones)   seguridad (hash de claves)
```

| Paquete | Clases | Responsabilidad |
|---|---|---|
| `conexion` | `ConexionBD` | Abre la conexión JDBC leyendo `db.properties` |
| `modelo` | `Jugador`, `Puntaje`, `FilaRanking` | Datos y validaciones |
| `seguridad` | `ClaveSegura` | PBKDF2-HMAC-SHA256 con sal aleatoria |
| `dao` | `JugadorDAO`, `PuntajeDAO` | Consultas SQL |
| `servlet` | `RegistroServlet`, `LoginServlet`, `SalirServlet`, `RankingServlet`, `PuntajeServlet`, `PerfilServlet`, `SesionJugador` | Controladores y manejo de sesión |
| `filtro` | `FiltroSesion` | UTF-8, cabeceras de seguridad y protección de rutas privadas |

## Rutas
| URL | Servlet | Método | Acceso | Vista |
|---|---|---|---|---|
| /registro | RegistroServlet | GET formulario / POST crea cuenta | público | registro.jsp |
| /login | LoginServlet | GET formulario / POST inicia sesión | público | login.jsp |
| /salir | SalirServlet | POST (con token CSRF) | sesión | – |
| /ranking?mapa=&nivel=&dificultad= | RankingServlet | GET | público | ranking.jsp |
| /perfil | PerfilServlet | GET | **privado** | perfil.jsp |
| /puntaje | PuntajeServlet | GET formulario / POST guarda | **privado** | puntaje.jsp |

## Seguridad aplicada
- Contraseñas: solo se guarda hash PBKDF2 (120 000 iteraciones) + sal; verificación en tiempo constante.
- Política de contraseña: 8 a 64 caracteres con letra y número.
- Login con mensaje genérico (no revela si falló el usuario o la clave) y nueva sesión al entrar (evita fijación de sesión).
- Consultas con `PreparedStatement` (sin inyección SQL); salida en JSP con `c:out` (sin XSS).
- Token CSRF en los POST que cambian estado (`/puntaje`, `/salir`); cookie de sesión `HttpOnly`.
- Filtro que protege `/perfil` y `/puntaje` y agrega `X-Content-Type-Options` y `X-Frame-Options`.
- Integridad en la base: `UNIQUE`, `FOREIGN KEY ... ON DELETE CASCADE` y `CHECK` en `puntaje`.

## Estándar de codificación
Ver `docs/ESTANDAR_CODIFICACION.md` (el mismo de la EV01/EV02): paquetes en minúscula, clases en PascalCase, métodos y variables en camelCase, constantes en MAYÚSCULAS, Javadoc en clases y métodos públicos, mensajes en español, `try-with-resources` en JDBC.

## Decisiones y límites
- El ranking toma el **menor tiempo** de cada jugador en la categoría (`MIN` + `GROUP BY`) y muestra el top 10.
- Hoy el juego (HTML/JS) guarda su progreso en `localStorage` y no se conecta a este servidor: los puntajes se registran con el formulario `/puntaje`. Conectar el juego (enviar el puntaje al terminar la partida) queda como mejora futura; un servidor real debería validar el tiempo contra la partida para evitar trampas.
- Las dificultades son las del juego: Fácil, Normal y Difícil.
- Los jugadores de ejemplo del script base no tienen contraseña: deben registrarse de nuevo para poder iniciar sesión.
