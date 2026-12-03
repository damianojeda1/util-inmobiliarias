package inmobiliaria.facturacion.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PreparacionLiquidacionDTO {
    private final int idContrato,idReciboOrigen;
    private final String tipoInmueble,direccion,nombrePropietario,documentoPropietario;
    private final List<ItemComprobanteDTO> items;
    public PreparacionLiquidacionDTO(int idContrato,String tipoInmueble,String direccion,
            String nombrePropietario,String documentoPropietario,int idReciboOrigen,List<ItemComprobanteDTO> items){
        this.idContrato=idContrato;this.tipoInmueble=tipoInmueble;this.direccion=direccion;
        this.nombrePropietario=nombrePropietario;this.documentoPropietario=documentoPropietario;
        this.idReciboOrigen=idReciboOrigen;this.items=Collections.unmodifiableList(new ArrayList<ItemComprobanteDTO>(items));
    }
    public int getIdContrato(){return idContrato;}public String getTipoInmueble(){return tipoInmueble;}
    public String getDireccion(){return direccion;}public String getNombrePropietario(){return nombrePropietario;}
    public String getDocumentoPropietario(){return documentoPropietario;}public int getIdReciboOrigen(){return idReciboOrigen;}
    public List<ItemComprobanteDTO> getItems(){return items;}
}
