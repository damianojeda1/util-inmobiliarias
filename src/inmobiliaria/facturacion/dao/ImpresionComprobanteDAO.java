package inmobiliaria.facturacion.dao;
import inmobiliaria.facturacion.dto.ComprobanteAlquilerImpresionDTO;import inmobiliaria.facturacion.dto.ComprobanteGeneralImpresionDTO;import java.sql.*;
public interface ImpresionComprobanteDAO {ComprobanteAlquilerImpresionDTO findRental(Connection c,int id)throws SQLException;ComprobanteGeneralImpresionDTO findGeneral(Connection c,int id)throws SQLException;}
