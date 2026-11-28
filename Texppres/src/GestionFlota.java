import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestionFlota {
    private final Map<String, Vehiculo> flotaPorPlaca;

    public GestionFlota() {
        this.flotaPorPlaca = new HashMap<>();
    }

    public void registrarVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }
        String placa = vehiculo.getPlaca();
        if (flotaPorPlaca.containsKey(placa)) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con la placa: " + placa);
        }
        flotaPorPlaca.put(placa, vehiculo);
    }

    public Vehiculo buscarPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar una placa válida.");
        }
        Vehiculo vehiculo = flotaPorPlaca.get(placa.trim().toUpperCase());
        if (vehiculo == null) {
            throw new IllegalArgumentException("No se encontró ningún vehículo con la placa: " + placa);
        }
        return vehiculo;
    }

    public void actualizarEstado(String placa, String nuevoEstado) {
        Vehiculo vehiculo = buscarPorPlaca(placa);
        vehiculo.setEstadoOperativo(nuevoEstado);
    }

    public List<Vehiculo> listarVehiculos() {
        return new ArrayList<>(flotaPorPlaca.values());
    }

    public List<Vehiculo> listarVehiculosDisponibles() {
        List<Vehiculo> disponibles = new ArrayList<>();
        for (Vehiculo v : flotaPorPlaca.values()) {
            if ("DISPONIBLE".equals(v.getEstadoOperativo())) {
                disponibles.add(v);
            }
        }
        return disponibles;
    }

    public double calcularKPIDisponibilidad() {
        if (flotaPorPlaca.isEmpty()) {
            return 0.0;
        }
        int disponibles = 0;
        for (Vehiculo v : flotaPorPlaca.values()) {
            if ("DISPONIBLE".equals(v.getEstadoOperativo())) {
                disponibles++;
            }
        }
        return (disponibles * 100.0) / flotaPorPlaca.size();
    }
}