package cl.duoc.riffestudio.dao;

import cl.duoc.riffestudio.config.ConexionBD;
import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.exception.ValidacionException;
import cl.duoc.riffestudio.model.ClienteProductor;
import cl.duoc.riffestudio.model.EstadoSesion;
import cl.duoc.riffestudio.model.FormatoEntrega;
import cl.duoc.riffestudio.model.GrabacionPista;
import cl.duoc.riffestudio.model.MezclaMasterizacion;
import cl.duoc.riffestudio.model.PostproduccionAudio;
import cl.duoc.riffestudio.model.SesionEstudio;
import cl.duoc.riffestudio.model.TipoPostproduccion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SesionEstudioMySQLDAO implements SesionEstudioDAO {

    private static final String SQL_BASE_SELECT = """
            SELECT s.codigo, s.tipo_sesion, s.titulo_proyecto, s.horas_estimadas,
                   s.tarifa_base_hora, s.estado, s.rut_cliente,
                   c.nombre_contacto, c.telefono,
                   g.cantidad_canales, g.requiere_bateria_acustica,
                   m.cantidad_pistas, m.formato_entrega,
                   p.duracion_minutos, p.tipo_proyecto
            FROM sesiones_estudio s
            INNER JOIN clientes_productores c ON s.rut_cliente = c.rut
            LEFT JOIN grabaciones_pista g ON s.codigo = g.codigo_sesion
            LEFT JOIN mezclas_masterizacion m ON s.codigo = m.codigo_sesion
            LEFT JOIN postproducciones_audio p ON s.codigo = p.codigo_sesion
            """;

    @Override
    public List<SesionEstudio> obtenerTodas() throws PersistenciaException {
        String sql = SQL_BASE_SELECT + " ORDER BY s.codigo ASC";
        List<SesionEstudio> sesiones = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                sesiones.add(mapearSesion(rs));
            }
            return sesiones;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al obtener las sesiones desde MySQL.", e);
        } finally {
            cerrarSilenciosamente(rs, ps, conn);
        }
    }

    @Override
    public Optional<SesionEstudio> buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = SQL_BASE_SELECT + " WHERE s.codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapearSesion(rs));
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar la sesión " + codigo + ".", e);
        } finally {
            cerrarSilenciosamente(rs, ps, conn);
        }
    }

    @Override
    public void insertar(SesionEstudio sesion) throws PersistenciaException {
        String sqlBase = """
                INSERT INTO sesiones_estudio
                (codigo, tipo_sesion, titulo_proyecto, horas_estimadas, tarifa_base_hora, estado, rut_cliente)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        PreparedStatement psBase = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            psBase = conn.prepareStatement(sqlBase);
            psBase.setString(1, sesion.getCodigo());
            psBase.setString(2, sesion.getTipoSesion().name());
            psBase.setString(3, sesion.getTituloProyecto());
            psBase.setInt(4, sesion.getHorasEstimadas());
            psBase.setDouble(5, sesion.getTarifaBaseHora());
            psBase.setString(6, sesion.getEstado().name());
            psBase.setString(7, sesion.getClienteProductor().getRut());

            int filas = psBase.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar la sesión " + sesion.getCodigo() + ".");
            }

            insertarDetalleSubtipo(conn, sesion);
            conn.commit();
        } catch (SQLException | PersistenciaException e) {
            rollbackSilenciosamente(conn);
            throw new PersistenciaException("Error al insertar la sesión " + sesion.getCodigo() + ".", e);
        } finally {
            restaurarAutoCommitYCerrar(null, psBase, conn);
        }
    }

    @Override
    public void actualizar(SesionEstudio sesion) throws PersistenciaException {
        String sqlBase = """
                UPDATE sesiones_estudio
                SET titulo_proyecto = ?, horas_estimadas = ?, tarifa_base_hora = ?, estado = ?, rut_cliente = ?
                WHERE codigo = ?
                """;
        Connection conn = null;
        PreparedStatement psBase = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            psBase = conn.prepareStatement(sqlBase);
            psBase.setString(1, sesion.getTituloProyecto());
            psBase.setInt(2, sesion.getHorasEstimadas());
            psBase.setDouble(3, sesion.getTarifaBaseHora());
            psBase.setString(4, sesion.getEstado().name());
            psBase.setString(5, sesion.getClienteProductor().getRut());
            psBase.setString(6, sesion.getCodigo());

            int filas = psBase.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la sesión " + sesion.getCodigo() + " para actualizar.");
            }

            actualizarDetalleSubtipo(conn, sesion);
            conn.commit();
        } catch (SQLException | PersistenciaException e) {
            rollbackSilenciosamente(conn);
            throw new PersistenciaException("Error al actualizar la sesión " + sesion.getCodigo() + ".", e);
        } finally {
            restaurarAutoCommitYCerrar(null, psBase, conn);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM sesiones_estudio WHERE codigo = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la sesión " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la sesión " + codigo + ".", e);
        } finally {
            cerrarSilenciosamente(null, ps, conn);
        }
    }

    private void insertarDetalleSubtipo(Connection conn, SesionEstudio sesion) throws SQLException, PersistenciaException {
        if (sesion instanceof GrabacionPista g) {
            String sql = "INSERT INTO grabaciones_pista (codigo_sesion, cantidad_canales, requiere_bateria_acustica) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, g.getCodigo());
                ps.setInt(2, g.getCantidadCanales());
                ps.setBoolean(3, g.isRequiereBateriaAcustica());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se insertó el detalle de grabación para " + g.getCodigo() + ".");
                }
            }
        } else if (sesion instanceof MezclaMasterizacion m) {
            String sql = "INSERT INTO mezclas_masterizacion (codigo_sesion, cantidad_pistas, formato_entrega) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, m.getCodigo());
                ps.setInt(2, m.getCantidadPistas());
                ps.setString(3, m.getFormatoEntrega().name());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se insertó el detalle de mezcla para " + m.getCodigo() + ".");
                }
            }
        } else if (sesion instanceof PostproduccionAudio p) {
            String sql = "INSERT INTO postproducciones_audio (codigo_sesion, duracion_minutos, tipo_proyecto) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getCodigo());
                ps.setInt(2, p.getDuracionMinutos());
                ps.setString(3, p.getTipoProyecto().name());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se insertó el detalle de postproducción para " + p.getCodigo() + ".");
                }
            }
        }
    }

    private void actualizarDetalleSubtipo(Connection conn, SesionEstudio sesion) throws SQLException, PersistenciaException {
        if (sesion instanceof GrabacionPista g) {
            String sql = "UPDATE grabaciones_pista SET cantidad_canales = ?, requiere_bateria_acustica = ? WHERE codigo_sesion = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, g.getCantidadCanales());
                ps.setBoolean(2, g.isRequiereBateriaAcustica());
                ps.setString(3, g.getCodigo());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se actualizó el detalle de grabación para " + g.getCodigo() + ".");
                }
            }
        } else if (sesion instanceof MezclaMasterizacion m) {
            String sql = "UPDATE mezclas_masterizacion SET cantidad_pistas = ?, formato_entrega = ? WHERE codigo_sesion = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, m.getCantidadPistas());
                ps.setString(2, m.getFormatoEntrega().name());
                ps.setString(3, m.getCodigo());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se actualizó el detalle de mezcla para " + m.getCodigo() + ".");
                }
            }
        } else if (sesion instanceof PostproduccionAudio p) {
            String sql = "UPDATE postproducciones_audio SET duracion_minutos = ?, tipo_proyecto = ? WHERE codigo_sesion = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, p.getDuracionMinutos());
                ps.setString(2, p.getTipoProyecto().name());
                ps.setString(3, p.getCodigo());
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se actualizó el detalle de postproducción para " + p.getCodigo() + ".");
                }
            }
        }
    }

    private SesionEstudio mapearSesion(ResultSet rs) throws SQLException, ValidacionException, PersistenciaException {
        ClienteProductor cliente = new ClienteProductor(
                rs.getString("rut_cliente"),
                rs.getString("nombre_contacto"),
                rs.getString("telefono")
        );
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_sesion");
        String titulo = rs.getString("titulo_proyecto");
        int horas = rs.getInt("horas_estimadas");
        double tarifa = rs.getDouble("tarifa_base_hora");
        EstadoSesion estado = EstadoSesion.valueOf(rs.getString("estado"));

        return switch (tipo) {
            case "GRABACION" -> new GrabacionPista(
                    codigo, titulo, horas, tarifa, estado, cliente,
                    rs.getInt("cantidad_canales"),
                    rs.getBoolean("requiere_bateria_acustica")
            );
            case "MEZCLA" -> new MezclaMasterizacion(
                    codigo, titulo, horas, tarifa, estado, cliente,
                    rs.getInt("cantidad_pistas"),
                    FormatoEntrega.valueOf(rs.getString("formato_entrega"))
            );
            case "POSTPRODUCCION" -> new PostproduccionAudio(
                    codigo, titulo, horas, tarifa, estado, cliente,
                    rs.getInt("duracion_minutos"),
                    TipoPostproduccion.valueOf(rs.getString("tipo_proyecto"))
            );
            default -> throw new PersistenciaException("Tipo de sesión desconocido en BD: " + tipo);
        };
    }

    private void rollbackSilenciosamente(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarAutoCommitYCerrar(ResultSet rs, PreparedStatement ps, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
            ConexionBD.cerrarConexion(conn);
        }
    }

    private void cerrarSilenciosamente(ResultSet rs, PreparedStatement ps, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
        ConexionBD.cerrarConexion(conn);
    }
}
