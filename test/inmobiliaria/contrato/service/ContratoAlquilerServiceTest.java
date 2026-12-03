package inmobiliaria.contrato.service;

import inmobiliaria.contrato.dao.ContratoAlquilerDAO;
import inmobiliaria.contrato.dto.ContratoAlquilerActualizarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerEdicionDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerGuardarDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerIdentidadDTO;
import inmobiliaria.contrato.dto.ContratoAlquilerPersistidoDTO;
import inmobiliaria.contrato.dto.ImpactoEdicionContratoDTO;
import inmobiliaria.contrato.dto.PersonaContratoDTO;
import inmobiliaria.contrato.dto.PreparacionAltaContratoDTO;
import inmobiliaria.infraestructura.jdbc.ConnectionProvider;
import inmobiliaria.infraestructura.jdbc.JdbcTransactionManager;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Pruebas unitarias sin BD ni dependencias externas. */
public final class ContratoAlquilerServiceTest {

    public static void main(String[] args) throws Exception {
        createsAllRelationsInOneTransaction();
        rollsBackWhenADetailFails();
        rejectsInvalidAccountingDataBeforeOpeningTransaction();
        dtoDefensivelyCopiesLists();
        keepsInternalIdSeparateFromBusinessNumber();
        loadsCompleteEditByBusinessNumber();
        preparesCreateDefaultsAndChecksNumber();
        updatesContractRelationsAtomically();
        rejectsPersonWithTwoRolesBeforeOpeningTransaction();
        rejectsHistoricalStartDateChange();
        System.out.println("ContratoAlquilerServiceTest: OK");
    }

    private static void updatesContractRelationsAtomically() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        service(dao, connection).actualizar(validUpdate(LocalDate.of(2026, 1, 1)));
        assertTrue(connection.committed, "edicion debe confirmar");
        assertEquals(Arrays.asList("findForUpdate", "impact", "otherActive", "update",
                "deleteGarantes", "garante:3", "garante:4", "deleteAdicionales",
                "adicional:5", "inmueble"),
                dao.calls, "orden de edicion");
    }

    private static void rejectsPersonWithTwoRolesBeforeOpeningTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        ContratoAlquilerActualizarDTO invalid = new ContratoAlquilerActualizarDTO(
                77, "Vigente", 10, new BigDecimal("1000.25"), new BigDecimal("1.25"),
                new BigDecimal("10.00"), 6, new BigDecimal("5.00"),
                new BigDecimal("500.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1), "obs", 1, 1, 2,
                Arrays.asList(3, 5), Collections.singletonList(5));
        try {
            service(new DaoSpy(false), connection).actualizar(invalid);
            throw new AssertionError("Se esperaba rechazo de roles cruzados");
        } catch (ContratoAlquilerException expected) {
            assertFalse(connection.requested, "roles invalidos no deben abrir conexion");
        }
    }

    private static void rejectsHistoricalStartDateChange() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        try {
            service(dao, connection).actualizar(validUpdate(LocalDate.of(2026, 2, 1)));
            throw new AssertionError("Se esperaba rechazo por historia contable");
        } catch (ContratoAlquilerException expected) {
            assertTrue(connection.rolledBack, "cambio historico debe revertir");
            assertFalse(dao.calls.contains("update"), "no debe actualizar historia");
        }
    }

    private static ContratoAlquilerActualizarDTO validUpdate(LocalDate start) {
        return new ContratoAlquilerActualizarDTO(77, "Vigente", 10,
                new BigDecimal("1000.25"), new BigDecimal("1.25"),
                new BigDecimal("10.00"), 6, new BigDecimal("5.00"),
                new BigDecimal("500.00"), start, LocalDate.of(2027, 1, 1),
                "obs", 1, 1, 2, Arrays.asList(3, 4), Collections.singletonList(5));
    }

    private static void keepsInternalIdSeparateFromBusinessNumber() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        ContratoAlquilerIdentidadDTO byNumber = service(dao, connection).buscarIdentidadPorNumero(900);
        assertEquals(77, byNumber.getIdContrato(), "PK interna");
        assertEquals(900, byNumber.getNumeroContrato(), "numero comercial");
        assertEquals("findNumero:900", dao.calls.get(0), "consulta explicita por numero");
    }

    private static void loadsCompleteEditByBusinessNumber() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        ContratoAlquilerEdicionDTO edit =
                service(dao, connection).obtenerEdicionPorNumero(900);
        assertEquals(77, edit.getIdContrato(), "PK de edicion");
        assertEquals(new BigDecimal("1000.25"), edit.getMontoInicial(), "importe exacto");
        assertEquals(1, edit.getGarantes().size(), "garantes cargados");
        assertEquals(1, edit.getInquilinosAdicionales().size(), "adicionales cargados");
        assertEquals(Arrays.asList("findNumero:900", "findEdit:77"), dao.calls,
                "lectura completa en una transaccion");
        assertTrue(connection.committed, "lectura debe confirmar");
    }

    private static void preparesCreateDefaultsAndChecksNumber() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        ContratoAlquilerService service = service(dao, connection);
        PreparacionAltaContratoDTO defaults = service.prepararAlta(1);
        assertEquals(new BigDecimal("850.75"), defaults.getValorAlquiler(),
                "valor de alquiler sugerido");
        assertEquals(901, defaults.getProximoNumeroSugerido(), "numero sugerido");
        assertFalse(service.existeNumero(901), "numero disponible");
        assertEquals(Arrays.asList("defaults:1", "exists"), dao.calls,
                "consultas preparacion alta");
    }

    private static void createsAllRelationsInOneTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        DaoSpy dao = new DaoSpy(false);
        ContratoAlquilerService service = service(dao, connection);
        int id = service.crear(validContract());

        assertEquals(77, id, "id retornado");
        assertTrue(connection.committed, "debe confirmar");
        assertFalse(connection.rolledBack, "no debe revertir");
        assertEquals(Arrays.asList("lock", "exists", "insert", "inmueble:1000.25", "garante:3",
                "garante:4", "adicional:5", "importe"), dao.calls, "orden DAO");
    }

    private static void rollsBackWhenADetailFails() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        ContratoAlquilerService service = service(new DaoSpy(true), connection);
        try {
            service.crear(validContract());
            throw new AssertionError("Se esperaba ContratoAlquilerException");
        } catch (ContratoAlquilerException expected) {
            assertTrue(connection.rolledBack, "debe revertir ante un detalle fallido");
            assertFalse(connection.committed, "no debe confirmar ante un detalle fallido");
        }
    }

    private static void rejectsInvalidAccountingDataBeforeOpeningTransaction() throws Exception {
        ConnectionSpy connection = new ConnectionSpy();
        ContratoAlquilerGuardarDTO invalid = contract(new BigDecimal("-0.01"), Arrays.asList(3, 4));
        try {
            service(new DaoSpy(false), connection).crear(invalid);
            throw new AssertionError("Se esperaba validacion de importe");
        } catch (ContratoAlquilerException expected) {
            assertFalse(connection.requested, "no debe abrir transaccion con datos invalidos");
        }
    }

    private static void dtoDefensivelyCopiesLists() {
        List<Integer> guarantors = new ArrayList<Integer>(Arrays.asList(3, 4));
        ContratoAlquilerGuardarDTO dto = contract(new BigDecimal("1000.25"), guarantors);
        guarantors.clear();
        assertEquals(2, dto.getIdsGarantes().size(), "copia defensiva");
        try {
            dto.getIdsGarantes().add(9);
            throw new AssertionError("La lista del DTO debe ser inmutable");
        } catch (UnsupportedOperationException expected) {
            // esperado
        }
    }

    private static ContratoAlquilerService service(DaoSpy dao, final ConnectionSpy spy) {
        ConnectionProvider provider = new ConnectionProvider() {
            @Override public Connection getConnection() {
                spy.requested = true;
                return spy.proxy();
            }
            @Override public boolean closeAfterUse() { return false; }
        };
        return new ContratoAlquilerService(dao, new JdbcTransactionManager(provider));
    }

    private static ContratoAlquilerGuardarDTO validContract() {
        return contract(new BigDecimal("1000.25"), Arrays.asList(3, 4));
    }

    private static ContratoAlquilerGuardarDTO contract(BigDecimal amount, List<Integer> guarantors) {
        return new ContratoAlquilerGuardarDTO(10, "obs", "Vigente", 10, amount,
                new BigDecimal("1.25"), new BigDecimal("10.00"), 6,
                new BigDecimal("5.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1), 1, 2, new BigDecimal("500.00"),
                LocalDate.of(2026, 1, 1), 1, 1, guarantors,
                Collections.singletonList(5));
    }

    private static final class DaoSpy implements ContratoAlquilerDAO {
        private final boolean failOnImporte;
        private final List<String> calls = new ArrayList<String>();
        DaoSpy(boolean failOnImporte) { this.failOnImporte = failOnImporte; }
        @Override public void lockForCreate(Connection c) { calls.add("lock"); }
        @Override public boolean existsByNumero(Connection c, int n) { calls.add("exists"); return false; }
        @Override public PreparacionAltaContratoDTO findCreateDefaults(Connection c, int property) {
            calls.add("defaults:" + property);
            return new PreparacionAltaContratoDTO(new BigDecimal("850.75"), 901);
        }
        @Override public ContratoAlquilerIdentidadDTO findIdentityById(Connection c, int id) {
            calls.add("findId:" + id); return new ContratoAlquilerIdentidadDTO(id, 900);
        }
        @Override public ContratoAlquilerIdentidadDTO findIdentityByNumero(Connection c, int number) {
            calls.add("findNumero:" + number); return new ContratoAlquilerIdentidadDTO(77, number);
        }
        @Override public ContratoAlquilerEdicionDTO findEditById(Connection c, int id) {
            calls.add("findEdit:" + id);
            return new ContratoAlquilerEdicionDTO(id, 900, "obs", "Vigente", 10,
                    new BigDecimal("1000.25"), new BigDecimal("1.25"),
                    new BigDecimal("10.00"), 6, new BigDecimal("5.00"),
                    new BigDecimal("500.00"), LocalDate.of(2026, 1, 1),
                    LocalDate.of(2027, 1, 1), 1, "Casa", "Calle 1",
                    new PersonaContratoDTO(2, "Titular"), 1, 1,
                    Collections.singletonList(new PersonaContratoDTO(3, "Garante")),
                    Collections.singletonList(new PersonaContratoDTO(5, "Adicional")));
        }
        @Override public ContratoAlquilerPersistidoDTO findForUpdate(Connection c, int id) {
            calls.add("findForUpdate");
            return new ContratoAlquilerPersistidoDTO(id, 1, "Vigente",
                    LocalDate.of(2026, 1, 1), new BigDecimal("1000.25"));
        }
        @Override public ImpactoEdicionContratoDTO findEditImpact(Connection c, int id) {
            calls.add("impact"); return new ImpactoEdicionContratoDTO(1, 2);
        }
        @Override public boolean existsOtherActiveContract(Connection c, int property, int id) {
            calls.add("otherActive"); return false;
        }
        @Override public void update(Connection c, ContratoAlquilerActualizarDTO dto) { calls.add("update"); }
        @Override public void deleteGarantes(Connection c, int id) { calls.add("deleteGarantes"); }
        @Override public void deleteInquilinosAdicionales(Connection c, int id) { calls.add("deleteAdicionales"); }
        @Override public int insert(Connection c, ContratoAlquilerGuardarDTO d) { calls.add("insert"); return 77; }
        @Override public void updateInmuebleParaAlta(Connection c, ContratoAlquilerGuardarDTO d) {
            calls.add("inmueble:" + d.getMontoInicial());
        }
        @Override public void updateEstadoInmueble(Connection c, int id, String e) { calls.add("inmueble"); }
        @Override public void insertGarante(Connection c, int id, int person) { calls.add("garante:" + person); }
        @Override public void insertInquilinoAdicional(Connection c, int id, int person) { calls.add("adicional:" + person); }
        @Override public void insertImporteInicial(Connection c, int id, ContratoAlquilerGuardarDTO d) throws SQLException {
            calls.add("importe");
            if (failOnImporte) throw new SQLException("fallo simulado");
        }
    }

    private static final class ConnectionSpy implements InvocationHandler {
        boolean autoCommit = true;
        boolean committed;
        boolean rolledBack;
        boolean requested;
        Connection proxy() {
            return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class}, this);
        }
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("getAutoCommit".equals(name)) return autoCommit;
            if ("setAutoCommit".equals(name)) { autoCommit = ((Boolean) args[0]).booleanValue(); return null; }
            if ("commit".equals(name)) { committed = true; return null; }
            if ("rollback".equals(name)) { rolledBack = true; return null; }
            if ("isClosed".equals(name)) return false;
            if ("close".equals(name)) return null;
            if ("toString".equals(name)) return "ConnectionSpy";
            throw new UnsupportedOperationException(name);
        }
    }

    private static void assertTrue(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    private static void assertFalse(boolean value, String message) { assertTrue(!value, message); }
    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": esperado=" + expected + ", actual=" + actual);
        }
    }
}
