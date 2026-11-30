import java.util.List;

public class VerificacionFuncional {

    public static void main(String[] args) {
        GestionFlota gestion = new GestionFlota();
        gestion.cargarDatosIniciales();

        System.out.println("=== VERIFICACION FUNCIONAL TEXPPREs (VF01 - VF04) ===");
        probarVF01(gestion);
        probarVF02(gestion);
        probarVF03(gestion);
        probarVF04();
        System.out.println("=== FIN DE VERIFICACION FUNCIONAL ===");
    }

    private static void probarVF01(GestionFlota gestion) {
        gestion.asignarVehiculoARuta("RUT-101", "GTR-5092");
        Ruta ruta = gestion.buscarRutaPorCodigo("RUT-101");
        Vehiculo vehiculo = gestion.buscarVehiculoPorPlaca("GTR-5092");
        boolean ok = "GTR-5092".equals(ruta.getPlacaVehiculoAsignado())
                && "En Ruta".equalsIgnoreCase(vehiculo.getEstado());
        System.out.println("VF01 (Asignacion de ruta - caso normal): " + (ok ? "CUMPLE" : "NO CUMPLE"));
    }

    private static void probarVF02(GestionFlota gestion) {
        boolean placaInexistenteOk = (gestion.buscarVehiculoPorPlaca("ZZZ-9999") == null);
        boolean guiaInexistenteOk = (gestion.buscarBinariaGuia("GUI-999") == null);
        boolean vacioLanzaExcepcion = false;
        try {
            gestion.buscarBinariaGuia("   ");
        } catch (IllegalArgumentException ex) {
            vacioLanzaExcepcion = true;
        }
        boolean ok = placaInexistenteOk && guiaInexistenteOk && vacioLanzaExcepcion;
        System.out.println("VF02 (Datos inexistentes y vacios): " + (ok ? "CUMPLE" : "NO CUMPLE"));
    }

    private static void probarVF03(GestionFlota gestion) {
        gestion.registrarGuiaEnvio("GUI-002", "Ana Demo", "Luis Demo", "Quito", "Cuenca", 10.0, 0.2, 3);
        gestion.registrarGuiaEnvio("GUI-001", "Ana Demo", "Luis Demo", "Quito", "Cuenca", 10.0, 0.2, 1);

        List<GuiaEnvio> cola = gestion.listarColaPendientes();
        boolean ordenCorrecto = !cola.isEmpty() && "GUI-001".equals(cola.get(0).getTrackingId());

        String resultadoDespacho = gestion.despacharSiguienteGuia();
        GuiaEnvio g1 = gestion.buscarBinariaGuia("GUI-001");
        GuiaEnvio g2 = gestion.buscarBinariaGuia("GUI-002");

        boolean ok = ordenCorrecto
                && resultadoDespacho.contains("GUI-001")
                && "ASIGNADA".equals(g1.getEstadoGuia())
                && "REGISTRADA".equals(g2.getEstadoGuia());
        System.out.println("VF03 (Cola de prioridad y despacho): " + (ok ? "CUMPLE" : "NO CUMPLE"));
    }

    private static void probarVF04() {
        GestionFlota gestion = new GestionFlota();
        gestion.cargarDatosIniciales();

        boolean capCeroRechazada = false;
        try {
            gestion.registrarVehiculo("ABC-1234", "Buseta Ejecutiva", "Hyundai", 0, "Disponible");
        } catch (IllegalArgumentException ex) {
            capCeroRechazada = true;
        }

        boolean capExcedidaRechazada = false;
        try {
            gestion.registrarVehiculo("ABC-1235", "Camion Pesado", "Hino", 201, "Disponible");
        } catch (IllegalArgumentException ex) {
            capExcedidaRechazada = true;
        }

        boolean colaVaciaRechazada = false;
        try {
            gestion.despacharSiguienteGuia();
        } catch (IllegalStateException ex) {
            colaVaciaRechazada = true;
        }

        gestion.registrarGuiaEnvio("GUI-LIM", "Ana Demo", "Luis Demo", "Quito", "Cuenca", 2500.0, 25.0, 1);
        boolean excesoCargaRechazado = false;
        try {
            gestion.despacharSiguienteGuia();
        } catch (IllegalStateException ex) {
            excesoCargaRechazado = true;
        }
        boolean sigueRegistrada = "REGISTRADA".equals(gestion.buscarBinariaGuia("GUI-LIM").getEstadoGuia());

        boolean ok = capCeroRechazada && capExcedidaRechazada && colaVaciaRechazada
                && excesoCargaRechazado && sigueRegistrada;
        System.out.println("VF04 (Valores limite y excepciones): " + (ok ? "CUMPLE" : "NO CUMPLE"));
    }
}