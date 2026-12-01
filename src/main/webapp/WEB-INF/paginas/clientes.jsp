<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Clientes"/>
</jsp:include>

<div class="row">
    <div class="${sessionScope.usuario.rol == 'ASESOR' ? 'col-xl-8' : 'col-12'} mb-4">
        <div class="card">
            <div class="table-responsive">
                <table class="table table-striped mb-0">
                    <thead class="thead-dark">
                        <tr>
                            <th>Cliente</th>
                            <th>Vinculación</th>
                            <th class="text-right">Ingresos</th>
                            <th class="text-right">Egresos</th>
                            <th class="text-right">Cuota máxima (35 %)</th>
                            <th>Superávit</th>
                            <c:if test="${sessionScope.usuario.rol == 'ASESOR'}"><th>Acciones</th></c:if>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="cliente" items="${clientes}">
                            <tr>
                                <td>
                                    <c:out value="${cliente.nombreCompleto}"/><br>
                                    <small class="text-muted">CC ${cliente.cedula} · ${cliente.antiguedad} años · asesor <c:out value="${cliente.asesor.nombreCompleto}"/></small>
                                </td>
                                <td>${cliente.vinculacion.nombre}</td>
                                <td class="text-right"><fmt:formatNumber value="${cliente.ingreso}" pattern="$#,##0"/></td>
                                <td class="text-right"><fmt:formatNumber value="${cliente.egresos}" pattern="$#,##0"/></td>
                                <td class="text-right"><fmt:formatNumber value="${cliente.cuotaMaxima}" pattern="$#,##0"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${cliente.tieneSuperavitSuficiente()}"><span class="badge badge-success">Suficiente</span></c:when>
                                        <c:otherwise><span class="badge badge-danger">Insuficiente</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <c:if test="${sessionScope.usuario.rol == 'ASESOR'}">
                                    <td class="text-nowrap">
                                        <a class="btn btn-sm btn-outline-primary mb-1" href="${pageContext.request.contextPath}/clientes?accion=editar&idCliente=${cliente.id}">Editar</a>
                                        <form action="${pageContext.request.contextPath}/clientes" method="POST" class="d-inline" onsubmit="return confirm('¿Eliminar este cliente? Los clientes con créditos asociados no se pueden eliminar.');">
                                            <input type="hidden" name="accion" value="eliminar">
                                            <input type="hidden" name="idCliente" value="${cliente.id}">
                                            <button class="btn btn-sm btn-outline-danger mb-1" type="submit">Eliminar</button>
                                        </form>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty clientes}">
                            <tr><td colspan="${sessionScope.usuario.rol == 'ASESOR' ? 7 : 6}" class="text-center text-muted">No hay clientes registrados</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${sessionScope.usuario.rol == 'ASESOR'}">
    <div class="col-xl-4">
        <div class="card">
            <div class="card-header bg-info text-white"><h5 class="mb-0">Creación de cliente</h5></div>
            <div class="card-body">
                    <form action="${pageContext.request.contextPath}/clientes" method="POST">
                        <div class="form-row">
                            <div class="form-group col-sm-6">
                                <label for="nombre">Nombre</label>
                                <input type="text" class="form-control" id="nombre" name="nombre" maxlength="80" required>
                            </div>
                            <div class="form-group col-sm-6">
                                <label for="apellido">Apellido</label>
                                <input type="text" class="form-control" id="apellido" name="apellido" maxlength="80" required>
                            </div>
                        </div>
                        <div class="form-group">
                            <label for="cedula">Cédula</label>
                            <input type="number" class="form-control" id="cedula" name="cedula" min="1" step="1" required>
                        </div>
                        <div class="form-row">
                            <div class="form-group col-sm-6">
                                <label for="ingreso">Ingreso mensual</label>
                                <input type="number" class="form-control" id="ingreso" name="ingreso" min="0" step="any" required>
                            </div>
                            <div class="form-group col-sm-6">
                                <label for="egreso">Egreso mensual</label>
                                <input type="number" class="form-control" id="egreso" name="egreso" min="0" step="any" required>
                            </div>
                        </div>
                        <div class="form-row">
                            <div class="form-group col-sm-6">
                                <label for="antiguedad">Antigüedad (años)</label>
                                <input type="number" class="form-control" id="antiguedad" name="antiguedad" min="0" step="1" required>
                            </div>
                            <div class="form-group col-sm-6">
                                <label for="vinculacion">Vinculación</label>
                                <select class="form-control" id="vinculacion" name="vinculacion" required>
                                    <c:forEach var="vinculacion" items="${vinculaciones}">
                                        <option value="${vinculacion.codigo}">${vinculacion.nombre}</option>
                                    </c:forEach>
                                </select>
                            </div>
                        </div>
                        <button class="btn btn-primary btn-block" type="submit"><i class="fas fa-user-plus"></i> Registrar cliente</button>
                    </form>
            </div>
        </div>
    </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
