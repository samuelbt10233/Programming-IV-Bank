<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="es_CO" scope="request"/>
<c:set var="ruta" value="${requestScope['javax.servlet.forward.servlet_path']}"/>
<c:set var="raiz" value="${pageContext.request.contextPath}"/>
<c:set var="sesion" value="${sessionScope.usuario}"/>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no">

        <!-- Bootstrap CSS -->
        <link rel="stylesheet" href="https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css" integrity="sha384-ggOyR0iXCbMQv3Xipma34MD+dH/1fQ784/j6cY/iJTQUOhcWr7x9JvoRxT2MZw1T" crossorigin="anonymous">
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=IBM+Plex+Sans:wght@400;500;600;700&display=swap">
        <link rel="stylesheet" href="${raiz}/css/app.css">
        <script src="https://kit.fontawesome.com/f90d3bf50d.js" crossorigin="anonymous"></script>

        <title><c:out value="${param.titulo}"/> | Créditos BBB</title>
    </head>
    <body>
        <c:choose>
            <c:when test="${not empty sesion}">
                <nav class="riel" aria-label="Secciones">
                    <a class="riel-logo" href="${raiz}/inicio" title="Créditos BBB">B</a>
                    <a class="riel-item ${ruta == '/inicio' ? 'activo' : ''}" href="${raiz}/inicio"><i class="fas fa-home"></i>Inicio</a>
                    <c:if test="${sesion.rol != 'ASESOR'}">
                        <a class="riel-item ${ruta == '/empleados' ? 'activo' : ''}" href="${raiz}/empleados"><i class="fas fa-id-badge"></i>Empleados</a>
                    </c:if>
                    <a class="riel-item ${ruta == '/clientes' ? 'activo' : ''}" href="${raiz}/clientes"><i class="fas fa-users"></i>Clientes</a>
                    <a class="riel-item ${ruta == '/creditos' ? 'activo' : ''}" href="${raiz}/creditos"><i class="fas fa-file-invoice-dollar"></i>Créditos</a>
                    <a class="riel-item ${ruta == '/liquidacion' ? 'activo' : ''}" href="${raiz}/liquidacion"><i class="fas fa-money-check-alt"></i>Liquidación</a>
                    <c:if test="${sesion.rol == 'ADMIN'}">
                        <a class="riel-item ${ruta == '/instructivo' ? 'activo' : ''}" href="${raiz}/instructivo"><i class="fas fa-book"></i>Instructivo</a>
                    </c:if>
                </nav>
                <div class="area">
                    <header class="barra-sup">
                        <span class="marca">Créditos BBB</span>
                        <form class="usuario mb-0" action="${raiz}/logout" method="post">
                            <span class="nombre"><c:out value="${sesion.nombreCompleto != null ? sesion.nombreCompleto : sesion.nombreUsuario}"/></span>
                            <span class="etiqueta-rol"><c:out value="${sesion.rol}"/></span>
                            <button type="submit" class="btn-salir">Cerrar sesión</button>
                        </form>
                    </header>
                    <main class="contenido">
                        <h1 class="titulo-pagina"><c:out value="${param.titulo}"/></h1>
                        <c:if test="${not empty param.subtitulo}"><p class="subtitulo-pagina"><c:out value="${param.subtitulo}"/></p></c:if>
            </c:when>
            <c:otherwise>
                <main class="pagina-login">
            </c:otherwise>
        </c:choose>

        <c:if test="${not empty sessionScope.mensajeExito}">
            <div class="alert alert-success"><c:out value="${sessionScope.mensajeExito}"/></div>
            <c:remove var="mensajeExito" scope="session"/>
        </c:if>
        <c:if test="${not empty sessionScope.mensajeError}">
            <div class="alert alert-danger"><c:out value="${sessionScope.mensajeError}"/></div>
            <c:remove var="mensajeError" scope="session"/>
        </c:if>
