package inmobiliaria.inmueble.service;

import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import inmobiliaria.infraestructura.jdbc.TransactionalWork;
import inmobiliaria.inmueble.dao.SectorDAO;
import inmobiliaria.inmueble.dto.SectorDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public final class SectorService {
    private final SectorDAO dao;
    private final JdbcTransactionManager transactions;

    public SectorService(SectorDAO dao, JdbcTransactionManager transactions) {
        if (dao == null || transactions == null) throw new IllegalArgumentException("DAO y transacciones son obligatorios");
        this.dao = dao;
        this.transactions = transactions;
    }

    public List<SectorDTO> listar() throws SectorException {
        try {
            return transactions.execute(new TransactionalWork<List<SectorDTO>>() {
                public List<SectorDTO> execute(Connection connection) throws SQLException { return dao.findAll(connection); }
            });
        } catch (SQLException ex) { throw new SectorException("No se pudieron consultar los sectores", ex); }
    }

    public SectorDTO crear(String rawName) throws SectorException {
        final String name = rawName == null ? "" : rawName.trim();
        if (name.length() == 0) throw new SectorException("Ingrese un nombre de sector");
        if (name.length() > 30) throw new SectorException("El sector no puede superar 30 caracteres");
        try {
            return transactions.execute(new TransactionalWork<SectorDTO>() {
                public SectorDTO execute(Connection connection) throws SQLException {
                    if (dao.existsByName(connection, name)) throw new SQLException("Ya existe un sector con ese nombre");
                    return dao.insert(connection, name);
                }
            });
        } catch (SQLException ex) { throw new SectorException(ex.getMessage(), ex); }
    }

    public boolean eliminar(final int id) throws SectorException {
        if (id <= 0) throw new SectorException("El sector no es válido");
        try {
            return transactions.execute(new TransactionalWork<Boolean>() {
                public Boolean execute(Connection connection) throws SQLException {
                    if (!dao.lockById(connection, id)) return false;
                    int properties = dao.countProperties(connection, id);
                    if (properties > 0) throw new SQLException("No puede eliminar sectores utilizados por inmuebles (" + properties + ")");
                    return dao.delete(connection, id) == 1;
                }
            });
        } catch (SQLException ex) { throw new SectorException(ex.getMessage(), ex); }
    }
}
