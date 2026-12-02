package inmobiliaria.persona.dao;
import java.sql.*;
public interface BajaPersonaDAO{boolean exists(Connection c,int id)throws SQLException;int deactivateUsers(Connection c,int id)throws SQLException;int deactivatePerson(Connection c,int id)throws SQLException;}
