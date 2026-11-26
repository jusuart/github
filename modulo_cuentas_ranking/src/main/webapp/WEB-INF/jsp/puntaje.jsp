<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Registrar puntaje - monster_days</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="encabezado.jsp"/>
<main>
  <h2>Registrar puntaje</h2>
  <jsp:include page="mensajes.jsp"/>
  <form action="${pageContext.request.contextPath}/puntaje" method="post">
    <input type="hidden" name="tokenCsrf" value="<c:out value='${sessionScope.tokenCsrf}'/>">
    <label for="mapa">Mapa</label>
    <select id="mapa" name="mapa" required>
      <option value="base">Base</option>
      <option value="infernal">Infernal</option>
    </select>
    <label for="nivel">Misión</label>
    <select id="nivel" name="nivel" required>
      <c:forEach var="n" begin="1" end="4"><option value="${n}">Misión ${n}</option></c:forEach>
    </select>
    <label for="dificultad">Dificultad</label>
    <select id="dificultad" name="dificultad" required>
      <option value="facil">Fácil</option>
      <option value="normal" selected>Normal</option>
      <option value="dificil">Difícil</option>
    </select>
    <label for="tiempo">Tiempo en segundos (1 a 7200)</label>
    <input id="tiempo" name="tiempo" type="number" min="1" max="7200" required>
    <label for="estrellas">Estrellas (1 a 3)</label>
    <input id="estrellas" name="estrellas" type="number" min="1" max="3" required>
    <button type="submit">Guardar puntaje</button>
  </form>
</main>
<jsp:include page="pie.jsp"/>
</body>
</html>
