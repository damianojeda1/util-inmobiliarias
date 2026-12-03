package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.PreparacionLiquidacionDAO;import inmobiliaria.facturacion.dto.*;import inmobiliaria.infraestructura.jdbc.*;
import java.math.BigDecimal;import java.sql.*;import java.time.LocalDate;import java.util.*;

public final class PreparacionLiquidacionService{
 private final PreparacionLiquidacionDAO dao;private final JdbcTransactionManager tx;
 public PreparacionLiquidacionService(PreparacionLiquidacionDAO dao,JdbcTransactionManager tx){if(dao==null||tx==null)throw new IllegalArgumentException("DAO y transacciones son obligatorios");this.dao=dao;this.tx=tx;}
 public PreparacionLiquidacionDTO preparar(final int id)throws FacturacionException{if(id<=0)throw new FacturacionException("El contrato no es válido");try{DatosPreparacionLiquidacionDTO d=tx.execute(new TransactionalWork<DatosPreparacionLiquidacionDTO>(){public DatosPreparacionLiquidacionDTO execute(Connection c)throws SQLException{return dao.findByContract(c,id);}});if(d==null)throw new FacturacionException("No se encontró el contrato de alquiler");return map(d);}catch(SQLException e){throw new FacturacionException("No se pudo preparar la liquidación",e);}}
 private PreparacionLiquidacionDTO map(DatosPreparacionLiquidacionDTO d){List<ItemComprobanteDTO> items=new ArrayList<ItemComprobanteDTO>(d.getItemsOrigen());if(d.getIdReciboOrigen()>0){BigDecimal alquiler=BigDecimal.ZERO,recargo=BigDecimal.ZERO;for(ItemComprobanteDTO i:d.getItemsOrigen()){String x=i.getDescripcion();if(alquiler.signum()==0&&x!=null&&x.startsWith("Alquiler del mes"))alquiler=i.getMonto();if(x!=null&&x.trim().equals("Recargo por retraso en el pago"))recargo=i.getMonto();}BigDecimal administracion=d.getTipoComision()==1?alquiler.add(recargo).multiply(d.getComision()).divide(new BigDecimal("100")).negate():d.getComision().negate();items.add(new ItemComprobanteDTO("Administración",LocalDate.now(),administracion));}return new PreparacionLiquidacionDTO(d.getIdContrato(),d.getTipoInmueble(),d.getDireccion(),d.getNombrePropietario(),d.getDocumentoPropietario(),d.getIdReciboOrigen(),items);}
}
