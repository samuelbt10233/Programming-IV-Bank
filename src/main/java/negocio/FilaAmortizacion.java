package negocio;

/**
 * Una fila de la tabla de amortizacion. Reemplaza la impresion por consola
 * del CLI para que la vista web pueda mostrarla.
 */
public class FilaAmortizacion {

    private final int mes;
    private final double cuota;
    private final double interes;
    private final double capital;
    private final double saldo;
    private final double interesAcumulado;

    public FilaAmortizacion(int mes, double cuota, double interes, double capital, double saldo, double interesAcumulado) {
        this.mes = mes;
        this.cuota = cuota;
        this.interes = interes;
        this.capital = capital;
        this.saldo = saldo;
        this.interesAcumulado = interesAcumulado;
    }

    public int getMes() {
        return mes;
    }

    public double getCuota() {
        return cuota;
    }

    public double getInteres() {
        return interes;
    }

    public double getCapital() {
        return capital;
    }

    public double getSaldo() {
        return saldo;
    }

    public double getInteresAcumulado() {
        return interesAcumulado;
    }
}
