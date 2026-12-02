<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="es_CO" scope="request"/>
<c:set var="ruta" value="${requestScope['javax.servlet.forward.servlet_path']}"/>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">

        <!-- Bootstrap CSS -->
        <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css" integrity="sha384-ggOyR0iXCbMQv3Xipma34MD+dH/1fQ784/j6cY/iJTQUOhcWr7x9JvoRxT2MZw1T" crossorigin="anonymous">
        <script src="https://kit.fontawesome.com/f90d3bf50d.js" crossorigin="anonymous"></script>

        <title><c:out value="${param.titulo}"/> | Créditos BBB</title>
    </head>
    <body class="d-flex flex-column min-vh-100">
        <header id="main-header">
            <nav class="navbar navbar-expand-md navbar-dark bg-primary">
                <div class="container-fluid px-md-4">
                    <a class="navbar-brand" href="${pageContext.request.contextPath}/inicio"><i class="fas fa-university"></i> Créditos BBB</a>
                    <c:if test="${not empty sessionScope.usuario}">
                        <ul class="navbar-nav flex-row flex-wrap flex-lg-nowrap">
                            <c:if test="${sessionScope.usuario.rol != 'ASESOR'}">
                                <li class="nav-item mr-3"><a class="nav-link ${ruta == '/empleados' ? 'active' : ''}" href="${pageContext.request.contextPath}/empleados">Empleados</a></li>
                            </c:if>
                            <li class="nav-item mr-3"><a class="nav-link ${ruta == '/clientes' ? 'active' : ''}" href="${pageContext.request.contextPath}/clientes">Clientes</a></li>
                            <li class="nav-item mr-3"><a class="nav-link ${ruta == '/creditos' ? 'active' : ''}" href="${pageContext.request.contextPath}/creditos">Créditos</a></li>
                            <li class="nav-item mr-3"><a class="nav-link ${ruta == '/liquidacion' ? 'active' : ''}" href="${pageContext.request.contextPath}/liquidacion">Liquidación</a></li>
                            <c:if test="${sessionScope.usuario.rol == 'ADMIN'}">
                                <li class="nav-item"><a class="nav-link ${ruta == '/instructivo' ? 'active' : ''}" href="${pageContext.request.contextPath}/instructivo">Instructivo</a></li>
                            </c:if>
                        </ul>
                        <form class="form-inline ml-md-auto" action="${pageContext.request.contextPath}/logout" method="post">
                            <span class="navbar-text text-white mr-2 d-none d-xl-inline"><c:out value="${sessionScope.usuario.nombreCompleto != null ? sessionScope.usuario.nombreCompleto : sessionScope.usuario.nombreUsuario}"/></span>
                            <span class="badge badge-light mr-3"><c:out value="${sessionScope.usuario.rol}"/></span>
                            <button type="submit" class="btn btn-sm btn-outline-light text-nowrap">Cerrar sesión</button>
                        </form>
                    </c:if>
                </div>
            </nav>
        </header>

        <main class="container-fluid px-md-4 my-4 flex-grow-1">
            <h2 class="mb-3"><c:out value="${param.titulo}"/></h2>

            <c:if test="${not empty sessionScope.mensajeExito}">
                <div class="alert alert-success"><c:out value="${sessionScope.mensajeExito}"/></div>
                <c:remove var="mensajeExito" scope="session"/>
            </c:if>
            <c:if test="${not empty sessionScope.mensajeError}">
                <div class="alert alert-danger"><c:out value="${sessionScope.mensajeError}"/></div>
                <c:remove var="mensajeError" scope="session"/>
            </c:if>
