package cl.duoc.riffestudio.model;

public enum TipoPostproduccion {
    PODCAST("Podcast", 5000.0),
    COMERCIAL("Comercial", 15000.0),
    CORTOMETRAJE("Cortometraje", 20000.0);

    private final String etiqueta;
    private final double bono;

    TipoPostproduccion(String etiqueta, double bono) {
        this.etiqueta = etiqueta;
        this.bono = bono;
    }

    public String getEtiqueta() { return etiqueta; }
    public double getBono() { return bono; }
}
