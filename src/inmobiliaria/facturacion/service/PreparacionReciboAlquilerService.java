package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.PreparacionReciboAlquilerDAO;
import inmobiliaria.facturacion.dto.DatosPreparacionReciboAlquilerDTO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.PreparacionReciboAlquilerDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PreparacionReciboAlquilerService {
    private final PreparacionReciboAlquilerDAO dao; private final JdbcTransactionManager tx;
    public PreparacionReciboAlquilerService(PreparacionReciboAlquilerDAO dao,JdbcTransactionManager tx){
        if(dao==null||tx==null)throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        this.dao=dao;this.tx=tx;
    }
    public PreparacionReciboAlquilerDTO preparar(final int idContrato)throws FacturacionException{
        if(idContrato<=0)throw new FacturacionException("El contrato no es válido");
        try{
            DatosPreparacionReciboAlquilerDTO datos=tx.execute(new TransactionalWork<DatosPreparacionReciboAlquilerDTO>(){
                public DatosPreparacionReciboAlquilerDTO execute(Connection c)throws SQLException{return dao.findByContract(c,idContrato);}
            });
            if(datos==null)throw new FacturacionException("No se encontró el contrato de alquiler");
            if(datos.getProximoCobro()==null)throw new FacturacionException("El contrato no tiene próximo cobro");
            return map(datos);
        }catch(SQLException ex){throw new FacturacionException("No se pudo preparar el recibo de alquiler",ex);}
    }
    private PreparacionReciboAlquilerDTO map(DatosPreparacionReciboAlquilerDTO d){
        LocalDate fecha=d.getProximoCobro();List<ItemComprobanteDTO> items=new ArrayList<ItemComprobanteDTO>();
        add(items,fecha,"Alquiler del mes "+fecha.getMonthValue()+" del "+fecha.getYear()+"  "+d.getMesesAbonados()+"/"+d.getMesesTotal(),d.getImporte());
        if(positive(d.getRecargo()))add(items,fecha,"Recargo por retraso en el pago",d.getRecargo());
        if(positive(d.getExpensas()))add(items,fecha,"Expensas del mes "+two(fecha.getMonthValue())+" del "+fecha.getYear(),d.getExpensas());
        if(positive(d.getMunicipal()))add(items,fecha,"Imp. Municipal "+two(fecha.getMonthValue())+"/"+fecha.getYear(),d.getMunicipal());
        if(positive(d.getEmos()))add(items,fecha,"EMOS "+two(fecha.getMonthValue())+"/"+fecha.getYear(),d.getEmos());
        if(positive(d.getSaldo()))add(items,fecha,"Bonificacion saldo anterior",d.getSaldo().negate());
        String direccion=d.getDireccion();if(d.getPiso()!=null)direccion+=" Piso:"+d.getPiso()+"-"+d.getDepartamento();
        return new PreparacionReciboAlquilerDTO(d.getIdContrato(),d.getTipoInmueble(),direccion,
                d.getNombreInquilino(),d.getDocumentoInquilino(),items);
    }
    private void add(List<ItemComprobanteDTO> items,LocalDate fecha,String descripcion,BigDecimal monto){items.add(new ItemComprobanteDTO(descripcion,fecha,monto));}
    private boolean positive(BigDecimal value){return value!=null&&value.signum()>0;}
    private String two(int value){return value<10?"0"+value:Integer.toString(value);}
}
