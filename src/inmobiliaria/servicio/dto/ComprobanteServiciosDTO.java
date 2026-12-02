package inmobiliaria.servicio.dto;

import java.time.LocalDate;import java.util.*;

public final class ComprobanteServiciosDTO {
    private final int idComprobante,numero;private final String tipo;private final LocalDate fecha;private final List<EstadoServicioDTO> servicios;
    public ComprobanteServiciosDTO(int id,String tipo,int numero,LocalDate fecha,List<EstadoServicioDTO> servicios){this.idComprobante=id;this.tipo=tipo;this.numero=numero;this.fecha=fecha;this.servicios=Collections.unmodifiableList(new ArrayList<EstadoServicioDTO>(servicios));}
    public int getIdComprobante(){return idComprobante;}public String getTipo(){return tipo;}public int getNumero(){return numero;}public LocalDate getFecha(){return fecha;}public List<EstadoServicioDTO> getServicios(){return servicios;}
    public boolean estado(int id){for(EstadoServicioDTO s:servicios)if(s.getIdServicio()==id)return s.isAlDia();return false;}
    public int getCantidadPendiente(){int n=0;for(EstadoServicioDTO s:servicios)if(!s.isAlDia())n++;return n;}
    public String getResumen(){StringBuilder b=new StringBuilder();for(EstadoServicioDTO s:servicios)b.append(s.getDetalle()).append(':').append(s.isAlDia()?"OK":"DEBE").append("  ");return b.toString();}
}
