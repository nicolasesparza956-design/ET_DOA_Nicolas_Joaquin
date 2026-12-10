package cl.duoc.ecolat.modelo;

/**
  Comportamiento común (C3) de los reportes cuyo volumen físico se mide en toneladas:
  la exportación de commodities (tonelaje embarcado) y el corredor bioceánico
  (capacidad de carga).
 */
public interface Transportable {

    /** Toneladas asociadas al reporte (embarcadas o de capacidad de carga). */
    double getToneladas();
}
