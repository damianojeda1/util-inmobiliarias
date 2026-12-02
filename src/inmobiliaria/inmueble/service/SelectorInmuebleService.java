package inmobiliaria.inmueble.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.inmueble.dao.SelectorInmuebleDAO;
import inmobiliaria.inmueble.dto.InmuebleSeleccionDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class SelectorInmuebleService {
    private final SelectorInmuebleDAO dao;
    private final JdbcTransactionManager transactionManager;

    public SelectorInmuebleService(SelectorInmuebleDAO dao,
            JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public List<InmuebleSeleccionDTO> listar(String rawState, String rawSearch)
            throws SelectorInmuebleException {
        final String state = normalize(rawState);
        final String search = normalize(rawSearch);
        if (state.length() == 0 || state.length() > 30) {
            throw new SelectorInmuebleException("El destino del inmueble no es válido");
        }
        if (search.length() > 100) {
            throw new SelectorInmuebleException("La búsqueda no puede superar 100 caracteres");
        }
        try {
            return transactionManager.execute(new TransactionalWork<List<InmuebleSeleccionDTO>>() {
                @Override public List<InmuebleSeleccionDTO> execute(Connection connection)
                        throws SQLException {
                    return dao.findAvailable(connection, state, search);
                }
            });
        } catch (SQLException ex) {
            throw new SelectorInmuebleException("No se pudo consultar los inmuebles.", ex);
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
