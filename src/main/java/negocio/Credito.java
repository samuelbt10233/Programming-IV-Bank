package negocio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Credito {

    private int id;

    private LocalDateTime fecha;

    private double monto;

    private int plazo;

    private double tasa;

    private double cuota;

    private Cliente cliente;

    private Asesor asesor;

    private Director director;

    private tipoCredito tipoCredito;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
        this.monto = monto;
        this.cuota = calcularCuota();
    }

    public int getPlazo() {
        return plazo;
    }

    // El plazo no puede ser menor al minimo del tipo de credito
    public void setPlazo(int plazo) {
        if (tipoCredito != null && plazo < tipoCredito.getPlazoMinimo()) {
            throw new IllegalArgumentException("El plazo mínimo para " + tipoCredito.getNombre()
                    + " es de " + tipoCredito.getPlazoMinimo() + " meses");
        }
        this.plazo = plazo;
        this.cuota = calcularCuota();
    }

    public double getTasa() {
        return tasa;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Asesor getAsesor() {
        return asesor;
    }

    public void setAsesor(Asesor asesor) {
        this.asesor = asesor;
    }

    public Director getDirector() {
        return director;
    }

    public void setDirector(Director director) {
        this.director = director;
    }

    public tipoCredito getTipoCredito() {
        return tipoCredito;
    }

    public void setTipoCredito(tipoCredito tipoCredito) {
        this.tipoCredito = tipoCredito;
        this.tasa = tipoCredito.getTasa();
        if (plazo < tipoCredito.getPlazoMinimo()) {
            this.plazo = tipoCredito.getPlazoMinimo();
        }
        this.cuota = calcularCuota();
    }

    public double getCuota() {
        return cuota;
    }

    // Se desembolsa solo si el superavit es >= 35% y la cuota no supera ese 35%
    public boolean esAprobado() {
        return cliente != null
                && cliente.tieneSuperavitSuficiente()
                && cuota <= cliente.getCuotaMaxima();
    }

    // Motivo del rechazo, o null si el credito es aprobado
    public String getMotivoRechazo() {
        if (esAprobado()) {
            return null;
        }
        if (!cliente.tieneSuperavitSuficiente()) {
            return "No es posible realizar la operación por su capacidad de pago (superávit menor al 35 % de los ingresos)";
        }
        return "No es posible realizar la operación: la cuota supera el 35 % de los ingresos";
    }

    /**
     * Tabla de amortizacion con cuota fija. Equivale a obtenerAmortizacion()
     * del CLI, pero devuelve las filas en lugar de imprimirlas.
     */
    public List<FilaAmortizacion> getAmortizacion() {
        List<FilaAmortizacion> filas = new ArrayList<>();
        double interesPagado = 0;
        double restante = monto;
        for (int mes = 1; mes <= plazo; mes++) {
            double interesMensual = restante * tasa;
            double capital = cuota - interesMensual;
            restante -= capital;
            interesPagado += interesMensual;
            // evita mostrar residuos de redondeo como -0 o 1
            if (Math.abs(restante) < 1) {
                restante = 0;
            }
            filas.add(new FilaAmortizacion(mes, cuota, interesMensual, capital, restante, interesPagado));
        }
        return filas;
    }

    public double getInteresTotal() {
        return cuota * plazo - monto;
    }

    public double getTotalPagado() {
        return cuota * plazo;
    }

    // Primer mes en que los intereses acumulados igualan o superan el monto; null si no ocurre
    public Integer getMesInteresesIgualanMonto() {
        for (FilaAmortizacion fila : getAmortizacion()) {
            if (fila.getInteresAcumulado() >= monto) {
                return fila.getMes();
            }
        }
        return null;
    }

    /**
     * Plazo minimo con el que la cuota no supera el 35% de los ingresos.
     * Devuelve null cuando ningun plazo lo logra (los intereses del primer mes
     * ya superan la cuota maxima).
     */
    public Integer getPlazoAdecuado() {
        double cuotaMaxima = cliente.getCuotaMaxima();
        if (cuotaMaxima <= 0) {
            return null;
        }
        double plazoCalculado;
        if (tasa == 0) {
            plazoCalculado = Math.ceil(monto / cuotaMaxima);
        } else {
            double proporcion = monto * tasa / cuotaMaxima;
            if (proporcion >= 1) {
                return null;
            }
            plazoCalculado = Math.ceil(-Math.log(1 - proporcion) / Math.log(1 + tasa));
        }
        return Math.max((int) plazoCalculado, tipoCredito.getPlazoMinimo());
    }

    // R = A * i / (1 - (1 + i)^-n)
    private double calcularCuota() {
        if (monto <= 0 || plazo <= 0) {
            return 0;
        }
        if (tasa == 0) {
            return monto / plazo;
        }
        return (monto * tasa) / (1 - Math.pow(1 + tasa, -plazo));
    }
}
