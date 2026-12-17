package cl.duoc.riffestudio.model;

import cl.duoc.riffestudio.exception.ValidacionException;

public class MezclaMasterizacion extends SesionEstudio implements ExportableTecnico {
    public static final int MIN_PISTAS = 1;
    public static final int MAX_PISTAS = 256;
    public static final double COSTO_POR_PISTA = 800.0;

    private int cantidadPistas;
    private FormatoEntrega formatoEntrega;

    public MezclaMasterizacion(
            String codigo,
            String tituloProyecto,
            int horasEstimadas,
            double tarifaBaseHora,
            EstadoSesion estado,
            ClienteProductor clienteProductor,
            int cantidadPistas,
            FormatoEntrega formatoEntrega
    ) throws ValidacionException {
        super(codigo, tituloProyecto, horasEstimadas, tarifaBaseHora, estado, clienteProductor);
        setCantidadPistas(cantidadPistas);
        setFormatoEntrega(formatoEntrega);
    }

    public int getCantidadPistas() { return cantidadPistas; }

    public void setCantidadPistas(int cantidadPistas) throws ValidacionException {
        if (cantidadPistas < MIN_PISTAS || cantidadPistas > MAX_PISTAS) {
            throw new ValidacionException("La cantidad de pistas debe estar entre " + MIN_PISTAS + " y " + MAX_PISTAS + ".");
        }
        this.cantidadPistas = cantidadPistas;
    }

    public FormatoEntrega getFormatoEntrega() { return formatoEntrega; }

    public void setFormatoEntrega(FormatoEntrega formatoEntrega) throws ValidacionException {
        if (formatoEntrega == null) {
            throw new ValidacionException("Debe seleccionar un formato de entrega.");
        }
        this.formatoEntrega = formatoEntrega;
    }

    @Override
    public TipoSesion getTipoSesion() {
        return TipoSesion.MEZCLA;
    }

    @Override
    public double calcularCostoEstimado() {
        return calcularSubtotalBase() + (cantidadPistas * COSTO_POR_PISTA) + formatoEntrega.getRecargo();
    }

    @Override
    public String resumenEspecifico() {
        return "Pistas: " + cantidadPistas + " | Formato: " + formatoEntrega.getEtiqueta();
    }

    @Override
    public String generarFichaTecnicaExportacion() {
        return "[" + getCodigo() + "] Master & Mix (" + cantidadPistas
                + " pistas) -> " + formatoEntrega.getEtiqueta();
    }

    @Override
    public String obtenerFormatoDestino() {
        return formatoEntrega.name();
    }
}
