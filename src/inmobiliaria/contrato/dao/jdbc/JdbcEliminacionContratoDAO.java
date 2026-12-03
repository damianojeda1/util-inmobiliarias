package inmobiliaria.contrato.dao.jdbc;

import inmobiliaria.contrato.dao.EliminacionContratoDAO;
import inmobiliaria.contrato.dto.EvaluacionEliminacionContratoDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class JdbcEliminacionContratoDAO implements EliminacionContratoDAO {
    public EvaluacionEliminacionContratoDTO evaluarAlquiler(Connection c,int numero)throws SQLException{
        String q="SELECT ca.id_contratoalquiler,ca.estado_contratoalquiler,"
                +"(SELECT COUNT(*) FROM inmobiliaria.comprobantealquiler co WHERE co.id_contratoalquiler_comprobantealquiler=ca.id_contratoalquiler),"
                +"(SELECT COUNT(*) FROM inmobiliaria.importealquiler ia WHERE ia.id_contratoalquiler_importealquiler=ca.id_contratoalquiler),"
                +"(SELECT COUNT(*) FROM inmobiliaria.garantea ga WHERE ga.id_contrato_garantea=ca.id_contratoalquiler),"
                +"(SELECT COUNT(*) FROM inmobiliaria.inquilinosadicionales ad WHERE ad.id_contratoalquiler_inquilinosadicionales=ca.id_contratoalquiler) "
                +"FROM inmobiliaria.contratoalquiler ca WHERE ca.nro_contratoalquiler=? FOR UPDATE";
        return one(c,q,numero);
    }
    public EvaluacionEliminacionContratoDTO evaluarVenta(Connection c,int numero)throws SQLException{
        String q="SELECT cv.id_contratoventa,cv.estado_contratoventa,0,0,"
                +"(SELECT COUNT(*) FROM inmobiliaria.garantev gv WHERE gv.id_contrato_garantev=cv.id_contratoventa),0 "
                +"FROM inmobiliaria.contratoventa cv WHERE cv.nro_contratoventa=? FOR UPDATE";
        return one(c,q,numero);
    }
    private EvaluacionEliminacionContratoDTO one(Connection c,String q,int numero)throws SQLException{
        try(PreparedStatement s=c.prepareStatement(q)){s.setInt(1,numero);try(ResultSet r=s.executeQuery()){if(!r.next())return new EvaluacionEliminacionContratoDTO(0,"",0,0,0,0);return new EvaluacionEliminacionContratoDTO(r.getInt(1),r.getString(2),r.getInt(3),r.getInt(4),r.getInt(5),r.getInt(6));}}
    }
    public void eliminarRelacionesAlquiler(Connection c,int id)throws SQLException{delete(c,"DELETE FROM inmobiliaria.garantea WHERE id_contrato_garantea=?",id);delete(c,"DELETE FROM inmobiliaria.inquilinosadicionales WHERE id_contratoalquiler_inquilinosadicionales=?",id);}
    public void eliminarRelacionesVenta(Connection c,int id)throws SQLException{delete(c,"DELETE FROM inmobiliaria.garantev WHERE id_contrato_garantev=?",id);}
    public int eliminarAlquiler(Connection c,int id)throws SQLException{return delete(c,"DELETE FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler=?",id);}
    public int eliminarVenta(Connection c,int id)throws SQLException{return delete(c,"DELETE FROM inmobiliaria.contratoventa WHERE id_contratoventa=?",id);}
    private int delete(Connection c,String q,int id)throws SQLException{try(PreparedStatement s=c.prepareStatement(q)){s.setInt(1,id);return s.executeUpdate();}}
}
