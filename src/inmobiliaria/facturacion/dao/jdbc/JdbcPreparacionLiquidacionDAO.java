package inmobiliaria.facturacion.dao.jdbc;

import inmobiliaria.facturacion.dao.PreparacionLiquidacionDAO;
import inmobiliaria.facturacion.dto.DatosPreparacionLiquidacionDTO;
import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import java.math.BigDecimal;import java.sql.*;import java.time.LocalDate;import java.util.*;

public final class JdbcPreparacionLiquidacionDAO implements PreparacionLiquidacionDAO{
 public DatosPreparacionLiquidacionDTO findByContract(Connection c,int id)throws SQLException{
  String q="SELECT i.tipo_inmueble,i.direccion_inmueble,p.razonsocial_persona,p.nrodoc_persona,c.comision_contratoalquiler,c.tipo_comision_contratoalquiler FROM inmobiliaria.contratoalquiler c JOIN inmobiliaria.inmueble i ON i.id_inmueble=c.id_inmueble_contratoalquiler LEFT JOIN inmobiliaria.persona p ON p.id_persona=i.id_propietario_inmueble AND p.tipo_persona<>'Titular' AND p.tipo_persona<>'Administrador' WHERE c.id_contratoalquiler=?";
  try(PreparedStatement s=c.prepareStatement(q)){s.setInt(1,id);try(ResultSet r=s.executeQuery()){if(!r.next())return null;String tipo=r.getString(1),dir=r.getString(2),nombre=r.getString(3),doc=r.getString(4);BigDecimal com=nz(r.getBigDecimal(5));int tipoCom=r.getInt(6);Source source=findSource(c,id);return new DatosPreparacionLiquidacionDTO(id,tipo,dir,nombre,doc,source.id,source.date,com,tipoCom,source.items);}}
 }
 private Source findSource(Connection c,int id)throws SQLException{
  String q="SELECT id_comprobantealquiler,fecha_comprobantealquiler FROM inmobiliaria.comprobantealquiler WHERE estado_comprobantealquiler='Aprobado' AND tipo_comprobantealquiler='Recibo de Alquiler' AND id_comprobante_liquidacion=0 AND id_contratoalquiler_comprobantealquiler=? ORDER BY id_comprobantealquiler ASC LIMIT 1";
  try(PreparedStatement s=c.prepareStatement(q)){s.setInt(1,id);try(ResultSet r=s.executeQuery()){if(!r.next())return new Source(-1,null,Collections.<ItemComprobanteDTO>emptyList());int receipt=r.getInt(1);LocalDate date=r.getDate(2).toLocalDate();return new Source(receipt,date,items(c,receipt,date));}}
 }
 private List<ItemComprobanteDTO> items(Connection c,int id,LocalDate receiptDate)throws SQLException{
  List<ItemComprobanteDTO> out=new ArrayList<ItemComprobanteDTO>();try(PreparedStatement s=c.prepareStatement("SELECT descripcion_item,monto_item FROM inmobiliaria.item WHERE id_comprobantealquiler_item=?")){s.setInt(1,id);try(ResultSet r=s.executeQuery()){while(r.next())out.add(new ItemComprobanteDTO(r.getString(1),receiptDate,nz(r.getBigDecimal(2))));}}return out;
 }
 private BigDecimal nz(BigDecimal v){return v==null?BigDecimal.ZERO:v;}
 private static final class Source{final int id;final LocalDate date;final List<ItemComprobanteDTO> items;Source(int id,LocalDate date,List<ItemComprobanteDTO> items){this.id=id;this.date=date;this.items=items;}}
}
