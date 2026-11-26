# Pruebas del módulo cuentas y ranking – GA7-220501096-AA3-EV01

## 1. Pruebas unitarias (automáticas)
Ejecutar `mvn test` en la carpeta `modulo_cuentas_ranking`. No requieren base de datos.

| Clase | Qué comprueba |
|---|---|
| `ClaveSeguraTest` | Hash correcto/incorrecto, sales distintas, longitud de hash y sal, política de contraseñas |
| `ModeloTest` | Validaciones de `Jugador` y `Puntaje`, formato de tiempo m:ss, rangos inválidos |

## 2. Pruebas funcionales (manuales)
Ejecutar con Tomcat + MySQL en marcha (http://localhost:8080/cuentas/). Anotar el resultado real y adjuntar capturas.

| N.º | Prueba | Método | Datos de entrada | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|---|
| 1 | Registrar cuenta válida | POST /registro | `heroe_01`, `heroe@correo.com`, `Dragon2026`, igual en confirmación | Redirige a /perfil con mensaje de bienvenida | |
| 2 | Nombre inválido | POST /registro | `a!` | Vuelve al formulario con error | |
| 3 | Contraseña débil | POST /registro | clave `abc` | Error de política de contraseña | |
| 4 | Contraseñas distintas | POST /registro | confirmación diferente | Error "no coinciden" | |
| 5 | Registro duplicado | POST /registro | mismo nombre o correo de la prueba 1 | Error "ya está registrado" | |
| 6 | Verificar hash en BD | SQL | `SELECT clave_hash, sal FROM jugador WHERE nombre_usuario='heroe_01'` | Hash de 64 caracteres, no aparece la clave en texto | |
| 7 | Login correcto | POST /login | `heroe_01` / `Dragon2026` | Redirige a /perfil | |
| 8 | Login con clave errónea | POST /login | `heroe_01` / `otra1234` | "Usuario o contraseña incorrectos." | |
| 9 | Login con usuario inexistente | POST /login | `fantasma` / `Dragon2026` | Mismo mensaje genérico de la prueba 8 | |
| 10 | Jugador de ejemplo sin clave | POST /login | `caballero_azul` / cualquiera | Mismo mensaje genérico | |
| 11 | Ruta privada sin sesión | GET /perfil y GET /puntaje | sin iniciar sesión | Redirige a /login con aviso | |
| 12 | Registrar puntaje válido | POST /puntaje | base, misión 1, normal, 150 s, 3 estrellas | Redirige a /perfil y aparece la partida | |
| 13 | Puntaje fuera de rango | POST /puntaje | tiempo 0 o 9999, estrellas 4 | Vuelve al formulario con error | |
| 14 | POST sin token CSRF | POST /puntaje (sin `tokenCsrf`) | enviado con una herramienta externa | Error 403 | |
| 15 | Ranking por defecto | GET /ranking | – | Muestra base / misión 1 / normal ordenado por tiempo | |
| 16 | Filtrar ranking | GET /ranking?mapa=infernal&nivel=1&dificultad=dificil | – | Solo puntajes de esa categoría | |
| 17 | Parámetros inválidos | GET /ranking?mapa=xx&nivel=99&dificultad=yy | – | Usa valores por defecto, sin error | |
| 18 | Mejor tiempo por jugador | Registrar 2 puntajes del mismo jugador en la misma categoría | 150 s y 120 s | Una sola fila con 2:00 y 2 partidas | |
| 19 | Cerrar sesión | POST /salir (botón Salir) | – | Redirige a /login; /perfil vuelve a pedir sesión | |
| 20 | Salir por GET | GET /salir | – | Redirige al ranking sin cerrar la sesión | |
