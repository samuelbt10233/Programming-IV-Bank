package negocio;

public enum tipoCredito {

    // nombre, tasa mensual, plazo minimo en meses, comision director, comision asesor
    VEHICULO("Vehículo", 0.02, 5 * 12, 0.03, 0.02),
    VIVIENDA("Vivienda", 0.009, 15 * 12, 0.04, 0.025),
    LIBREINVERSION("Libre inversión", 0.05, 3 * 12, 0.025, 0.015);

    private final String nombre;

    private final double tasa;

    private final int plazoMinimo;

    private final double comisionDirector;

    private final double comisionAsesor;

    private tipoCredito(String nombre, double tasa, int plazoMinimo, double comisionDirector, double comisionAsesor) {
        this.nombre = nombre;
        this.tasa = tasa;
        this.plazoMinimo = plazoMinimo;
        this.comisionDirector = comisionDirector;
        this.comisionAsesor = comisionAsesor;
    }

    public String getNombre() {
        return nombre;
    }

    public double getTasa() {
        return tasa;
    }

    public int getPlazoMinimo() {
        return plazoMinimo;
    }

    public double getComisionDirector() {
        return comisionDirector;
    }

    public double getComisionAsesor() {
        return comisionAsesor;
    }

    // necesario para leer la constante desde JSP (EL no accede a name())
    public String getCodigo() {
        return name();
    }
}
