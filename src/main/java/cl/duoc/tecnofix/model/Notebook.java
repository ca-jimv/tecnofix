package cl.duoc.tecnofix.model;

import java.util.List;

public class Notebook extends Dispositivo {
    public static final List<String> TIPOS_ALMACENAMIENTO = List.of("SSD", "HDD", "M.2 NVMe");

    private int memoriaRamGb;
    private String tipoAlmacenamiento;

    public Notebook(String codigoOrden, String marca, String modelo, int anioFabricacion,
                    EstadoOrden estado, Cliente cliente, int memoriaRamGb,
                    String tipoAlmacenamiento) throws ValidacionException {
        super(codigoOrden, marca, modelo, anioFabricacion, estado, cliente);
        setMemoriaRamGb(memoriaRamGb);
        setTipoAlmacenamiento(tipoAlmacenamiento);
    }

    @Override
    protected void validarFormatoCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().toUpperCase().matches("^NB-[0-9]{4}$")) {
            throw new ValidacionException("El código de Notebook debe tener formato NB-0000 (ej: NB-1024).");
        }
    }

    @Override
    public String getTipoDispositivo() {
        return "Notebook";
    }

    @Override
    public double calcularCostoReparacion() {
        double costo = 35000.0;
        if (memoriaRamGb > 16) {
            costo += 10000.0;
        }
        if ("HDD".equalsIgnoreCase(tipoAlmacenamiento)) {
            costo -= 5000.0;
        }
        return costo;
    }

    public int getMemoriaRamGb() {
        return memoriaRamGb;
    }

    public final void setMemoriaRamGb(int memoriaRamGb) throws ValidacionException {
        if (memoriaRamGb < 4 || memoriaRamGb > 64) {
            throw new ValidacionException("La memoria RAM debe estar entre 4 y 64 GB.");
        }
        this.memoriaRamGb = memoriaRamGb;
    }

    public String getTipoAlmacenamiento() {
        return tipoAlmacenamiento;
    }

    public final void setTipoAlmacenamiento(String tipoAlmacenamiento) throws ValidacionException {
        if (tipoAlmacenamiento == null || !TIPOS_ALMACENAMIENTO.contains(tipoAlmacenamiento)) {
            throw new ValidacionException("Seleccione un tipo de almacenamiento válido (SSD, HDD o M.2 NVMe).");
        }
        this.tipoAlmacenamiento = tipoAlmacenamiento;
    }
}
