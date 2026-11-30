import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public class PanelModulo2GuiasDespacho {

    private JPanel panelPrincipal;

    private JTextField txtTrackingId;
    private JButton btnRegistrarGuia;
    private JTable tablaGuias;
    private JTextField txtRemitente;
    private JTextField txtDestinatario;
    private JTextField txtOrigen;
    private JTextField txtDestino;
    private JTextField txtPesoKg;
    private JTextField txtVolumenM3;
    private JComboBox<String> cmbPrioridad;
    private JButton btnLimpiarGuia;

    private JTextField txtBuscarTracking;
    private JButton btnBuscarTracking;
    private JButton btnVerColaPrioridad;
    private JButton btnVerTodasGuias;
    private JButton btnDespacharSiguiente;

    private JComboBox<String> cmbGuiaManual;
    private JComboBox<String> cmbVehiculoManual;
    private JButton btnAsignarManual;
    private JLabel lblTrackingId;
    private JLabel lblRemitente;
    private JLabel lblDestinatario;
    private JLabel lblOrigen;
    private JLabel lblDestino;
    private JLabel lblPesoKg;
    private JLabel lblVolumenM3;
    private JLabel lblPrioridad;

    private DefaultTableModel modeloGuias;

    private final GestionFlota gestionFlota;
    private final Consumer<String> notificador;

    public PanelModulo2GuiasDespacho(GestionFlota gestionFlota, Consumer<String> notificador) {
        this.gestionFlota = gestionFlota;
        this.notificador = notificador;

        inicializarCombos();
        configurarTabla();
        configurarEventos();
        refrescarTodo();
    }

    public JPanel getPanelPrincipal() {
        return panelPrincipal;
    }

    private void inicializarCombos() {
        cmbPrioridad.removeAllItems();
        cmbPrioridad.addItem("Alta");
        cmbPrioridad.addItem("Media");
        cmbPrioridad.addItem("Baja");
    }

    private int obtenerPrioridadNumerica() {
        Object seleccion = cmbPrioridad.getSelectedItem();
        if (seleccion == null) {
            return 2;
        }
        String texto = seleccion.toString().trim().toLowerCase();
        if (texto.startsWith("alt")) {
            return 1;
        }
        if (texto.startsWith("baj")) {
            return 3;
        }
        return 2;
    }

    private String formatearPrioridad(int prioridad) {
        switch (prioridad) {
            case 1:
                return "Alta (1)";
            case 3:
                return "Baja (3)";
            default:
                return "Media (2)";
        }
    }

    private void configurarTabla() {
        modeloGuias = new DefaultTableModel(
                new String[]{"Tracking ID", "Remitente", "Destinatario", "Origen", "Destino", "Peso (kg)", "Volumen (m3)", "Prioridad", "Estado"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaGuias.setModel(modeloGuias);
        tablaGuias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarEventos() {
        btnRegistrarGuia.addActionListener(e -> registrarGuia());
        btnLimpiarGuia.addActionListener(e -> limpiarFormulario());
        btnBuscarTracking.addActionListener(e -> buscarGuiaPorTracking());
        btnVerColaPrioridad.addActionListener(e -> {
            cargarTablaGuias(gestionFlota.listarColaPendientes());
            avisar("Mostrando guías pendientes ordenadas por prioridad.");
        });
        btnVerTodasGuias.addActionListener(e -> {
            refrescarTodo();
            avisar("Mostrando todas las guías registradas.");
        });
        btnDespacharSiguiente.addActionListener(e -> despacharSiguiente());
        btnAsignarManual.addActionListener(e -> asignarManual());
    }

    private void registrarGuia() {
        try {
            String trackingId = txtTrackingId.getText().trim();
            String remitente = txtRemitente.getText().trim();
            String destinatario = txtDestinatario.getText().trim();
            String origen = txtOrigen.getText().trim();
            String destino = txtDestino.getText().trim();
            String pesoTexto = txtPesoKg.getText().trim().replace(",", ".");
            String volTexto = txtVolumenM3.getText().trim().replace(",", ".");
            int prioridad = obtenerPrioridadNumerica();

            if (trackingId.isEmpty() || remitente.isEmpty() || destinatario.isEmpty()
                    || origen.isEmpty() || destino.isEmpty() || pesoTexto.isEmpty() || volTexto.isEmpty()) {
                mostrarAlerta("Complete todos los campos de la guía.");
                return;
            }

            double pesoKg;
            double volumenM3;
            try {
                pesoKg = Double.parseDouble(pesoTexto);
                volumenM3 = Double.parseDouble(volTexto);
            } catch (NumberFormatException ex) {
                mostrarAlerta("Peso y volumen deben ser valores numéricos válidos.");
                return;
            }

            GuiaEnvio registrada = gestionFlota.registrarGuiaEnvio(
                    trackingId, remitente, destinatario, origen, destino, pesoKg, volumenM3, prioridad
            );
            limpiarFormulario();
            refrescarTodo();
            avisar("Guía registrada: " + registrada.getTrackingId());
        } catch (RuntimeException ex) {
            mostrarAlerta(ex.getMessage());
        }
    }

    private void buscarGuiaPorTracking() {
        try {
            String tracking = txtBuscarTracking.getText().trim();
            if (tracking.isEmpty()) {
                mostrarAlerta("Ingrese un Tracking ID para buscar.");
                return;
            }

            GuiaEnvio encontrada = gestionFlota.buscarBinariaGuia(tracking);
            if (encontrada == null) {
                mostrarAlerta("No se encontró ninguna guía con Tracking ID: " + tracking.toUpperCase());
                return;
            }

            cargarTablaGuias(Collections.singletonList(encontrada));
            avisar("Guía encontrada: " + encontrada.getTrackingId() + " (" + encontrada.getEstadoGuia() + ")");
        } catch (RuntimeException ex) {
            mostrarAlerta(ex.getMessage());
        }
    }

    private void despacharSiguiente() {
        try {
            String resultado = gestionFlota.despacharSiguienteGuia();
            refrescarTodo();
            avisar(resultado);
            JOptionPane.showMessageDialog(panelPrincipal, resultado, "Despacho realizado", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            mostrarAlerta(ex.getMessage());
        }
    }

    private void asignarManual() {
        try {
            if (cmbGuiaManual.getItemCount() == 0) {
                mostrarAlerta("No hay guías pendientes en estado REGISTRADA para asignar.");
                return;
            }
            if (cmbVehiculoManual.getItemCount() == 0) {
                mostrarAlerta("No hay vehículos registrados en la flota.");
                return;
            }

            String trackingId = String.valueOf(cmbGuiaManual.getSelectedItem()).split(" ")[0].trim();
            String placa = String.valueOf(cmbVehiculoManual.getSelectedItem()).split(" ")[0].trim();

            String resultado = gestionFlota.asignarGuiaManual(trackingId, placa);
            refrescarTodo();
            avisar(resultado);
            JOptionPane.showMessageDialog(panelPrincipal, resultado, "Asignación manual", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            mostrarAlerta(ex.getMessage());
        }
    }

    public void refrescarTodo() {
        cargarTablaGuias(gestionFlota.listarTodasLasGuias());

        cmbGuiaManual.removeAllItems();
        for (GuiaEnvio g : gestionFlota.listarColaPendientes()) {
            cmbGuiaManual.addItem(g.getTrackingId() + " (" + formatearPrioridad(g.getPrioridad()) + ", " + g.getPesoKg() + "kg)");
        }

        cmbVehiculoManual.removeAllItems();
        for (Vehiculo v : gestionFlota.listarVehiculos()) {
            cmbVehiculoManual.addItem(v.getPlaca() + " [" + v.getEstado() + "]");
        }
    }

    private void cargarTablaGuias(List<GuiaEnvio> guias) {
        modeloGuias.setRowCount(0);
        for (GuiaEnvio g : guias) {
            modeloGuias.addRow(new Object[]{
                    g.getTrackingId(),
                    g.getRemitente(),
                    g.getDestinatario(),
                    g.getOrigen(),
                    g.getDestino(),
                    g.getPesoKg(),
                    g.getVolumenM3(),
                    formatearPrioridad(g.getPrioridad()),
                    g.getEstadoGuia()
            });
        }
    }

    private void limpiarFormulario() {
        txtTrackingId.setText("");
        txtRemitente.setText("");
        txtDestinatario.setText("");
        txtOrigen.setText("");
        txtDestino.setText("");
        txtPesoKg.setText("");
        txtVolumenM3.setText("");
        if (cmbPrioridad.getItemCount() > 0) {
            cmbPrioridad.setSelectedIndex(0);
        }
    }

    private void avisar(String mensaje) {
        if (notificador != null) {
            notificador.accept(mensaje);
        }
    }

    private void mostrarAlerta(String mensaje) {
        avisar(mensaje);
        JOptionPane.showMessageDialog(panelPrincipal, mensaje, "Aviso - Módulo 2", JOptionPane.WARNING_MESSAGE);
    }
}
