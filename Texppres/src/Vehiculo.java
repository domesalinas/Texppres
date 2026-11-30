import java.util.Objects;

public class Vehiculo {
    private String placa;
    private String tipo;
    private String modelo;
    private int capacidad;
    private String estado;

    public Vehiculo(String placa, String tipo, String modelo, int capacidad, String estado) {
        setPlaca(placa);
        setTipo(tipo);
        setModelo(modelo);
        setCapacidad(capacidad);
        setEstado(estado);
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("La placa del vehículo no puede estar vacía.");
        }
        String normalizada = placa.trim().toUpperCase();
        if (!normalizada.matches("^[A-Z0-9-]{5,10}$")) {
            throw new IllegalArgumentException("Formato de placa inválido (ej. PBA-1420).");
        }
        this.placa = normalizada;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de vehículo es obligatorio.");
        }
        this.tipo = tipo.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("La marca o modelo del vehículo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        if (capacidad <= 0 || capacidad > 200) {
            throw new IllegalArgumentException("La capacidad debe estar entre 1 y 200.");
        }
        this.capacidad = capacidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("El estado del vehículo es obligatorio.");
        }
        this.estado = estado.trim();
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
        return placa + " - " + tipo + " (" + modelo + ", Cap: " + capacidad + ") [" + estado + "]";
    }
}
