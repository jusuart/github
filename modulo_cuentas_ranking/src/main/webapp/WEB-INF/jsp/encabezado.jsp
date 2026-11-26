<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="encabezado">
  <h1>⚔ monster_days</h1>
  <nav>
    <a href="${pageContext.request.contextPath}/ranking">Ranking</a>
    <c:choose>
      <c:when test="${not empty sessionScope.idJugador}">
        <a href="${pageContext.request.contextPath}/perfil">Perfil</a>
        <a href="${pageContext.request.contextPath}/puntaje">Registrar puntaje</a>
        <form class="salir" action="${pageContext.request.contextPath}/salir" method="post">
          <input type="hidden" name="tokenCsrf" value="<c:out value='${sessionScope.tokenCsrf}'/>">
          <button type="submit">Salir (<c:out value="${sessionScope.nombreUsuario}"/>)</button>
        </form>
      </c:when>
      <c:otherwise>
        <a href="${pageContext.request.contextPath}/login">Entrar</a>
        <a href="${pageContext.request.contextPath}/registro">Registrarse</a>
      </c:otherwise>
    </c:choose>
  </nav>
</header>
