package inmobiliaria.servicio.dto;

public final class EstadoServicioDTO {
    private final int idServicio; private final String detalle; private final boolean alDia;
    public EstadoServicioDTO(int idServicio,String detalle,boolean alDia){this.idServicio=idServicio;this.detalle=detalle;this.alDia=alDia;}
    public int getIdServicio(){return idServicio;} public String getDetalle(){return detalle;} public boolean isAlDia(){return alDia;}
}
