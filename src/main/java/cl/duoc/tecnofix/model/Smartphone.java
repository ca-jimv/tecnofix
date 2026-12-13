package cl.duoc.tecnofix.model;

import java.util.List;

public class Smartphone extends Dispositivo {
    public static final List<String> SISTEMAS_OPERATIVOS = List.of("Android", "iOS");

    private int almacenamientoGb;
    private String sistemaOperativo;

    public Smartphone(String codigoOrden, String marca, String modelo, int anioFabricacion,
                      EstadoOrden estado, Cliente cliente, int almacenamientoGb,
                      String sistemaOperativo) throws ValidacionException {
        super(codigoOrden, marca, modelo, anioFabricacion, estado, cliente);
        setAlmacenamientoGb(almacenamientoGb);
        setSistemaOperativo(sistemaOperativo);
    }

    @Override
    protected void validarFormatoCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().toUpperCase().matches("^SP-[0-9]{4}$")) {
            throw new ValidacionException("El código de Smartphone debe tener formato SP-0000 (ej: SP-4580).");
        }
    }

    @Override
    public String getTipoDispositivo() {
        return "Smartphone";
    }

    @Override
    public double calcularCostoReparacion() {
        double costo = 25000.0;
        if ("iOS".equalsIgnoreCase(sistemaOperativo)) {
            costo += 8000.0;
        }
        return costo;
    }

    public int getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public final void setAlmacenamientoGb(int almacenamientoGb) throws ValidacionException {
        if (almacenamientoGb < 32 || almacenamientoGb > 1024) {
            throw new ValidacionException("El almacenamiento del Smartphone debe estar entre 32 y 1024 GB.");
        }
        this.almacenamientoGb = almacenamientoGb;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public final void setSistemaOperativo(String sistemaOperativo) throws ValidacionException {
        if (sistemaOperativo == null || !SISTEMAS_OPERATIVOS.contains(sistemaOperativo)) {
            throw new ValidacionException("Seleccione un sistema operativo válido (Android o iOS).");
        }
        this.sistemaOperativo = sistemaOperativo;
    }
}
