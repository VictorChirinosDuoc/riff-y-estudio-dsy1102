package cl.duoc.riffestudio.model;

public enum TipoSesion {
    GRABACION("Grabación de pista"),
    MEZCLA("Mezcla y masterización"),
    POSTPRODUCCION("Postproducción de audio");

    private final String etiqueta;

    TipoSesion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
