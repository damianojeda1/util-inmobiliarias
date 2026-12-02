package inmobiliaria.persona.dao;import inmobiliaria.persona.dto.PersonaPersistenciaDTO;import java.sql.*;
public interface PersonaPersistenciaDAO{Integer findIdByDocument(Connection c,String doc)throws SQLException;int insert(Connection c,PersonaPersistenciaDTO p)throws SQLException;int update(Connection c,PersonaPersistenciaDTO p)throws SQLException;}
