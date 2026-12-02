package inmobiliaria.contrato.dao.jdbc;

import inmobiliaria.contrato.dao.ListadoContratoAlquilerDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerListadoDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcListadoContratoAlquilerDAO implements ListadoContratoAlquilerDAO {
    @Override
    public List<ContratoAlquilerListadoDTO> find(Connection connection, String search,
            boolean includeClosed) throws SQLException {
        StringBuilder sql=new StringBuilder("SELECT ca.nro_contratoalquiler, inm.direccion_inmueble, "
                + "p.razonsocial_persona, ca.estado_contratoalquiler, ca.monto_contratoalquiler, "
                + "ca.proximocobro_contratoalquiler, ca.montoactual_contratoalquiler, "
                + "ca.fecha_contratoalquiler, ca.fin_contratoalquiler, (SELECT COUNT(*) "
                + "FROM inmobiliaria.serviciocomprobante sc WHERE sc.estado_serviciocomprobante=0 "
                + "AND sc.id_comprobante_serviciocomprobante IN (SELECT c.id_comprobantealquiler "
                + "FROM inmobiliaria.comprobantealquiler c WHERE "
                + "c.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler)) servicios "
                + "FROM inmobiliaria.contratoalquiler ca INNER JOIN inmobiliaria.inmueble inm ON "
                + "inm.id_inmueble=ca.id_inmueble_contratoalquiler INNER JOIN inmobiliaria.persona p ON "
                + "p.id_persona=ca.id_inquilino_contratoalquiler WHERE 1=1");
        if(!includeClosed) sql.append(" AND ca.estado_contratoalquiler='Vigente'");
        if(search!=null&&!search.isEmpty()) sql.append(" AND (UPPER(inm.direccion_inmueble) LIKE ? ESCAPE '\\' OR UPPER(p.razonsocial_persona) LIKE ? ESCAPE '\\')");
        sql.append(" ORDER BY p.razonsocial_persona, ca.nro_contratoalquiler");
        List<ContratoAlquilerListadoDTO> result=new ArrayList<ContratoAlquilerListadoDTO>();
        try(PreparedStatement statement=connection.prepareStatement(sql.toString())){
            if(search!=null&&!search.isEmpty()){
                String pattern="%"+escapeLike(search.toUpperCase())+"%";
                statement.setString(1,pattern);statement.setString(2,pattern);
            }
            try(ResultSet rs=statement.executeQuery()){
                while(rs.next()){
                    Date next=rs.getDate("proximocobro_contratoalquiler"),start=rs.getDate("fecha_contratoalquiler"),end=rs.getDate("fin_contratoalquiler");
                    BigDecimal initial=rs.getBigDecimal("monto_contratoalquiler"),current=rs.getBigDecimal("montoactual_contratoalquiler");
                    result.add(new ContratoAlquilerListadoDTO(rs.getInt("nro_contratoalquiler"),rs.getString("direccion_inmueble"),rs.getString("razonsocial_persona"),rs.getString("estado_contratoalquiler"),next==null?null:next.toLocalDate(),initial==null?BigDecimal.ZERO:initial,rs.getInt("servicios")>0,current==null?BigDecimal.ZERO:current,start==null?null:start.toLocalDate(),end==null?null:end.toLocalDate()));
                }
            }
        }
        return result;
    }
    private String escapeLike(String value){return value.replace("\\","\\\\").replace("%","\\%").replace("_","\\_");}
}
