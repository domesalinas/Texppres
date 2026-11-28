import java.util.ArrayList;
import java.util.HashMap;
import java.util.PriorityQueue;

public class GestionFlota {

    private HashMap<String, Vehiculo> mapaVehiculos;
    private HashMap<String, Ruta> mapaRutas;
    private ArrayList<GuiaEnvio> listaGuias;
    private PriorityQueue<GuiaEnvio> colaDespacho;

    public GestionFlota() {
        mapaVehiculos = new HashMap<>();
        mapaRutas = new HashMap<>();
        listaGuias = new ArrayList<>();
        colaDespacho = new PriorityQueue<>();
    }

    public void registrarVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }
        String placa = vehiculo.getPlaca();
        if (mapaVehiculos.containsKey(placa)) {
            throw new IllegalArgumentException("Ya existe un vehículo con la placa: " + placa);
        }
        mapaVehiculos.put(placa, vehiculo);
    }

    public Vehiculo buscarVehiculoPorPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese una placa válida.");
        }
        Vehiculo v = mapaVehiculos.get(placa.trim().toUpperCase());
        if (v == null) {
            throw new IllegalArgumentException("No se encontró el vehículo con placa: " + placa);
        }
        return v;
    }

    public void cambiarEstadoVehiculo(String placa, String nuevoEstado) {
        Vehiculo v = buscarVehiculoPorPlaca(placa);
        if (nuevoEstado.equalsIgnoreCase("DISPONIBLE")) {
            v.liberarCarga();
        }
        v.setEstadoOperativo(nuevoEstado);
    }

    public void registrarRuta(Ruta ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta no puede ser nula.");
        }
        String codigo = ruta.getCodigoRuta();
        if (mapaRutas.containsKey(codigo)) {
            throw new IllegalArgumentException("Ya existe una ruta con el código: " + codigo);
        }
        mapaRutas.put(codigo, ruta);
    }

    public Ruta buscarRutaPorTramo(String origen, String destino) {
        if (origen == null || destino == null || origen.trim().isEmpty() || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("Origen y destino son obligatorios.");
        }
        ArrayList<Ruta> rutas = new ArrayList<>(mapaRutas.values());
        for (int i = 0; i < rutas.size(); i++) {
            Ruta r = rutas.get(i);
            if (r.getOrigen().equalsIgnoreCase(origen.trim()) && r.getDestino().equalsIgnoreCase(destino.trim())) {
                return r;
            }
        }
        return null;
    }

    public ArrayList<Vehiculo> ordenarVehiculosPorCapacidadDisponible() {
        ArrayList<Vehiculo> lista = new ArrayList<>(mapaVehiculos.values());
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                double libre1 = lista.get(j).getCapacidadCargaKg() - lista.get(j).getCargaActualKg();
                double libre2 = lista.get(j + 1).getCapacidadCargaKg() - lista.get(j + 1).getCargaActualKg();
                if (libre1 < libre2) {
                    Vehiculo aux = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, aux);
                }
            }
        }
        return lista;
    }

    public void registrarGuiaEnvio(GuiaEnvio guia) {
        if (guia == null) {
            throw new IllegalArgumentException("La guía de envío no puede ser nula.");
        }
        for (int i = 0; i < listaGuias.size(); i++) {
            if (listaGuias.get(i).getTrackingId().equalsIgnoreCase(guia.getTrackingId())) {
                throw new IllegalArgumentException("Ya existe una guía con el código: " + guia.getTrackingId());
            }
        }
        listaGuias.add(guia);
        ordenarGuiasPorTracking();
        colaDespacho.offer(guia);
    }

    public void ordenarGuiasPorTracking() {
        int n = listaGuias.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (listaGuias.get(j).getTrackingId().compareTo(listaGuias.get(j + 1).getTrackingId()) > 0) {
                    GuiaEnvio aux = listaGuias.get(j);
                    listaGuias.set(j, listaGuias.get(j + 1));
                    listaGuias.set(j + 1, aux);
                }
            }
        }
    }

    public int buscarBinariaGuia(String trackingId) {
        if (trackingId == null || trackingId.trim().isEmpty()) {
            return -1;
        }
        String buscado = trackingId.trim().toUpperCase();
        int inicio = 0;
        int fin = listaGuias.size() - 1;

        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            int comparacion = listaGuias.get(medio).getTrackingId().compareTo(buscado);

            if (comparacion == 0) {
                return medio;
            } else if (comparacion < 0) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return -1;
    }

    public GuiaEnvio buscarGuiaPorTracking(String trackingId) {
        int indice = buscarBinariaGuia(trackingId);
        if (indice == -1) {
            throw new IllegalArgumentException("No existe ninguna guía con código: " + trackingId);
        }
        return listaGuias.get(indice);
    }

    public String despacharSiguienteGuia() {
        if (colaDespacho.isEmpty()) {
            throw new IllegalStateException("No hay guías pendientes en la cola de despacho.");
        }

        GuiaEnvio guiaUrgente = colaDespacho.peek();
        Ruta ruta = buscarRutaPorTramo(guiaUrgente.getOrigen(), guiaUrgente.getDestino());
        if (ruta == null) {
            throw new IllegalStateException("No existe ruta para el tramo " + guiaUrgente.getOrigen() + " - " + guiaUrgente.getDestino());
        }

        ArrayList<Vehiculo> vehiculos = ordenarVehiculosPorCapacidadDisponible();
        Vehiculo seleccionado = null;
        for (int i = 0; i < vehiculos.size(); i++) {
            if (vehiculos.get(i).puedeCargar(guiaUrgente)) {
                seleccionado = vehiculos.get(i);
                break;
            }
        }

        if (seleccionado == null) {
            throw new IllegalStateException("Ningún vehículo disponible soporta la carga de la guía " + guiaUrgente.getTrackingId());
        }

        colaDespacho.poll();
        seleccionado.asignarCarga(guiaUrgente);

        return "Guía " + guiaUrgente.getTrackingId() + " asignada al vehículo " + seleccionado.getPlaca()
                + " en ruta " + ruta.getCodigoRuta() + " (" + ruta.getDistanciaKm() + " km).";
    }

    public void asignarGuiaManual(String trackingId, String placa) {
        GuiaEnvio guia = buscarGuiaPorTracking(trackingId);
        Vehiculo vehiculo = buscarVehiculoPorPlaca(placa);

        if (!guia.getEstadoGuia().equals("REGISTRADA")) {
            throw new IllegalStateException("La guía " + trackingId + " ya fue procesada.");
        }

        Ruta ruta = buscarRutaPorTramo(guia.getOrigen(), guia.getDestino());
        if (ruta == null) {
            throw new IllegalStateException("No hay ruta entre " + guia.getOrigen() + " y " + guia.getDestino());
        }

        vehiculo.asignarCarga(guia);
        colaDespacho.remove(guia);
    }

    public ArrayList<Vehiculo> listarVehiculos() {
        return new ArrayList<>(mapaVehiculos.values());
    }

    public ArrayList<Ruta> listarRutas() {
        return new ArrayList<>(mapaRutas.values());
    }

    public ArrayList<GuiaEnvio> listarTodasLasGuias() {
        return listaGuias;
    }

    public ArrayList<GuiaEnvio> listarColaPendientes() {
        return new ArrayList<>(colaDespacho);
    }
}