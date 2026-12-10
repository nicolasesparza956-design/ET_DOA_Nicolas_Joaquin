package cl.duoc.ecolat.dao;

import cl.duoc.ecolat.conexion.ConexionBD;
import cl.duoc.ecolat.modelo.CorredorBioceanico;
import cl.duoc.ecolat.modelo.EconomistaJefe;
import cl.duoc.ecolat.modelo.EstadoReporte;
import cl.duoc.ecolat.modelo.ExportacionCommodities;
import cl.duoc.ecolat.modelo.IndicadorInflacionario;
import cl.duoc.ecolat.modelo.RegimenCambiario;
import cl.duoc.ecolat.modelo.ReporteIndicador;
import cl.duoc.ecolat.modelo.VolatilidadPrecio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAOImpl implements ReporteDAO {

    private static final int TIPO_COMMODITIES = 1;
    private static final int TIPO_INFLACION = 2;
    private static final int TIPO_CORREDOR = 3;

    private static final int MAX_REPORTES_POR_ECONOMISTA = 3;

    @Override
    public List<ReporteIndicador> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT r.id, r.id_tipo, r.codigo_bitacora, r.codigo_pais, r.sector,
                       r.anio_fiscal, r.volumen_comercial, r.estado,
                       r.tonelaje, r.volatilidad, r.variacion_interanual,
                       r.regimen_cambiario, r.capacidad_carga, r.aduanas_conectadas,
                       e.documento, e.nombre_completo, e.telefono
                FROM reporte r
                JOIN economista_jefe e ON e.documento = r.documento_economista
                ORDER BY r.id
                """;

        List<ReporteIndicador> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String bitacora = rs.getString("codigo_bitacora");
                String pais = rs.getString("codigo_pais");
                String sector = rs.getString("sector");
                int anio = rs.getInt("anio_fiscal");
                double volumen = rs.getDouble("volumen_comercial");
                EstadoReporte estado = EstadoReporte.valueOf(rs.getString("estado"));

                ReporteIndicador reporte;

                if (idTipo == TIPO_COMMODITIES) {
                    reporte = new ExportacionCommodities(
                            pais, sector, anio, volumen, bitacora, estado,
                            rs.getDouble("tonelaje"),
                            VolatilidadPrecio.valueOf(rs.getString("volatilidad"))
                    );
                } else if (idTipo == TIPO_INFLACION) {
                    reporte = new IndicadorInflacionario(
                            pais, sector, anio, volumen, bitacora, estado,
                            rs.getDouble("variacion_interanual"),
                            RegimenCambiario.valueOf(rs.getString("regimen_cambiario"))
                    );
                } else {
                    reporte = new CorredorBioceanico(
                            pais, sector, anio, volumen, bitacora, estado,
                            rs.getDouble("capacidad_carga"),
                            rs.getInt("aduanas_conectadas")
                    );
                }

                reporte.setId(id);
                reporte.setEconomistaJefe(new EconomistaJefe(
                        rs.getString("documento"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
                lista.add(reporte);
            }
            return lista;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible obtener la lista de reportes.", e);
        }
    }

    @Override
    public void insertar(ReporteIndicador reporte) throws PersistenciaException {
        String sql = """
                INSERT INTO reporte (id_tipo, codigo_bitacora, codigo_pais, sector,
                                     anio_fiscal, volumen_comercial, estado, documento_economista,
                                     tonelaje, volatilidad, variacion_interanual,
                                     regimen_cambiario, capacidad_carga, aduanas_conectadas)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection()) {

            validarReglas(conn, reporte);

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                asignarParametros(ps, reporte);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        reporte.setId(keys.getInt(1));
                    } else {
                        throw new SQLException("No se obtuvo el ID generado del reporte.");
                    }
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el reporte.", e);
        }
    }

    @Override
    public void actualizar(ReporteIndicador reporte) throws PersistenciaException {
        String sql = """
                UPDATE reporte
                SET id_tipo = ?, codigo_bitacora = ?, codigo_pais = ?, sector = ?,
                    anio_fiscal = ?, volumen_comercial = ?, estado = ?, documento_economista = ?,
                    tonelaje = ?, volatilidad = ?, variacion_interanual = ?,
                    regimen_cambiario = ?, capacidad_carga = ?, aduanas_conectadas = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection()) {

            validarReglas(conn, reporte);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                asignarParametros(ps, reporte);
                ps.setInt(15, reporte.getId());
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del reporte.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM reporte WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el reporte.", e);
        }
    }


    private void asignarParametros(PreparedStatement ps, ReporteIndicador reporte) throws SQLException {
        ps.setInt(1, idTipo(reporte));
        ps.setString(2, reporte.getCodigoBitacora());
        ps.setString(3, reporte.getCodigoPais());
        ps.setString(4, reporte.getSector());
        ps.setInt(5, reporte.getAnioFiscal());
        ps.setDouble(6, reporte.getVolumenComercial());
        ps.setString(7, reporte.getEstado().name());
        ps.setString(8, reporte.getEconomistaJefe().getDocumento());

        ps.setNull(9, Types.DECIMAL);
        ps.setNull(10, Types.VARCHAR);
        ps.setNull(11, Types.DECIMAL);
        ps.setNull(12, Types.VARCHAR);
        ps.setNull(13, Types.DECIMAL);
        ps.setNull(14, Types.INTEGER);

        if (reporte instanceof ExportacionCommodities commodities) {
            ps.setDouble(9, commodities.getTonelaje());
            ps.setString(10, commodities.getVolatilidad().name());
        } else if (reporte instanceof IndicadorInflacionario inflacion) {
            ps.setDouble(11, inflacion.getVariacionInteranual());
            ps.setString(12, inflacion.getRegimenCambiario().name());
        } else if (reporte instanceof CorredorBioceanico corredor) {
            ps.setDouble(13, corredor.getCapacidadCarga());
            ps.setInt(14, corredor.getAduanasConectadas());
        }
    }

    private int idTipo(ReporteIndicador reporte) {
        if (reporte instanceof ExportacionCommodities) {
            return TIPO_COMMODITIES;
        } else if (reporte instanceof IndicadorInflacionario) {
            return TIPO_INFLACION;
        }
        return TIPO_CORREDOR;
    }


    private void validarReglas(Connection conn, ReporteIndicador reporte)
            throws SQLException, PersistenciaException {

        int repetidos = contar(conn,
                "SELECT COUNT(*) FROM reporte WHERE codigo_bitacora = ? AND id <> ?",
                reporte.getCodigoBitacora(), reporte.getId());
        if (repetidos > 0) {
            throw new PersistenciaException(
                    "Ya existe un reporte con el código de bitácora " + reporte.getCodigoBitacora() + ".");
        }

        EconomistaJefe economista = reporte.getEconomistaJefe();
        int delEconomista = contar(conn,
                "SELECT COUNT(*) FROM reporte WHERE documento_economista = ? AND id <> ?",
                economista.getDocumento(), reporte.getId());
        if (delEconomista >= MAX_REPORTES_POR_ECONOMISTA) {
            throw new PersistenciaException(
                    economista.getNombreCompleto() + " ya tiene " + MAX_REPORTES_POR_ECONOMISTA
                            + " reportes (máximo permitido por economista jefe).");
        }

        if (reporte.getEstado() != EstadoReporte.FINALIZADO) {
            int sinFinalizar = contar(conn,
                    "SELECT COUNT(*) FROM reporte WHERE id_tipo = ? AND estado <> ? AND id <> ?",
                    idTipo(reporte), EstadoReporte.FINALIZADO.name(), reporte.getId());
            if (sinFinalizar >= reporte.getLimiteSimultaneos()) {
                throw new PersistenciaException(
                        "Ya hay " + reporte.getLimiteSimultaneos() + " reportes de tipo "
                                + reporte.getTipo() + " sin finalizar (máximo permitido).");
            }
        }
    }

    private int contar(Connection conn, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
