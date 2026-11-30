import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

public class PanelModulo1FlotaRutas {

    private JPanel panelPrincipal;
    private JTabbedPane tabbedPaneModulo1;

    private JPanel tabFlota;
    private JPanel panelFormVehiculo;
    private JTextField txtPlaca;
    private JComboBox<String> cmbTipoVehiculo;
    private JTextField txtModelo;
    private JTextField txtCapacidad;
    private JComboBox<String> cmbEstadoVehiculo;
    private JButton btnRegistrarVehiculo;
    private JButton btnLimpiarVehiculo;

    private JPanel panelTablaFlota;
    private JTextField txtBuscarPlaca;
    private JButton btnBuscarPlaca;
    private JButton btnVerTodosVehiculos;
    private JButton btnOrdenarCapacidad;
    private JScrollPane scrollVehiculos;
    private JTable tablaVehiculos;
    private JButton btnCambiarEstado;
    private JButton btnEliminarVehiculo;

    private JPanel tabRutas;
    private JPanel panelFormRuta;
    private JTextField txtCodigoRuta;
    private JTextField txtOrigen;
    private JTextField txtDestino;
    private JTextField txtDistancia;
    private JTextField txtTiempo;
    private JTextField txtTarifa;
    private JButton btnRegistrarRuta;
    private JButton btnLimpiarRuta;

    private JPanel panelTablaRutas;
    private JTextField txtFiltroOrigen;
    private JTextField txtFiltroDestino;
    private JButton btnConsultarRutas;
    private JButton btnVerTodasRutas;
    private JButton btnOrdenarDistancia;
    private JButton btnOrdenarTarifa;
    private JScrollPane scrollRutas;
    private JTable tablaRutas;
    private JComboBox<String> cmbRutaAsignar;
    private JComboBox<String> cmbVehiculoAsignar;
    private JButton btnAsignarUnidad;

    private final GestionFlota gestionFlota;
    private final Consumer<String> notificador;
    private DefaultTableModel modeloVehiculos;
    private DefaultTableModel modeloRutas;
    private boolean ordenCapacidadDesc = true;

    public PanelModulo1FlotaRutas(GestionFlota gestionFlota, Consumer<String> notificador) {
        if (panelPrincipal == null) {
            inicializarRespaldo();
        }
        this.gestionFlota = gestionFlota;
        this.notificador = notificador;

        configurarTablas();
        configurarEventos();
        refrescarTodo();
    }

    public JPanel getPanelPrincipal() {
        return panelPrincipal;
    }

    private void configurarTablas() {
        modeloVehiculos = new DefaultTableModel(
                new String[]{"Placa", "Tipo", "Modelo", "Capacidad", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVehiculos.setModel(modeloVehiculos);
        tablaVehiculos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        modeloRutas = new DefaultTableModel(
                new String[]{"Código", "Origen", "Destino", "Distancia (km)", "Tiempo (h)", "Tarifa ($)", "Vehículo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaRutas.setModel(modeloRutas);
        tablaRutas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void configurarEventos() {
        btnRegistrarVehiculo.addActionListener(e -> registrarVehiculo());
        btnLimpiarVehiculo.addActionListener(e -> limpiarVehiculo());
        btnBuscarPlaca.addActionListener(e -> buscarVehiculo());
        btnVerTodosVehiculos.addActionListener(e -> {
            txtBuscarPlaca.setText("");
            cargarTablaVehiculos(gestionFlota.listarVehiculos());
            avisar("Mostrando todos los vehículos.");
        });
        btnOrdenarCapacidad.addActionListener(e -> {
            cargarTablaVehiculos(gestionFlota.obtenerVehiculosOrdenadosPorCapacidad(ordenCapacidadDesc));
            ordenCapacidadDesc = !ordenCapacidadDesc;
            avisar("Flota ordenada por capacidad.");
        });
        btnCambiarEstado.addActionListener(e -> cambiarEstadoVehiculo());
        btnEliminarVehiculo.addActionListener(e -> eliminarVehiculo());

        btnRegistrarRuta.addActionListener(e -> registrarRuta());
        btnLimpiarRuta.addActionListener(e -> limpiarRuta());
        btnConsultarRutas.addActionListener(e -> consultarRutas());
        btnVerTodasRutas.addActionListener(e -> {
            txtFiltroOrigen.setText("");
            txtFiltroDestino.setText("");
            cargarTablaRutas(gestionFlota.listarRutas());
            avisar("Mostrando todas las rutas.");
        });
        btnOrdenarDistancia.addActionListener(e -> {
            cargarTablaRutas(gestionFlota.obtenerRutasOrdenadasPorDistancia());
            avisar("Rutas ordenadas por distancia.");
        });
        btnOrdenarTarifa.addActionListener(e -> {
            cargarTablaRutas(gestionFlota.obtenerRutasOrdenadasPorTarifa());
            avisar("Rutas ordenadas por tarifa.");
        });
        btnAsignarUnidad.addActionListener(e -> asignarVehiculo());
    }

    private void registrarVehiculo() {
        try {
            String placa = txtPlaca.getText().trim();
            String tipo = String.valueOf(cmbTipoVehiculo.getSelectedItem());
            String modelo = txtModelo.getText().trim();
            String capTexto = txtCapacidad.getText().trim();
            String estado = String.valueOf(cmbEstadoVehiculo.getSelectedItem());

            if (placa.isEmpty() || modelo.isEmpty() || capTexto.isEmpty()) {
                mostrarAlerta("Complete todos los campos del vehículo.");
                return;
            }

            int capacidad;
            try {
                capacidad = Integer.parseInt(capTexto);
            } catch (NumberFormatException ex) {
                mostrarAlerta("La capacidad debe ser un número entero.");
                return;
            }

            Vehiculo v = gestionFlota.registrarVehiculo(placa, tipo, modelo, capacidad, estado);
            limpiarVehiculo();
            refrescarTodo();
            avisar("Vehículo registrado: " + v.getPlaca());
        } catch (IllegalArgumentException ex) {
            mostrarAlerta(ex.getMessage());
        }
    }

    private void buscarVehiculo() {
        String placa = txtBuscarPlaca.getText().trim();
        if (placa.isEmpty()) {
            mostrarAlerta("Ingrese una placa para buscar.");
            return;
        }
        Vehiculo v = gestionFlota.buscarVehiculoPorPlaca(placa);
        if (v == null) {
            mostrarAlerta("No se encontró vehículo con placa: " + placa.toUpperCase());
            return;
        }
        cargarTablaVehiculos(gestionFlota.listarVehiculos());
        for (int i = 0; i < modeloVehiculos.getRowCount(); i++) {
            if (v.getPlaca().equalsIgnoreCase(String.valueOf(modeloVehiculos.getValueAt(i, 0)))) {
                tablaVehiculos.setRowSelectionInterval(i, i);
                break;
            }
        }
        avisar("Vehículo encontrado: " + v);
    }

    private void cambiarEstadoVehiculo() {
        int fila = tablaVehiculos.getSelectedRow();
        if (fila < 0) {
            mostrarAlerta("Seleccione un vehículo de la tabla.");
            return;
        }
        String placa = String.valueOf(modeloVehiculos.getValueAt(fila, 0));
        String estadoActual = String.valueOf(modeloVehiculos.getValueAt(fila, 4));
        if ("En Ruta".equalsIgnoreCase(estadoActual)) {
            mostrarAlerta("El vehículo está asignado en una ruta.");
            return;
        }
        String nuevoEstado = "Disponible".equalsIgnoreCase(estadoActual) ? "Mantenimiento" : "Disponible";
        gestionFlota.actualizarEstadoVehiculo(placa, nuevoEstado);
        refrescarTodo();
        avisar("Estado de " + placa + " actualizado a " + nuevoEstado + ".");
    }

    private void eliminarVehiculo() {
        int fila = tablaVehiculos.getSelectedRow();
        if (fila < 0) {
            mostrarAlerta("Seleccione un vehículo de la tabla.");
            return;
        }
        String placa = String.valueOf(modeloVehiculos.getValueAt(fila, 0));
        gestionFlota.eliminarVehiculo(placa);
        refrescarTodo();
        avisar("Vehículo eliminado: " + placa);
    }

    private void limpiarVehiculo() {
        txtPlaca.setText("");
        txtModelo.setText("");
        txtCapacidad.setText("");
        if (cmbTipoVehiculo.getItemCount() > 0) cmbTipoVehiculo.setSelectedIndex(0);
        if (cmbEstadoVehiculo.getItemCount() > 0) cmbEstadoVehiculo.setSelectedIndex(0);
    }

    private void registrarRuta() {
        try {
            String codigo = txtCodigoRuta.getText().trim();
            String origen = txtOrigen.getText().trim();
            String destino = txtDestino.getText().trim();
            String distTexto = txtDistancia.getText().trim().replace(",", ".");
            String tiempoTexto = txtTiempo.getText().trim().replace(",", ".");
            String tarifaTexto = txtTarifa.getText().trim().replace(",", ".");

            if (codigo.isEmpty() || origen.isEmpty() || destino.isEmpty()
                    || distTexto.isEmpty() || tiempoTexto.isEmpty() || tarifaTexto.isEmpty()) {
                mostrarAlerta("Complete todos los campos de la ruta.");
                return;
            }

            double distancia;
            double tiempo;
            double tarifa;
            try {
                distancia = Double.parseDouble(distTexto);
                tiempo = Double.parseDouble(tiempoTexto);
                tarifa = Double.parseDouble(tarifaTexto);
            } catch (NumberFormatException ex) {
                mostrarAlerta("Distancia, tiempo y tarifa deben ser numéricos.");
                return;
            }

            Ruta r = gestionFlota.registrarRuta(codigo, origen, destino, distancia, tiempo, tarifa);
            limpiarRuta();
            refrescarTodo();
            avisar("Ruta registrada: " + r.getCodigoRuta());
        } catch (IllegalArgumentException ex) {
            mostrarAlerta(ex.getMessage());
        }
    }

    private void consultarRutas() {
        List<Ruta> filtradas = gestionFlota.consultarRutasPorOrigenDestino(
                txtFiltroOrigen.getText(), txtFiltroDestino.getText()
        );
        cargarTablaRutas(filtradas);
        avisar("Rutas encontradas: " + filtradas.size());
    }

    private void asignarVehiculo() {
        if (cmbRutaAsignar.getItemCount() == 0 || cmbVehiculoAsignar.getItemCount() == 0) {
            mostrarAlerta("Debe haber al menos una ruta y un vehículo disponible.");
            return;
        }
        try {
            String codRuta = String.valueOf(cmbRutaAsignar.getSelectedItem()).split(" ")[0].trim();
            String placa = String.valueOf(cmbVehiculoAsignar.getSelectedItem()).split(" ")[0].trim();
            gestionFlota.asignarVehiculoARuta(codRuta, placa);
            refrescarTodo();
            avisar("Vehículo " + placa + " asignado a ruta " + codRuta + ".");
        } catch (RuntimeException ex) {
            mostrarAlerta(ex.getMessage());
        }
    }

    private void limpiarRuta() {
        txtCodigoRuta.setText("");
        txtOrigen.setText("");
        txtDestino.setText("");
        txtDistancia.setText("");
        txtTiempo.setText("");
        txtTarifa.setText("");
    }

    public void refrescarTodo() {
        List<Vehiculo> vehiculos = gestionFlota.listarVehiculos();
        List<Ruta> rutas = gestionFlota.listarRutas();
        cargarTablaVehiculos(vehiculos);
        cargarTablaRutas(rutas);

        cmbRutaAsignar.removeAllItems();
        for (Ruta r : rutas) {
            cmbRutaAsignar.addItem(r.getCodigoRuta() + " (" + r.getOrigen() + " - " + r.getDestino() + ")");
        }

        cmbVehiculoAsignar.removeAllItems();
        for (Vehiculo v : gestionFlota.obtenerVehiculosDisponibles()) {
            cmbVehiculoAsignar.addItem(v.getPlaca() + " (" + v.getTipo() + ")");
        }
    }

    private void cargarTablaVehiculos(List<Vehiculo> lista) {
        modeloVehiculos.setRowCount(0);
        for (Vehiculo v : lista) {
            modeloVehiculos.addRow(new Object[]{
                    v.getPlaca(), v.getTipo(), v.getModelo(), v.getCapacidad(), v.getEstado()
            });
        }
    }

    private void cargarTablaRutas(List<Ruta> lista) {
        modeloRutas.setRowCount(0);
        for (Ruta r : lista) {
            modeloRutas.addRow(new Object[]{
                    r.getCodigoRuta(), r.getOrigen(), r.getDestino(),
                    r.getDistanciaKm(), r.getTiempoEstimadoHoras(), r.getTarifaBase(),
                    r.getPlacaVehiculoAsignado()
            });
        }
    }

    private void avisar(String msg) {
        if (notificador != null) notificador.accept(msg);
    }

    private void mostrarAlerta(String msg) {
        avisar(msg);
        JOptionPane.showMessageDialog(panelPrincipal, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void inicializarRespaldo() {
        panelPrincipal = new JPanel(new BorderLayout());
        tabbedPaneModulo1 = new JTabbedPane();

        tabFlota = new JPanel(new BorderLayout(8, 8));
        panelFormVehiculo = new JPanel(new GridLayout(0, 1, 4, 4));
        txtPlaca = new JTextField();
        cmbTipoVehiculo = new JComboBox<>(new String[]{"Bus Interprovincial", "Buseta Ejecutiva", "Furgoneta Carga", "Camión Pesado"});
        txtModelo = new JTextField();
        txtCapacidad = new JTextField();
        cmbEstadoVehiculo = new JComboBox<>(new String[]{"Disponible", "Mantenimiento", "En Ruta"});
        btnRegistrarVehiculo = new JButton("Registrar");
        btnLimpiarVehiculo = new JButton("Limpiar");
        panelFormVehiculo.add(new JLabel("Placa:"));
        panelFormVehiculo.add(txtPlaca);
        panelFormVehiculo.add(new JLabel("Tipo:"));
        panelFormVehiculo.add(cmbTipoVehiculo);
        panelFormVehiculo.add(new JLabel("Modelo:"));
        panelFormVehiculo.add(txtModelo);
        panelFormVehiculo.add(new JLabel("Capacidad:"));
        panelFormVehiculo.add(txtCapacidad);
        panelFormVehiculo.add(new JLabel("Estado:"));
        panelFormVehiculo.add(cmbEstadoVehiculo);
        panelFormVehiculo.add(btnRegistrarVehiculo);
        panelFormVehiculo.add(btnLimpiarVehiculo);

        panelTablaFlota = new JPanel(new BorderLayout(4, 4));
        JPanel barraFlota = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtBuscarPlaca = new JTextField(10);
        btnBuscarPlaca = new JButton("Buscar");
        btnVerTodosVehiculos = new JButton("Todos");
        btnOrdenarCapacidad = new JButton("Ordenar Capacidad");
        barraFlota.add(new JLabel("Placa:"));
        barraFlota.add(txtBuscarPlaca);
        barraFlota.add(btnBuscarPlaca);
        barraFlota.add(btnVerTodosVehiculos);
        barraFlota.add(btnOrdenarCapacidad);
        tablaVehiculos = new JTable();
        scrollVehiculos = new JScrollPane(tablaVehiculos);
        JPanel pieFlota = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnCambiarEstado = new JButton("Cambiar Estado");
        btnEliminarVehiculo = new JButton("Eliminar");
        pieFlota.add(btnCambiarEstado);
        pieFlota.add(btnEliminarVehiculo);
        panelTablaFlota.add(barraFlota, BorderLayout.NORTH);
        panelTablaFlota.add(scrollVehiculos, BorderLayout.CENTER);
        panelTablaFlota.add(pieFlota, BorderLayout.SOUTH);

        tabFlota.add(panelFormVehiculo, BorderLayout.WEST);
        tabFlota.add(panelTablaFlota, BorderLayout.CENTER);

        tabRutas = new JPanel(new BorderLayout(8, 8));
        panelFormRuta = new JPanel(new GridLayout(0, 1, 4, 4));
        txtCodigoRuta = new JTextField();
        txtOrigen = new JTextField();
        txtDestino = new JTextField();
        txtDistancia = new JTextField();
        txtTiempo = new JTextField();
        txtTarifa = new JTextField();
        btnRegistrarRuta = new JButton("Registrar Ruta");
        btnLimpiarRuta = new JButton("Limpiar");
        panelFormRuta.add(new JLabel("Código Ruta:"));
        panelFormRuta.add(txtCodigoRuta);
        panelFormRuta.add(new JLabel("Origen:"));
        panelFormRuta.add(txtOrigen);
        panelFormRuta.add(new JLabel("Destino:"));
        panelFormRuta.add(txtDestino);
        panelFormRuta.add(new JLabel("Distancia (km):"));
        panelFormRuta.add(txtDistancia);
        panelFormRuta.add(new JLabel("Tiempo (horas):"));
        panelFormRuta.add(txtTiempo);
        panelFormRuta.add(new JLabel("Tarifa ($):"));
        panelFormRuta.add(txtTarifa);
        panelFormRuta.add(btnRegistrarRuta);
        panelFormRuta.add(btnLimpiarRuta);

        panelTablaRutas = new JPanel(new BorderLayout(4, 4));
        JPanel barraRutas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtFiltroOrigen = new JTextField(8);
        txtFiltroDestino = new JTextField(8);
        btnConsultarRutas = new JButton("Buscar");
        btnVerTodasRutas = new JButton("Todas");
        btnOrdenarDistancia = new JButton("Orden km");
        btnOrdenarTarifa = new JButton("Orden $");
        barraRutas.add(new JLabel("Origen:"));
        barraRutas.add(txtFiltroOrigen);
        barraRutas.add(new JLabel("Destino:"));
        barraRutas.add(txtFiltroDestino);
        barraRutas.add(btnConsultarRutas);
        barraRutas.add(btnVerTodasRutas);
        barraRutas.add(btnOrdenarDistancia);
        barraRutas.add(btnOrdenarTarifa);
        tablaRutas = new JTable();
        scrollRutas = new JScrollPane(tablaRutas);
        JPanel pieRutas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cmbRutaAsignar = new JComboBox<>();
        cmbVehiculoAsignar = new JComboBox<>();
        btnAsignarUnidad = new JButton("Asignar");
        pieRutas.add(new JLabel("Ruta:"));
        pieRutas.add(cmbRutaAsignar);
        pieRutas.add(new JLabel("Vehículo:"));
        pieRutas.add(cmbVehiculoAsignar);
        pieRutas.add(btnAsignarUnidad);
        panelTablaRutas.add(barraRutas, BorderLayout.NORTH);
        panelTablaRutas.add(scrollRutas, BorderLayout.CENTER);
        panelTablaRutas.add(pieRutas, BorderLayout.SOUTH);

        tabRutas.add(panelFormRuta, BorderLayout.WEST);
        tabRutas.add(panelTablaRutas, BorderLayout.CENTER);

        tabbedPaneModulo1.addTab("Flota (Vehículos)", tabFlota);
        tabbedPaneModulo1.addTab("Rutas y Asignación", tabRutas);
        panelPrincipal.add(tabbedPaneModulo1, BorderLayout.CENTER);
    }
}
