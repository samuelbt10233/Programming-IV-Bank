package negocio;

public class Director extends Empleado {

    public Director() {
    }

    public Director(int id) {
        this.id = id;
    }

    @Override
    public String getCargo() {
        return "Director";
    }

    @Override
    public double getPorcentajeComision(tipoCredito tipo) {
        return tipo.getComisionDirector();
    }

    @Override
    public boolean participaEn(Credito credito) {
        return credito.getDirector() != null && credito.getDirector().getId() == id;
    }
}
