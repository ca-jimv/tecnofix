package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.conexion.ConexionBD;
import cl.duoc.tecnofix.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLDispositivoDAO implements DispositivoDAO {

    // ==================== OPERACIONES DE DISPOSITIVO ====================

    @Override
    public List<Dispositivo> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT d.codigo_orden, d.tipo_dispositivo, d.marca, d.modelo, d.anio_fabricacion, d.estado, " +
                     "d.memoria_ram_gb, d.tipo_almacenamiento, d.almacenamiento_gb, d.sistema_operativo, " +
                     "c.rut, c.nombre_completo, c.telefono " +
                     "FROM dispositivo d INNER JOIN cliente c ON d.rut_cliente = c.rut " +
                     "ORDER BY d.codigo_orden";
        List<Dispositivo> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearDispositivo(rs));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al obtener dispositivos: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Dispositivo d) throws PersistenciaException {
        String sql = "INSERT INTO dispositivo (codigo_orden, rut_cliente, tipo_dispositivo, marca, modelo, " +
                     "anio_fabricacion, estado, memoria_ram_gb, tipo_almacenamiento, almacenamiento_gb, sistema_operativo) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, d, true);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se insertó ningún dispositivo en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Dispositivo d) throws PersistenciaException {
        String sql = "UPDATE dispositivo SET rut_cliente = ?, tipo_dispositivo = ?, marca = ?, modelo = ?, " +
                     "anio_fabricacion = ?, estado = ?, memoria_ram_gb = ?, tipo_almacenamiento = ?, " +
                     "almacenamiento_gb = ?, sistema_operativo = ? WHERE codigo_orden = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, d, false);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el dispositivo " + d.getCodigoOrden() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigoOrden) throws PersistenciaException {
        String sql = "DELETE FROM dispositivo WHERE codigo_orden = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la orden " + codigoOrden + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar dispositivo: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigoOrden) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM dispositivo WHERE codigo_orden = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoOrden.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar código de orden: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorCliente(String rutCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM dispositivo WHERE rut_cliente = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutCliente.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar dispositivos del cliente: " + e.getMessage(), e);
        }
    }

    // ==================== OPERACIONES DE CLIENTE ====================

    @Override
    public List<Cliente> obtenerTodosClientes() throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al listar clientes: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Cliente> buscarClientePorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertarCliente(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo registrar el cliente.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarCliente(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el cliente para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar cliente: " + e.getMessage(), e);
        }
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private void asignarParametros(PreparedStatement ps, Dispositivo d, boolean esInsert) throws SQLException {
        int idx = 1;
        if (esInsert) {
            ps.setString(idx++, d.getCodigoOrden());
        }
        ps.setString(idx++, d.getCliente().getRut());
        ps.setString(idx++, d.getTipoDispositivo());
        ps.setString(idx++, d.getMarca());
        ps.setString(idx++, d.getModelo());
        ps.setInt(idx++, d.getAnioFabricacion());
        ps.setString(idx++, d.getEstado().name());

        if (d instanceof Notebook nb) {
            ps.setInt(idx++, nb.getMemoriaRamGb());
            ps.setString(idx++, nb.getTipoAlmacenamiento());
            ps.setNull(idx++, Types.INTEGER);
            ps.setNull(idx++, Types.VARCHAR);
        } else if (d instanceof Smartphone sp) {
            ps.setNull(idx++, Types.INTEGER);
            ps.setNull(idx++, Types.VARCHAR);
            ps.setInt(idx++, sp.getAlmacenamientoGb());
            ps.setString(idx++, sp.getSistemaOperativo());
        }

        if (!esInsert) {
            ps.setString(idx, d.getCodigoOrden());
        }
    }

    private Dispositivo mapearDispositivo(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = mapearCliente(rs);
        String codigo = rs.getString("codigo_orden");
        String tipo = rs.getString("tipo_dispositivo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_fabricacion");
        EstadoOrden estado = EstadoOrden.valueOf(rs.getString("estado"));

        return switch (tipo) {
            case "Notebook" -> new Notebook(codigo, marca, modelo, anio, estado, cliente,
                    rs.getInt("memoria_ram_gb"), rs.getString("tipo_almacenamiento"));
            case "Smartphone" -> new Smartphone(codigo, marca, modelo, anio, estado, cliente,
                    rs.getInt("almacenamiento_gb"), rs.getString("sistema_operativo"));
            default -> throw new ValidacionException("Tipo de dispositivo no soportado: " + tipo);
        };
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException, ValidacionException {
        return new Cliente(
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("telefono")
        );
    }
}
