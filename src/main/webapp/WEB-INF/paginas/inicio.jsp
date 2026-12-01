<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Simulador de créditos"/>
</jsp:include>

<p class="lead">
    El asesor registra a los clientes y les simula un crédito. El crédito se aprueba solo si el cliente
    tiene un superávit de al menos el 35 % de sus ingresos y la cuota no supera ese 35 %.
    Por cada crédito aprobado, el asesor y el director reciben una comisión sobre el monto.
</p>

<c:set var="columna" value="${sessionScope.usuario.rol == 'ASESOR' ? 'col-lg-4' : 'col-lg-3'}"/>
<div class="row">
    <c:if test="${sessionScope.usuario.rol != 'ASESOR'}">
    <div class="col-md-6 ${columna} mb-3">
        <div class="card h-100">
            <div class="card-body">
                <h6 class="text-muted">Paso 1</h6>
                <h5 class="card-title">Empleados</h5>
                <p class="display-4 mb-2">${totalEmpleados}</p>
                <p class="card-text">Asesores y directores con su salario básico y retención.</p>
            </div>
            <div class="card-footer bg-transparent">
                <a href="${pageContext.request.contextPath}/empleados" class="btn btn-outline-primary btn-block">${sessionScope.usuario.rol == 'ADMIN' ? 'Registrar empleado' : 'Ver empleados'}</a>
            </div>
        </div>
    </div>
    </c:if>
    <div class="col-md-6 ${columna} mb-3">
        <div class="card h-100">
            <div class="card-body">
                <h6 class="text-muted">Paso 2</h6>
                <h5 class="card-title">Clientes</h5>
                <p class="display-4 mb-2">${totalClientes}</p>
                <p class="card-text">Ingresos, egresos, antigüedad y vinculación de cada cliente.</p>
            </div>
            <div class="card-footer bg-transparent">
                <a href="${pageContext.request.contextPath}/clientes" class="btn btn-outline-primary btn-block">${sessionScope.usuario.rol == 'ASESOR' ? 'Registrar cliente' : 'Ver clientes'}</a>
            </div>
        </div>
    </div>
    <div class="col-md-6 ${columna} mb-3">
        <div class="card h-100">
            <div class="card-body">
                <h6 class="text-muted">Paso 3</h6>
                <h5 class="card-title">Créditos</h5>
                <p class="display-4 mb-2">${totalCreditos}</p>
                <p class="card-text">${creditosAprobados} aprobados. Simulación, decisión y tabla de amortización.</p>
            </div>
            <div class="card-footer bg-transparent">
                <a href="${pageContext.request.contextPath}/creditos" class="btn btn-primary btn-block">${sessionScope.usuario.rol == 'ASESOR' ? 'Solicitar crédito' : 'Ver créditos'}</a>
            </div>
        </div>
    </div>
    <div class="col-md-6 ${columna} mb-3">
        <div class="card h-100">
            <div class="card-body">
                <h6 class="text-muted">Paso 4</h6>
                <h5 class="card-title">Liquidación</h5>
                <p class="display-4 mb-2"><i class="fas fa-money-check-alt"></i></p>
                <p class="card-text">Salario de cada empleado más sus comisiones por créditos aprobados.</p>
            </div>
            <div class="card-footer bg-transparent">
                <a href="${pageContext.request.contextPath}/liquidacion" class="btn btn-outline-primary btn-block">Ver liquidación</a>
            </div>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header"><h5 class="mb-0">Tipos de crédito</h5></div>
    <div class="table-responsive">
        <table class="table mb-0">
            <thead class="thead-light">
                <tr><th>Tipo</th><th class="text-right">Tasa mensual</th><th class="text-right">Plazo mínimo</th><th class="text-right">Comisión director</th><th class="text-right">Comisión asesor</th></tr>
            </thead>
            <tbody>
                <tr><td>Vehículo</td><td class="text-right">2 %</td><td class="text-right">60 meses</td><td class="text-right">3 %</td><td class="text-right">2 %</td></tr>
                <tr><td>Vivienda</td><td class="text-right">0,9 %</td><td class="text-right">180 meses</td><td class="text-right">4 %</td><td class="text-right">2,5 %</td></tr>
                <tr><td>Libre inversión</td><td class="text-right">5 %</td><td class="text-right">36 meses</td><td class="text-right">2,5 %</td><td class="text-right">1,5 %</td></tr>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
