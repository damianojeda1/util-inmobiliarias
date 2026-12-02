package inmobiliaria.facturacion.dao;

import inmobiliaria.facturacion.dto.PagoComprobanteDTO;
import inmobiliaria.facturacion.dto.ReciboGeneralDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public interface ReciboGeneralDAO {
    void lockForIssue(Connection connection) throws SQLException;
    boolean existsNumber(Connection connection, int number) throws SQLException;
    int insertReceipt(Connection connection, ReciboGeneralDTO receipt) throws SQLException;
    void insertPayment(Connection connection, int idReceipt, LocalDate date,
            PagoComprobanteDTO payment) throws SQLException;
}
