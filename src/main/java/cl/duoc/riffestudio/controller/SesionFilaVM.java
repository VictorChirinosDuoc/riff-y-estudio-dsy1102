package cl.duoc.riffestudio.controller;

import cl.duoc.riffestudio.model.EstadoSesion;
import cl.duoc.riffestudio.model.SesionEstudio;
import cl.duoc.riffestudio.model.TipoSesion;
import java.text.NumberFormat;
import java.util.Locale;

public class SesionFilaVM {
    private static final NumberFormat CLP_FORMAT = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    private final SesionEstudio sesion;
    private final String codigo;
    private final String titulo;
    private final TipoSesion tipoSesion;
    private final String tipoTexto;
    private final String clienteTexto;
    private final String rutCliente;
    private final EstadoSesion estado;
    private final String estadoTexto;
    private final double costoCalculado;
    private final String costoTexto;

    public SesionFilaVM(SesionEstudio sesion, double costoCalculado) {
        this.sesion = sesion;
        this.codigo = sesion.getCodigo();
        this.titulo = sesion.getTituloProyecto();
        this.tipoSesion = sesion.getTipoSesion();
        this.tipoTexto = sesion.getTipoSesion().getEtiqueta();
        this.clienteTexto = sesion.getClienteProductor().getNombreContacto()
                + " (" + sesion.getClienteProductor().getRut() + ")";
        this.rutCliente = sesion.getClienteProductor().getRut();
        this.estado = sesion.getEstado();
        this.estadoTexto = sesion.getEstado().getEtiqueta();
        this.costoCalculado = costoCalculado;
        this.costoTexto = CLP_FORMAT.format(Math.round(costoCalculado));
    }

    public SesionEstudio getSesion() { return sesion; }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public TipoSesion getTipoSesion() { return tipoSesion; }
    public String getTipoTexto() { return tipoTexto; }
    public String getClienteTexto() { return clienteTexto; }
    public String getRutCliente() { return rutCliente; }
    public EstadoSesion getEstado() { return estado; }
    public String getEstadoTexto() { return estadoTexto; }
    public double getCostoCalculado() { return costoCalculado; }
    public String getCostoTexto() { return costoTexto; }
}
