package cl.duoc.tecnofix.model;

public abstract class Dispositivo implements DiagnosticoGenerable {
    private String codigoOrden;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private EstadoOrden estado;
    private Cliente cliente;

    protected Dispositivo(String codigoOrden, String marca, String modelo,
                          int anioFabricacion, EstadoOrden estado, Cliente cliente) throws ValidacionException {
        validarFormatoCodigo(codigoOrden);
        this.codigoOrden = codigoOrden.trim().toUpperCase();
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setEstado(estado != null ? estado : EstadoOrden.INGRESADO);
        setCliente(cliente);
    }

    protected abstract void validarFormatoCodigo(String codigo) throws ValidacionException;

    public abstract String getTipoDispositivo();

    public abstract double calcularCostoReparacion();

    @Override
    public String generarResumenOrden() {
        return String.format("[%s] %s %s %s (%d) | Cliente: %s | Estado: %s | Total: $%,.0f",
                codigoOrden, getTipoDispositivo(), marca, modelo, anioFabricacion,
                cliente.getNombreCompleto(), estado.getEtiqueta(), calcularCostoReparacion());
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public String getMarca() {
        return marca;
    }

    public final void setMarca(String marca) throws ValidacionException {
        if (marca == null || marca.trim().isEmpty()) {
            throw new ValidacionException("La marca del dispositivo es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public final void setModelo(String modelo) throws ValidacionException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El modelo del dispositivo es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public final void setAnioFabricacion(int anioFabricacion) throws ValidacionException {
        if (anioFabricacion < 2010 || anioFabricacion > 2026) {
            throw new ValidacionException("El año de fabricación debe estar entre 2010 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public final void setEstado(EstadoOrden estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El estado de la orden es obligatorio.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debe asociar un cliente válido al dispositivo.");
        }
        this.cliente = cliente;
    }
}
