package servicios;

import java.util.ArrayList;
import java.util.List;
import negocio.Credito;
import negocio.Empleado;

public class ServLiquidacionSalario {

    // salario normal + comision por el credito (polimorfismo segun el tipo de empleado)
    public double liquidar(Empleado empleado, Credito credito) {
        return empleado.liquidarSalario() + empleado.calcularComision(credito);
    }

    // liquidacion del empleado con las comisiones de todos los creditos en que participo
    public Liquidacion liquidar(Empleado empleado, List<Credito> creditos) {
        Liquidacion liquidacion = new Liquidacion(empleado);
        for (Credito credito : creditos) {
            double comision = empleado.calcularComision(credito);
            if (comision > 0) {
                liquidacion.agregar(new Comision(credito, empleado.getPorcentajeComision(credito.getTipoCredito()), comision));
            }
        }
        return liquidacion;
    }

    public static class Liquidacion {

        private final Empleado empleado;
        private final List<Comision> comisiones = new ArrayList<>();
        private double totalComisiones;

        Liquidacion(Empleado empleado) {
            this.empleado = empleado;
        }

        void agregar(Comision comision) {
            comisiones.add(comision);
            totalComisiones += comision.getValor();
        }

        public Empleado getEmpleado() {
            return empleado;
        }

        public List<Comision> getComisiones() {
            return comisiones;
        }

        public double getSalarioNormal() {
            return empleado.liquidarSalario();
        }

        public double getTotalComisiones() {
            return totalComisiones;
        }

        public double getSalarioTotal() {
            return empleado.liquidarSalario() + totalComisiones;
        }
    }

    public static class Comision {

        private final Credito credito;
        private final double porcentaje;
        private final double valor;

        Comision(Credito credito, double porcentaje, double valor) {
            this.credito = credito;
            this.porcentaje = porcentaje;
            this.valor = valor;
        }

        public Credito getCredito() {
            return credito;
        }

        public double getPorcentaje() {
            return porcentaje;
        }

        public double getValor() {
            return valor;
        }
    }
}
