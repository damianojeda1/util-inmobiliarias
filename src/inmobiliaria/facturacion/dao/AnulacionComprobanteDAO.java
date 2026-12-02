package inmobiliaria.facturacion.dao;

import java.sql.Connection;
import java.sql.SQLException;

/** Operaciones de persistencia necesarias para anulaciones no destructivas. */
public interface AnulacionComprobanteDAO {
    int lockApprovedRentalReceipt(Connection connection, int idReceipt) throws SQLException;
    boolean hasLaterApprovedRentalReceipt(Connection connection, int idReceipt, int idContract)
            throws SQLException;
    boolean hasLiquidationLink(Connection connection, int idReceipt) throws SQLException;
    void annulRentalReceipt(Connection connection, int idReceipt) throws SQLException;
    void moveNextCollectionBackOneMonth(Connection connection, int idContract) throws SQLException;

    boolean lockApprovedLiquidation(Connection connection, int idLiquidation) throws SQLException;
    int countLinkedRentalReceipts(Connection connection, int idLiquidation) throws SQLException;
    void unlinkRentalReceipt(Connection connection, int idLiquidation) throws SQLException;
    void annulLiquidation(Connection connection, int idLiquidation) throws SQLException;

    boolean lockApprovedGeneralReceipt(Connection connection, int idReceipt) throws SQLException;
    void annulGeneralReceipt(Connection connection, int idReceipt) throws SQLException;
}
