package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DatosPreparacionLiquidacionDTO {
    private final int idContrato,idReciboOrigen,tipoComision;
    private final String tipoInmueble,direccion,nombrePropietario,documentoPropietario;
    private final BigDecimal comision;
    private final LocalDate fechaRecibo;
    private final List<ItemComprobanteDTO> itemsOrigen;
    public DatosPreparacionLiquidacionDTO(int idContrato,String tipoInmueble,String direccion,
            String nombrePropietario,String documentoPropietario,int idReciboOrigen,
            LocalDate fechaRecibo,BigDecimal comision,int tipoComision,List<ItemComprobanteDTO> itemsOrigen){
        this.idContrato=idContrato;this.tipoInmueble=tipoInmueble;this.direccion=direccion;
        this.nombrePropietario=nombrePropietario;this.documentoPropietario=documentoPropietario;
        this.idReciboOrigen=idReciboOrigen;this.fechaRecibo=fechaRecibo;this.comision=comision;
        this.tipoComision=tipoComision;this.itemsOrigen=Collections.unmodifiableList(new ArrayList<ItemComprobanteDTO>(itemsOrigen));
    }
    public int getIdContrato(){return idContrato;}public String getTipoInmueble(){return tipoInmueble;}
    public String getDireccion(){return direccion;}public String getNombrePropietario(){return nombrePropietario;}
    public String getDocumentoPropietario(){return documentoPropietario;}public int getIdReciboOrigen(){return idReciboOrigen;}
    public LocalDate getFechaRecibo(){return fechaRecibo;}public BigDecimal getComision(){return comision;}
    public int getTipoComision(){return tipoComision;}public List<ItemComprobanteDTO> getItemsOrigen(){return itemsOrigen;}
}
