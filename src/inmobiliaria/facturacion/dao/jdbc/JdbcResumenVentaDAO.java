package inmobiliaria.facturacion.dao.jdbc;

import inmobiliaria.facturacion.dao.ResumenVentaDAO;
import inmobiliaria.facturacion.dto.PagoImpresionDTO;
import inmobiliaria.facturacion.dto.ResumenVentaDTO;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public final class JdbcResumenVentaDAO implements ResumenVentaDAO {
    public List<ResumenVentaDTO> findApprovedBetween(Connection connection,
            LocalDate desde, LocalDate hasta) throws SQLException {
        String sql="SELECT c.id_comprobante,c.tipo_comprobante,c.nro_comprobante,"
                +"c.total_comprobante,c.fecha_comprobante,p.tipo_pago,p.monto_pago "
                +"FROM inmobiliaria.comprobante c LEFT JOIN inmobiliaria.pago p "
                +"ON p.id_comprobante_pago=c.id_comprobante "
                +"WHERE c.fecha_comprobante BETWEEN ? AND ? "
                +"AND c.estado_comprobante='Aprobado' AND c.tipo_comprobante<>'Recibo' "
                +"ORDER BY c.fecha_comprobante,c.id_comprobante,p.id_pago";
        Map<Integer,Row> rows=new LinkedHashMap<Integer,Row>();
        try(PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setDate(1,java.sql.Date.valueOf(desde));statement.setDate(2,java.sql.Date.valueOf(hasta));
            try(ResultSet result=statement.executeQuery()){
                while(result.next()){
                    int id=result.getInt(1);Row row=rows.get(id);
                    if(row==null){row=new Row(id,result.getInt(3),result.getString(2),
                            nonNull(result.getBigDecimal(4)),result.getDate(5).toLocalDate());rows.put(id,row);}
                    String tipoPago=result.getString(6);
                    if(tipoPago!=null)row.pagos.add(new PagoImpresionDTO(tipoPago,
                            nonNull(result.getBigDecimal(7))));
                }
            }
        }
        List<ResumenVentaDTO> result=new ArrayList<ResumenVentaDTO>();
        for(Row row:rows.values())result.add(new ResumenVentaDTO(row.id,row.numero,row.tipo,
                row.total,row.fecha,row.pagos));
        return result;
    }
    private BigDecimal nonNull(BigDecimal value){return value==null?BigDecimal.ZERO:value;}
    private static final class Row{
        final int id,numero;final String tipo;final BigDecimal total;final LocalDate fecha;
        final List<PagoImpresionDTO> pagos=new ArrayList<PagoImpresionDTO>();
        Row(int id,int numero,String tipo,BigDecimal total,LocalDate fecha){this.id=id;this.numero=numero;this.tipo=tipo;this.total=total;this.fecha=fecha;}
    }
}
