package cl.duoc.riffestudio.config;

public final class ConfiguracionVariantes {
    private boolean reglaAvanceSecuencialR1 = true;
    private boolean reglaLimitePorClienteR2 = true;
    private int limiteSesionesPorCliente = 3;
    private boolean reglaCapacidadPorTipoR3 = true;
    private int capacidadMaxGrabacion = 6;
    private int capacidadMaxMezcla = 6;
    private int capacidadMaxPostproduccion = 6;
    private boolean reglaDescuentoVolumenR4 = true;
    private int umbralSesionesDescuento = 3;
    private double porcentajeDescuento = 0.10;

    private boolean interfazTemaEstudioI1 = true;
    private boolean interfazEstiloPorEstadoI2 = true;
    private boolean interfazFiltroPorTipoI3 = true;
    private boolean interfazIndicadoresPermanentesI4 = true;

    public boolean isReglaAvanceSecuencialR1() { return reglaAvanceSecuencialR1; }
    public void setReglaAvanceSecuencialR1(boolean v) { this.reglaAvanceSecuencialR1 = v; }

    public boolean isReglaLimitePorClienteR2() { return reglaLimitePorClienteR2; }
    public void setReglaLimitePorClienteR2(boolean v) { this.reglaLimitePorClienteR2 = v; }

    public int getLimiteSesionesPorCliente() { return limiteSesionesPorCliente; }
    public void setLimiteSesionesPorCliente(int v) { this.limiteSesionesPorCliente = v; }

    public boolean isReglaCapacidadPorTipoR3() { return reglaCapacidadPorTipoR3; }
    public void setReglaCapacidadPorTipoR3(boolean v) { this.reglaCapacidadPorTipoR3 = v; }

    public int getCapacidadMaxGrabacion() { return capacidadMaxGrabacion; }
    public void setCapacidadMaxGrabacion(int v) { this.capacidadMaxGrabacion = v; }

    public int getCapacidadMaxMezcla() { return capacidadMaxMezcla; }
    public void setCapacidadMaxMezcla(int v) { this.capacidadMaxMezcla = v; }

    public int getCapacidadMaxPostproduccion() { return capacidadMaxPostproduccion; }
    public void setCapacidadMaxPostproduccion(int v) { this.capacidadMaxPostproduccion = v; }

    public boolean isReglaDescuentoVolumenR4() { return reglaDescuentoVolumenR4; }
    public void setReglaDescuentoVolumenR4(boolean v) { this.reglaDescuentoVolumenR4 = v; }

    public int getUmbralSesionesDescuento() { return umbralSesionesDescuento; }
    public void setUmbralSesionesDescuento(int v) { this.umbralSesionesDescuento = v; }

    public double getPorcentajeDescuento() { return porcentajeDescuento; }
    public void setPorcentajeDescuento(double v) { this.porcentajeDescuento = v; }

    public boolean isInterfazTemaEstudioI1() { return interfazTemaEstudioI1; }
    public void setInterfazTemaEstudioI1(boolean v) { this.interfazTemaEstudioI1 = v; }

    public boolean isInterfazEstiloPorEstadoI2() { return interfazEstiloPorEstadoI2; }
    public void setInterfazEstiloPorEstadoI2(boolean v) { this.interfazEstiloPorEstadoI2 = v; }

    public boolean isInterfazFiltroPorTipoI3() { return interfazFiltroPorTipoI3; }
    public void setInterfazFiltroPorTipoI3(boolean v) { this.interfazFiltroPorTipoI3 = v; }

    public boolean isInterfazIndicadoresPermanentesI4() { return interfazIndicadoresPermanentesI4; }
    public void setInterfazIndicadoresPermanentesI4(boolean v) { this.interfazIndicadoresPermanentesI4 = v; }
}
