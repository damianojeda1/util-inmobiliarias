package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.ContratoAlquilerDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerActualizarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerEdicionDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerGuardarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerIdentidadDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerPersistidoDTO;
import inmobiliaria.contrato.dto.ImpactoEdicionContratoDTO;
import inmobiliaria.contrato.dto.PreparacionAltaContratoDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ContratoAlquilerService {

    private final ContratoAlquilerDAO dao;
    private final JdbcTransactionManager transactionManager;

    public ContratoAlquilerService(ContratoAlquilerDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public int crear(final ContratoAlquilerGuardarDTO contrato) throws ContratoAlquilerException {
        validar(contrato);
        try {
            return transactionManager.execute(new TransactionalWork<Integer>() {
                @Override
                public Integer execute(Connection connection) throws SQLException {
                    dao.lockForCreate(connection);
                    if (dao.existsByNumero(connection, contrato.getNumeroContrato())) {
                        throw new SQLException("Ya existe el numero de contrato " + contrato.getNumeroContrato(), "23505");
                    }
                    int idContrato = dao.insert(connection, contrato);
                    dao.updateEstadoInmueble(connection, contrato.getIdInmueble(), contrato.getEstado());
                    for (Integer idGarante : contrato.getIdsGarantes()) {
                        dao.insertGarante(connection, idContrato, idGarante.intValue());
                    }
                    for (Integer idInquilino : contrato.getIdsInquilinosAdicionales()) {
                        dao.insertInquilinoAdicional(connection, idContrato, idInquilino.intValue());
                    }
                    dao.insertImporteInicial(connection, idContrato, contrato);
                    return idContrato;
                }
            });
        } catch (SQLException ex) {
            throw new ContratoAlquilerException("No se pudo guardar el contrato. No se aplicaron cambios.", ex);
        }
    }

    public PreparacionAltaContratoDTO prepararAlta(final int idInmueble)
            throws ContratoAlquilerException {
        if (idInmueble <= 0) {
            throw new ContratoAlquilerException("El inmueble seleccionado no es válido");
        }
        try {
            PreparacionAltaContratoDTO result = transactionManager.execute(
                    new TransactionalWork<PreparacionAltaContratoDTO>() {
                @Override public PreparacionAltaContratoDTO execute(Connection connection)
                        throws SQLException {
                    return dao.findCreateDefaults(connection, idInmueble);
                }
            });
            if (result == null) {
                throw new ContratoAlquilerException("No se encontró el inmueble seleccionado");
            }
            return result;
        } catch (SQLException ex) {
            throw new ContratoAlquilerException("No se pudo preparar el alta del contrato", ex);
        }
    }

    public boolean existeNumero(final int numeroContrato) throws ContratoAlquilerException {
        if (numeroContrato <= 0) {
            throw new ContratoAlquilerException("El número de contrato debe ser positivo");
        }
        try {
            return transactionManager.execute(new TransactionalWork<Boolean>() {
                @Override public Boolean execute(Connection connection) throws SQLException {
                    return dao.existsByNumero(connection, numeroContrato);
                }
            });
        } catch (SQLException ex) {
            throw new ContratoAlquilerException("No se pudo validar el número de contrato", ex);
        }
    }

    public ContratoAlquilerIdentidadDTO buscarIdentidadPorId(final int idContrato)
            throws ContratoAlquilerException {
        if (idContrato <= 0) throw new ContratoAlquilerException("El ID del contrato debe ser positivo");
        return buscarIdentidad(new IdentityLookup() {
            @Override public ContratoAlquilerIdentidadDTO find(Connection connection) throws SQLException {
                return dao.findIdentityById(connection, idContrato);
            }
        });
    }

    public ContratoAlquilerIdentidadDTO buscarIdentidadPorNumero(final int numeroContrato)
            throws ContratoAlquilerException {
        if (numeroContrato <= 0) throw new ContratoAlquilerException("El numero del contrato debe ser positivo");
        return buscarIdentidad(new IdentityLookup() {
            @Override public ContratoAlquilerIdentidadDTO find(Connection connection) throws SQLException {
                return dao.findIdentityByNumero(connection, numeroContrato);
            }
        });
    }

    private ContratoAlquilerIdentidadDTO buscarIdentidad(final IdentityLookup lookup)
            throws ContratoAlquilerException {
        try {
            ContratoAlquilerIdentidadDTO identity = transactionManager.execute(
                    new TransactionalWork<ContratoAlquilerIdentidadDTO>() {
                @Override public ContratoAlquilerIdentidadDTO execute(Connection connection) throws SQLException {
                    return lookup.find(connection);
                }
            });
            if (identity == null) throw new ContratoAlquilerException("No se encontro el contrato solicitado");
            return identity;
        } catch (SQLException ex) {
            throw new ContratoAlquilerException("No se pudo consultar el contrato", ex);
        }
    }

    private interface IdentityLookup {
        ContratoAlquilerIdentidadDTO find(Connection connection) throws SQLException;
    }

    public ContratoAlquilerEdicionDTO obtenerEdicionPorId(final int idContrato)
            throws ContratoAlquilerException {
        if (idContrato <= 0) {
            throw new ContratoAlquilerException("El ID del contrato debe ser positivo");
        }
        return obtenerEdicion(new IdentityLookup() {
            @Override public ContratoAlquilerIdentidadDTO find(Connection connection)
                    throws SQLException {
                return dao.findIdentityById(connection, idContrato);
            }
        });
    }

    public ContratoAlquilerEdicionDTO obtenerEdicionPorNumero(final int numeroContrato)
            throws ContratoAlquilerException {
        if (numeroContrato <= 0) {
            throw new ContratoAlquilerException("El numero del contrato debe ser positivo");
        }
        return obtenerEdicion(new IdentityLookup() {
            @Override public ContratoAlquilerIdentidadDTO find(Connection connection)
                    throws SQLException {
                return dao.findIdentityByNumero(connection, numeroContrato);
            }
        });
    }

    private ContratoAlquilerEdicionDTO obtenerEdicion(final IdentityLookup lookup)
            throws ContratoAlquilerException {
        try {
            ContratoAlquilerEdicionDTO result = transactionManager.execute(
                    new TransactionalWork<ContratoAlquilerEdicionDTO>() {
                @Override public ContratoAlquilerEdicionDTO execute(Connection connection)
                        throws SQLException {
                    ContratoAlquilerIdentidadDTO identity = lookup.find(connection);
                    return identity == null ? null
                            : dao.findEditById(connection, identity.getIdContrato());
                }
            });
            if (result == null) {
                throw new ContratoAlquilerException("No se encontro el contrato solicitado");
            }
            return result;
        } catch (SQLException ex) {
            throw new ContratoAlquilerException("No se pudo cargar el contrato", ex);
        }
    }

    public void actualizar(final ContratoAlquilerActualizarDTO contrato)
            throws ContratoAlquilerException {
        validarActualizacion(contrato);
        try {
            transactionManager.execute(new TransactionalWork<Void>() {
                @Override public Void execute(Connection connection) throws SQLException {
                    ContratoAlquilerPersistidoDTO persistido = dao.findForUpdate(
                            connection, contrato.getIdContrato());
                    if (persistido == null) throw new SQLException("No se encontro el contrato");

                    ImpactoEdicionContratoDTO impacto = dao.findEditImpact(
                            connection, contrato.getIdContrato());
                    validarCambiosHistoricos(contrato, persistido, impacto);
                    if ("Vigente".equals(contrato.getEstado())
                            && dao.existsOtherActiveContract(connection,
                                    persistido.getIdInmueble(), contrato.getIdContrato())) {
                        throw new SQLException("El inmueble ya posee otro contrato vigente", "23505");
                    }

                    dao.update(connection, contrato);
                    dao.deleteGarantes(connection, contrato.getIdContrato());
                    for (Integer idGarante : contrato.getIdsGarantes()) {
                        dao.insertGarante(connection, contrato.getIdContrato(), idGarante.intValue());
                    }
                    dao.deleteInquilinosAdicionales(connection, contrato.getIdContrato());
                    for (Integer idInquilino : contrato.getIdsInquilinosAdicionales()) {
                        dao.insertInquilinoAdicional(connection, contrato.getIdContrato(),
                                idInquilino.intValue());
                    }
                    dao.updateEstadoInmueble(connection, persistido.getIdInmueble(),
                            "Vigente".equals(contrato.getEstado()) ? "Vigente" : "Alquiler");
                    return null;
                }
            });
        } catch (SQLException ex) {
            String detail = ex.getMessage();
            String message = detail != null
                    && (detail.contains("otro contrato vigente") || detail.startsWith("No se puede"))
                    ? detail : "No se pudo modificar el contrato. No se aplicaron cambios.";
            throw new ContratoAlquilerException(message, ex);
        }
    }

    private void validarCambiosHistoricos(ContratoAlquilerActualizarDTO actualizacion,
            ContratoAlquilerPersistidoDTO persistido, ImpactoEdicionContratoDTO impacto)
            throws SQLException {
        if (!impacto.tieneHistoriaContable()) return;
        if (!persistido.getFechaInicio().equals(actualizacion.getFechaInicio())) {
            throw new SQLException("No se puede cambiar la fecha inicial: el contrato posee "
                    + impacto.getCantidadImportesHistoricos() + " importes historicos y "
                    + impacto.getCantidadComprobantes() + " comprobantes");
        }
        if (persistido.getMontoInicial().compareTo(actualizacion.getMontoInicial()) != 0) {
            throw new SQLException("No se puede cambiar el monto inicial porque el contrato posee historia contable");
        }
    }

    private void validarActualizacion(ContratoAlquilerActualizarDTO c)
            throws ContratoAlquilerException {
        if (c == null || c.getIdContrato() <= 0) {
            throw new ContratoAlquilerException("El contrato a modificar no es valido");
        }
        if (c.getEstado() == null || c.getEstado().trim().isEmpty()) {
            throw new ContratoAlquilerException("El estado es obligatorio");
        }
        if (c.getFechaInicio() == null || c.getFechaFin() == null
                || c.getFechaFin().isBefore(c.getFechaInicio())) {
            throw new ContratoAlquilerException("Las fechas del contrato no son validas");
        }
        if (c.getDiaVencimiento() < 1 || c.getDiaVencimiento() > 31) {
            throw new ContratoAlquilerException("El dia de vencimiento debe estar entre 1 y 31");
        }
        if (c.getMesesReajuste() <= 0) {
            throw new ContratoAlquilerException("Los meses de reajuste deben ser positivos");
        }
        requireNonNegative(c.getMontoInicial(), "monto inicial");
        requireNonNegative(c.getRecargo(), "recargo");
        requireNonNegative(c.getReajuste(), "reajuste");
        requireNonNegative(c.getComision(), "comision");
        requireNonNegative(c.getDeposito(), "deposito");
        requireType(c.getTipoComision(), "tipo de comision");
        requireType(c.getTipoRecargo(), "tipo de recargo");
        requireUniquePositive(c.getIdsGarantes(), "garantes");
        requireUniquePositive(c.getIdsInquilinosAdicionales(), "inquilinos adicionales");
        if (c.getIdInquilinoTitular() <= 0) {
            throw new ContratoAlquilerException("El inquilino titular no es válido");
        }
        if (c.getIdsInquilinosAdicionales().contains(c.getIdInquilinoTitular())) {
            throw new ContratoAlquilerException(
                    "El inquilino titular no puede repetirse como adicional");
        }
        if (c.getIdsGarantes().contains(c.getIdInquilinoTitular())) {
            throw new ContratoAlquilerException("El inquilino titular no puede ser garante");
        }
        for (Integer adicional : c.getIdsInquilinosAdicionales()) {
            if (c.getIdsGarantes().contains(adicional)) {
                throw new ContratoAlquilerException(
                        "Una persona no puede ser inquilino adicional y garante");
            }
        }
        if (c.getIdsGarantes().isEmpty()) {
            throw new ContratoAlquilerException("El contrato debe conservar al menos un garante");
        }
    }

    private void validar(ContratoAlquilerGuardarDTO c) throws ContratoAlquilerException {
        if (c == null) throw new ContratoAlquilerException("El contrato es obligatorio");
        if (c.getNumeroContrato() <= 0) throw new ContratoAlquilerException("El numero de contrato debe ser positivo");
        if (c.getIdInmueble() <= 0 || c.getIdInquilinoTitular() <= 0) {
            throw new ContratoAlquilerException("Inmueble e inquilino titular son obligatorios");
        }
        if (c.getEstado() == null || c.getEstado().trim().isEmpty()) {
            throw new ContratoAlquilerException("El estado es obligatorio");
        }
        if (c.getFechaInicio() == null || c.getFechaFin() == null || c.getProximoCobro() == null) {
            throw new ContratoAlquilerException("Las fechas del contrato son obligatorias");
        }
        if (c.getFechaFin().isBefore(c.getFechaInicio())) {
            throw new ContratoAlquilerException("La fecha de fin no puede ser anterior al inicio");
        }
        if (c.getMesesReajuste() <= 0) throw new ContratoAlquilerException("Los meses de reajuste deben ser positivos");
        if (c.getDiaVencimiento() <= 0 || c.getDiaVencimiento() > 31) {
            throw new ContratoAlquilerException("El dia de vencimiento debe estar entre 1 y 31");
        }
        requireNonNegative(c.getMontoInicial(), "monto inicial");
        requireNonNegative(c.getRecargo(), "recargo");
        requireNonNegative(c.getReajuste(), "reajuste");
        requireNonNegative(c.getComision(), "comision");
        requireNonNegative(c.getDeposito(), "deposito");
        requireType(c.getTipoComision(), "tipo de comision");
        requireType(c.getTipoRecargo(), "tipo de recargo");
        requireUniquePositive(c.getIdsGarantes(), "garantes");
        requireUniquePositive(c.getIdsInquilinosAdicionales(), "inquilinos adicionales");
        if (c.getIdsGarantes().contains(c.getIdInquilinoTitular())) {
            throw new ContratoAlquilerException("El inquilino titular no puede ser garante");
        }
        for (Integer adicional : c.getIdsInquilinosAdicionales()) {
            if (c.getIdsGarantes().contains(adicional)) {
                throw new ContratoAlquilerException(
                        "Una persona no puede ser inquilino adicional y garante");
            }
        }
    }

    private void requireNonNegative(BigDecimal value, String field) throws ContratoAlquilerException {
        if (value == null || value.signum() < 0) {
            throw new ContratoAlquilerException("El " + field + " no puede ser negativo");
        }
    }

    private void requireType(int value, String field) throws ContratoAlquilerException {
        if (value != 1 && value != 2) throw new ContratoAlquilerException("El " + field + " no es valido");
    }

    private void requireUniquePositive(List<Integer> ids, String field) throws ContratoAlquilerException {
        Set<Integer> unique = new HashSet<Integer>();
        for (Integer id : ids) {
            if (id == null || id.intValue() <= 0 || !unique.add(id)) {
                throw new ContratoAlquilerException("La lista de " + field + " contiene identificadores invalidos o repetidos");
            }
        }
    }
}
