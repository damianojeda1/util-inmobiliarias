package inmobiliaria.servicio.dao;

import inmobiliaria.servicio.dto.ComprobanteServiciosDTO;import java.sql.*;import java.util.*;

public interface ServicioComprobanteDAO {
 List<ComprobanteServiciosDTO> findByContractNumber(Connection c,int number)throws SQLException;
 List<Integer> lockServiceIds(Connection c,int receiptId)throws SQLException;
 void updateState(Connection c,int receiptId,int serviceId,boolean current)throws SQLException;
}
