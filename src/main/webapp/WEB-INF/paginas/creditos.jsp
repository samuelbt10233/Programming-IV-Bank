<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Créditos"/>
</jsp:include>

<div class="row">
    <div class="${sessionScope.usuario.rol == 'ASESOR' ? 'col-xl-8' : 'col-12'} mb-4">
        <div class="card">
            <div class="table-responsive">
                <table class="table table-striped mb-0">
                    <thead class="thead-dark">
                        <tr>
                            <th>#</th>
                            <th>Cliente</th>
                            <th>Tipo</th>
                            <th class="text-right">Monto</th>
                            <th class="text-right">Cuota</th>
                            <th>Estado</th>
                            <th></th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="credito" items="${creditos}">
                            <tr>
                                <td>${credito.id}</td>
                                <td><c:out value="${credito.cliente.nombreCompleto}"/></td>
                                <td>${credito.tipoCredito.nombre}<br><small class="text-muted">${credito.plazo} meses</small></td>
                                <td class="text-right"><fmt:formatNumber value="${credito.monto}" pattern="$#,##0"/></td>
                                <td class="text-right"><fmt:formatNumber value="${credito.cuota}" pattern="$#,##0"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${credito.esAprobado()}"><span class="badge badge-success">Aprobado</span></c:when>
                                        <c:otherwise><span class="badge badge-danger">No aprobado</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <a class="btn btn-sm btn-secondary" href="${pageContext.request.contextPath}/creditos?accion=ver&idCredito=${credito.id}">
                                        <i class="fas fa-angle-double-right"></i> Ver
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty creditos}">
                            <tr><td colspan="7" class="text-center text-muted">Aún no hay créditos solicitados</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${sessionScope.usuario.rol == 'ASESOR'}">
    <div class="col-xl-4">
        <div class="card">
            <div class="card-header bg-info text-white"><h5 class="mb-0">Solicitud de crédito</h5></div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty clientes or empty directores}">
                        <p class="text-muted mb-0">
                            Para simular un crédito necesita al menos un cliente suyo y un director.
                            <c:if test="${empty clientes}">Registre sus clientes en <a href="${pageContext.request.contextPath}/clientes">Clientes</a>.</c:if>
                            <c:if test="${empty directores}">Pida al administrador que registre un director.</c:if>
                        </p>
                    </c:when>
                    <c:otherwise>
                        <form action="${pageContext.request.contextPath}/creditos" method="POST">
                            <div class="form-group">
                                <label for="idCliente">Cliente</label>
                                <select class="form-control" id="idCliente" name="idCliente" required>
                                    <c:forEach var="cliente" items="${clientes}">
                                        <option value="${cliente.id}">
                                            <c:out value="${cliente.nombreCompleto}"/> – CC ${cliente.cedula}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="idDirector">Director</label>
                                <select class="form-control" id="idDirector" name="idDirector" required>
                                    <c:forEach var="director" items="${directores}">
                                        <option value="${director.id}"><c:out value="${director.nombreCompleto}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="tipo">Tipo de crédito</label>
                                <select class="form-control" id="tipo" name="tipo" required>
                                    <c:forEach var="tipo" items="${tipos}">
                                        <option value="${tipo.codigo}" data-plazo-minimo="${tipo.plazoMinimo}">
                                            ${tipo.nombre} – <fmt:formatNumber value="${tipo.tasa}" type="percent" maxFractionDigits="1"/> mensual
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="form-group">
                                <label for="monto">Monto a solicitar</label>
                                <input type="number" class="form-control" id="monto" name="monto" min="1" step="any" required>
                            </div>
                            <div class="form-group">
                                <label for="plazo">Plazo en meses</label>
                                <input type="number" class="form-control" id="plazo" name="plazo" min="1" step="1" required>
                                <small class="form-text text-muted" id="ayudaPlazo"></small>
                            </div>
                            <button class="btn btn-primary btn-block" type="submit"><i class="fas fa-calculator"></i> Simular crédito</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
    </c:if>
</div>

<script>
    // Ajusta el plazo minimo segun el tipo
    (function () {
        var tipo = document.getElementById('tipo');
        var plazo = document.getElementById('plazo');
        var ayuda = document.getElementById('ayudaPlazo');
        if (!tipo) {
            return;
        }
        function actualizarPlazo() {
            var minimo = tipo.options[tipo.selectedIndex].getAttribute('data-plazo-minimo');
            plazo.min = minimo;
            ayuda.textContent = 'Mínimo ' + minimo + ' meses para este tipo de crédito.';
            if (!plazo.value || Number(plazo.value) < Number(minimo)) {
                plazo.value = minimo;
            }
        }
        tipo.addEventListener('change', actualizarPlazo);
        actualizarPlazo();
    })();
</script>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
