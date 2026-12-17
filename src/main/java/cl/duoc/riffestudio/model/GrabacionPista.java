package cl.duoc.riffestudio.model;

import cl.duoc.riffestudio.exception.ValidacionException;

public class GrabacionPista extends SesionEstudio implements ExportableTecnico {
    public static final int MIN_CANALES = 1;
    public static final int MAX_CANALES = 64;
    public static final double COSTO_POR_CANAL = 1500.0;
    public static final double RECARGO_BATERIA_ACUSTICA = 25000.0;

    private int cantidadCanales;
    private boolean requiereBateriaAcustica;

    public GrabacionPista(
            String codigo,
            String tituloProyecto,
            int horasEstimadas,
            double tarifaBaseHora,
            EstadoSesion estado,
            ClienteProductor clienteProductor,
            int cantidadCanales,
            boolean requiereBateriaAcustica
    ) throws ValidacionException {
        super(codigo, tituloProyecto, horasEstimadas, tarifaBaseHora, estado, clienteProductor);
        setCantidadCanales(cantidadCanales);
        this.requiereBateriaAcustica = requiereBateriaAcustica;
    }

    public int getCantidadCanales() { return cantidadCanales; }

    public void setCantidadCanales(int cantidadCanales) throws ValidacionException {
        if (cantidadCanales < MIN_CANALES || cantidadCanales > MAX_CANALES) {
            throw new ValidacionException("La cantidad de canales debe estar entre " + MIN_CANALES + " y " + MAX_CANALES + ".");
        }
        this.cantidadCanales = cantidadCanales;
    }

    public boolean isRequiereBateriaAcustica() { return requiereBateriaAcustica; }

    public void setRequiereBateriaAcustica(boolean requiereBateriaAcustica) {
        this.requiereBateriaAcustica = requiereBateriaAcustica;
    }

    @Override
    public TipoSesion getTipoSesion() {
        return TipoSesion.GRABACION;
    }

    @Override
    public double calcularCostoEstimado() {
        double recargoBateria = requiereBateriaAcustica ? RECARGO_BATERIA_ACUSTICA : 0.0;
        return calcularSubtotalBase() + (cantidadCanales * COSTO_POR_CANAL) + recargoBateria;
    }

    @Override
    public String resumenEspecifico() {
        return "Canales: " + cantidadCanales + " | Batería acústica: " + (requiereBateriaAcustica ? "Sí" : "No");
    }

    @Override
    public String generarFichaTecnicaExportacion() {
        return "[" + getCodigo() + "] Grabación multipista (" + cantidadCanales
                + " canales, batería acústica=" + requiereBateriaAcustica + ") -> Stems WAV";
    }

    @Override
    public String obtenerFormatoDestino() {
        return "STEMS_WAV_24BIT";
    }
}
