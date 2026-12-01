<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Crédito #${credito.id}"/>
</jsp:include>

<c:set var="cliente" value="${credito.cliente}"/>
<c:set var="aprobado" value="${credito.esAprobado()}"/>

<div class="mb-3">
    <a class="btn btn-light" href="${pageContext.request.contextPath}/creditos"><i class="fas fa-arrow-left"></i> Volver a créditos</a>
</div>

<div class="row">
    <div class="col-lg-7 mb-4">
        <div class="card h-100">
            <div class="card-header"><h5 class="mb-0">Información del crédito</h5></div>
            <div class="card-body">
                <dl class="row mb-0">
                    <dt class="col-sm-6">Cliente</dt>
                    <dd class="col-sm-6"><c:out value="${cliente.nombreCompleto}"/> (CC ${cliente.cedula})</dd>
                    <dt class="col-sm-6">Tipo de crédito</dt>
                    <dd class="col-sm-6">${credito.tipoCredito.nombre}</dd>
                    <dt class="col-sm-6">Monto</dt>
                    <dd class="col-sm-6"><fmt:formatNumber value="${credito.monto}" pattern="$#,##0"/></dd>
                    <dt class="col-sm-6">Plazo</dt>
                    <dd class="col-sm-6">${credito.plazo} meses</dd>
                    <dt class="col-sm-6">Tasa mensual</dt>
                    <dd class="col-sm-6"><fmt:formatNumber value="${credito.tasa}" type="percent" maxFractionDigits="1"/></dd>
                    <dt class="col-sm-6">Fecha de solicitud</dt>
                    <dd class="col-sm-6">${fn:replace(credito.fecha, 'T', ' ')}</dd>
                    <dt class="col-sm-6">Ingresos − egresos al solicitar (superávit)</dt>
                    <dd class="col-sm-6"><fmt:formatNumber value="${cliente.disponible}" pattern="$#,##0"/></dd>
                    <dt class="col-sm-6">Superávit mínimo exigido (35 %)</dt>
                    <dd class="col-sm-6"><fmt:formatNumber value="${cliente.cuotaMaxima}" pattern="$#,##0"/></dd>
                    <dt class="col-sm-6">Cuota máxima que puede pagar</dt>
                    <dd class="col-sm-6"><fmt:formatNumber value="${cliente.cuotaMaxima}" pattern="$#,##0"/></dd>
                    <dt class="col-sm-6">Cuota mensual del crédito</dt>
                    <dd class="col-sm-6 font-weight-bold"><fmt:formatNumber value="${credito.cuota}" pattern="$#,##0"/></dd>
                </dl>
            </div>
        </div>
    </div>

    <div class="col-lg-5 mb-4">
        <c:choose>
            <c:when test="${aprobado}">
                <div class="card text-center bg-success text-white mb-3">
                    <div class="card-body">
                        <h3 class="mb-1"><i class="fas fa-check-circle"></i> Crédito aprobado</h3>
                        <p class="mb-0">La cuota no supera el 35 % de los ingresos y el superávit es suficiente.</p>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="card text-center bg-danger text-white mb-3">
                    <div class="card-body">
                        <h3 class="mb-1"><i class="fas fa-times-circle"></i> Crédito no aprobado</h3>
                        <p class="mb-0"><c:out value="${credito.motivoRechazo}"/></p>
                    </div>
                </div>
                <c:if test="${cliente.tieneSuperavitSuficiente()}">
                    <c:set var="plazoAdecuado" value="${credito.plazoAdecuado}"/>
                    <div class="card mb-3">
                        <div class="card-body">
                            <c:choose>
                                <c:when test="${empty plazoAdecuado}">
                                    <p class="mb-0">Ningún plazo logra que la cuota quede por debajo del 35 % de los ingresos: el interés del primer mes ya supera la cuota máxima. Se debe solicitar un monto menor.</p>
                                </c:when>
                                <c:otherwise>
                                    <p>El plazo necesario para que la cuota sea menor al 35 % de los ingresos es de <strong>${plazoAdecuado} meses</strong>.</p>
                                    <c:if test="${sessionScope.usuario.rol == 'ASESOR'}">
                                    <form action="${pageContext.request.contextPath}/creditos" method="POST" class="mb-0">
                                        <input type="hidden" name="idCliente" value="${cliente.id}">
                                        <input type="hidden" name="idDirector" value="${credito.director.id}">
                                        <input type="hidden" name="tipo" value="${credito.tipoCredito.codigo}">
                                        <input type="hidden" name="monto" value="${credito.monto}">
                                        <input type="hidden" name="plazo" value="${plazoAdecuado}">
                                        <button class="btn btn-outline-primary btn-block" type="submit">
                                            <i class="fas fa-redo"></i> Simular de nuevo a ${plazoAdecuado} meses
                                        </button>
                                    </form>
                                    </c:if>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:if>
            </c:otherwise>
        </c:choose>

        <div class="card">
            <div class="card-header"><h5 class="mb-0">Comisiones por este crédito</h5></div>
            <ul class="list-group list-group-flush">
                <li class="list-group-item d-flex justify-content-between">
                    <span>Asesor: <c:out value="${credito.asesor.nombreCompleto}"/>
                        <small class="text-muted">(<fmt:formatNumber value="${credito.asesor.getPorcentajeComision(credito.tipoCredito)}" type="percent" maxFractionDigits="1"/>)</small></span>
                    <strong><fmt:formatNumber value="${comisionAsesor}" pattern="$#,##0"/></strong>
                </li>
                <li class="list-group-item d-flex justify-content-between">
                    <span>Director: <c:out value="${credito.director.nombreCompleto}"/>
                        <small class="text-muted">(<fmt:formatNumber value="${credito.director.getPorcentajeComision(credito.tipoCredito)}" type="percent" maxFractionDigits="1"/>)</small></span>
                    <strong><fmt:formatNumber value="${comisionDirector}" pattern="$#,##0"/></strong>
                </li>
            </ul>
            <div class="card-footer text-muted small">
                <c:choose>
                    <c:when test="${aprobado}">
                        <c:set var="esAdmin" value="${sessionScope.usuario.rol == 'ADMIN'}"/>
                        <c:set var="veSalarioAsesor" value="${esAdmin or sessionScope.usuario.empleadoId == credito.asesor.id}"/>
                        <c:set var="veSalarioDirector" value="${esAdmin or sessionScope.usuario.empleadoId == credito.director.id}"/>
                        <c:if test="${veSalarioAsesor}">Salario del asesor con esta comisión: <fmt:formatNumber value="${salarioAsesor}" pattern="$#,##0"/>.</c:if>
                        <c:if test="${veSalarioDirector}">Salario del director con esta comisión: <fmt:formatNumber value="${salarioDirector}" pattern="$#,##0"/>.</c:if>
                        <c:if test="${not veSalarioAsesor and not veSalarioDirector}">El salario de cada empleado solo lo ve su titular.</c:if>
                    </c:when>
                    <c:otherwise>Un crédito no aprobado no genera comisión.</c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<c:if test="${aprobado}">
    <div class="row mb-3">
        <div class="col-md-4 mb-2">
            <div class="card text-center"><div class="card-body">
                <h6 class="text-muted">Interés pagado</h6>
                <h4 class="mb-0"><fmt:formatNumber value="${credito.interesTotal}" pattern="$#,##0"/></h4>
            </div></div>
        </div>
        <div class="col-md-4 mb-2">
            <div class="card text-center"><div class="card-body">
                <h6 class="text-muted">Total pagado</h6>
                <h4 class="mb-0"><fmt:formatNumber value="${credito.totalPagado}" pattern="$#,##0"/></h4>
            </div></div>
        </div>
        <div class="col-md-4 mb-2">
            <div class="card text-center"><div class="card-body">
                <h6 class="text-muted">Mes en que los intereses igualan el monto</h6>
                <h4 class="mb-0">
                    <c:set var="mesIgual" value="${credito.mesInteresesIgualanMonto}"/>
                    <c:choose>
                        <c:when test="${empty mesIgual}">No ocurre</c:when>
                        <c:otherwise>Mes ${mesIgual}</c:otherwise>
                    </c:choose>
                </h4>
            </div></div>
        </div>
    </div>

    <div class="card">
        <div class="card-header"><h5 class="mb-0">Tabla de amortización</h5></div>
        <div class="table-responsive">
            <table class="table table-sm table-striped mb-0">
                <thead class="thead-dark">
                    <tr>
                        <th>Mes</th>
                        <th class="text-right">Cuota fija mensual</th>
                        <th class="text-right">Interés mensual</th>
                        <th class="text-right">Capital</th>
                        <th class="text-right">Saldo pendiente</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>0</td><td></td><td></td><td></td>
                        <td class="text-right"><fmt:formatNumber value="${credito.monto}" pattern="$#,##0"/></td>
                    </tr>
                    <c:forEach var="fila" items="${credito.amortizacion}">
                        <tr class="${fila.mes == mesIgual ? 'table-warning' : ''}">
                            <td>${fila.mes}</td>
                            <td class="text-right"><fmt:formatNumber value="${fila.cuota}" pattern="$#,##0"/></td>
                            <td class="text-right"><fmt:formatNumber value="${fila.interes}" pattern="$#,##0"/></td>
                            <td class="text-right"><fmt:formatNumber value="${fila.capital}" pattern="$#,##0"/></td>
                            <td class="text-right"><fmt:formatNumber value="${fila.saldo}" pattern="$#,##0"/></td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</c:if>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
