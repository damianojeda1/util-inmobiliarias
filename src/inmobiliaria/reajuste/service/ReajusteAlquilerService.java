package inmobiliaria.reajuste.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.reajuste.dao.ReajusteAlquilerDAO;
import inmobiliaria.reajuste.dto.EstadoReajusteDTO;
import inmobiliaria.reajuste.dto.PropuestaReajusteDTO;
import inmobiliaria.reajuste.dto.ReajusteConfirmadoDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Calcula sin escribir y aplica toda la serie confirmada en una unica transaccion. */
public final class ReajusteAlquilerService {
    private static final int MAX_REAJUSTES_POR_OPERACION = 600;
    private final ReajusteAlquilerDAO dao;
    private final JdbcTransactionManager transactionManager;

    public ReajusteAlquilerService(ReajusteAlquilerDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public List<PropuestaReajusteDTO> proponer(final int idContrato)
            throws ReajusteAlquilerException {
        validarId(idContrato);
        try {
            return transactionManager.execute(new TransactionalWork<List<PropuestaReajusteDTO>>() {
                @Override public List<PropuestaReajusteDTO> execute(Connection connection) throws SQLException {
                    EstadoReajusteDTO estado = dao.findEstado(connection, idContrato, false);
                    if (estado == null) throw new SQLException("No se encontro el contrato " + idContrato);
                    return calcular(estado);
                }
            });
        } catch (SQLException ex) {
            throw new ReajusteAlquilerException("No se pudieron calcular los reajustes", ex);
        }
    }

    public void aplicar(final int idContrato, final List<ReajusteConfirmadoDTO> confirmados)
            throws ReajusteAlquilerException {
        validarId(idContrato);
        if (confirmados == null) throw new ReajusteAlquilerException("La confirmacion es obligatoria");
        validarConfirmados(confirmados);
        try {
            transactionManager.execute(new TransactionalWork<Void>() {
                @Override public Void execute(Connection connection) throws SQLException {
                    EstadoReajusteDTO estado = dao.findEstado(connection, idContrato, true);
                    if (estado == null) throw new SQLException("No se encontro el contrato " + idContrato);
                    List<PropuestaReajusteDTO> actuales = calcular(estado);
                    validarSinCambiosConcurrentes(actuales, confirmados);

                    if (estado.tieneHistorial() && confirmados.isEmpty()) return null;

                    if (!estado.tieneHistorial()) dao.insertImporteInicial(connection, estado);
                    ReajusteConfirmadoDTO ultimo = new ReajusteConfirmadoDTO(
                            estado.tieneHistorial() ? estado.getUltimaFecha() : estado.getFechaInicio(),
                            estado.tieneHistorial() ? estado.getProximoAjusteHistorico()
                                    : estado.getFechaInicio().plusMonths(estado.getMesesReajuste()),
                            estado.tieneHistorial() ? estado.getUltimoImporte() : estado.getMontoInicial());
                    for (ReajusteConfirmadoDTO confirmado : confirmados) {
                        dao.insertReajuste(connection, idContrato, confirmado);
                        ultimo = confirmado;
                    }
                    dao.updateEstadoActual(connection, idContrato, ultimo);
                    return null;
                }
            });
        } catch (SQLException ex) {
            throw new ReajusteAlquilerException(
                    "No se pudieron guardar los reajustes. No se aplicaron cambios.", ex);
        }
    }

    private List<PropuestaReajusteDTO> calcular(EstadoReajusteDTO estado) throws SQLException {
        validarEstado(estado);
        LocalDate fecha = estado.tieneHistorial()
                ? estado.getProximoAjusteHistorico()
                : estado.getFechaInicio().plusMonths(estado.getMesesReajuste());
        BigDecimal anterior = estado.tieneHistorial()
                ? estado.getUltimoImporte() : estado.getMontoInicial();
        LocalDate limite = estado.getProximoCobro().isBefore(estado.getFechaFin())
                ? estado.getProximoCobro() : estado.getFechaFin();
        if (estado.tieneHistorial() && !fecha.isAfter(estado.getUltimaFecha())) {
            throw new SQLException("El historial del contrato tiene una proxima fecha invalida");
        }

        List<PropuestaReajusteDTO> propuestas = new ArrayList<PropuestaReajusteDTO>();
        BigDecimal factor = BigDecimal.ONE.add(
                estado.getPorcentaje().divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP));
        while (!fecha.isAfter(limite)) {
            if (propuestas.size() >= MAX_REAJUSTES_POR_OPERACION) {
                throw new SQLException("Cantidad de reajustes fuera del limite de seguridad");
            }
            BigDecimal sugerido = anterior.multiply(factor).setScale(2, RoundingMode.HALF_UP);
            LocalDate proximo = fecha.plusMonths(estado.getMesesReajuste());
            propuestas.add(new PropuestaReajusteDTO(fecha, proximo, anterior, sugerido));
            anterior = sugerido;
            fecha = proximo;
        }
        return Collections.unmodifiableList(propuestas);
    }

    private void validarEstado(EstadoReajusteDTO estado)
            throws SQLException {

        if (estado == null) {
            throw new SQLException("No existe el estado del contrato");
        }

        if (estado.getMontoInicial() == null
                || estado.getMontoInicial().signum() <= 0
                || estado.getPorcentaje() == null
                || estado.getPorcentaje().signum() < 0
                || estado.getMesesReajuste() <= 0
                || estado.getFechaInicio() == null
                || estado.getFechaFin() == null
                || estado.getProximoCobro() == null) {

            throw new SQLException(
                    "El contrato contiene datos inválidos "
                    + "para calcular reajustes");
        }

        if (estado.getFechaFin().isBefore(estado.getFechaInicio())) {

            throw new SQLException(
                    "La fecha de finalización es anterior al inicio");
        }

        if (estado.tieneHistorial()) {

            if (estado.getUltimoImporte() == null
                    || estado.getUltimoImporte().signum() <= 0
                    || estado.getUltimaFecha() == null
                    || estado.getProximoAjusteHistorico() == null) {

                throw new SQLException(
                        "El último importe histórico es inválido");
            }

            if (!estado.getProximoAjusteHistorico()
                    .isAfter(estado.getUltimaFecha())) {

                throw new SQLException(
                        "La próxima fecha de reajuste es inválida");
            }
        }
    }

    private void validarConfirmados(List<ReajusteConfirmadoDTO> confirmados)
            throws ReajusteAlquilerException {
        LocalDate anterior = null;
        for (ReajusteConfirmadoDTO item : confirmados) {
            if (item == null || item.getImporte() == null || item.getImporte().signum() <= 0
                    || item.getFechaVigencia() == null || item.getProximoAjuste() == null
                    || !item.getProximoAjuste().isAfter(item.getFechaVigencia())
                    || (anterior != null && !item.getFechaVigencia().isAfter(anterior))) {
                throw new ReajusteAlquilerException("La serie de reajustes confirmada es invalida");
            }
            anterior = item.getFechaVigencia();
        }
    }

    private void validarSinCambiosConcurrentes(List<PropuestaReajusteDTO> actuales,
            List<ReajusteConfirmadoDTO> confirmados) throws SQLException {
        if (actuales.size() != confirmados.size()) {
            throw new SQLException("El historial cambio mientras se confirmaban los reajustes");
        }
        for (int i = 0; i < actuales.size(); i++) {
            if (!actuales.get(i).getFechaVigencia().equals(confirmados.get(i).getFechaVigencia())
                    || !actuales.get(i).getProximoAjuste().equals(confirmados.get(i).getProximoAjuste())) {
                throw new SQLException("El historial cambio mientras se confirmaban los reajustes");
            }
        }
    }

    private void validarId(int idContrato) throws ReajusteAlquilerException {
        if (idContrato <= 0) throw new ReajusteAlquilerException("El ID del contrato debe ser positivo");
    }
}
