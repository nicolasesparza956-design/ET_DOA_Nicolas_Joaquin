package cl.duoc.ecolat.dao;

import cl.duoc.ecolat.conexion.ConexionBD;
import cl.duoc.ecolat.modelo.EconomistaJefe;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EconomistaJefeDAOImpl implements EconomistaJefeDAO {

    @Override
    public List<EconomistaJefe> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT documento, nombre_completo, telefono
                FROM economista_jefe
                ORDER BY nombre_completo
                """;

        List<EconomistaJefe> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new EconomistaJefe(
                        rs.getString("documento"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }
            return lista;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener la lista de economistas.", e);
        }
    }

    @Override
    public void insertar(EconomistaJefe economista) throws PersistenciaException {
        String sql = """
                INSERT INTO economista_jefe (documento, nombre_completo, telefono)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, economista.getDocumento());
            ps.setString(2, economista.getNombreCompleto());
            ps.setString(3, economista.getTelefono());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar al economista. Verifica que el documento no esté ya registrado.", e);
        }
    }

    @Override
    public void actualizar(EconomistaJefe economista) throws PersistenciaException {
        String sql = """
                UPDATE economista_jefe
                SET nombre_completo = ?, telefono = ?
                WHERE documento = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, economista.getNombreCompleto());
            ps.setString(2, economista.getTelefono());
            ps.setString(3, economista.getDocumento());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del economista.", e);
        }
    }

    @Override
    public void eliminar(String documento) throws PersistenciaException {
        String sql = "DELETE FROM economista_jefe WHERE documento = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, documento);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible eliminar al economista. Verifica que no tenga reportes asociados.", e);
        }
    }
}
