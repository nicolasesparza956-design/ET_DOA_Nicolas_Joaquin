package cl.duoc.ecolat.model;

/**
 * Reporte de exportación de commodities.
 * <p>
 * Fondo estimado: US$ 150.000 base; +US$ 65.000 si la volatilidad es crítica
 * o -US$ 25.000 si es estable.
 */
public class ExportacionMateriasPrimas extends ReporteIndicador implements Transportable {

    public static final String TIPO = "Exportación de Commodities";
    public static final double TONELAJE_MAXIMO = 250000;
    public static final int LIMITE_SIMULTANEOS = 10;
    private static final double FONDO_BASE = 150000;
    private static final double AJUSTE_CRITICA = 65000;
    private static final double AJUSTE_ESTABLE = -25000;

    private double tonelaje;
    private VolatilidadPrecio volatilidad;

    public ExportacionMateriasPrimas(String codigoPais, String sector, int anioFiscal,
                                     double volumenComercial, String codigoBitacora,
                                     EstadoReporte estado, double tonelaje,
                                     VolatilidadPrecio volatilidad) {
        super(codigoPais, sector, anioFiscal, volumenComercial, codigoBitacora, estado);
        setTonelaje(tonelaje);
        setVolatilidad(volatilidad);
    }

    public double getTonelaje() {
        return tonelaje;
    }

    public void setTonelaje(double tonelaje) {
        if (tonelaje <= 0 || tonelaje > TONELAJE_MAXIMO) {
            throw new IllegalArgumentException(
                    "El tonelaje debe ser mayor que 0 y hasta 250.000 toneladas.");
        }
        this.tonelaje = tonelaje;
    }

    public VolatilidadPrecio getVolatilidad() {
        return volatilidad;
    }

    public void setVolatilidad(VolatilidadPrecio volatilidad) {
        if (volatilidad == null) {
            throw new IllegalArgumentException("La volatilidad del precio no puede estar vacía.");
        }
        this.volatilidad = volatilidad;
    }

    @Override
    public double getToneladas() {
        return tonelaje;
    }

    @Override
    protected String getPatronCodigo() {
        return PATRON_CODIGO_GENERAL;
    }

    @Override
    protected String getMensajeCodigo() {
        return MENSAJE_CODIGO_GENERAL;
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
        if (volatilidad == VolatilidadPrecio.CRITICA) {
            fondo += AJUSTE_CRITICA;
        } else if (volatilidad == VolatilidadPrecio.ESTABLE) {
            fondo += AJUSTE_ESTABLE;
        }
        return fondo;
    }
}
