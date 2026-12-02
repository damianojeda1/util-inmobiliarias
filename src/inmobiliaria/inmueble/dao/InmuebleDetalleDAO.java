package inmobiliaria.inmueble.dao;
import inmobiliaria.inmueble.dto.InmuebleDetalleDTO;import java.sql.*;
public interface InmuebleDetalleDAO{InmuebleDetalleDTO findById(Connection c,int id)throws SQLException;int findActiveRentalContractId(Connection c,int propertyId)throws SQLException;boolean existsByAddress(Connection c,String address)throws SQLException;}
