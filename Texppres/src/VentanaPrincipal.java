import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class VentanaPrincipal extends JFrame {

    private JPanel panelPrincipal;
    private JTabbedPane tabbedPaneModulos;
    private JPanel tabModulo1;
    private JPanel tabModulo2;
    private JPanel tabModulo3;
    private JLabel lblEstado;

    private final GestionFlota gestionFlota;
    private final PanelModulo1FlotaRutas panelModulo1;
    private final PanelModulo2GuiasDespacho panelModulo2;

    public VentanaPrincipal() {
        if (panelPrincipal == null) {
            inicializarRespaldo();
        }

        gestionFlota = new GestionFlota();
        gestionFlota.cargarDatosIniciales();

        setTitle("Texppres - Gestión de Transporte");
        setContentPane(panelPrincipal);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 620);
        setLocationRelativeTo(null);

        panelModulo1 = new PanelModulo1FlotaRutas(gestionFlota, this::setEstado);
        tabModulo1.setLayout(new BorderLayout());
        tabModulo1.add(panelModulo1.getPanelPrincipal(), BorderLayout.CENTER);

        panelModulo2 = new PanelModulo2GuiasDespacho(gestionFlota, this::setEstado);
        tabModulo2.removeAll();
        tabModulo2.setLayout(new BorderLayout());
        tabModulo2.add(panelModulo2.getPanelPrincipal(), BorderLayout.CENTER);
    }

    public void setEstado(String texto) {
        if (lblEstado != null && texto != null) {
            lblEstado.setText(texto);
        }
    }

    private void inicializarRespaldo() {
        panelPrincipal = new JPanel(new BorderLayout(5, 5));
        tabbedPaneModulos = new JTabbedPane();
        tabModulo1 = new JPanel(new BorderLayout());
        tabModulo2 = new JPanel(new BorderLayout());
        tabModulo2.add(new JLabel("Módulo 2: Encomiendas / Pasajes", JLabel.CENTER), BorderLayout.CENTER);
        tabModulo3 = new JPanel(new BorderLayout());
        tabModulo3.add(new JLabel("Módulo 3: Reportes y Trazabilidad", JLabel.CENTER), BorderLayout.CENTER);

        tabbedPaneModulos.addTab("Módulo 1: Flota y Rutas", tabModulo1);
        tabbedPaneModulos.addTab("Módulo 2: Encomiendas", tabModulo2);
        tabbedPaneModulos.addTab("Módulo 3: Reportes", tabModulo3);

        lblEstado = new JLabel("Listo.");
        panelPrincipal.add(tabbedPaneModulos, BorderLayout.CENTER);
        panelPrincipal.add(lblEstado, BorderLayout.SOUTH);
    }
}
