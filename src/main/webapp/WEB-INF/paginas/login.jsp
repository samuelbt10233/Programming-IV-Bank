<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Iniciar sesión"/>
</jsp:include>

<div class="row justify-content-center">
    <div class="col-12 col-sm-8 col-md-5 col-lg-4">
        <div class="card shadow-sm">
            <div class="card-body">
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
                    <button type="submit" class="btn btn-primary btn-block">Ingresar</button>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
