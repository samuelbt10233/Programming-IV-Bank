<%@page isErrorPage="true" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="${pageContext.errorData.statusCode == 403 ? 'Acceso denegado' : 'Ocurrió un error'}"/>
</jsp:include>

<c:set var="excepcion" value="${requestScope['javax.servlet.error.exception']}"/>
<%-- Sin sesion no hay barra ni titulo: el error se muestra en una caja centrada --%>
<c:if test="${empty sessionScope.usuario}">
    <div class="caja-login">
        <h1>${pageContext.errorData.statusCode == 403 ? 'Acceso denegado' : 'Ocurrió un error'}</h1>
</c:if>
<div class="alert alert-danger">
    <c:choose>
        <c:when test="${excepcion.getClass().name == 'datos.DatosException'}">
            <c:out value="${excepcion.message}"/>. Verifique que la base de datos creditos_bbb esté disponible.
        </c:when>
        <c:when test="${pageContext.errorData.statusCode == 403}">No tiene permiso para realizar esta acción.</c:when>
        <c:when test="${pageContext.errorData.statusCode == 404}">La página solicitada no existe.</c:when>
        <c:otherwise>Ocurrió un error inesperado. Intente nuevamente.</c:otherwise>
    </c:choose>
</div>
<a class="btn btn-light" href="${pageContext.request.contextPath}/inicio"><i class="fas fa-home"></i> Ir al inicio</a>
<c:if test="${empty sessionScope.usuario}">
    </div>
</c:if>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
