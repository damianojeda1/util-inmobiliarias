package inmobiliaria.facturacion.dao.jdbc;

import inmobiliaria.facturacion.dao.PreparacionReciboAlquilerDAO;
import inmobiliaria.facturacion.dto.DatosPreparacionReciboAlquilerDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcPreparacionReciboAlquilerDAO implements PreparacionReciboAlquilerDAO {
    @Override public DatosPreparacionReciboAlquilerDTO findByContract(
            Connection connection, int idContrato) throws SQLException {
        String sql="SELECT c.id_contratoalquiler,i.tipo_inmueble,i.direccion_inmueble,"
                +"d.piso_departamento,d.dpto_departamento,p.razonsocial_persona,p.nrodoc_persona,"
                +"c.montoactual_contratoalquiler,c.proximocobro_contratoalquiler,"
                +"CASE WHEN c.tipo_recargo_contratoalquiler=1 THEN "
                +"(c.montoactual_contratoalquiler*c.recargo_contratoalquiler/100)*date_part('day',current_date-(c.proximocobro_contratoalquiler+(c.diavencimiento_contratoalquiler-1||' day')::interval)) "
                +"WHEN c.tipo_recargo_contratoalquiler=2 THEN c.recargo_contratoalquiler*date_part('day',current_date-(c.proximocobro_contratoalquiler+(c.diavencimiento_contratoalquiler-1||' day')::interval)) END,"
                +"COALESCE(i.montoExpensas_inmueble,0),COALESCE(i.montoMunicipal_inmueble,0),"
                +"COALESCE(i.montoEMOS_inmueble,0),COALESCE(c.saldo_contratoalquiler,0),"
                +"extract(year from age(c.proximocobro_contratoalquiler,c.fecha_contratoalquiler))*12+extract(month from age(c.proximocobro_contratoalquiler,c.fecha_contratoalquiler))+1,"
                +"extract(year from age(c.fin_contratoalquiler,c.fecha_contratoalquiler))*12+extract(month from age(c.fin_contratoalquiler,c.fecha_contratoalquiler))+1 "
                +"FROM inmobiliaria.contratoalquiler c JOIN inmobiliaria.inmueble i ON i.id_inmueble=c.id_inmueble_contratoalquiler "
                +"LEFT JOIN inmobiliaria.departamento d ON d.id_inmueble_departamento=i.id_inmueble "
                +"LEFT JOIN inmobiliaria.persona p ON p.id_persona=c.id_inquilino_contratoalquiler "
                +"AND p.tipo_persona<>'Titular' AND p.tipo_persona<>'Administrador' WHERE c.id_contratoalquiler=?";
        try(PreparedStatement statement=connection.prepareStatement(sql)){
            statement.setInt(1,idContrato);
            try(ResultSet r=statement.executeQuery()){
                if(!r.next())return null;
                java.sql.Date fecha=r.getDate(9);
                return new DatosPreparacionReciboAlquilerDTO(r.getInt(1),r.getString(2),r.getString(3),
                        r.getString(4),r.getString(5),r.getString(6),r.getString(7),decimal(r,8),
                        decimal(r,10),decimal(r,11),decimal(r,12),decimal(r,13),decimal(r,14),
                        fecha==null?null:fecha.toLocalDate(),r.getInt(15),r.getInt(16));
            }
        }
    }
    private BigDecimal decimal(ResultSet result,int column)throws SQLException{
        BigDecimal value=result.getBigDecimal(column);return value==null?BigDecimal.ZERO:value;
    }
}
