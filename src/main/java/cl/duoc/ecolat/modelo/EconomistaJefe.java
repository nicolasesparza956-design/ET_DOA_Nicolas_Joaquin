package cl.duoc.ecolat.modelo;

import java.util.Objects;

/**
 * Economista jefe que supervisa reportes. Un economista puede supervisar varios reportes.
 * <p>
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public class EconomistaJefe {

    public static final int DOCUMENTO_MAXIMO = 20;
    public static final int NOMBRE_MAXIMO = 100;
    public static final int DIGITOS_TELEFONO = 9;

    private String documento;
    private String nombreCompleto;
    private String telefono;

    public EconomistaJefe(String documento, String nombreCompleto, String telefono) {
        setDocumento(documento);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getDocumento() {
        return documento;
    }


    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("El RUT o documento no puede estar vacío.");
        }
        if (documento.trim().length() > DOCUMENTO_MAXIMO) {
            throw new IllegalArgumentException(
                    "El RUT o documento no puede tener más de " + DOCUMENTO_MAXIMO + " caracteres.");
        }
        this.documento = documento.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }


    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío.");
        }
        if (nombreCompleto.trim().length() > NOMBRE_MAXIMO) {
            throw new IllegalArgumentException(
                    "El nombre completo no puede tener más de " + NOMBRE_MAXIMO + " caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }


    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{" + DIGITOS_TELEFONO + "}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener " + DIGITOS_TELEFONO + " dígitos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof EconomistaJefe e && documento.equals(e.documento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(documento);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + documento + ")";
    }
}
