<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Empleados"/>
</jsp:include>

<c:set var="esAdmin" value="${sessionScope.usuario.rol == 'ADMIN'}"/>
<div class="row">
    <div class="${esAdmin ? 'col-xl-8' : 'col-12'} mb-4">
        <div class="card">
            <div class="table-responsive">
                <table class="table table-striped mb-0">
                    <thead class="thead-dark">
                        <tr>
                            <th>Cargo</th>
                            <th>Nombre</th>
                            <th>Cédula</th>
                            <th class="text-right">Salario básico</th>
                            <th class="text-right">Retención</th>
                            <th>Usuario</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="empleado" items="${empleados}">
                            <tr>
                                <td><span class="badge ${empleado.cargo == 'Director' ? 'badge-warning' : 'badge-info'}">${empleado.cargo}</span></td>
                                <td><c:out value="${empleado.nombreCompleto}"/></td>
                                <td>${empleado.cedula}</td>
                                <td class="text-right"><fmt:formatNumber value="${empleado.salario}" pattern="$#,##0"/></td>
                                <td class="text-right"><fmt:formatNumber value="${empleado.retencion}" pattern="$#,##0"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty usuarios[empleado.id]}"><c:out value="${usuarios[empleado.id]}"/></c:when>
                                        <c:when test="${esAdmin}">
                                            <details>
                                                <summary class="btn btn-sm btn-outline-primary">Asignar usuario</summary>
                                                <form action="${pageContext.request.contextPath}/empleados" method="POST" class="mt-2">
                                                    <input type="hidden" name="accion" value="asignarUsuario">
                                                    <input type="hidden" name="idEmpleado" value="${empleado.id}">
                                                    <input type="text" class="form-control form-control-sm mb-1" name="usuario" placeholder="Usuario" maxlength="40" required>
                                                    <input type="password" class="form-control form-control-sm mb-1" name="clave" placeholder="Contraseña (mín. 8)" minlength="8" autocomplete="new-password" required>
                                                    <input type="password" class="form-control form-control-sm mb-1" name="clave2" placeholder="Repita la contraseña" minlength="8" autocomplete="new-password" required>
                                                    <button class="btn btn-sm btn-primary btn-block" type="submit">Guardar</button>
                                                </form>
                                            </details>
                                        </c:when>
                                        <c:otherwise><span class="text-muted">Sin usuario</span></c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty empleados}">
                            <tr><td colspan="6" class="text-center text-muted">${esAdmin ? 'Registre al menos un asesor y un director para poder simular créditos' : 'Aún no hay empleados registrados'}</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <c:if test="${esAdmin}">
    <div class="col-xl-4">
        <div class="card">
            <div class="card-header bg-info text-white"><h5 class="mb-0">Registrar empleado</h5></div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/empleados" method="POST">
                    <div class="form-group">
                        <label for="cargo">Cargo</label>
                        <select class="form-control" id="cargo" name="cargo" required>
                            <option value="ASESOR">Asesor</option>
                            <option value="DIRECTOR">Director</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="nombre">Nombre</label>
                        <input type="text" class="form-control" id="nombre" name="nombre" maxlength="80" required>
                    </div>
                    <div class="form-group">
                        <label for="apellido">Apellido</label>
                        <input type="text" class="form-control" id="apellido" name="apellido" maxlength="80" required>
                    </div>
                    <div class="form-group">
                        <label for="cedula">Cédula</label>
                        <input type="number" class="form-control" id="cedula" name="cedula" min="1" step="1" required>
                    </div>
                    <div class="form-group">
                        <label for="salario">Salario básico</label>
                        <input type="number" class="form-control" id="salario" name="salario" min="1" step="any" required>
                    </div>
                    <div class="form-group">
                        <label for="retencion">Retención</label>
                        <input type="number" class="form-control" id="retencion" name="retencion" min="0" step="any" value="0" required>
                    </div>
                    <div class="form-group">
                        <label for="usuario">Usuario</label>
                        <input type="text" class="form-control" id="usuario" name="usuario" maxlength="40" required>
                    </div>
                    <div class="form-group">
                        <label for="clave">Contraseña</label>
                        <input type="password" class="form-control" id="clave" name="clave" minlength="8" autocomplete="new-password" required>
                    </div>
                    <div class="form-group">
                        <label for="clave2">Repita la contraseña</label>
                        <input type="password" class="form-control" id="clave2" name="clave2" minlength="8" autocomplete="new-password" required>
                    </div>
                    <button class="btn btn-primary btn-block" type="submit"><i class="fas fa-user-plus"></i> Guardar</button>
                </form>
            </div>
        </div>
    </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
