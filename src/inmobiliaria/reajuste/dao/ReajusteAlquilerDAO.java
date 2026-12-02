package inmobiliaria.reajuste.dao;

import inmobiliaria.reajuste.dto.EstadoReajusteDTO;
import inmobiliaria.reajuste.dto.ReajusteConfirmadoDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface ReajusteAlquilerDAO {
    EstadoReajusteDTO findEstado(Connection connection, int idContrato, boolean bloquear) throws SQLException;
    void insertImporteInicial(Connection connection, EstadoReajusteDTO estado) throws SQLException;
    void insertReajuste(Connection connection, int idContrato, ReajusteConfirmadoDTO reajuste) throws SQLException;
    void updateEstadoActual(Connection connection, int idContrato,
            ReajusteConfirmadoDTO ultimo) throws SQLException;
}
