package inmobiliaria.contrato.dao;

import inmobiliaria.contrato.dto.ContratoAlquilerActualizarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerGuardarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerEdicionDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerIdentidadDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerPersistidoDTO;
import inmobiliaria.contrato.dto.ImpactoEdicionContratoDTO;
import inmobiliaria.contrato.dto.PreparacionAltaContratoDTO;
import java.sql.Connection;
import java.sql.SQLException;

public interface ContratoAlquilerDAO {
    void lockForCreate(Connection connection) throws SQLException;
    boolean existsByNumero(Connection connection, int numeroContrato) throws SQLException;
    PreparacionAltaContratoDTO findCreateDefaults(Connection connection, int idInmueble)
            throws SQLException;
    ContratoAlquilerIdentidadDTO findIdentityById(Connection connection, int idContrato) throws SQLException;
    ContratoAlquilerIdentidadDTO findIdentityByNumero(Connection connection, int numeroContrato) throws SQLException;
    ContratoAlquilerEdicionDTO findEditById(Connection connection, int idContrato) throws SQLException;
    ContratoAlquilerPersistidoDTO findForUpdate(Connection connection, int idContrato) throws SQLException;
    ImpactoEdicionContratoDTO findEditImpact(Connection connection, int idContrato) throws SQLException;
    boolean existsOtherActiveContract(Connection connection, int idInmueble, int idContrato) throws SQLException;
    void update(Connection connection, ContratoAlquilerActualizarDTO contrato) throws SQLException;
    void deleteGarantes(Connection connection, int idContrato) throws SQLException;
    void deleteInquilinosAdicionales(Connection connection, int idContrato) throws SQLException;
    int insert(Connection connection, ContratoAlquilerGuardarDTO contrato) throws SQLException;
    void updateInmuebleParaAlta(Connection connection, ContratoAlquilerGuardarDTO contrato)
            throws SQLException;
    void updateEstadoInmueble(Connection connection, int idInmueble, String estado) throws SQLException;
    void insertGarante(Connection connection, int idContrato, int idGarante) throws SQLException;
    void insertInquilinoAdicional(Connection connection, int idContrato, int idInquilino) throws SQLException;
    void insertImporteInicial(Connection connection, int idContrato,
            ContratoAlquilerGuardarDTO contrato) throws SQLException;
}
