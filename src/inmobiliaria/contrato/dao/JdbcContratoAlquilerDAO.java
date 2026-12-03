package inmobiliaria.contrato.dao;

import inmobiliaria.contrato.dto.ContratoAlquilerActualizarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerEdicionDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerGuardarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerIdentidadDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerPersistidoDTO;
import inmobiliaria.contrato.dto.ImpactoEdicionContratoDTO;
import inmobiliaria.contrato.dto.PersonaContratoDTO;
import inmobiliaria.contrato.dto.PreparacionAltaContratoDTO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class JdbcContratoAlquilerDAO implements ContratoAlquilerDAO {

    @Override
    public void lockForCreate(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("LOCK TABLE inmobiliaria.contratoalquiler IN SHARE ROW EXCLUSIVE MODE");
        }
    }

    @Override
    public boolean existsByNumero(Connection connection, int numeroContrato) throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.contratoalquiler WHERE nro_contratoalquiler = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, numeroContrato);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    @Override
    public PreparacionAltaContratoDTO findCreateDefaults(Connection connection, int idInmueble)
            throws SQLException {
        String sql = "SELECT i.valoralquiler_inmueble, "
                + "(SELECT COALESCE(MAX(ca.nro_contratoalquiler), 0) + 1 "
                + "FROM inmobiliaria.contratoalquiler ca) "
                + "FROM inmobiliaria.inmueble i WHERE i.id_inmueble = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idInmueble);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return null;
                java.math.BigDecimal amount = row.getBigDecimal(1);
                return new PreparacionAltaContratoDTO(
                        amount == null ? java.math.BigDecimal.ZERO : amount, row.getInt(2));
            }
        }
    }

    @Override
    public ContratoAlquilerIdentidadDTO findIdentityById(Connection connection, int idContrato)
            throws SQLException {
        return findIdentity(connection,
                "SELECT id_contratoalquiler, nro_contratoalquiler "
                + "FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ?",
                idContrato);
    }

    @Override
    public ContratoAlquilerIdentidadDTO findIdentityByNumero(Connection connection, int numeroContrato)
            throws SQLException {
        return findIdentity(connection,
                "SELECT id_contratoalquiler, nro_contratoalquiler "
                + "FROM inmobiliaria.contratoalquiler WHERE nro_contratoalquiler = ?",
                numeroContrato);
    }

    private ContratoAlquilerIdentidadDTO findIdentity(Connection connection, String sql, int value)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, value);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                ContratoAlquilerIdentidadDTO identity = new ContratoAlquilerIdentidadDTO(
                        result.getInt("id_contratoalquiler"),
                        result.getInt("nro_contratoalquiler"));
                if (result.next()) {
                    throw new SQLException("Se encontro mas de un contrato para el identificador solicitado");
                }
                return identity;
            }
        }
    }

    @Override
    public ContratoAlquilerEdicionDTO findEditById(Connection connection, int idContrato)
            throws SQLException {
        String sql = "SELECT ca.nro_contratoalquiler, ca.observacion_contratoalquiler, "
                + "ca.estado_contratoalquiler, ca.diavencimiento_contratoalquiler, "
                + "ca.monto_contratoalquiler, ca.recargo_contratoalquiler, "
                + "ca.reajuste_contratoalquiler, ca.tiemporeajuste_contratoalquiler, "
                + "ca.comision_contratoalquiler, ca.deposito_contratoalquiler, "
                + "ca.fecha_contratoalquiler, ca.fin_contratoalquiler, "
                + "i.id_inmueble, i.tipo_inmueble, i.direccion_inmueble, "
                + "p.id_persona, p.razonsocial_persona, "
                + "ca.tipo_comision_contratoalquiler, ca.tipo_recargo_contratoalquiler "
                + "FROM inmobiliaria.contratoalquiler ca "
                + "INNER JOIN inmobiliaria.persona p "
                + "ON p.id_persona = ca.id_inquilino_contratoalquiler "
                + "INNER JOIN inmobiliaria.inmueble i "
                + "ON i.id_inmueble = ca.id_inmueble_contratoalquiler "
                + "WHERE ca.id_contratoalquiler = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idContrato);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return null;
                List<PersonaContratoDTO> guarantors = findPersons(connection,
                        "SELECT p.id_persona, p.razonsocial_persona "
                        + "FROM inmobiliaria.garantea g INNER JOIN inmobiliaria.persona p "
                        + "ON p.id_persona = g.id_garante_garantea "
                        + "WHERE g.id_contrato_garantea = ? ORDER BY p.razonsocial_persona, p.id_persona",
                        idContrato);
                List<PersonaContratoDTO> additional = findPersons(connection,
                        "SELECT p.id_persona, p.razonsocial_persona "
                        + "FROM inmobiliaria.inquilinosadicionales ia "
                        + "INNER JOIN inmobiliaria.persona p "
                        + "ON p.id_persona = ia.id_inquilino_inquilinosadicionales "
                        + "WHERE ia.id_contratoalquiler_inquilinosadicionales = ? "
                        + "ORDER BY p.razonsocial_persona, p.id_persona",
                        idContrato);
                return new ContratoAlquilerEdicionDTO(idContrato, row.getInt(1),
                        row.getString(2), row.getString(3), row.getInt(4),
                        row.getBigDecimal(5), row.getBigDecimal(6), row.getBigDecimal(7),
                        row.getInt(8), row.getBigDecimal(9), row.getBigDecimal(10),
                        row.getDate(11).toLocalDate(), row.getDate(12).toLocalDate(),
                        row.getInt(13), row.getString(14), row.getString(15),
                        new PersonaContratoDTO(row.getInt(16), row.getString(17)),
                        row.getInt(18), row.getInt(19), guarantors, additional);
            }
        }
    }

    private List<PersonaContratoDTO> findPersons(Connection connection, String sql, int idContrato)
            throws SQLException {
        List<PersonaContratoDTO> result = new ArrayList<PersonaContratoDTO>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idContrato);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new PersonaContratoDTO(rows.getInt(1), rows.getString(2)));
                }
            }
        }
        return result;
    }

    @Override
    public ContratoAlquilerPersistidoDTO findForUpdate(Connection connection, int idContrato)
            throws SQLException {
        String sql = "SELECT id_contratoalquiler, id_inmueble_contratoalquiler, "
                + "estado_contratoalquiler, fecha_contratoalquiler, monto_contratoalquiler "
                + "FROM inmobiliaria.contratoalquiler WHERE id_contratoalquiler = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idContrato);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                return new ContratoAlquilerPersistidoDTO(result.getInt(1), result.getInt(2),
                        result.getString(3), result.getDate(4).toLocalDate(), result.getBigDecimal(5));
            }
        }
    }

    @Override
    public ImpactoEdicionContratoDTO findEditImpact(Connection connection, int idContrato)
            throws SQLException {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM inmobiliaria.importealquiler WHERE id_contratoalquiler_importealquiler = ?), "
                + "(SELECT COUNT(*) FROM inmobiliaria.comprobantealquiler WHERE id_contratoalquiler_comprobantealquiler = ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idContrato);
            statement.setInt(2, idContrato);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return new ImpactoEdicionContratoDTO(result.getInt(1), result.getInt(2));
            }
        }
    }

    @Override
    public boolean existsOtherActiveContract(Connection connection, int idInmueble, int idContrato)
            throws SQLException {
        String sql = "SELECT 1 FROM inmobiliaria.contratoalquiler "
                + "WHERE id_inmueble_contratoalquiler = ? AND id_contratoalquiler <> ? "
                + "AND TRIM(estado_contratoalquiler) = 'Vigente'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idInmueble);
            statement.setInt(2, idContrato);
            try (ResultSet result = statement.executeQuery()) { return result.next(); }
        }
    }

    @Override
    public void update(Connection connection, ContratoAlquilerActualizarDTO c) throws SQLException {
        String sql = "UPDATE inmobiliaria.contratoalquiler SET "
                + "estado_contratoalquiler=?, monto_contratoalquiler=?, comision_contratoalquiler=?, "
                + "reajuste_contratoalquiler=?, tiemporeajuste_contratoalquiler=?, "
                + "diavencimiento_contratoalquiler=?, recargo_contratoalquiler=?, "
                + "observacion_contratoalquiler=?, fecha_contratoalquiler=?, fin_contratoalquiler=?, "
                + "deposito_contratoalquiler=?, tipo_comision_contratoalquiler=?, "
                + "tipo_recargo_contratoalquiler=? WHERE id_contratoalquiler=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int i = 1;
            statement.setString(i++, c.getEstado());
            statement.setBigDecimal(i++, c.getMontoInicial());
            statement.setBigDecimal(i++, c.getComision());
            statement.setBigDecimal(i++, c.getReajuste());
            statement.setInt(i++, c.getMesesReajuste());
            statement.setInt(i++, c.getDiaVencimiento());
            statement.setBigDecimal(i++, c.getRecargo());
            statement.setString(i++, c.getObservacion());
            statement.setDate(i++, Date.valueOf(c.getFechaInicio()));
            statement.setDate(i++, Date.valueOf(c.getFechaFin()));
            statement.setBigDecimal(i++, c.getDeposito());
            statement.setInt(i++, c.getTipoComision());
            statement.setInt(i++, c.getTipoRecargo());
            statement.setInt(i, c.getIdContrato());
            requireOneRow(statement.executeUpdate(), "contrato", c.getIdContrato());
        }
    }

    @Override
    public void deleteGarantes(Connection connection, int idContrato) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM inmobiliaria.garantea WHERE id_contrato_garantea = ?")) {
            statement.setInt(1, idContrato);
            statement.executeUpdate();
        }
    }

    @Override
    public void deleteInquilinosAdicionales(Connection connection, int idContrato)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM inmobiliaria.inquilinosadicionales "
                + "WHERE id_contratoalquiler_inquilinosadicionales = ?")) {
            statement.setInt(1, idContrato);
            statement.executeUpdate();
        }
    }

    @Override
    public int insert(Connection connection, ContratoAlquilerGuardarDTO c) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.contratoalquiler ("
                + "nro_contratoalquiler, observacion_contratoalquiler, path_contratoalquiler, "
                + "estado_contratoalquiler, diavencimiento_contratoalquiler, monto_contratoalquiler, "
                + "recargo_contratoalquiler, reajuste_contratoalquiler, tiemporeajuste_contratoalquiler, "
                + "montoactual_contratoalquiler, comision_contratoalquiler, fecha_contratoalquiler, "
                + "fin_contratoalquiler, id_inmueble_contratoalquiler, id_inquilino_contratoalquiler, "
                + "proximoajuste_contratoalquiler, deposito_contratoalquiler, proximocobro_contratoalquiler, "
                + "tipo_comision_contratoalquiler, tipo_recargo_contratoalquiler) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "RETURNING id_contratoalquiler";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int index = 1;
            statement.setInt(index++, c.getNumeroContrato());
            statement.setString(index++, c.getObservacion());
            statement.setString(index++, "");
            statement.setString(index++, c.getEstado());
            statement.setInt(index++, c.getDiaVencimiento());
            statement.setBigDecimal(index++, c.getMontoInicial());
            statement.setBigDecimal(index++, c.getRecargo());
            statement.setBigDecimal(index++, c.getReajuste());
            statement.setInt(index++, c.getMesesReajuste());
            statement.setBigDecimal(index++, c.getMontoInicial());
            statement.setBigDecimal(index++, c.getComision());
            statement.setDate(index++, Date.valueOf(c.getFechaInicio()));
            statement.setDate(index++, Date.valueOf(c.getFechaFin()));
            statement.setInt(index++, c.getIdInmueble());
            statement.setInt(index++, c.getIdInquilinoTitular());
            statement.setDate(index++, Date.valueOf(c.getProximoAjuste()));
            statement.setBigDecimal(index++, c.getDeposito());
            statement.setDate(index++, Date.valueOf(c.getProximoCobro()));
            statement.setInt(index++, c.getTipoComision());
            statement.setInt(index, c.getTipoRecargo());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("El INSERT del contrato no devolvio su identificador");
                }
                return result.getInt(1);
            }
        }
    }

    @Override
    public void updateInmuebleParaAlta(Connection connection, ContratoAlquilerGuardarDTO contrato)
            throws SQLException {
        String sql = "UPDATE inmobiliaria.inmueble SET estado_inmueble = ?, "
                + "valoralquiler_inmueble = ? WHERE id_inmueble = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, contrato.getEstado());
            statement.setBigDecimal(2, contrato.getMontoInicial());
            statement.setInt(3, contrato.getIdInmueble());
            requireOneRow(statement.executeUpdate(), "inmueble", contrato.getIdInmueble());
        }
    }

    @Override
    public void updateEstadoInmueble(Connection connection, int idInmueble, String estado)
            throws SQLException {
        String sql = "UPDATE inmobiliaria.inmueble SET estado_inmueble = ? WHERE id_inmueble = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, estado);
            statement.setInt(2, idInmueble);
            requireOneRow(statement.executeUpdate(), "inmueble", idInmueble);
        }
    }

    @Override
    public void insertGarante(Connection connection, int idContrato, int idGarante) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.garantea "
                + "(id_garante_garantea, id_contrato_garantea) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idGarante);
            statement.setInt(2, idContrato);
            statement.executeUpdate();
        }
    }

    @Override
    public void insertInquilinoAdicional(Connection connection, int idContrato, int idInquilino)
            throws SQLException {
        String sql = "INSERT INTO inmobiliaria.inquilinosadicionales "
                + "(id_contratoalquiler_inquilinosadicionales, id_inquilino_inquilinosadicionales) "
                + "VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idContrato);
            statement.setInt(2, idInquilino);
            statement.executeUpdate();
        }
    }

    @Override
    public void insertImporteInicial(Connection connection, int idContrato,
            ContratoAlquilerGuardarDTO c) throws SQLException {
        String sql = "INSERT INTO inmobiliaria.importealquiler "
                + "(importe_importealquiler, fecha_importealquiler, proximoajuste_importealquiler, "
                + "id_contratoalquiler_importealquiler) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, c.getMontoInicial());
            statement.setDate(2, Date.valueOf(c.getFechaInicio()));
            statement.setDate(3, Date.valueOf(c.getProximoAjuste()));
            statement.setInt(4, idContrato);
            statement.executeUpdate();
        }
    }

    private void requireOneRow(int affected, String entity, int id) throws SQLException {
        if (affected != 1) {
            throw new SQLException("No se encontro " + entity + " con id " + id);
        }
    }
}
