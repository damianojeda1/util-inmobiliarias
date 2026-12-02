package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.MovimientoCajaDAO;
import inmobiliaria.contabilidad.dto.MovimientoCajaDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public final class MovimientoCajaService {
    private static final String INCOME = "Ingreso";
    private static final String EXPENSE = "Egreso";
    private static final String REVERSAL_PREFIX = "Anulacion movimiento #";

    private final MovimientoCajaDAO dao;
    private final JdbcTransactionManager transactionManager;

    public MovimientoCajaService(MovimientoCajaDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public int registrarAporte(String description, String responsible, BigDecimal amount,
            LocalDate date, int userId) throws MovimientoCajaException {
        return register("Aporte - ", INCOME, description, responsible, amount, date, userId);
    }

    public int registrarEgreso(String description, String responsible, BigDecimal amount,
            LocalDate date, int userId) throws MovimientoCajaException {
        return register("Egreso - ", EXPENSE, description, responsible, amount, date, userId);
    }

    public int anular(final int idMovement, final int userId) throws MovimientoCajaException {
        if (idMovement <= 0 || userId <= 0) {
            throw new MovimientoCajaException("Movimiento o usuario invalido");
        }
        try {
            return transactionManager.execute(new TransactionalWork<Integer>() {
                @Override public Integer execute(Connection connection) throws SQLException {
                    MovimientoCajaDTO original = dao.lockById(connection, idMovement);
                    if (original == null) fail("El movimiento ya no existe", "P2001");
                    if (original.getDescripcion() == null
                            || original.getDescripcion().startsWith(REVERSAL_PREFIX)) {
                        fail("Un contramovimiento no puede volver a anularse", "P2002");
                    }
                    if (!INCOME.equals(original.getTipo()) && !EXPENSE.equals(original.getTipo())) {
                        fail("El tipo del movimiento no es conciliable", "P2003");
                    }
                    if (original.getMonto() == null || original.getMonto().signum() <= 0
                            || original.getFecha() == null) {
                        fail("El movimiento posee datos contables invalidos", "P2004");
                    }
                    if (dao.hasReversal(connection, idMovement)) {
                        fail("El movimiento ya posee un contramovimiento", "P2005");
                    }
                    String description = reversalDescription(idMovement, original.getDescripcion());
                    String opposite = INCOME.equals(original.getTipo()) ? EXPENSE : INCOME;
                    return dao.insert(connection, new MovimientoCajaDTO(0, description, opposite,
                            original.getResponsable(), money(original.getMonto()),
                            original.getFecha(), userId));
                }
            });
        } catch (SQLException ex) {
            if (ex.getSQLState() != null && ex.getSQLState().startsWith("P20")) {
                throw new MovimientoCajaException(ex.getMessage(), ex);
            }
            throw persistenceFailure(ex);
        }
    }

    private int register(String prefix, String type, String description, String responsible,
            BigDecimal amount, LocalDate date, int userId) throws MovimientoCajaException {
        final String fullDescription = prefix + clean(description, "descripcion");
        final String cleanResponsible = clean(responsible, "responsable");
        if (fullDescription.length() > 100) {
            throw new MovimientoCajaException("La descripcion completa supera los 100 caracteres");
        }
        if (cleanResponsible.length() > 50) {
            throw new MovimientoCajaException("El responsable supera los 50 caracteres");
        }
        if (amount == null || amount.signum() <= 0 || date == null || userId <= 0) {
            throw new MovimientoCajaException("Monto, fecha y usuario son obligatorios");
        }
        final BigDecimal normalized = money(amount);
        if (normalized.signum() <= 0 || normalized.precision() > 20) {
            throw new MovimientoCajaException("El monto esta fuera del rango permitido");
        }
        final MovimientoCajaDTO movement = new MovimientoCajaDTO(0, fullDescription, type,
                cleanResponsible, normalized, date, userId);
        try {
            return transactionManager.execute(new TransactionalWork<Integer>() {
                @Override public Integer execute(Connection connection) throws SQLException {
                    return dao.insert(connection, movement);
                }
            });
        } catch (SQLException ex) {
            throw persistenceFailure(ex);
        }
    }

    private MovimientoCajaException persistenceFailure(SQLException ex) {
        if ("23503".equals(ex.getSQLState())) {
            return new MovimientoCajaException("El usuario informado ya no existe", ex);
        }
        return new MovimientoCajaException(
                "No se pudo guardar el movimiento. No se aplicaron cambios.", ex);
    }

    private String clean(String value, String field) throws MovimientoCajaException {
        if (value == null || value.trim().isEmpty()) {
            throw new MovimientoCajaException("El campo " + field + " es obligatorio");
        }
        return value.trim();
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private String reversalDescription(int id, String original) {
        String prefix = REVERSAL_PREFIX + id + " - ";
        int available = 100 - prefix.length();
        String detail = original.length() <= available ? original : original.substring(0, available);
        return prefix + detail;
    }

    private static void fail(String message, String state) throws SQLException {
        throw new SQLException(message, state);
    }
}
