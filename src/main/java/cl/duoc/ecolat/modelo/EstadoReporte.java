package cl.duoc.ecolat.modelo;


public enum EstadoReporte {
    RECOPILADO("Recopilado"),
    EN_AUDITORIA("En auditoría"),
    EN_PROYECCION("En proyección"),
    FINALIZADO("Finalizado");

    private final String etiqueta;

    EstadoReporte(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** @return el estado que sigue en el proceso, o null si este es el último. */
    public EstadoReporte siguiente() {
        int indice = ordinal() + 1;
        return indice < values().length ? values()[indice] : null;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
