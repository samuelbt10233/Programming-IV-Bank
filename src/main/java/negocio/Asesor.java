package negocio;

public class Asesor extends Empleado {

    public Asesor() {
    }

    public Asesor(int id) {
        this.id = id;
    }

    // el asesor queda como responsable del cliente
    public void registrarCliente(Cliente cliente) {
        cliente.setAsesor(this);
    }

    public Credito simularCredito(Cliente cliente, Director director, double monto, tipoCredito tipo, int plazo) {
        Credito credito = new Credito();
        credito.setCliente(cliente);
        credito.setAsesor(this);
        credito.setDirector(director);
        credito.setTipoCredito(tipo);
        credito.setPlazo(plazo);
        credito.setMonto(monto);
        return credito;
    }

    @Override
    public String getCargo() {
        return "Asesor";
    }

    @Override
    public double getPorcentajeComision(tipoCredito tipo) {
        return tipo.getComisionAsesor();
    }

    @Override
    public boolean participaEn(Credito credito) {
        return credito.getAsesor() != null && credito.getAsesor().getId() == id;
    }
}
