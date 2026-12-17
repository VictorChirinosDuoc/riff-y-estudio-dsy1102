package cl.duoc.riffestudio.dao;

import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.model.SesionEstudio;
import java.util.List;
import java.util.Optional;

public interface SesionEstudioDAO {
    List<SesionEstudio> obtenerTodas() throws PersistenciaException;
    Optional<SesionEstudio> buscarPorCodigo(String codigo) throws PersistenciaException;
    void insertar(SesionEstudio sesion) throws PersistenciaException;
    void actualizar(SesionEstudio sesion) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
