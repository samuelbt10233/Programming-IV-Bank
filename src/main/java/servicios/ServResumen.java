package servicios;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import negocio.Credito;
import negocio.Empleado;

/** Datos del inicio de cada rol: los créditos de un empleado y los más recientes. */
public class ServResumen {

    public List<Credito> participados(Empleado empleado, List<Credito> creditos) {
        return creditos.stream().filter(empleado::participaEn).collect(Collectors.toList());
    }

    /** Ordena por fecha descendente (sin fecha al final; a igual fecha, el id mayor primero). */
    public List<Credito> recientes(List<Credito> creditos, int cantidad) {
        Comparator<Credito> orden = Comparator
                .comparing(Credito::getFecha, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Comparator.comparingInt(Credito::getId).reversed());
        return creditos.stream().sorted(orden).limit(cantidad).collect(Collectors.toList());
    }
}
