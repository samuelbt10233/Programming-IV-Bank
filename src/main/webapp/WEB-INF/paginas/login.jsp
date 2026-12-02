<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Iniciar sesión"/>
</jsp:include>

<div class="caja-login">
    <div class="riel-logo">B</div>
    <h1>Créditos BBB</h1>
    <p class="text-muted mb-4">Ingrese con su usuario</p>
    <c:if test="${not empty errorLogin}">
        <div class="alert alert-danger"><c:out value="${errorLogin}"/></div>
    </c:if>
    <form action="${pageContext.request.contextPath}/login" method="post">
        <div class="form-group">
            <label for="usuario">Usuario</label>
            <input type="text" class="form-control" id="usuario" name="usuario"
                   value="<c:out value='${usuarioEscrito}'/>" required autofocus autocomplete="username">
        </div>
        <div class="form-group">
            <label for="clave">Contraseña</label>
            <input type="password" class="form-control" id="clave" name="clave"
                   required autocomplete="current-password">
        </div>
        <button type="submit" class="btn btn-primary btn-block mt-4">Iniciar sesión</button>
    </form>
</div>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
