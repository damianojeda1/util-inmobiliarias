package inmobiliaria.facturacion.service;

import inmobiliaria.facturacion.dao.ListadoComprobanteDAO;
import inmobiliaria.facturacion.dto.ComprobanteListadoDTO;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public final class ListadoComprobanteService {
    private final ListadoComprobanteDAO dao;
    private final JdbcTransactionManager transactionManager;

    public ListadoComprobanteService(ListadoComprobanteDAO dao,
            JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transactionManager son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public List<ComprobanteListadoDTO> listarActivos(final LocalDate from, final LocalDate to)
            throws ListadoComprobanteException {
        validateRange(from, to, true);
        return execute(new Query() {
            @Override public List<ComprobanteListadoDTO> run(Connection connection)
                    throws SQLException { return dao.findActive(connection, from, to); }
        });
    }

    public List<ComprobanteListadoDTO> listarAnulados(final LocalDate from, final LocalDate to)
            throws ListadoComprobanteException {
        validateRange(from, to, false);
        return execute(new Query() {
            @Override public List<ComprobanteListadoDTO> run(Connection connection)
                    throws SQLException { return dao.findAnnulled(connection, from, to); }
        });
    }

    private List<ComprobanteListadoDTO> execute(final Query query)
            throws ListadoComprobanteException {
        try {
            return transactionManager.execute(new TransactionalWork<List<ComprobanteListadoDTO>>() {
                @Override public List<ComprobanteListadoDTO> execute(Connection connection)
                        throws SQLException { return query.run(connection); }
            });
        } catch (SQLException ex) {
            throw new ListadoComprobanteException("No se pudo consultar el listado de comprobantes.", ex);
        }
    }

    private void validateRange(LocalDate from, LocalDate to, boolean required)
            throws ListadoComprobanteException {
        if (required && (from == null || to == null)) {
            throw new ListadoComprobanteException("Las fechas del listado son obligatorias");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new ListadoComprobanteException("Fecha desde debe ser menor o igual a Fecha Hasta.");
        }
    }

    private interface Query {
        List<ComprobanteListadoDTO> run(Connection connection) throws SQLException;
    }
}
