import java.util.Objects;

public class Ruta {
    private String codigoRuta;
    private String origen;
    private String destino;
    private double distanciaKm;
    private double tiempoEstimadoHoras;
    private double costoPeajes;

    public Ruta(String codigoRuta, String origen, String destino,
                double distanciaKm, double tiempoEstimadoHoras, double costoPeajes) {
        setCodigoRuta(codigoRuta);
        setOrigen(origen);
        setDestino(destino);
        setDistanciaKm(distanciaKm);
        setTiempoEstimadoHoras(tiempoEstimadoHoras);
        setCostoPeajes(costoPeajes);
    }

    public String getCodigoRuta() {
        return codigoRuta;
    }

    public void setCodigoRuta(String codigoRuta) {
        if (codigoRuta == null || codigoRuta.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de ruta es obligatorio.");
        }
        this.codigoRuta = codigoRuta.trim().toUpperCase();
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("El origen de la ruta es obligatorio.");
        }
        this.origen = origen.trim();
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("El destino de la ruta es obligatorio.");
        }
        if (this.origen != null && this.origen.equalsIgnoreCase(destino.trim())) {
            throw new IllegalArgumentException("El origen y el destino de la ruta no pueden ser iguales.");
        }
        this.destino = destino.trim();
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        if (distanciaKm <= 0) {
            throw new IllegalArgumentException("La distancia debe ser mayor a 0 km.");
        }
        this.distanciaKm = distanciaKm;
    }

    public double getTiempoEstimadoHoras() {
        return tiempoEstimadoHoras;
    }

    public void setTiempoEstimadoHoras(double tiempoEstimadoHoras) {
        if (tiempoEstimadoHoras <= 0) {
            throw new IllegalArgumentException("El tiempo estimado debe ser mayor a 0 horas.");
        }
        this.tiempoEstimadoHoras = tiempoEstimadoHoras;
    }

    public double getCostoPeajes() {
        return costoPeajes;
    }

    public void setCostoPeajes(double costoPeajes) {
        if (costoPeajes < 0) {
            throw new IllegalArgumentException("El costo de peajes no puede ser negativo.");
        }
        this.costoPeajes = costoPeajes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ruta)) return false;
        Ruta ruta = (Ruta) o;
        return Objects.equals(codigoRuta, ruta.codigoRuta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoRuta);
    }

    @Override
    public String toString() {
        return codigoRuta + ": " + origen + " -> " + destino + " (" + distanciaKm + " km, " + tiempoEstimadoHoras + " h)";
    }
}