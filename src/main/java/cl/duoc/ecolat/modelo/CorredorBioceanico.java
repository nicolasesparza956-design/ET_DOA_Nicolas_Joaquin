package cl.duoc.ecolat.modelo;

/**
 * Reporte de corredor bioceánico (apoyo).
 * <p>
 * Fondo estimado: US$ 210.000 base; +US$ 45.000 por cada aduana fronteriza conectada.
 */
public class CorredorBioceanico extends ReporteIndicador implements Transportable {

    public static final String TIPO = "Corredor Bioceánico";
    public static final double CAPACIDAD_MAXIMA = 120000;
    public static final int ADUANAS_MINIMAS = 1;
    public static final int ADUANAS_MAXIMAS = 4;
    public static final int LIMITE_SIMULTANEOS = 3;
    private static final double FONDO_BASE = 210000;
    private static final double AJUSTE_POR_ADUANA = 45000;

    private double capacidadCarga;
    private int aduanasConectadas;

    public CorredorBioceanico(String codigoPais, String sector, int anioFiscal,
                              double volumenComercial, String codigoBitacora,
                              EstadoReporte estado, double capacidadCarga,
                              int aduanasConectadas) {
        super(codigoPais, sector, anioFiscal, volumenComercial, codigoBitacora, estado);
        setCapacidadCarga(capacidadCarga);
        setAduanasConectadas(aduanasConectadas);
    }

    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(double capacidadCarga) {
        if (capacidadCarga <= 0 || capacidadCarga > CAPACIDAD_MAXIMA) {
            throw new IllegalArgumentException(
                    "La capacidad de carga debe ser mayor que 0 y hasta 120.000 toneladas.");
        }
        this.capacidadCarga = capacidadCarga;
    }

    public int getAduanasConectadas() {
        return aduanasConectadas;
    }

    public void setAduanasConectadas(int aduanasConectadas) {
        if (aduanasConectadas < ADUANAS_MINIMAS || aduanasConectadas > ADUANAS_MAXIMAS) {
            throw new IllegalArgumentException(
                    "Las aduanas conectadas deben estar entre 1 y 4.");
        }
        this.aduanasConectadas = aduanasConectadas;
    }

    @Override
    public double getToneladas() {
        return capacidadCarga;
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
        return FONDO_BASE + AJUSTE_POR_ADUANA * aduanasConectadas;
    }
}
