package cl.duoc.riffestudio.repository;

import cl.duoc.riffestudio.config.ConfiguracionVariantes;
import cl.duoc.riffestudio.dao.SesionEstudioDAO;
import cl.duoc.riffestudio.exception.PersistenciaException;
import cl.duoc.riffestudio.exception.ValidacionException;
import cl.duoc.riffestudio.model.EstadoSesion;
import cl.duoc.riffestudio.model.SesionEstudio;
import cl.duoc.riffestudio.model.TipoSesion;
import java.util.List;
import java.util.Optional;

public class SesionEstudioRepository {
    private final SesionEstudioDAO sesionDAO;
    private final ConfiguracionVariantes variantes;

    public SesionEstudioRepository(SesionEstudioDAO sesionDAO, ConfiguracionVariantes variantes) {
        if (sesionDAO == null) {
            throw new IllegalArgumentException("SesionEstudioDAO no puede ser nulo.");
        }
        this.sesionDAO = sesionDAO;
        this.variantes = (variantes != null) ? variantes : new ConfiguracionVariantes();
    }

    public ConfiguracionVariantes getVariantes() {
        return variantes;
    }

    public List<SesionEstudio> listarSesiones() throws PersistenciaException {
        return sesionDAO.obtenerTodas();
    }

    public void registrarSesion(SesionEstudio nuevaSesion) throws PersistenciaException, ValidacionException {
        if (nuevaSesion == null) {
            throw new ValidacionException("La sesión a registrar no puede ser nula.");
        }
        Optional<SesionEstudio> duplicada = sesionDAO.buscarPorCodigo(nuevaSesion.getCodigo());
        if (duplicada.isPresent()) {
            throw new ValidacionException("Ya existe una sesión registrada con el código " + nuevaSesion.getCodigo() + ".");
        }

        nuevaSesion.setEstado(EstadoSesion.AGENDADA);
        List<SesionEstudio> actuales = sesionDAO.obtenerTodas();

        if (variantes.isReglaLimitePorClienteR2()) {
            long sesionesCliente = actuales.stream()
                    .filter(s -> s.getClienteProductor().getRut().equalsIgnoreCase(nuevaSesion.getClienteProductor().getRut()))
                    .count();
            if (sesionesCliente >= variantes.getLimiteSesionesPorCliente()) {
                throw new ValidacionException(
                        "Límite alcanzado (R2): el cliente " + nuevaSesion.getClienteProductor().getRut()
                                + " ya tiene el máximo de " + variantes.getLimiteSesionesPorCliente() + " sesiones."
                );
            }
        }

        if (variantes.isReglaCapacidadPorTipoR3()) {
            long activasTipo = actuales.stream()
                    .filter(s -> s.getTipoSesion() == nuevaSesion.getTipoSesion())
                    .filter(s -> !s.getEstado().esUltimoEstado())
                    .count();
            int cap = capacidadMaximaPara(nuevaSesion.getTipoSesion());
            if (activasTipo >= cap) {
                throw new ValidacionException(
                        "Capacidad agotada (R3): el tipo " + nuevaSesion.getTipoSesion().getEtiqueta()
                                + " admite como máximo " + cap + " sesiones no entregadas."
                );
            }
        }

        sesionDAO.insertar(nuevaSesion);
    }

    public void actualizarSesion(SesionEstudio sesionEditada) throws PersistenciaException, ValidacionException {
        if (sesionEditada == null) {
            throw new ValidacionException("La sesión a actualizar no puede ser nula.");
        }
        Optional<SesionEstudio> previaOpt = sesionDAO.buscarPorCodigo(sesionEditada.getCodigo());
        if (previaOpt.isEmpty()) {
            throw new ValidacionException("No existe la sesión " + sesionEditada.getCodigo() + " para editar.");
        }

        SesionEstudio previa = previaOpt.get();
        if (previa.getTipoSesion() != sesionEditada.getTipoSesion()) {
            throw new ValidacionException("No es posible cambiar el tipo de una sesión ya registrada.");
        }

        if (variantes.isReglaAvanceSecuencialR1()) {
            if (previa.getEstado().esUltimoEstado()) {
                throw new ValidacionException("Regla R1: una sesión en estado ENTREGADA no puede editarse.");
            }
            EstadoSesion estadoSolicitado = sesionEditada.getEstado();
            if (estadoSolicitado != previa.getEstado() && estadoSolicitado != previa.getEstado().siguienteEstado()) {
                throw new ValidacionException(
                        "Regla R1: el estado solo puede mantenerse en " + previa.getEstado().getEtiqueta()
                                + " o avanzar al siguiente ("
                                + (previa.getEstado().siguienteEstado() != null ? previa.getEstado().siguienteEstado().getEtiqueta() : "ninguno")
                                + ")."
                );
            }
        }

        sesionDAO.actualizar(sesionEditada);
    }

    public void eliminarSesion(String codigo) throws PersistenciaException, ValidacionException {
        Optional<SesionEstudio> previaOpt = sesionDAO.buscarPorCodigo(codigo);
        if (previaOpt.isEmpty()) {
            throw new ValidacionException("No existe la sesión " + codigo + " para eliminar.");
        }
        SesionEstudio previa = previaOpt.get();
        if (variantes.isReglaAvanceSecuencialR1() && previa.getEstado().esUltimoEstado()) {
            throw new ValidacionException("Regla R1: una sesión en estado ENTREGADA no puede eliminarse.");
        }
        sesionDAO.eliminar(codigo);
    }

    public double calcularCostoEfectivo(SesionEstudio sesion, List<SesionEstudio> contextoSesiones) {
        double costo = sesion.calcularCostoEstimado();
        if (variantes.isReglaDescuentoVolumenR4() && contextoSesiones != null) {
            long cantidadCliente = contextoSesiones.stream()
                    .filter(s -> s.getClienteProductor().getRut().equalsIgnoreCase(sesion.getClienteProductor().getRut()))
                    .count();
            if (cantidadCliente >= variantes.getUmbralSesionesDescuento()) {
                costo = costo * (1.0 - variantes.getPorcentajeDescuento());
            }
        }
        return costo;
    }

    private int capacidadMaximaPara(TipoSesion tipo) {
        return switch (tipo) {
            case GRABACION -> variantes.getCapacidadMaxGrabacion();
            case MEZCLA -> variantes.getCapacidadMaxMezcla();
            case POSTPRODUCCION -> variantes.getCapacidadMaxPostproduccion();
        };
    }
}
