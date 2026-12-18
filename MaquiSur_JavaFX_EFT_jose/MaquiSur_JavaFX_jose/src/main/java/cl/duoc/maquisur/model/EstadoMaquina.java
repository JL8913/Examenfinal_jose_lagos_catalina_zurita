package cl.duoc.maquisur.model;

public enum EstadoMaquina {
    DISPONIBLE("Disponible"),
    RESERVADA("Reservada"),
    EN_FAENA("En faena"),
    EN_MANTENCION("En mantención");

    private final String descripcion;

    EstadoMaquina(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static EstadoMaquina fromDescripcion(String texto) {
        for (EstadoMaquina e : values()) {
            if (e.name().equalsIgnoreCase(texto) || e.descripcion.equalsIgnoreCase(texto)) {
                return e;
            }
        }
        return DISPONIBLE;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
