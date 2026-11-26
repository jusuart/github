<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Entrar - monster_days</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="encabezado.jsp"/>
<main>
  <h2>Iniciar sesión</h2>
  <jsp:include page="mensajes.jsp"/>
  <form action="${pageContext.request.contextPath}/login" method="post">
    <label for="nombreUsuario">Nombre de usuario</label>
    <input id="nombreUsuario" name="nombreUsuario" type="text" maxlength="30" required
           autocomplete="username" value="<c:out value='${nombreUsuario}'/>">
    <label for="clave">Contraseña</label>
    <input id="clave" name="clave" type="password" maxlength="64" required autocomplete="current-password">
    <button type="submit">Entrar</button>
  </form>
  <p>¿No tiene cuenta? <a href="${pageContext.request.contextPath}/registro">Regístrese</a></p>
</main>
<jsp:include page="pie.jsp"/>
</body>
</html>
