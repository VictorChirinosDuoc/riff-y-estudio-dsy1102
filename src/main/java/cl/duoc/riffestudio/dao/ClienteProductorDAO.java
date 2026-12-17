package cl.duoc.riffestudio.dao;

import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.model.ClienteProductor;
import java.util.List;
import java.util.Optional;

public interface ClienteProductorDAO {
    List<ClienteProductor> obtenerTodos() throws PersistenciaException;
    Optional<ClienteProductor> buscarPorRut(String rut) throws PersistenciaException;
    void insertar(ClienteProductor cliente) throws PersistenciaException;
    void actualizar(ClienteProductor cliente) throws PersistenciaException;
    void eliminar(String rut) throws PersistenciaException;
}
