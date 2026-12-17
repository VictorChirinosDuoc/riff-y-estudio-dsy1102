package cl.duoc.riffestudio.model;

import cl.duoc.riffestudio.exception.ValidacionException;

public class PostproduccionAudio extends SesionEstudio {
    public static final int MIN_DURACION = 1;
    public static final int MAX_DURACION = 180;
    public static final double COSTO_POR_MINUTO = 1200.0;

    private int duracionMinutos;
    private TipoPostproduccion tipoProyecto;

    public PostproduccionAudio(
            String codigo,
            String tituloProyecto,
            int horasEstimadas,
            double tarifaBaseHora,
            EstadoSesion estado,
            ClienteProductor clienteProductor,
            int duracionMinutos,
            TipoPostproduccion tipoProyecto
    ) throws ValidacionException {
        super(codigo, tituloProyecto, horasEstimadas, tarifaBaseHora, estado, clienteProductor);
        setDuracionMinutos(duracionMinutos);
        setTipoProyecto(tipoProyecto);
    }

    public int getDuracionMinutos() { return duracionMinutos; }

    public void setDuracionMinutos(int duracionMinutos) throws ValidacionException {
        if (duracionMinutos < MIN_DURACION || duracionMinutos > MAX_DURACION) {
            throw new ValidacionException("La duración debe estar entre " + MIN_DURACION + " y " + MAX_DURACION + " minutos.");
        }
        this.duracionMinutos = duracionMinutos;
    }

    public TipoPostproduccion getTipoProyecto() { return tipoProyecto; }

    public void setTipoProyecto(TipoPostproduccion tipoProyecto) throws ValidacionException {
        if (tipoProyecto == null) {
            throw new ValidacionException("Debe seleccionar un tipo de proyecto de postproducción.");
        }
        this.tipoProyecto = tipoProyecto;
    }

    @Override
    public TipoSesion getTipoSesion() {
        return TipoSesion.POSTPRODUCCION;
    }

    @Override
    public double calcularCostoEstimado() {
        return calcularSubtotalBase() + (duracionMinutos * COSTO_POR_MINUTO) + tipoProyecto.getBono();
    }

    @Override
    public String resumenEspecifico() {
        return "Duración: " + duracionMinutos + " min | Proyecto: " + tipoProyecto.getEtiqueta();
    }
}
