package inmobiliaria.contabilidad.service;

import inmobiliaria.contabilidad.dao.CajaDiariaDAO;
import inmobiliaria.contabilidad.dto.LineaAdministracionDTO;
import inmobiliaria.contabilidad.dto.LineaCajaDTO;
import inmobiliaria.contabilidad.dto.ResumenCajaDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CajaDiariaService {
    private final CajaDiariaDAO dao;
    private final JdbcTransactionManager transactionManager;

    public CajaDiariaService(CajaDiariaDAO dao, JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public ResumenCajaDTO consultar(final LocalDate date) throws CajaDiariaException {
        if (date == null) throw new CajaDiariaException("La fecha de caja es obligatoria");
        try {
            return transactionManager.execute(new TransactionalWork<ResumenCajaDTO>() {
                @Override public ResumenCajaDTO execute(Connection connection) throws SQLException {
                    List<LineaCajaDTO> lines = dao.findLines(connection, date);
                    List<LineaAdministracionDTO> administration =
                            dao.findAdministrationLines(connection, date);
                    List<LineaCajaDTO> income = new ArrayList<LineaCajaDTO>();
                    List<LineaCajaDTO> expenses = new ArrayList<LineaCajaDTO>();
                    BigDecimal incomeTotal = BigDecimal.ZERO;
                    BigDecimal expenseTotal = BigDecimal.ZERO;
                    BigDecimal administrationTotal = BigDecimal.ZERO;
                    for (LineaCajaDTO line : lines) {
                        if (line.esEgreso()) {
                            expenses.add(line);
                            expenseTotal = expenseTotal.add(line.getMonto());
                        } else {
                            income.add(line);
                            incomeTotal = incomeTotal.add(line.getMonto());
                        }
                    }
                    for (LineaAdministracionDTO line : administration) {
                        administrationTotal = administrationTotal.add(line.getMonto());
                    }
                    return new ResumenCajaDTO(income, expenses, administration,
                            incomeTotal, expenseTotal, administrationTotal);
                }
            });
        } catch (SQLException ex) {
            throw new CajaDiariaException("No se pudo consultar la caja diaria.", ex);
        }
    }
}
