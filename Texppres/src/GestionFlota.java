import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestionFlota {
    private final Map<String, Vehiculo> mapaVehiculos;
    private final Map<String, Ruta> mapaRutas;

    public GestionFlota() {
        this.mapaVehiculos = new HashMap<>();
        this.mapaRutas = new HashMap<>();
    }

    public void registrarVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }
        String clave = vehiculo.getPlaca().trim().toUpperCase();
        if (mapaVehiculos.containsKey(clave)) {
            throw new IllegalArgumentException("Ya existe un vehículo registrado con la placa: " + clave);
        }
        mapaVehiculos.put(clave, vehiculo);
    }

    public Vehiculo registrarVehiculo(String placa, String tipo, String modelo, int capacidad, String estado) {
        Vehiculo nuevo = new Vehiculo(placa, tipo, modelo, capacidad, estado);
        registrarVehiculo(nuevo);
        return nuevo;
    }

    public Vehiculo buscarVehiculoPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese una placa válida para buscar.");
        }
        return mapaVehiculos.get(placa.trim().toUpperCase());
    }

    public void actualizarEstadoVehiculo(String placa, String nuevoEstado) {
        Vehiculo v = buscarVehiculoPorPlaca(placa);
        if (v == null) {
            throw new IllegalArgumentException("No se encontró ningún vehículo con placa: " + placa);
        }
        v.setEstado(nuevoEstado);
    }

    public boolean eliminarVehiculo(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe indicar la placa del vehículo a eliminar.");
        }
        String clave = placa.trim().toUpperCase();
        Vehiculo eliminado = mapaVehiculos.remove(clave);
        if (eliminado == null) {
            return false;
        }
        for (Ruta r : mapaRutas.values()) {
            if (clave.equalsIgnoreCase(r.getPlacaVehiculoAsignado())) {
                r.setPlacaVehiculoAsignado("Sin asignar");
            }
        }
        return true;
    }

    public List<Vehiculo> listarVehiculos() {
        return new ArrayList<>(mapaVehiculos.values());
    }

    public List<Vehiculo> obtenerVehiculosOrdenadosPorCapacidad(boolean descendente) {
        List<Vehiculo> lista = new ArrayList<>(mapaVehiculos.values());
        Comparator<Vehiculo> cmp = Comparator.comparingInt(Vehiculo::getCapacidad)
                .thenComparing(Vehiculo::getPlaca);
        if (descendente) {
            cmp = cmp.reversed();
        }
        lista.sort(cmp);
        return lista;
    }

    public List<Vehiculo> obtenerVehiculosDisponibles() {
        List<Vehiculo> disponibles = new ArrayList<>();
        for (Vehiculo v : mapaVehiculos.values()) {
            if ("Disponible".equalsIgnoreCase(v.getEstado())) {
                disponibles.add(v);
            }
        }
        disponibles.sort(Comparator.comparing(Vehiculo::getPlaca));
        return disponibles;
    }

    public void registrarRuta(Ruta ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta no puede ser nula.");
        }
        String clave = ruta.getCodigoRuta().trim().toUpperCase();
        if (mapaRutas.containsKey(clave)) {
            throw new IllegalArgumentException("Ya existe una ruta registrada con el código: " + clave);
        }
        mapaRutas.put(clave, ruta);
    }

    public Ruta registrarRuta(String codigo, String origen, String destino,
                              double distanciaKm, double tiempoHoras, double tarifaBase) {
        Ruta nueva = new Ruta(codigo, origen, destino, distanciaKm, tiempoHoras, tarifaBase);
        registrarRuta(nueva);
        return nueva;
    }

    public Ruta buscarRutaPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un código de ruta válido.");
        }
        return mapaRutas.get(codigo.trim().toUpperCase());
    }

    public List<Ruta> consultarRutasPorOrigenDestino(String origen, String destino) {
        String fOrigen = (origen == null) ? "" : origen.trim().toLowerCase();
        String fDestino = (destino == null) ? "" : destino.trim().toLowerCase();
        List<Ruta> resultado = new ArrayList<>();
        for (Ruta r : mapaRutas.values()) {
            boolean okOrigen = fOrigen.isEmpty() || r.getOrigen().toLowerCase().contains(fOrigen);
            boolean okDestino = fDestino.isEmpty() || r.getDestino().toLowerCase().contains(fDestino);
            if (okOrigen && okDestino) {
                resultado.add(r);
            }
        }
        resultado.sort(Comparator.comparing(Ruta::getCodigoRuta));
        return resultado;
    }

    public void asignarVehiculoARuta(String codigoRuta, String placaVehiculo) {
        Ruta ruta = buscarRutaPorCodigo(codigoRuta);
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta seleccionada no existe (" + codigoRuta + ").");
        }
        Vehiculo vehiculo = buscarVehiculoPorPlaca(placaVehiculo);
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo seleccionado no existe (" + placaVehiculo + ").");
        }
        if (!"Disponible".equalsIgnoreCase(vehiculo.getEstado())) {
            throw new IllegalStateException("El vehículo " + vehiculo.getPlaca()
                    + " no está disponible (Estado: " + vehiculo.getEstado() + ").");
        }

        String anteriorPlaca = ruta.getPlacaVehiculoAsignado();
        if (anteriorPlaca != null && !"Sin asignar".equalsIgnoreCase(anteriorPlaca)) {
            Vehiculo anterior = mapaVehiculos.get(anteriorPlaca);
            if (anterior != null) {
                anterior.setEstado("Disponible");
            }
        }
        ruta.setPlacaVehiculoAsignado(vehiculo.getPlaca());
        vehiculo.setEstado("En Ruta");
    }

    public List<Ruta> listarRutas() {
        List<Ruta> lista = new ArrayList<>(mapaRutas.values());
        lista.sort(Comparator.comparing(Ruta::getCodigoRuta));
        return lista;
    }

    public List<Ruta> obtenerRutasOrdenadasPorDistancia() {
        List<Ruta> lista = new ArrayList<>(mapaRutas.values());
        lista.sort(Comparator.comparingDouble(Ruta::getDistanciaKm));
        return lista;
    }

    public List<Ruta> obtenerRutasOrdenadasPorTarifa() {
        List<Ruta> lista = new ArrayList<>(mapaRutas.values());
        lista.sort(Comparator.comparingDouble(Ruta::getTarifaBase));
        return lista;
    }

    public void cargarDatosIniciales() {
        mapaVehiculos.clear();
        mapaRutas.clear();
        registrarVehiculo("PBA-1420", "Bus Interprovincial", "Mercedes-Benz OF-1721", 44, "Disponible");
        registrarVehiculo("PCQ-8831", "Buseta Ejecutiva", "Hyundai County", 28, "Disponible");
        registrarVehiculo("GTR-5092", "Furgoneta Carga", "Chevrolet NHR", 12, "Disponible");
        registrarVehiculo("AAB-3310", "Bus Interprovincial", "Hino AK8J", 42, "Mantenimiento");

        registrarRuta("RUT-101", "Quito", "Guayaquil", 420.5, 8.0, 14.50);
        registrarRuta("RUT-102", "Quito", "Cuenca", 455.0, 8.5, 16.00);
        registrarRuta("RUT-103", "Quito", "Ambato", 152.0, 2.5, 5.75);
        registrarRuta("RUT-104", "Guayaquil", "Manta", 196.0, 3.5, 7.25);
    }

    public int getTotalVehiculos() {
        return mapaVehiculos.size();
    }

    public int getTotalRutas() {
        return mapaRutas.size();
    }

    private final java.util.PriorityQueue<GuiaEnvio> colaDespacho =
            new java.util.PriorityQueue<>((a, b) -> {
                int cmp = Integer.compare(a.getPrioridad(), b.getPrioridad());
                return (cmp != 0) ? cmp : a.getTrackingId().compareToIgnoreCase(b.getTrackingId());
            });
    private final List<GuiaEnvio> listaGuias = new ArrayList<>();

    public void registrarGuiaEnvio(GuiaEnvio guia) {
        if (guia == null) {
            throw new IllegalArgumentException("La guía no puede ser nula.");
        }
        for (GuiaEnvio g : listaGuias) {
            if (g.getTrackingId().equalsIgnoreCase(guia.getTrackingId())) {
                throw new IllegalArgumentException("Ya existe una guía con trackingId: " + guia.getTrackingId());
            }
        }
        listaGuias.add(guia);
        if ("REGISTRADA".equalsIgnoreCase(guia.getEstadoGuia())) {
            colaDespacho.offer(guia);
        }
    }

    public GuiaEnvio registrarGuiaEnvio(String trackingId, String remitente, String destinatario,
                                        String origen, String destino, double pesoKg,
                                        double volumenM3, int prioridad) {
        GuiaEnvio nueva = new GuiaEnvio(trackingId, remitente, destinatario,
                origen, destino, pesoKg, volumenM3, prioridad);
        registrarGuiaEnvio(nueva);
        return nueva;
    }

    public List<GuiaEnvio> listarColaPendientes() {
        List<GuiaEnvio> pendientes = new ArrayList<>(colaDespacho);
        pendientes.sort((a, b) -> {
            int cmp = Integer.compare(a.getPrioridad(), b.getPrioridad());
            return (cmp != 0) ? cmp : a.getTrackingId().compareToIgnoreCase(b.getTrackingId());
        });
        return pendientes;
    }

    public List<GuiaEnvio> listarTodasLasGuias() {
        return new ArrayList<>(listaGuias);
    }

    public void ordenarGuiasPorTracking() {
        listaGuias.sort(Comparator.comparing(GuiaEnvio::getTrackingId, String.CASE_INSENSITIVE_ORDER));
    }

    public GuiaEnvio buscarBinariaGuia(String trackingId) {
        if (trackingId == null || trackingId.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese un trackingId válido.");
        }
        String objetivo = trackingId.trim().toUpperCase();
        ordenarGuiasPorTracking();

        int izq = 0;
        int der = listaGuias.size() - 1;
        while (izq <= der) {
            int mid = izq + (der - izq) / 2;
            GuiaEnvio actual = listaGuias.get(mid);
            int cmp = actual.getTrackingId().compareToIgnoreCase(objetivo);
            if (cmp == 0) {
                return actual;
            } else if (cmp < 0) {
                izq = mid + 1;
            } else {
                der = mid - 1;
            }
        }
        return null;
    }

    public String asignarGuiaManual(String trackingId, String placaVehiculo) {
        GuiaEnvio guia = buscarBinariaGuia(trackingId);
        if (guia == null) {
            throw new IllegalArgumentException("No existe guía con trackingId: " + trackingId);
        }
        if (!"REGISTRADA".equalsIgnoreCase(guia.getEstadoGuia())) {
            throw new IllegalStateException("La guía " + guia.getTrackingId() + " no está REGISTRADA.");
        }
        Vehiculo vehiculo = buscarVehiculoPorPlaca(placaVehiculo);
        if (vehiculo == null) {
            throw new IllegalArgumentException("No existe vehículo con placa: " + placaVehiculo);
        }
        vehiculo.asignarCarga(guia.getPesoKg(), guia.getVolumenM3());
        guia.marcarAsignada();
        colaDespacho.remove(guia);
        return "Guía " + guia.getTrackingId() + " asignada al vehículo " + vehiculo.getPlaca() + ".";
    }

    public String despacharSiguienteGuia() {
        if (colaDespacho.isEmpty()) {
            throw new IllegalStateException("No hay guías pendientes en la cola de despacho.");
        }
        GuiaEnvio siguiente = colaDespacho.peek();
        Vehiculo elegido = null;
        for (Vehiculo v : mapaVehiculos.values()) {
            if (v.puedeCargar(siguiente.getPesoKg(), siguiente.getVolumenM3())) {
                elegido = v;
                break;
            }
        }
        if (elegido == null) {
            throw new IllegalStateException("Ningún vehículo disponible puede cargar la guía " + siguiente.getTrackingId() + ".");
        }
        colaDespacho.poll();
        elegido.asignarCarga(siguiente.getPesoKg(), siguiente.getVolumenM3());
        siguiente.marcarAsignada();
        return "Despachada guía " + siguiente.getTrackingId() + " -> Vehículo " + elegido.getPlaca() + ".";
    }

}
