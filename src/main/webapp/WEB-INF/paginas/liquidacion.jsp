<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Liquidación de salarios"/>
</jsp:include>

<p>
    El salario normal es el básico menos la retención. A él se suma una comisión por cada crédito aprobado
    en el que participó el empleado, calculada sobre el monto solicitado.
</p>

<div class="row mb-3">
    <div class="col-md-6 mb-2">
        <div class="card text-center"><div class="card-body">
            <h6 class="text-muted">Total comisiones</h6>
            <h4 class="mb-0"><fmt:formatNumber value="${totalComisiones}" pattern="$#,##0"/></h4>
        </div></div>
    </div>
    <div class="col-md-6 mb-2">
        <div class="card text-center"><div class="card-body">
            <h6 class="text-muted">${sessionScope.usuario.rol == 'ADMIN' ? 'Total nómina' : 'Total a pagar'}</h6>
            <h4 class="mb-0"><fmt:formatNumber value="${totalNomina}" pattern="$#,##0"/></h4>
        </div></div>
    </div>
</div>

<c:forEach var="liquidacion" items="${liquidaciones}">
    <c:set var="empleado" value="${liquidacion.empleado}"/>
    <div class="card mb-3">
        <div class="card-header d-flex justify-content-between align-items-center flex-wrap">
            <h5 class="mb-0">
                <span class="badge ${empleado.cargo == 'Director' ? 'badge-warning' : 'badge-info'}">${empleado.cargo}</span>
                <c:out value="${empleado.nombreCompleto}"/>
            </h5>
            <strong>Salario total: <fmt:formatNumber value="${liquidacion.salarioTotal}" pattern="$#,##0"/></strong>
        </div>
        <div class="card-body">
            <dl class="row mb-0">
                <dt class="col-sm-4">Salario básico</dt>
                <dd class="col-sm-8"><fmt:formatNumber value="${empleado.salario}" pattern="$#,##0"/></dd>
                <dt class="col-sm-4">Retención</dt>
                <dd class="col-sm-8"><fmt:formatNumber value="${empleado.retencion}" pattern="$#,##0"/></dd>
                <dt class="col-sm-4">Salario normal</dt>
                <dd class="col-sm-8"><fmt:formatNumber value="${liquidacion.salarioNormal}" pattern="$#,##0"/></dd>
                <dt class="col-sm-4">Comisiones</dt>
                <dd class="col-sm-8"><fmt:formatNumber value="${liquidacion.totalComisiones}" pattern="$#,##0"/></dd>
            </dl>
        </div>
        <c:if test="${not empty liquidacion.comisiones}">
            <div class="table-responsive">
                <table class="table table-sm mb-0">
                    <thead class="thead-light">
                        <tr>
                            <th>Crédito</th>
                            <th>Cliente</th>
                            <th>Tipo</th>
                            <th class="text-right">Monto</th>
                            <th class="text-right">Porcentaje</th>
                            <th class="text-right">Comisión</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="comision" items="${liquidacion.comisiones}">
                            <tr>
                                <td><a href="${pageContext.request.contextPath}/creditos?accion=ver&idCredito=${comision.credito.id}">#${comision.credito.id}</a></td>
                                <td><c:out value="${comision.credito.cliente.nombreCompleto}"/></td>
                                <td>${comision.credito.tipoCredito.nombre}</td>
                                <td class="text-right"><fmt:formatNumber value="${comision.credito.monto}" pattern="$#,##0"/></td>
                                <td class="text-right"><fmt:formatNumber value="${comision.porcentaje}" type="percent" maxFractionDigits="1"/></td>
                                <td class="text-right"><fmt:formatNumber value="${comision.valor}" pattern="$#,##0"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:if>
    </div>
</c:forEach>
<c:if test="${empty liquidaciones}">
    <p class="text-muted">No hay empleados registrados.</p>
</c:if>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
