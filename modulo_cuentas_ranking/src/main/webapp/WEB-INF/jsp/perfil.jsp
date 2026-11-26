<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Perfil - monster_days</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="encabezado.jsp"/>
<main>
  <h2>Perfil de <c:out value="${jugador.nombreUsuario}"/></h2>
  <jsp:include page="mensajes.jsp"/>
  <p>Correo: <c:out value="${jugador.correo}"/></p>
  <p>Miembro desde: <c:out value="${jugador.fechaRegistro}"/></p>

  <h3>Mis últimas partidas</h3>
  <c:choose>
    <c:when test="${empty puntajes}">
      <p class="aviso">Todavía no ha registrado puntajes.
        <a href="${pageContext.request.contextPath}/puntaje">Registrar el primero</a></p>
    </c:when>
    <c:otherwise>
      <table>
        <thead>
          <tr><th>Fecha</th><th>Mapa</th><th>Misión</th><th>Dificultad</th><th>Tiempo</th><th>Estrellas</th></tr>
        </thead>
        <tbody>
          <c:forEach var="p" items="${puntajes}">
            <tr>
              <td><c:out value="${p.fechaTexto}"/></td>
              <td><c:out value="${p.mapa}"/></td>
              <td><c:out value="${p.nivel}"/></td>
              <td><c:out value="${p.dificultad}"/></td>
              <td><c:out value="${p.tiempoTexto}"/></td>
              <td><c:out value="${p.estrellas}"/> ★</td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </c:otherwise>
  </c:choose>
</main>
<jsp:include page="pie.jsp"/>
</body>
</html>
