package cl.duoc.ecolat.modelo;


public enum RegimenCambiario {
    FIJO("Fijo"),
    FLOTANTE("Flotante"),
    DOLARIZADO("Dolarizado");

    private final String etiqueta;

    RegimenCambiario(String etiqueta) {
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
