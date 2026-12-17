package cl.duoc.riffestudio.model;

import cl.duoc.riffestudio.exception.ValidacionException;
import java.util.Objects;

public abstract class SesionEstudio {
    public static final String PATRON_CODIGO = "^SES-[0-9]{4}$";
    public static final int MIN_HORAS = 1;
    public static final int MAX_HORAS = 24;

    private final String codigo;
    private String tituloProyecto;
    private int horasEstimadas;
    private double tarifaBaseHora;
    private EstadoSesion estado;
    private ClienteProductor clienteProductor;

    protected SesionEstudio(
            String codigo,
            String tituloProyecto,
            int horasEstimadas,
            double tarifaBaseHora,
            EstadoSesion estado,
            ClienteProductor clienteProductor
    ) throws ValidacionException {
        this.codigo = validarYNormalizarCodigo(codigo);
        setTituloProyecto(tituloProyecto);
        setHorasEstimadas(horasEstimadas);
        setTarifaBaseHora(tarifaBaseHora);
        setClienteProductor(clienteProductor);
        this.estado = (estado != null) ? estado : EstadoSesion.AGENDADA;
    }

    public static String validarYNormalizarCodigo(String codigo) throws ValidacionException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("El código de sesión es obligatorio.");
        }
        String normalizado = codigo.trim().toUpperCase();
        if (!normalizado.matches(PATRON_CODIGO)) {
            throw new ValidacionException("El código debe cumplir el formato SES-XXXX con 4 dígitos (ej.: SES-1001).");
        }
        return normalizado;
    }

    public String getCodigo() { return codigo; }

    public String getTituloProyecto() { return tituloProyecto; }

    public void setTituloProyecto(String tituloProyecto) throws ValidacionException {
        if (tituloProyecto == null || tituloProyecto.trim().isEmpty()) {
            throw new ValidacionException("El título del proyecto no puede estar vacío.");
        }
        this.tituloProyecto = tituloProyecto.trim();
    }

    public int getHorasEstimadas() { return horasEstimadas; }

    public void setHorasEstimadas(int horasEstimadas) throws ValidacionException {
        if (horasEstimadas < MIN_HORAS || horasEstimadas > MAX_HORAS) {
            throw new ValidacionException("Las horas estimadas deben estar entre " + MIN_HORAS + " y " + MAX_HORAS + ".");
        }
        this.horasEstimadas = horasEstimadas;
    }

    public double getTarifaBaseHora() { return tarifaBaseHora; }

    public void setTarifaBaseHora(double tarifaBaseHora) throws ValidacionException {
        if (Double.isNaN(tarifaBaseHora) || Double.isInfinite(tarifaBaseHora) || tarifaBaseHora <= 0) {
            throw new ValidacionException("La tarifa base por hora debe ser mayor que 0.");
        }
        this.tarifaBaseHora = tarifaBaseHora;
    }

    public EstadoSesion getEstado() { return estado; }

    public void setEstado(EstadoSesion estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El estado de la sesión es obligatorio.");
        }
        this.estado = estado;
    }

    public void avanzarEstadoSecuencial() throws ValidacionException {
        EstadoSesion siguiente = this.estado.siguienteEstado();
        if (siguiente == null) {
            throw new ValidacionException("La sesión ya se encuentra en el estado final (ENTREGADA).");
        }
        this.estado = siguiente;
    }

    public ClienteProductor getClienteProductor() { return clienteProductor; }

    public void setClienteProductor(ClienteProductor clienteProductor) throws ValidacionException {
        if (clienteProductor == null) {
            throw new ValidacionException("Debe asociar una sesión a un cliente o productor.");
        }
        this.clienteProductor = clienteProductor;
    }

    protected double calcularSubtotalBase() {
        return horasEstimadas * tarifaBaseHora;
    }

    public abstract TipoSesion getTipoSesion();

    public abstract double calcularCostoEstimado();

    public abstract String resumenEspecifico();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SesionEstudio that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
