package cl.duoc.riffestudio.dao;

import cl.duoc.riffestudio.config.ConexionBD;
import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.exception.ValidacionException;
import cl.duoc.riffestudio.model.ClienteProductor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteProductorMySQLDAO implements ClienteProductorDAO {

    @Override
    public List<ClienteProductor> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT rut, nombre_contacto, telefono FROM clientes_productores ORDER BY nombre_contacto ASC";
        List<ClienteProductor> lista = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al consultar los clientes/productores en MySQL.", e);
        } finally {
            cerrarSilenciosamente(rs, ps, conn);
        }
    }

    @Override
    public Optional<ClienteProductor> buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_contacto, telefono FROM clientes_productores WHERE rut = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, rut);
            rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapearCliente(rs));
            }
            return Optional.empty();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar el cliente/productor con RUT " + rut + ".", e);
        } finally {
            cerrarSilenciosamente(rs, ps, conn);
        }
    }

    @Override
    public void insertar(ClienteProductor cliente) throws PersistenciaException {
        String sql = "INSERT INTO clientes_productores (rut, nombre_contacto, telefono) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreContacto());
            ps.setString(3, cliente.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó el cliente/productor " + cliente.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el cliente/productor " + cliente.getRut() + ".", e);
        } finally {
            cerrarSilenciosamente(null, ps, conn);
        }
    }

    @Override
    public void actualizar(ClienteProductor cliente) throws PersistenciaException {
        String sql = "UPDATE clientes_productores SET nombre_contacto = ?, telefono = ? WHERE rut = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, cliente.getNombreContacto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el cliente/productor " + cliente.getRut() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente/productor " + cliente.getRut() + ".", e);
        } finally {
            cerrarSilenciosamente(null, ps, conn);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        String sql = "DELETE FROM clientes_productores WHERE rut = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql);
            ps.setString(1, rut);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el cliente/productor " + rut + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el cliente/productor " + rut + ".", e);
        } finally {
            cerrarSilenciosamente(null, ps, conn);
        }
    }

    private ClienteProductor mapearCliente(ResultSet rs) throws SQLException, ValidacionException {
        return new ClienteProductor(
                rs.getString("rut"),
                rs.getString("nombre_contacto"),
                rs.getString("telefono")
        );
    }

    private void cerrarSilenciosamente(ResultSet rs, PreparedStatement ps, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (ps != null) ps.close(); } catch (SQLException ignored) {}
        ConexionBD.cerrarConexion(conn);
    }
}
