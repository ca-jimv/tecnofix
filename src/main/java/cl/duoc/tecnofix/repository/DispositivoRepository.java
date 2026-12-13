package cl.duoc.tecnofix.repository;

import cl.duoc.tecnofix.dao.DispositivoDAO;
import cl.duoc.tecnofix.dao.PersistenciaException;
import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.Dispositivo;
import cl.duoc.tecnofix.model.EstadoOrden;
import cl.duoc.tecnofix.model.ValidacionException;

import java.util.List;
import java.util.Optional;

public class DispositivoRepository {
    private static final int MAX_DISPOSITIVOS_POR_CLIENTE = 3; // Regla R2

    private final DispositivoDAO dao;

    public DispositivoRepository(DispositivoDAO dao) {
        this.dao = dao;
    }

    public List<Dispositivo> listarTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return dao.obtenerTodosClientes();
    }

    public void registrarDispositivo(Dispositivo dispositivo, boolean esClienteNuevo)
            throws PersistenciaException, ValidacionException {
        if (dao.existeCodigo(dispositivo.getCodigoOrden())) {
            throw new ValidacionException("Ya existe una orden con el código " + dispositivo.getCodigoOrden() + ".");
        }

        Cliente cliente = dispositivo.getCliente();
        Optional<Cliente> existente = dao.buscarClientePorRut(cliente.getRut());

        if (esClienteNuevo) {
            if (existente.isPresent()) {
                throw new ValidacionException("El RUT " + cliente.getRut() + " ya está registrado. Selecciónelo de la lista.");
            }
            dao.insertarCliente(cliente);
        } else if (existente.isEmpty()) {
            dao.insertarCliente(cliente);
        }

        // Regla R2: máximo 3 dispositivos por cliente
        if (dao.contarPorCliente(cliente.getRut()) >= MAX_DISPOSITIVOS_POR_CLIENTE) {
            throw new ValidacionException("Regla R2: El cliente " + cliente.getNombreCompleto() +
                    " ya alcanzó el máximo de " + MAX_DISPOSITIVOS_POR_CLIENTE + " dispositivos.");
        }

        dao.insertar(dispositivo);
    }

    public void actualizarDispositivo(Dispositivo dispositivo) throws PersistenciaException, ValidacionException {
        dao.actualizarCliente(dispositivo.getCliente());
        dao.actualizar(dispositivo);
    }

    public void avanzarEstado(Dispositivo dispositivo) throws PersistenciaException, ValidacionException {
        if (dispositivo.getEstado() == EstadoOrden.ENTREGADO) {
            throw new ValidacionException("El dispositivo ya se encuentra en estado Entregado.");
        }
        dispositivo.setEstado(dispositivo.getEstado().siguiente());
        dao.actualizar(dispositivo);
    }

    public void eliminarDispositivo(String codigoOrden) throws PersistenciaException {
        dao.eliminar(codigoOrden);
    }
}
