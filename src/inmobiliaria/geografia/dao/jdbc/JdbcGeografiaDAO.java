package inmobiliaria.geografia.dao.jdbc;

import inmobiliaria.geografia.dao.GeografiaDAO;
import inmobiliaria.geografia.dto.GeografiaItemDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcGeografiaDAO implements GeografiaDAO {
    @Override public List<GeografiaItemDTO> findProvincias(Connection c) throws SQLException {
        return list(c, "SELECT id_provincia,nombre_provincia FROM inmobiliaria.provincia ORDER BY nombre_provincia,id_provincia");
    }

    @Override public List<GeografiaItemDTO> findLocalidades(Connection c, int provinciaId) throws SQLException {
        return list(c, "SELECT id_ciudad,nombre_ciudad FROM inmobiliaria.ciudad WHERE id_provincia_ciudad=? ORDER BY nombre_ciudad,id_ciudad", provinciaId);
    }

    @Override public GeografiaItemDTO findLocalidadById(Connection c, int localidadId) throws SQLException {
        return one(c, "SELECT id_ciudad,nombre_ciudad FROM inmobiliaria.ciudad WHERE id_ciudad=?", localidadId);
    }

    @Override public GeografiaItemDTO findProvinciaByLocalidadId(Connection c, int localidadId) throws SQLException {
        return one(c, "SELECT p.id_provincia,p.nombre_provincia FROM inmobiliaria.ciudad ci JOIN inmobiliaria.provincia p ON p.id_provincia=ci.id_provincia_ciudad WHERE ci.id_ciudad=?", localidadId);
    }

    private List<GeografiaItemDTO> list(Connection c, String sql, Integer... values) throws SQLException {
        List<GeografiaItemDTO> result = new ArrayList<GeografiaItemDTO>();
        try (PreparedStatement s = c.prepareStatement(sql)) {
            for (int i=0;i<values.length;i++) s.setInt(i+1, values[i]);
            try (ResultSet r=s.executeQuery()) {
                while (r.next()) result.add(new GeografiaItemDTO(r.getInt(1),r.getString(2)));
            }
        }
        return result;
    }

    private GeografiaItemDTO one(Connection c, String sql, int id) throws SQLException {
        List<GeografiaItemDTO> result=list(c,sql,id);
        return result.isEmpty()?null:result.get(0);
    }
}
