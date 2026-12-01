package negocio;

public class Cliente extends Persona {

    // porcentaje minimo de superavit requerido para el desembolso
    public static final double PORCENTAJE_SUPERAVIT = 0.35;

    private double ingresos;

    private int antiguedad;

    private double egresos;

    private Vinculacion vinculacion;

    private Asesor asesor;

    public Cliente() {
    }

    public Cliente(String nombre, String apellido, long cedula, double ingresos, double egresos, Vinculacion vinculacion) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedula = cedula;
        this.ingresos = ingresos;
        this.egresos = egresos;
        this.vinculacion = vinculacion;
    }

    public double getIngreso() {
        return ingresos;
    }

    public void setIngreso(double ingresos) {
        this.ingresos = ingresos;
    }

    public int getAntiguedad() {
        return antiguedad;
    }

    public void setAntiguedad(int antiguedad) {
        this.antiguedad = antiguedad;
    }

    public double getEgresos() {
        return egresos;
    }

    public void setEgresos(double egresos) {
        this.egresos = egresos;
    }

    public Vinculacion getVinculacion() {
        return vinculacion;
    }

    public void setVinculacion(Vinculacion vinculacion) {
        this.vinculacion = vinculacion;
    }

    public Asesor getAsesor() {
        return asesor;
    }

    public void setAsesor(Asesor asesor) {
        this.asesor = asesor;
    }

    // ingresos - egresos
    public double getDisponible() {
        return ingresos - egresos;
    }

    // 35% de los ingresos: superavit minimo exigido y tope de la cuota
    public double getCuotaMaxima() {
        return ingresos * PORCENTAJE_SUPERAVIT;
    }

    public boolean tieneSuperavitSuficiente() {
        return ingresos > 0 && getDisponible() >= getCuotaMaxima();
    }
}
