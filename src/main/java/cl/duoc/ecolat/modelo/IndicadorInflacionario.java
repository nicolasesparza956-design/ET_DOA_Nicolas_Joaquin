package cl.duoc.ecolat.modelo;

/**
 * Reporte de indicador inflacionario (IPC).
 * <p>
 * Fondo estimado: US$ 85.000 base; +US$ 40.000 si la variación interanual supera el 15 por ciento.
 */
public class IndicadorInflacionario extends ReporteIndicador {

    public static final String TIPO = "Indicador Inflacionario (IPC)";
    public static final double VARIACION_MINIMA = 0.5;
    public static final double VARIACION_MAXIMA = 300;
    public static final int LIMITE_SIMULTANEOS = 6;
    private static final double FONDO_BASE = 85000;
    private static final double UMBRAL_VARIACION = 15;
    private static final double AJUSTE_VARIACION_ALTA = 40000;

    private double variacionInteranual;
    private RegimenCambiario regimenCambiario;

    public IndicadorInflacionario(String codigoPais, String sector, int anioFiscal,
                                  double volumenComercial, String codigoBitacora,
                                  EstadoReporte estado, double variacionInteranual,
                                  RegimenCambiario regimenCambiario) {
        super(codigoPais, sector, anioFiscal, volumenComercial, codigoBitacora, estado);
        setVariacionInteranual(variacionInteranual);
        setRegimenCambiario(regimenCambiario);
    }

    public double getVariacionInteranual() {
        return variacionInteranual;
    }

    public void setVariacionInteranual(double variacionInteranual) {
        if (variacionInteranual < VARIACION_MINIMA || variacionInteranual > VARIACION_MAXIMA) {
            throw new IllegalArgumentException(
                    "La variación interanual debe estar entre 0,5 y 300 por ciento.");
        }
        this.variacionInteranual = variacionInteranual;
    }

    public RegimenCambiario getRegimenCambiario() {
        return regimenCambiario;
    }

    public void setRegimenCambiario(RegimenCambiario regimenCambiario) {
        if (regimenCambiario == null) {
            throw new IllegalArgumentException("El régimen cambiario no puede estar vacío.");
        }
        this.regimenCambiario = regimenCambiario;
    }

    @Override
    protected String getPatronCodigo() {
        return "[A-Za-z]{3}\\d{2}";
    }

    @Override
    protected String getMensajeCodigo() {
        return "El código de bitácora del indicador inflacionario debe tener "
                + "tres letras y dos dígitos (IPC12).";
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int getLimiteSimultaneos() {
        return LIMITE_SIMULTANEOS;
    }

    @Override
    public double calcularFondoEstimado() {
        double fondo = FONDO_BASE;
        if (variacionInteranual > UMBRAL_VARIACION) {
            fondo += AJUSTE_VARIACION_ALTA;
        }
        return fondo;
    }
}
