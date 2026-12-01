package negocio;

import java.util.List;
import static org.junit.Assert.*;
import org.junit.Test;

public class CreditoTest {

    private Cliente cliente(double ingresos, double egresos) {
        return new Cliente("Emp", "Prueba", 123L, ingresos, egresos, Vinculacion.EMPLEADO);
    }

    private Credito credito(Cliente cliente, double monto, tipoCredito tipo, int plazo) {
        return new Asesor(1).simularCredito(cliente, new Director(2), monto, tipo, plazo);
    }

    // Mismos datos que la ejecucion del CLI: 5.000.000 a 36 meses de libre inversion
    @Test
    public void calculaIgualQueElCli() {
        Credito credito = credito(cliente(8000000, 2000000), 5000000, tipoCredito.LIBREINVERSION, 36);
        assertEquals(302172, Math.round(credito.getCuota()));
        assertEquals(0.05, credito.getTasa(), 0);
        assertEquals(5878202, Math.round(credito.getInteresTotal()));
        assertEquals(10878202, Math.round(credito.getTotalPagado()));
        assertTrue(credito.esAprobado());
        assertNull(credito.getMotivoRechazo());
    }

    @Test
    public void tablaDeAmortizacionTerminaEnCero() {
        Credito credito = credito(cliente(8000000, 2000000), 5000000, tipoCredito.LIBREINVERSION, 36);
        List<FilaAmortizacion> filas = credito.getAmortizacion();
        assertEquals(36, filas.size());
        assertEquals(250000, filas.get(0).getInteres(), 0.001);
        assertEquals(0, filas.get(35).getSaldo(), 0);
        assertEquals(credito.getInteresTotal(), filas.get(35).getInteresAcumulado(), 0.01);
    }

    @Test
    public void mesEnQueLosInteresesIgualanElMonto() {
        Credito credito = credito(cliente(8000000, 2000000), 5000000, tipoCredito.LIBREINVERSION, 36);
        int mes = credito.getMesInteresesIgualanMonto();
        List<FilaAmortizacion> filas = credito.getAmortizacion();
        assertTrue(filas.get(mes - 1).getInteresAcumulado() >= 5000000);
        assertTrue(filas.get(mes - 2).getInteresAcumulado() < 5000000);
        // vehiculo a 60 meses: los intereses totales (~726.000) nunca llegan al monto
        assertNull(credito(cliente(8000000, 0), 1000000, tipoCredito.VEHICULO, 60).getMesInteresesIgualanMonto());
    }

    @Test
    public void rechazaPorSuperavitInsuficiente() {
        // disponible 2.000.000 < 35 % de 8.000.000 = 2.800.000
        Credito credito = credito(cliente(8000000, 6000000), 1000000, tipoCredito.VEHICULO, 60);
        assertFalse(credito.esAprobado());
        assertTrue(credito.getMotivoRechazo().contains("capacidad de pago"));
    }

    @Test
    public void rechazaPorCuotaYSugierePlazo() {
        // cuota maxima 350.000; a 60 meses la cuota es ~431.520
        Credito credito = credito(cliente(1000000, 0), 15000000, tipoCredito.VEHICULO, 60);
        assertFalse(credito.esAprobado());
        assertTrue(credito.getMotivoRechazo().contains("cuota supera"));
        int plazo = credito.getPlazoAdecuado();
        assertEquals(99, plazo);
        assertTrue(credito(cliente(1000000, 0), 15000000, tipoCredito.VEHICULO, plazo).esAprobado());
        assertFalse(credito(cliente(1000000, 0), 15000000, tipoCredito.VEHICULO, plazo - 1).esAprobado());
    }

    @Test
    public void sinPlazoPosibleCuandoElInteresSuperaLaCuotaMaxima() {
        // interes del primer mes 500.000 > cuota maxima 350.000
        Credito credito = credito(cliente(1000000, 0), 10000000, tipoCredito.LIBREINVERSION, 36);
        assertNull(credito.getPlazoAdecuado());
    }

    @Test
    public void plazoAdecuadoRespetaElMinimoDelTipo() {
        Credito credito = credito(cliente(20000000, 0), 100000000, tipoCredito.VIVIENDA, 180);
        assertTrue(credito.esAprobado());
        assertEquals(Integer.valueOf(180), credito.getPlazoAdecuado());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaPlazoMenorAlMinimo() {
        credito(cliente(8000000, 0), 1000000, tipoCredito.VIVIENDA, 120);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaMontoNoPositivo() {
        credito(cliente(8000000, 0), 0, tipoCredito.VEHICULO, 60);
    }
}
