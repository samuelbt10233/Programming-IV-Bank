package negocio;

public enum Vinculacion {

    EMPLEADO("Empleado"), INDEPENDIENTE("Independiente"), PENSIONADO("Pensionado");

    private final String nombre;

    private Vinculacion(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigo() {
        return name();
    }
}
