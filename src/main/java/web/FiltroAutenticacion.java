package web;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Exige una sesion iniciada en todas las rutas salvo /login y la hoja de estilos
 * (/css/), que el login necesita. No lee parametros para no interferir con la
 * codificacion que fija FiltroCodificacion.
 */
@WebFilter("/*")
public class FiltroAutenticacion implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        // La hoja de estilos es publica: la necesita la pagina de login
        if (req.getServletPath().startsWith("/css/")) {
            chain.doFilter(request, response);
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        HttpSession sesion = req.getSession(false);
        boolean autenticado = sesion != null && sesion.getAttribute(Acceso.ATRIBUTO) != null;
        if (autenticado || "/login".equals(req.getServletPath())) {
            chain.doFilter(request, response);
        } else {
            Peticiones.redirigir(req, resp, "/login");
        }
    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void destroy() {
    }
}
