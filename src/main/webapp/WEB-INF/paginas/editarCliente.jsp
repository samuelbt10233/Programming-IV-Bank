<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Editar cliente"/>
</jsp:include>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card">
            <div class="card-header"><h5 class="mb-0">Actualizar datos del cliente</h5></div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/clientes" method="POST">
                    <input type="hidden" name="accion" value="actualizar">
                    <input type="hidden" name="idCliente" value="${cliente.id}">
                    <div class="form-row">
                        <div class="form-group col-sm-6">
                            <label for="nombre">Nombre</label>
                            <input type="text" class="form-control" id="nombre" name="nombre" maxlength="80" value="<c:out value='${cliente.nombre}'/>" required>
                        </div>
                        <div class="form-group col-sm-6">
                            <label for="apellido">Apellido</label>
                            <input type="text" class="form-control" id="apellido" name="apellido" maxlength="80" value="<c:out value='${cliente.apellido}'/>" required>
                        </div>
                    </div>
                    <div class="form-group">
                        <label for="cedula">Cédula</label>
                        <input type="number" class="form-control" id="cedula" name="cedula" min="1" step="1" value="${cliente.cedula}" required>
                    </div>
                    <div class="form-row">
                        <div class="form-group col-sm-6">
                            <label for="ingreso">Ingreso mensual</label>
                            <input type="number" class="form-control" id="ingreso" name="ingreso" min="0" step="any" value="${cliente.ingreso % 1 == 0 ? Math.round(cliente.ingreso) : cliente.ingreso}" required>
                        </div>
                        <div class="form-group col-sm-6">
                            <label for="egreso">Egreso mensual</label>
                            <input type="number" class="form-control" id="egreso" name="egreso" min="0" step="any" value="${cliente.egresos % 1 == 0 ? Math.round(cliente.egresos) : cliente.egresos}" required>
                        </div>
                    </div>
                    <div class="form-row">
                        <div class="form-group col-sm-6">
                            <label for="antiguedad">Antigüedad (años)</label>
                            <input type="number" class="form-control" id="antiguedad" name="antiguedad" min="0" step="1" value="${cliente.antiguedad}" required>
                        </div>
                        <div class="form-group col-sm-6">
                            <label for="vinculacion">Vinculación</label>
                            <select class="form-control" id="vinculacion" name="vinculacion" required>
                                <c:forEach var="vinculacion" items="${vinculaciones}">
                                    <option value="${vinculacion.codigo}" ${cliente.vinculacion == vinculacion ? 'selected' : ''}>${vinculacion.nombre}</option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <p class="text-muted small">Los cambios de ingresos y egresos aplican a los créditos nuevos. Los créditos ya registrados conservan los datos con los que se evaluaron.</p>
                    <button class="btn btn-primary" type="submit">Guardar cambios</button>
                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/clientes">Cancelar</a>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
