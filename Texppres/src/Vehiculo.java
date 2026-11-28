import java.util.Objects;

public class Vehiculo {
    private String placa;
    private String marca;
    private String modelo;
    private double capacidadCargaKg;
    private double capacidadVolumenM3;
    private double cargaActualKg;
    private double volumenActualM3;
    private String estadoOperativo; // DISPONIBLE, EN_RUTA, EN_MANTENIMIENTO, FUERA_DE_SERVICIO

    public Vehiculo(String placa, String marca, String modelo,
                    double capacidadCargaKg, double capacidadVolumenM3, String estadoOperativo) {
        setPlaca(placa);
        setMarca(marca);
        setModelo(modelo);
        setCapacidadCargaKg(capacidadCargaKg);
        setCapacidadVolumenM3(capacidadVolumenM3);
        this.cargaActualKg = 0.0;
        this.volumenActualM3 = 0.0;
        setEstadoOperativo(estadoOperativo);
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa del vehículo es obligatoria.");
        }
        this.placa = placa.trim().toUpperCase();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca del vehículo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del vehículo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public double getCapacidadCargaKg() {
        return capacidadCargaKg;
    }

    public void setCapacidadCargaKg(double capacidadCargaKg) {
        if (capacidadCargaKg <= 0) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor a 0 kg.");
        }
        this.capacidadCargaKg = capacidadCargaKg;
    }

    public double getCapacidadVolumenM3() {
        return capacidadVolumenM3;
    }

    public void setCapacidadVolumenM3(double capacidadVolumenM3) {
        if (capacidadVolumenM3 <= 0) {
            throw new IllegalArgumentException("La capacidad de volumen debe ser mayor a 0 m3.");
        }
        this.capacidadVolumenM3 = capacidadVolumenM3;
    }

    public double getCargaActualKg() {
        return cargaActualKg;
    }

    public double getVolumenActualM3() {
        return volumenActualM3;
    }

    public String getEstadoOperativo() {
        return estadoOperativo;
    }

    public void setEstadoOperativo(String estadoOperativo) {
        if (estadoOperativo == null || estadoOperativo.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado operativo es obligatorio.");
        }
        String estadoNormalizado = estadoOperativo.trim().toUpperCase();
        if (!estadoNormalizado.equals("DISPONIBLE") && !estadoNormalizado.equals("EN_RUTA")
                && !estadoNormalizado.equals("EN_MANTENIMIENTO") && !estadoNormalizado.equals("FUERA_DE_SERVICIO")) {
            throw new IllegalArgumentException("Estado operativo inválido: " + estadoOperativo);
        }
        this.estadoOperativo = estadoNormalizado;
    }

    public boolean puedeCargar(GuiaEnvio guia) {
        if (guia == null || !"DISPONIBLE".equals(estadoOperativo)) {
            return false;
        }
        boolean cabePeso = (cargaActualKg + guia.getPesoKg()) <= capacidadCargaKg;
        boolean cabeVolumen = (volumenActualM3 + guia.getVolumenM3()) <= capacidadVolumenM3;
        return cabePeso && cabeVolumen;
    }

    public void asignarCarga(GuiaEnvio guia) {
        if (!puedeCargar(guia)) {
            throw new IllegalArgumentException("El vehículo " + placa + " no puede cargar la guía " + guia.getTrackingId() + ".");
        }
        cargaActualKg += guia.getPesoKg();
        volumenActualM3 += guia.getVolumenM3();
        guia.setEstadoGuia("ASIGNADA");
    }

    public void liberarCarga() {
        cargaActualKg = 0.0;
        volumenActualM3 = 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehiculo)) return false;
        Vehiculo vehiculo = (Vehiculo) o;
        return Objects.equals(placa, vehiculo.placa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(placa);
    }

    @Override
    public String toString() {
        return placa + " - " + marca + " " + modelo + " (" + cargaActualKg + "/" + capacidadCargaKg + " kg, " + estadoOperativo + ")";
    }
}