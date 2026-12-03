package inmobiliaria.facturacion.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PreparacionReciboAlquilerDTO {
    private final int idContrato;
    private final String tipoInmueble, direccion, nombreInquilino, documentoInquilino;
    private final List<ItemComprobanteDTO> items;
    public PreparacionReciboAlquilerDTO(int idContrato, String tipoInmueble,
            String direccion, String nombreInquilino, String documentoInquilino,
            List<ItemComprobanteDTO> items) {
        this.idContrato=idContrato; this.tipoInmueble=tipoInmueble;
        this.direccion=direccion; this.nombreInquilino=nombreInquilino;
        this.documentoInquilino=documentoInquilino;
        this.items=Collections.unmodifiableList(new ArrayList<ItemComprobanteDTO>(items));
    }
    public int getIdContrato(){return idContrato;} public String getTipoInmueble(){return tipoInmueble;}
    public String getDireccion(){return direccion;} public String getNombreInquilino(){return nombreInquilino;}
    public String getDocumentoInquilino(){return documentoInquilino;}
    public List<ItemComprobanteDTO> getItems(){return items;}
}
