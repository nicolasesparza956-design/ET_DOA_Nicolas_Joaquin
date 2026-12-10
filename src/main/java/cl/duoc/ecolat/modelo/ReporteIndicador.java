package cl.duoc.ecolat.modelo;

import java.time.Year;

/**
 * Datos comunes de todos los reportes de indicadores económicos.
 * <p>
 * El identificador (id) vale 0 mientras el reporte no ha sido almacenado.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class ReporteIndicador {

    public static final int ANIO_MINIMO = 1990;
    public static final int PAIS_MINIMO = 2;
    public static final int PAIS_MAXIMO = 3;

    /** Cuatro letras y dos dígitos (LATM12) o dos letras y cuatro dígitos (LA1234). */
    protected static final String PATRON_CODIGO_GENERAL = "[A-Za-z]{4}\\d{2}|[A-Za-z]{2}\\d{4}";
    protected static final String MENSAJE_CODIGO_GENERAL =
            "El código de bitácora debe tener cuatro letras y dos dígitos (LATM12) "
                    + "o dos letras y cuatro dígitos (LA1234).";

    private int id;
    private String codigoPais;
    private String sector;
    private int anioFiscal;
    private double volumenComercial;
    private String codigoBitacora;
    private EstadoReporte estado;
    private EconomistaJefe economistaJefe;

    protected ReporteIndicador(String codigoPais, String sector, int anioFiscal,
                               double volumenComercial, String codigoBitacora,
                               EstadoReporte estado) {
        setCodigoPais(codigoPais);
        setSector(sector);
        setAnioFiscal(anioFiscal);
        setVolumenComercial(volumenComercial);
        setCodigoBitacora(codigoBitacora);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoPais() {
        return codigoPais;
    }

    public void setCodigoPais(String codigoPais) {
        if (codigoPais == null
                || !codigoPais.trim().matches("[A-Za-z]{" + PAIS_MINIMO + "," + PAIS_MAXIMO + "}")) {
            throw new IllegalArgumentException(
                    "El código de país debe tener 2 o 3 letras (ISO).");
        }
        this.codigoPais = codigoPais.trim().toUpperCase();
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        if (sector == null || sector.isBlank()) {
            throw new IllegalArgumentException("El sector no puede estar vacío.");
        }
        this.sector = sector.trim();
    }

    public int getAnioFiscal() {
        return anioFiscal;
    }

    public void setAnioFiscal(int anioFiscal) {
        int anioActual = Year.now().getValue();
        if (anioFiscal < ANIO_MINIMO || anioFiscal > anioActual) {
            throw new IllegalArgumentException(
                    "El año fiscal debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioFiscal = anioFiscal;
    }

    public double getVolumenComercial() {
        return volumenComercial;
    }

    public void setVolumenComercial(double volumenComercial) {
        if (volumenComercial < 0) {
            throw new IllegalArgumentException("El volumen comercial no puede ser negativo.");
        }
        this.volumenComercial = volumenComercial;
    }

    public String getCodigoBitacora() {
        return codigoBitacora;
    }

    /** @param codigoBitacora debe cumplir el formato propio del tipo de reporte. */
    public void setCodigoBitacora(String codigoBitacora) {
        if (codigoBitacora == null || !codigoBitacora.trim().matches(getPatronCodigo())) {
            throw new IllegalArgumentException(getMensajeCodigo());
        }
        this.codigoBitacora = codigoBitacora.trim().toUpperCase();
    }

    public EstadoReporte getEstado() {
        return estado;
    }

    public void setEstado(EstadoReporte estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede estar vacío.");
        }
        this.estado = estado;
    }

    public EconomistaJefe getEconomistaJefe() {
        return economistaJefe;
    }

    public void setEconomistaJefe(EconomistaJefe economistaJefe) {
        if (economistaJefe == null) {
            throw new IllegalArgumentException("El reporte debe tener un economista jefe.");
        }
        this.economistaJefe = economistaJefe;
    }

    /**
     * Expresión regular del código de bitácora. Se invoca desde el constructor,
     * por lo que las subclases deben devolver una constante.
     */
    protected abstract String getPatronCodigo();

    protected abstract String getMensajeCodigo();

    public abstract String getTipo();

    public abstract int getLimiteSimultaneos();

    public abstract double calcularFondoEstimado();
}
