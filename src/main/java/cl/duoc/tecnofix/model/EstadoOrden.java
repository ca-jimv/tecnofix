package cl.duoc.tecnofix.model;

public enum EstadoOrden {
    INGRESADO("Ingresado"),
    EN_DIAGNOSTICO("En diagnóstico"),
    REPARADO("Reparado"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoOrden siguiente() {
        EstadoOrden[] valores = values();
        int idx = this.ordinal();
        return (idx + 1 < valores.length) ? valores[idx + 1] : this;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
