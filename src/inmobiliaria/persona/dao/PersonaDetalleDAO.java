package inmobiliaria.persona.dao;import inmobiliaria.persona.dto.PersonaDetalleDTO;import java.sql.*;
public interface PersonaDetalleDAO{PersonaDetalleDTO findActiveClientByName(Connection c,String name)throws SQLException;PersonaDetalleDTO findActiveClientById(Connection c,int id)throws SQLException;}
