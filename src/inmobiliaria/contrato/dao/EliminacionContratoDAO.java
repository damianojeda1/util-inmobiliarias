package inmobiliaria.contrato.dao;

import inmobiliaria.contrato.dto.EvaluacionEliminacionContratoDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface EliminacionContratoDAO {
    EvaluacionEliminacionContratoDTO evaluarAlquiler(Connection c,int numero)throws SQLException;
    EvaluacionEliminacionContratoDTO evaluarVenta(Connection c,int numero)throws SQLException;
    void eliminarRelacionesAlquiler(Connection c,int id)throws SQLException;
    void eliminarRelacionesVenta(Connection c,int id)throws SQLException;
    int eliminarAlquiler(Connection c,int id)throws SQLException;
    int eliminarVenta(Connection c,int id)throws SQLException;
}
