package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.LiquidacionDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public interface LiquidacionDAO {
    void lockForIssue(Connection connection) throws SQLException;
    boolean existsNumber(Connection connection, int number) throws SQLException;
    boolean lockAvailableSource(Connection connection, int idReceipt, int idContract)
            throws SQLException;
    int insertLiquidation(Connection connection, LiquidacionDTO liquidation) throws SQLException;
    void associateSource(Connection connection, int idReceipt, int idContract, int idLiquidation)
            throws SQLException;
    void insertItem(Connection connection, int idLiquidation, ItemComprobanteDTO item)
            throws SQLException;
    void insertPayment(Connection connection, int idLiquidation, LocalDate date,
            PagoComprobanteDTO payment) throws SQLException;
}
