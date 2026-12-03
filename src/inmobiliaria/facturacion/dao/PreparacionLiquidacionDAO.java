package inmobiliaria.facturacion.dao;
import inmobiliaria.facturacion.dto.DatosPreparacionLiquidacionDTO;
import java.sql.Connection;import java.sql.SQLException;
public interface PreparacionLiquidacionDAO{DatosPreparacionLiquidacionDTO findByContract(Connection connection,int idContrato)throws SQLException;}
