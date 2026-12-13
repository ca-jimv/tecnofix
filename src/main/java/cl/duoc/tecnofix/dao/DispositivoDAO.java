package cl.duoc.tecnofix.dao;

import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Dispositivo;

import java.util.List;
import java.util.Optional;

public interface DispositivoDAO {
    // Operaciones de Dispositivo
    List<Dispositivo> obtenerTodos() throws PersistenciaException;
    void insertar(Dispositivo dispositivo) throws PersistenciaException;
    void actualizar(Dispositivo dispositivo) throws PersistenciaException;
    void eliminar(String codigoOrden) throws PersistenciaException;
    boolean existeCodigo(String codigoOrden) throws PersistenciaException;
    int contarPorCliente(String rutCliente) throws PersistenciaException;

    // Operaciones de Cliente (entidad relacionada)
    List<Cliente> obtenerTodosClientes() throws PersistenciaException;
    Optional<Cliente> buscarClientePorRut(String rut) throws PersistenciaException;
    void insertarCliente(Cliente cliente) throws PersistenciaException;
    void actualizarCliente(Cliente cliente) throws PersistenciaException;
}
