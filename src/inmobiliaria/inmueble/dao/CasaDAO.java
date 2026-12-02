package inmobiliaria.inmueble.dao;import inmobiliaria.inmueble.dto.CasaDTO;import java.sql.*;
public interface CasaDAO{CasaDTO findByPropertyId(Connection c,int id)throws SQLException;boolean lockProperty(Connection c,int id)throws SQLException;int update(Connection c,CasaDTO d)throws SQLException;int insert(Connection c,CasaDTO d)throws SQLException;}
