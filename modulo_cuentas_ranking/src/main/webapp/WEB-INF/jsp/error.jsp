<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Error - monster_days</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="encabezado.jsp"/>
<main>
  <h2>Algo salió mal</h2>
  <p class="aviso error">No se pudo completar la acción. Intente de nuevo más tarde.</p>
  <p><a href="${pageContext.request.contextPath}/ranking">Volver al ranking</a></p>
</main>
<jsp:include page="pie.jsp"/>
</body>
</html>
