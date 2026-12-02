package servicios;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import negocio.Asesor;
import negocio.Cliente;
import negocio.Credito;
import negocio.Director;
import negocio.Vinculacion;
import negocio.tipoCredito;
import static org.junit.Assert.*;
import org.junit.Test;

public class ServResumenTest {

    private final ServResumen servicio = new ServResumen();

    private Credito credito(int id, int idDirector, LocalDateTime fecha) {
        Cliente cliente = new Cliente("Emp", "Prueba", 123L, 8000000, 2000000, Vinculacion.EMPLEADO);
        Credito credito = new Asesor(1).simularCredito(cliente, new Director(idDirector), 5000000, tipoCredito.LIBREINVERSION, 36);
        credito.setId(id);
        credito.setFecha(fecha);
        return credito;
    }

    private LocalDateTime diciembre(int dia) {
        return LocalDateTime.of(2026, 12, dia, 10, 0);
    }

    @Test
    public void participadosFiltraPorDirector() {
        List<Credito> lista = Arrays.asList(credito(1, 2, diciembre(1)), credito(2, 3, diciembre(2)), credito(3, 2, diciembre(3)));
        List<Credito> resultado = servicio.participados(new Director(2), lista);
        assertEquals(2, resultado.size());
        assertEquals(1, resultado.get(0).getId());
        assertEquals(3, resultado.get(1).getId());
    }

    @Test
    public void participadosSinCoincidencias() {
        List<Credito> lista = Arrays.asList(credito(1, 2, diciembre(1)), credito(2, 3, diciembre(2)));
        assertTrue(servicio.participados(new Director(9), lista).isEmpty());
    }

    @Test
    public void recientesOrdenaYLimita() {
        List<Credito> lista = new ArrayList<>(Arrays.asList(credito(1, 2, diciembre(1)), credito(2, 2, diciembre(3)), credito(3, 2, diciembre(2))));
        List<Credito> resultado = servicio.recientes(lista, 2);
        assertEquals(2, resultado.size());
        assertEquals(diciembre(3), resultado.get(0).getFecha());
        assertEquals(diciembre(2), resultado.get(1).getFecha());
        assertEquals(1, lista.get(0).getId());
        assertEquals(3, lista.size());
    }

    @Test
    public void recientesConFechaNulaVanAlFinal() {
        List<Credito> lista = Arrays.asList(credito(1, 2, null), credito(2, 2, diciembre(1)), credito(3, 2, diciembre(2)));
        List<Credito> resultado = servicio.recientes(lista, 5);
        assertEquals(3, resultado.size());
        assertEquals(3, resultado.get(0).getId());
        assertEquals(1, resultado.get(2).getId());
    }
}
