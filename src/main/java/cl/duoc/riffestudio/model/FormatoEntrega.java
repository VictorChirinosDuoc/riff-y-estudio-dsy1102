package cl.duoc.riffestudio.model;

public enum FormatoEntrega {
    WAV_24BIT("WAV 24-bit", 10000.0),
    MP3_320("MP3 320 kbps", 0.0),
    DOLBY_ATMOS("Dolby Atmos", 30000.0);

    private final String etiqueta;
    private final double recargo;

    FormatoEntrega(String etiqueta, double recargo) {
        this.etiqueta = etiqueta;
        this.recargo = recargo;
    }

    public String getEtiqueta() { return etiqueta; }
    public double getRecargo() { return recargo; }
}
