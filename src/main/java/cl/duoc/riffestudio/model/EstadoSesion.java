package cl.duoc.riffestudio.model;

public enum EstadoSesion {
    AGENDADA("Agendada"),
    EN_PROCESO("En proceso"),
    REVISION("Revisión"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoSesion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esUltimoEstado() {
        return this == ENTREGADA;
    }

    public EstadoSesion siguienteEstado() {
        EstadoSesion[] valores = values();
        int idx = this.ordinal();
        if (idx + 1 >= valores.length) {
            return null;
        }
        return valores[idx + 1];
    }
}
