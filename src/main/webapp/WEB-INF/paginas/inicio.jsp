<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="usuario" value="${sessionScope.usuario}"/>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Hola, ${usuario.saludo}"/>
    <jsp:param name="subtitulo" value="${hoy}"/>
</jsp:include>

<c:choose>
    <c:when test="${usuario.rol == 'ADMIN'}">
        <div class="row">
            <div class="col-sm-6 col-lg-3 mb-3">
                <div class="card h-100"><div class="card-body">
                    <h6 class="text-muted">Empleados</h6>
                    <p class="h2 mb-0">${totalEmpleados}</p>
                </div></div>
            </div>
            <div class="col-sm-6 col-lg-3 mb-3">
                <div class="card h-100"><div class="card-body">
                    <h6 class="text-muted">Clientes</h6>
                    <p class="h2 mb-0">${totalClientes}</p>
                </div></div>
            </div>
            <div class="col-sm-6 col-lg-3 mb-3">
                <div class="card h-100"><div class="card-body">
                    <h6 class="text-muted">Créditos</h6>
                    <p class="h2 mb-0">${totalCreditos}</p>
                    <small class="text-muted">${creditosAprobados}${creditosAprobados == 1 ? ' aprobado' : ' aprobados'}</small>
                </div></div>
            </div>
            <div class="col-sm-6 col-lg-3 mb-3">
                <div class="card h-100"><div class="card-body">
                    <h6 class="text-muted">Nómina total</h6>
                    <p class="h2 mb-0"><fmt:formatNumber value="${totalNomina}" pattern="$#,##0"/></p>
                </div></div>
            </div>
        </div>
        <div class="row">
            <div class="col-lg-8 mb-3">
                <div class="card h-100">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <h5 class="mb-0">Empleados sin usuario</h5>
                        <a href="${raiz}/empleados" class="btn btn-sm btn-outline-primary">Ir a Empleados</a>
                    </div>
                    <ul class="list-group list-group-flush">
                        <c:forEach var="empleado" items="${sinUsuario}">
                            <li class="list-group-item d-flex justify-content-between">
                                <span><c:out value="${empleado.nombreCompleto}"/></span>
                                <span class="badge ${empleado.cargo == 'Director' ? 'badge-warning' : 'badge-info'} align-self-center">${empleado.cargo}</span>
                            </li>
                        </c:forEach>
                        <c:if test="${empty sinUsuario}">
                            <li class="list-group-item text-muted">Todos los empleados tienen usuario.</li>
                        </c:if>
                    </ul>
                </div>
            </div>
            <div class="col-lg-4 mb-3">
                <div class="card h-100 border-primary">
                    <div class="card-body">
                        <h5 class="card-title"><i class="fas fa-book"></i> Instructivo</h5>
                        <p class="card-text">Guía de cada sección, las reglas de aprobación y los permisos por rol.</p>
                    </div>
                    <div class="card-footer bg-transparent">
                        <a href="${raiz}/instructivo" class="btn btn-primary btn-block">Abrir instructivo</a>
                    </div>
                </div>
            </div>
        </div>
    </c:when>

    <c:otherwise>
        <c:set var="esAsesor" value="${usuario.rol == 'ASESOR'}"/>
        <c:if test="${esAsesor}">
            <div class="mb-3">
                <a href="${raiz}/creditos" class="btn btn-primary mr-2 mb-2"><i class="fas fa-plus"></i> Nuevo crédito</a>
                <a href="${raiz}/clientes" class="btn btn-outline-primary mb-2"><i class="fas fa-user-plus"></i> Nuevo cliente</a>
            </div>
        </c:if>
        <div class="row">
            <c:if test="${esAsesor}">
                <div class="col-sm-6 col-lg-4 mb-3">
                    <div class="card h-100"><div class="card-body">
                        <h6 class="text-muted">Mis clientes</h6>
                        <p class="h2 mb-0">${misClientes}</p>
                    </div></div>
                </div>
            </c:if>
            <div class="col-sm-6 col-lg-4 mb-3">
                <div class="card h-100"><div class="card-body">
                    <h6 class="text-muted">${esAsesor ? 'Mis créditos' : 'Créditos que dirijo'}</h6>
                    <p class="h2 mb-0">${misCreditos}</p>
                    <small class="text-muted">${aprobados}${aprobados == 1 ? ' aprobado' : ' aprobados'} · ${rechazados}${rechazados == 1 ? ' no aprobado' : ' no aprobados'}</small>
                </div></div>
            </div>
            <div class="col-sm-6 col-lg-4 mb-3">
                <div class="card h-100"><div class="card-body">
                    <h6 class="text-muted">Mis comisiones</h6>
                    <p class="h2 mb-0"><fmt:formatNumber value="${misComisiones}" pattern="$#,##0"/></p>
                    <a href="${raiz}/liquidacion" class="small">Ver mi liquidación</a>
                </div></div>
            </div>
        </div>

        <div class="card">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h5 class="mb-0">Créditos recientes</h5>
                <a href="${raiz}/creditos" class="btn btn-sm btn-outline-primary">Ver todos</a>
            </div>
            <c:choose>
                <c:when test="${empty recientes}">
                    <div class="card-body text-muted">Aún no tiene créditos.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead class="thead-light">
                                <tr><th>Fecha</th><th>Cliente</th><th>Tipo</th><th class="text-right">Monto</th><th>Estado</th><th></th></tr>
                            </thead>
                            <tbody>
                                <c:forEach var="credito" items="${recientes}">
                                    <tr>
                                        <td>${fn:substring(fn:replace(credito.fecha, 'T', ' '), 0, 16)}</td>
                                        <td><c:out value="${credito.cliente.nombreCompleto}"/></td>
                                        <td>${credito.tipoCredito.nombre}</td>
                                        <td class="text-right"><fmt:formatNumber value="${credito.monto}" pattern="$#,##0"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${credito.esAprobado()}"><span class="badge badge-success">Aprobado</span></c:when>
                                                <c:otherwise><span class="badge badge-danger">No aprobado</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-right">
                                            <a class="btn btn-sm btn-secondary" href="${raiz}/creditos?accion=ver&idCredito=${credito.id}">Ver</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
