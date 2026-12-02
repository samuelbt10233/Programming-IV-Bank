<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        </main>
        <c:if test="${not empty sessionScope.usuario}">
                    <footer class="pie">Créditos BBB · Programación IV</footer>
                </div>
        </c:if>
    </body>
</html>
