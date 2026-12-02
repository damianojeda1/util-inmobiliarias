package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.ItemComprobanteDTO;
import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboAlquilerDTO;
import inmobiliaria.facturacion.dto.ServicioComprobanteDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public interface ReciboAlquilerDAO {
    void lockForIssue(Connection connection) throws SQLException;
    boolean existsNumber(Connection connection, int numero) throws SQLException;
    void lockContract(Connection connection, int idContrato) throws SQLException;
    int insertReceipt(Connection connection, ReciboAlquilerDTO receipt) throws SQLException;
    void insertItem(Connection connection, int idReceipt, ItemComprobanteDTO item) throws SQLException;
    void insertPayment(Connection connection, int idReceipt, java.time.LocalDate date,
            PagoComprobanteDTO payment) throws SQLException;
    void insertService(Connection connection, int idReceipt, ServicioComprobanteDTO service)
            throws SQLException;
    void replaceBalanceForNegativeReceipt(Connection connection, int idContrato,
            BigDecimal balance) throws SQLException;
    void addBalanceAdjustment(Connection connection, int idContrato, BigDecimal amount)
            throws SQLException;
    void advanceCollectionPeriod(Connection connection, int idContrato) throws SQLException;
}
