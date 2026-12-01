package negocio;

import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;
import org.junit.Test;
import servicios.ServLiquidacionSalario;

public class LiquidacionTest {

    private Asesor asesor() {
        Asesor asesor = new Asesor(1);
        asesor.setSalario(3000000);
        asesor.setRetencion(100000);
        return asesor;
    }

    private Director director() {
        Director director = new Director(2);
        director.setSalario(6000000);
        director.setRetencion(300000);
        return director;
    }

    private Credito credito(Asesor asesor, Director director, double ingresos, double monto, tipoCredito tipo, int plazo) {
        Cliente cliente = new Cliente("Emp", "Prueba", 123L, ingresos, 0, Vinculacion.EMPLEADO);
        return asesor.simularCredito(cliente, director, monto, tipo, plazo);
    }

    // Mismo resultado que la ejecucion del CLI
    @Test
    public void liquidaIgualQueElCli() {
        Asesor asesor = asesor();
        Director director = director();
        Credito credito = credito(asesor, director, 8000000, 5000000, tipoCredito.LIBREINVERSION, 36);
        ServLiquidacionSalario servicio = new ServLiquidacionSalario();

        assertEquals(2975000, servicio.liquidar(asesor, credito), 0.001);
        assertEquals(5825000, servicio.liquidar(director, credito), 0.001);
    }

    @Test
    public void porcentajesPorPolimorfismo() {
        List<Empleado> empleados = Arrays.asList(asesor(), director());
        double[][] esperados = {{0.02, 0.025, 0.015}, {0.03, 0.04, 0.025}};
        tipoCredito[] tipos = {tipoCredito.VEHICULO, tipoCredito.VIVIENDA, tipoCredito.LIBREINVERSION};
        for (int e = 0; e < empleados.size(); e++) {
            for (int t = 0; t < tipos.length; t++) {
                assertEquals(esperados[e][t], empleados.get(e).getPorcentajeComision(tipos[t]), 0);
            }
        }
    }

    @Test
    public void sumaSoloCreditosAprobadosEnQueParticipa() {
        Asesor asesor = asesor();
        Director director = director();
        Asesor otroAsesor = new Asesor(3);
        Credito aprobado = credito(asesor, director, 8000000, 5000000, tipoCredito.LIBREINVERSION, 36);
        Credito rechazado = credito(asesor, director, 1000000, 50000000, tipoCredito.VEHICULO, 60);
        Credito deOtroAsesor = credito(otroAsesor, director, 20000000, 10000000, tipoCredito.VEHICULO, 60);
        List<Credito> creditos = Arrays.asList(aprobado, rechazado, deOtroAsesor);
        ServLiquidacionSalario servicio = new ServLiquidacionSalario();

        ServLiquidacionSalario.Liquidacion delAsesor = servicio.liquidar(asesor, creditos);
        assertEquals(1, delAsesor.getComisiones().size());
        assertEquals(75000, delAsesor.getTotalComisiones(), 0.001);
        assertEquals(2975000, delAsesor.getSalarioTotal(), 0.001);

        // director: 2,5 % de 5.000.000 + 3 % de 10.000.000
        ServLiquidacionSalario.Liquidacion delDirector = servicio.liquidar(director, creditos);
        assertEquals(2, delDirector.getComisiones().size());
        assertEquals(425000, delDirector.getTotalComisiones(), 0.001);
        assertEquals(6125000, delDirector.getSalarioTotal(), 0.001);
    }
}
