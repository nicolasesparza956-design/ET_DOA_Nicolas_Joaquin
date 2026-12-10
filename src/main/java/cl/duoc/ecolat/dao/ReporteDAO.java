package cl.duoc.ecolat.dao;

import cl.duoc.ecolat.modelo.ReporteIndicador;

import java.util.List;


public interface ReporteDAO {

    List<ReporteIndicador> obtenerTodos() throws PersistenciaException;

    void insertar(ReporteIndicador reporte) throws PersistenciaException;

    void actualizar(ReporteIndicador reporte) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
