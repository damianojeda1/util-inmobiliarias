package inmobiliaria.inmueble.dao;
import inmobiliaria.inmueble.dto.EvaluacionEliminacionInmuebleDTO;import java.sql.*;
public interface EliminacionInmuebleDAO {EvaluacionEliminacionInmuebleDTO evaluate(Connection c,int id)throws SQLException;int deleteDetails(Connection c,int id)throws SQLException;int deleteProperty(Connection c,int id)throws SQLException;}
