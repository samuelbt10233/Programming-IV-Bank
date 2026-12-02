<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:include page="/WEB-INF/paginas/comunes/cabecero.jsp">
    <jsp:param name="titulo" value="Instructivo"/>
</jsp:include>

<p class="lead">Guía de cada sección de Créditos BBB: qué hace, quién la usa y cómo.</p>

<div class="row">
    <nav class="col-lg-3 mb-3">
        <div class="list-group sticky-top">
            <a class="list-group-item list-group-item-action" href="#inicio">Inicio</a>
            <a class="list-group-item list-group-item-action" href="#empleados">Empleados</a>
            <a class="list-group-item list-group-item-action" href="#clientes">Clientes</a>
            <a class="list-group-item list-group-item-action" href="#creditos">Créditos</a>
            <a class="list-group-item list-group-item-action" href="#liquidacion">Liquidación</a>
            <a class="list-group-item list-group-item-action" href="#reglas">Reglas</a>
            <a class="list-group-item list-group-item-action" href="#permisos">Permisos por rol</a>
        </div>
    </nav>

    <div class="col-lg-9">
        <section id="inicio" class="card mb-3">
            <div class="card-header"><h5 class="mb-0"><i class="fas fa-home"></i> Inicio</h5></div>
            <div class="card-body">
                <p>Es lo primero que ve cada usuario al iniciar sesión, con su trabajo del día.</p>
                <ul class="mb-0">
                    <li><strong>Asesor:</strong> botones "Nuevo crédito" y "Nuevo cliente", sus clientes, sus créditos
                        (aprobados y no aprobados), sus comisiones y sus 5 créditos más recientes.</li>
                    <li><strong>Director:</strong> los créditos en los que figura como director, su comisión acumulada y
                        los 5 más recientes.</li>
                    <li><strong>Administrador:</strong> totales de empleados, clientes, créditos y nómina, y la lista de
                        empleados que todavía no tienen usuario.</li>
                </ul>
            </div>
        </section>

        <section id="empleados" class="card mb-3">
            <div class="card-header"><h5 class="mb-0"><i class="fas fa-id-badge"></i> Empleados</h5></div>
            <div class="card-body">
                <p><strong>Quién la usa:</strong> el administrador registra; el director solo consulta. El asesor no la ve.</p>
                <ol>
                    <li>En "Registrar empleado", elija el cargo (Asesor o Director) y escriba nombre, apellido, cédula,
                        salario básico y retención.</li>
                    <li>Escriba el usuario y la contraseña (dos veces) con que esa persona entrará al sistema.</li>
                    <li>Presione "Guardar". El empleado y su usuario se crean juntos: si el usuario ya existe, no se
                        guarda ninguno de los dos.</li>
                </ol>
                <p class="mb-0">Los empleados que no tengan usuario aparecen con la opción "Asignar usuario" en la tabla.
                    Para poder simular créditos debe existir al menos un asesor y un director.</p>
            </div>
        </section>

        <section id="clientes" class="card mb-3">
            <div class="card-header"><h5 class="mb-0"><i class="fas fa-users"></i> Clientes</h5></div>
            <div class="card-body">
                <p><strong>Quién la usa:</strong> el asesor crea, edita y elimina sus propios clientes. El director y el
                    administrador ven todos los clientes, sin modificarlos.</p>
                <ol>
                    <li>En "Creación de cliente", escriba nombre, apellido, cédula, ingreso mensual, egreso mensual,
                        antigüedad (años) y vinculación (empleado, independiente o pensionado).</li>
                    <li>El asesor que lo registra queda como su asesor.</li>
                    <li>Con "Editar" se cambian sus datos; los créditos que ya tenía no cambian, porque cada crédito
                        guarda los ingresos y egresos con que se evaluó.</li>
                    <li>"Eliminar" solo funciona si el cliente no tiene créditos.</li>
                </ol>
            </div>
        </section>

        <section id="creditos" class="card mb-3">
            <div class="card-header"><h5 class="mb-0"><i class="fas fa-file-invoice-dollar"></i> Créditos</h5></div>
            <div class="card-body">
                <p><strong>Quién la usa:</strong> el asesor solicita créditos y ve los suyos; el director y el
                    administrador ven todos.</p>
                <h6>Solicitud</h6>
                <ol>
                    <li>Elija uno de sus clientes, el director que respalda el crédito y el tipo de crédito.</li>
                    <li>Escriba el monto y el plazo en meses (no puede ser menor al plazo mínimo del tipo).</li>
                    <li>El sistema decide de inmediato si se aprueba, con las <a href="#reglas">reglas</a> de abajo.</li>
                </ol>
                <h6>Detalle</h6>
                <ul class="mb-0">
                    <li>Si se aprueba: cuota, tabla de amortización, interés total, total pagado y el mes en que los
                        intereses igualan el monto.</li>
                    <li>Si se rechaza por la cuota: el plazo que la haría aceptable y un botón para volver a simular. Si ningún
                        plazo logra una cuota aceptable, el sistema lo indica y hay que solicitar un monto menor.</li>
                    <li>Las comisiones del asesor y del director por ese crédito. Cada empleado ve solo su propio salario;
                        el administrador ve ambos.</li>
                </ul>
            </div>
        </section>

        <section id="liquidacion" class="card mb-3">
            <div class="card-header"><h5 class="mb-0"><i class="fas fa-money-check-alt"></i> Liquidación</h5></div>
            <div class="card-body">
                <p><strong>Quién la usa:</strong> el administrador ve la de todos y el total de la nómina; el asesor y el
                    director ven solo la propia.</p>
                <p class="mb-0">Salario a pagar = salario básico − retención + una comisión por cada crédito
                    <strong>aprobado</strong> en que participó, calculada sobre el monto. Los créditos no aprobados no
                    generan comisión.</p>
            </div>
        </section>

        <section id="reglas" class="card mb-3">
            <div class="card-header"><h5 class="mb-0"><i class="fas fa-balance-scale"></i> Reglas</h5></div>
            <div class="card-body">
                <p>Un crédito se aprueba solo si se cumplen las dos condiciones:</p>
                <ul>
                    <li>El superávit del cliente (ingresos − egresos) es al menos el 35 % de sus ingresos.</li>
                    <li>La cuota no supera el 35 % de sus ingresos.</li>
                </ul>
                <p>Cuota fija mensual: <code>R = A·i / (1 − (1+i)<sup>−n</sup>)</code>, con <em>A</em> el monto,
                    <em>i</em> la tasa mensual y <em>n</em> el plazo en meses.</p>
            </div>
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
        </section>

        <section id="permisos" class="card mb-3">
            <div class="card-header"><h5 class="mb-0"><i class="fas fa-user-shield"></i> Permisos por rol</h5></div>
            <div class="table-responsive">
                <table class="table mb-0">
                    <thead class="thead-light">
                        <tr><th>Pantalla</th><th>Administrador</th><th>Asesor</th><th>Director</th></tr>
                    </thead>
                    <tbody>
                        <tr><td>Empleados</td><td>registrar y crear su usuario</td><td>—</td><td>solo ver</td></tr>
                        <tr><td>Clientes</td><td>ver todos</td><td>crear, editar y eliminar los suyos</td><td>ver todos</td></tr>
                        <tr><td>Solicitar crédito</td><td>—</td><td>sí; él queda como asesor</td><td>—</td></tr>
                        <tr><td>Ver créditos</td><td>todos</td><td>los suyos</td><td>todos</td></tr>
                        <tr><td>Liquidación</td><td>la de cualquiera</td><td>solo la propia</td><td>solo la propia</td></tr>
                        <tr><td>Instructivo</td><td>sí</td><td>—</td><td>—</td></tr>
                    </tbody>
                </table>
            </div>
            <div class="card-footer text-muted small">Cada permiso también se valida en el servidor: si un usuario abre una
                dirección que no le corresponde, recibe "acceso denegado" (403).</div>
        </section>
    </div>
</div>

<jsp:include page="/WEB-INF/paginas/comunes/piePagina.jsp"/>
