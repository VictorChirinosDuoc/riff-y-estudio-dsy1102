package cl.duoc.riffestudio.repository;

import cl.duoc.riffestudio.dao.ClienteProductorDAO;
import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.exception.ValidacionException;
import cl.duoc.riffestudio.model.ClienteProductor;
import java.util.List;
import java.util.Optional;

public class ClienteProductorRepository {
    private final ClienteProductorDAO clienteDAO;

    public ClienteProductorRepository(ClienteProductorDAO clienteDAO) {
        if (clienteDAO == null) {
            throw new IllegalArgumentException("ClienteProductorDAO no puede ser nulo.");
        }
        this.clienteDAO = clienteDAO;
    }

    public List<ClienteProductor> listarClientes() throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public ClienteProductor obtenerOInsertarCliente(ClienteProductor cliente)
            throws PersistenciaException, ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe indicar un cliente/productor válido.");
        }
        Optional<ClienteProductor> existente = clienteDAO.buscarPorRut(cliente.getRut());
        if (existente.isPresent()) {
            clienteDAO.actualizar(cliente);
            return cliente;
        }
        clienteDAO.insertar(cliente);
        return cliente;
    }
}
