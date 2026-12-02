package inmobiliaria.usuario.dao;

import inmobiliaria.usuario.dto.PersonalUsuarioDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface PersonalUsuarioDAO {
    List<PersonalUsuarioDTO> findActiveStaff(Connection connection)throws SQLException;
    PersonalUsuarioDTO findActiveStaffByPersonId(Connection connection,int personId)throws SQLException;
    boolean hasAdministrationRole(Connection connection,int personId)throws SQLException;
}
