package cl.duoc.ecolat.dao;

import cl.duoc.ecolat.modelo.EconomistaJefe;

import java.util.List;

public interface EconomistaJefeDAO {

    List<EconomistaJefe> obtenerTodos() throws PersistenciaException;

    void insertar(EconomistaJefe economista) throws PersistenciaException;

    void actualizar(EconomistaJefe economista) throws PersistenciaException;

    void eliminar(String documento) throws PersistenciaException;
}
