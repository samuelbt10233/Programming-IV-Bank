package negocio;

public abstract class Empleado extends Persona {

    protected double salario;

    protected double retencion;

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    public double getRetencion() {
        return retencion;
    }

    public void setRetencion(double retencion) {
        this.retencion = retencion;
    }

    // salario normal: basico menos retencion
    public double liquidarSalario() {
        return salario - retencion;
    }

    // "Asesor" o "Director"
    public abstract String getCargo();

    // porcentaje de comision segun el tipo de credito; cada subclase lo define (polimorfismo)
    public abstract double getPorcentajeComision(tipoCredito tipo);

    // indica si el empleado intervino en el credito como asesor o como director
    public abstract boolean participaEn(Credito credito);

    // comision sobre el monto solicitado, solo si el credito fue aprobado y el empleado participo
    public double calcularComision(Credito credito) {
        if (credito == null || !credito.esAprobado() || !participaEn(credito)) {
            return 0;
        }
        return credito.getMonto() * getPorcentajeComision(credito.getTipoCredito());
    }
}
