package inmobiliaria.facturacion.dto;

public final class ServicioComprobanteDTO {
    private final int idServicio;
    private final int estado;

    public ServicioComprobanteDTO(int idServicio, int estado) {
        this.idServicio = idServicio;
        this.estado = estado;
    }

    public int getIdServicio() { return idServicio; }
    public int getEstado() { return estado; }
}
