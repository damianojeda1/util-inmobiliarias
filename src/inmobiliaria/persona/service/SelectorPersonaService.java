package inmobiliaria.persona.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.persona.dao.SelectorPersonaDAO;
import inmobiliaria.persona.dto.PersonaSeleccionDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class SelectorPersonaService {
    private final SelectorPersonaDAO dao;
    private final JdbcTransactionManager transactionManager;

    public SelectorPersonaService(SelectorPersonaDAO dao,
            JdbcTransactionManager transactionManager) {
        if (dao == null || transactionManager == null) {
            throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        }
        this.dao = dao;
        this.transactionManager = transactionManager;
    }

    public List<PersonaSeleccionDTO> listar(String rawType, String rawSearch)
            throws SelectorPersonaException {
        final String type = normalize(rawType);
        final String search = normalize(rawSearch);
        if (type.length() == 0 || type.length() > 30) {
            throw new SelectorPersonaException("El tipo de persona no es válido");
        }
        if (search.length() > 100) {
            throw new SelectorPersonaException("La búsqueda no puede superar 100 caracteres");
        }
        try {
            return transactionManager.execute(new TransactionalWork<List<PersonaSeleccionDTO>>() {
                @Override public List<PersonaSeleccionDTO> execute(Connection connection)
                        throws SQLException {
                    return dao.findActive(connection, type, search);
                }
            });
        } catch (SQLException ex) {
            throw new SelectorPersonaException("No se pudo consultar los clientes.", ex);
        }
    }

    public List<PersonaSeleccionDTO> listarTodosDelTipo(String rawType)
            throws SelectorPersonaException {
        final String type=normalize(rawType);
        if(type.length()==0||type.length()>30)
            throw new SelectorPersonaException("El tipo de persona no es válido");
        try {
            return transactionManager.execute(new TransactionalWork<List<PersonaSeleccionDTO>>() {
                @Override public List<PersonaSeleccionDTO> execute(Connection connection)
                        throws SQLException { return dao.findByType(connection,type); }
            });
        } catch(SQLException ex) {
            throw new SelectorPersonaException("No se pudieron consultar las personas.",ex);
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
