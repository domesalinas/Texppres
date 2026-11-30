import java.util.Objects;

public class GuiaEnvio {
    private String trackingId;
    private String remitente;
    private String destinatario;
    private String origen;
    private String destino;
    private double pesoKg;
    private double volumenM3;
    private int prioridad; // 1 = Alta (Express), 2 = Media, 3 = Baja (Estándar)
    private String estadoGuia; // REGISTRADA, ASIGNADA, EN_TRANSITO, ENTREGADA

    public GuiaEnvio(String trackingId, String remitente, String destinatario,
                     String origen, String destino, double pesoKg, double volumenM3, int prioridad) {
        setTrackingId(trackingId);
        setRemitente(remitente);
        setDestinatario(destinatario);
        setOrigen(origen);
        setDestino(destino);
        setPesoKg(pesoKg);
        setVolumenM3(volumenM3);
        setPrioridad(prioridad);
        this.estadoGuia = "REGISTRADA";
    }

    public String getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(String trackingId) {
        if (trackingId == null || trackingId.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de guía (trackingId) es obligatorio.");
        }
        this.trackingId = trackingId.trim().toUpperCase();
    }

    public String getRemitente() {
        return remitente;
    }

    public void setRemitente(String remitente) {
        if (remitente == null || remitente.trim().isEmpty()) {
            throw new IllegalArgumentException("El remitente es obligatorio.");
        }
        this.remitente = remitente.trim();
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        if (destinatario == null || destinatario.trim().isEmpty()) {
            throw new IllegalArgumentException("El destinatario es obligatorio.");
        }
        this.destinatario = destinatario.trim();
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("El origen es obligatorio.");
        }
        this.origen = origen.trim();
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("El destino es obligatorio.");
        }
        if (this.origen != null && this.origen.equalsIgnoreCase(destino.trim())) {
            throw new IllegalArgumentException("El origen y el destino de la guía no pueden ser iguales.");
        }
        this.destino = destino.trim();
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg <= 0) {
            throw new IllegalArgumentException("El peso de la guía debe ser mayor a 0 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public double getVolumenM3() {
        return volumenM3;
    }

    public void setVolumenM3(double volumenM3) {
        if (volumenM3 <= 0) {
            throw new IllegalArgumentException("El volumen de la guía debe ser mayor a 0 m3.");
        }
        this.volumenM3 = volumenM3;
    }

    public int getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(int prioridad) {
        if (prioridad < 1 || prioridad > 3) {
            throw new IllegalArgumentException("La prioridad debe estar entre 1 (Alta) y 3 (Baja).");
        }
        this.prioridad = prioridad;
    }

    public String getEstadoGuia() {
        return estadoGuia;
    }

    public void setEstadoGuia(String estadoGuia) {
        if (estadoGuia == null || estadoGuia.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado de la guía no puede estar vacío.");
        }
        String estadoNormalizado = estadoGuia.trim().toUpperCase();
        if (!estadoNormalizado.equals("REGISTRADA") && !estadoNormalizado.equals("ASIGNADA")
                && !estadoNormalizado.equals("EN_TRANSITO") && !estadoNormalizado.equals("ENTREGADA")) {
            throw new IllegalArgumentException("Estado de guía inválido: " + estadoGuia);
        }
        this.estadoGuia = estadoNormalizado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GuiaEnvio)) return false;
        GuiaEnvio guiaEnvio = (GuiaEnvio) o;
        return Objects.equals(trackingId, guiaEnvio.trackingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trackingId);
    }

    @Override
    public String toString() {
        return trackingId + " [" + origen + " -> " + destino + ", " + pesoKg + " kg, " + volumenM3 + " m3, P" + prioridad + "]";
    }

    public void marcarAsignada() {
        this.estadoGuia = "ASIGNADA";
    }

    public int compareTo(GuiaEnvio otra) {
        if (otra == null) {
            return -1;
        }
        int cmpPrioridad = Integer.compare(this.prioridad, otra.prioridad);
        if (cmpPrioridad != 0) {
            return cmpPrioridad;
        }
        return this.trackingId.compareToIgnoreCase(otra.trackingId);
    }

}