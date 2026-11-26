<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Ranking - monster_days</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="encabezado.jsp"/>
<main>
  <h2>Ranking de mejores tiempos</h2>
  <jsp:include page="mensajes.jsp"/>
  <!-- Filtros por GET: la categoría se puede compartir en la URL -->
  <form class="filtros" action="${pageContext.request.contextPath}/ranking" method="get">
    <label for="mapa">Mapa</label>
    <select id="mapa" name="mapa">
      <option value="base" <c:if test="${mapa eq 'base'}">selected</c:if>>Base</option>
      <option value="infernal" <c:if test="${mapa eq 'infernal'}">selected</c:if>>Infernal</option>
    </select>
    <label for="nivel">Misión</label>
    <select id="nivel" name="nivel">
      <c:forEach var="n" begin="1" end="4">
        <option value="${n}" <c:if test="${nivel eq n}">selected</c:if>>Misión ${n}</option>
      </c:forEach>
    </select>
    <label for="dificultad">Dificultad</label>
    <select id="dificultad" name="dificultad">
      <option value="facil" <c:if test="${dificultad eq 'facil'}">selected</c:if>>Fácil</option>
      <option value="normal" <c:if test="${dificultad eq 'normal'}">selected</c:if>>Normal</option>
      <option value="dificil" <c:if test="${dificultad eq 'dificil'}">selected</c:if>>Difícil</option>
    </select>
    <button type="submit">Ver ranking</button>
  </form>

  <c:choose>
    <c:when test="${empty ranking}">
      <p class="aviso">Aún no hay puntajes en esta categoría.</p>
    </c:when>
    <c:otherwise>
      <table>
        <thead>
          <tr><th>#</th><th>Jugador</th><th>Mejor tiempo</th><th>Estrellas</th><th>Partidas</th></tr>
        </thead>
        <tbody>
          <c:forEach var="fila" items="${ranking}">
            <tr>
              <td><c:out value="${fila.posicion}"/></td>
              <td><c:out value="${fila.nombreUsuario}"/></td>
              <td><c:out value="${fila.tiempoTexto}"/></td>
              <td><c:out value="${fila.estrellas}"/> ★</td>
              <td><c:out value="${fila.partidas}"/></td>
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
