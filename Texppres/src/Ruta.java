import java.util.Objects;

public class Ruta {
    private String codigoRuta;
    private String origen;
    private String destino;
    private double distanciaKm;
    private double tiempoEstimadoHoras;
    private double tarifaBase;
    private String placaVehiculoAsignado;

    public Ruta(String codigoRuta, String origen, String destino,
                double distanciaKm, double tiempoEstimadoHoras, double tarifaBase) {
        setCodigoRuta(codigoRuta);
        setOrigen(origen);
        setDestino(destino);
        if (this.origen.equalsIgnoreCase(this.destino)) {
            throw new IllegalArgumentException("El origen y el destino de la ruta no pueden ser iguales.");
        }
        setDistanciaKm(distanciaKm);
        setTiempoEstimadoHoras(tiempoEstimadoHoras);
        setTarifaBase(tarifaBase);
        this.placaVehiculoAsignado = "Sin asignar";
    }

    public String getCodigoRuta() {
        return codigoRuta;
    }

    public void setCodigoRuta(String codigoRuta) {
        if (codigoRuta == null || codigoRuta.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de ruta es obligatorio.");
        }
        String normalizado = codigoRuta.trim().toUpperCase();
        if (!normalizado.matches("^[A-Z0-9-]{3,12}$")) {
            throw new IllegalArgumentException("Código de ruta inválido (ej. RUT-101).");
        }
        this.codigoRuta = normalizado;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("La ciudad de origen es obligatoria.");
        }
        this.origen = origen.trim();
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("La ciudad de destino es obligatoria.");
        }
        this.destino = destino.trim();
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        if (Double.isNaN(distanciaKm) || Double.isInfinite(distanciaKm) || distanciaKm <= 0) {
            throw new IllegalArgumentException("La distancia debe ser mayor a 0 km.");
        }
        this.distanciaKm = distanciaKm;
    }

    public double getTiempoEstimadoHoras() {
        return tiempoEstimadoHoras;
    }

    public void setTiempoEstimadoHoras(double tiempoEstimadoHoras) {
        if (Double.isNaN(tiempoEstimadoHoras) || Double.isInfinite(tiempoEstimadoHoras) || tiempoEstimadoHoras <= 0) {
            throw new IllegalArgumentException("El tiempo estimado debe ser mayor a 0 horas.");
        }
        this.tiempoEstimadoHoras = tiempoEstimadoHoras;
    }

    public double getTarifaBase() {
        return tarifaBase;
    }

    public void setTarifaBase(double tarifaBase) {
        if (Double.isNaN(tarifaBase) || Double.isInfinite(tarifaBase) || tarifaBase < 0) {
            throw new IllegalArgumentException("La tarifa base no puede ser negativa.");
        }
        this.tarifaBase = tarifaBase;
    }

    public String getPlacaVehiculoAsignado() {
        return placaVehiculoAsignado;
    }

    public void setPlacaVehiculoAsignado(String placaVehiculoAsignado) {
        this.placaVehiculoAsignado = (placaVehiculoAsignado == null || placaVehiculoAsignado.trim().isEmpty())
                ? "Sin asignar"
                : placaVehiculoAsignado.trim().toUpperCase();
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
        return codigoRuta + ": " + origen + " -> " + destino + " (" + distanciaKm + " km)";
    }
}
