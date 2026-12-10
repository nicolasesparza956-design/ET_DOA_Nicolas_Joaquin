package cl.duoc.ecolat.modelo;


public enum VolatilidadPrecio {
    ESTABLE("Estable"),
    MODERADA("Moderada"),
    CRITICA("Crítica");

    private final String etiqueta;

    VolatilidadPrecio(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
