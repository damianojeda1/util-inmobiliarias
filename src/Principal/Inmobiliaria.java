package Principal;

import Datos.Instancias;
import ProcedimientosSQL.Conexion;
import java.io.IOException;
import java.util.Calendar;


public class Inmobiliaria {

    
    public static void main(String[] args) {
        boolean comprobar = args.length == 1 && "--comprobar-conexion".equals(args[0]);
        ConfiguracionConexion configuracion;
        try {
            configuracion = ConfiguracionConexion.cargar();
        } catch (IOException ex) {
            informarErrorConexion(comprobar, ex.getMessage());
            return;
        }
        if (configuracion != null) {
            Conexion conexion = Conexion.conConfiguracion(configuracion.url, configuracion.usuario,
                    configuracion.clave);
            if (!conexion.conected) {
                informarErrorConexion(comprobar, "No se pudo conectar a la base configurada para esta instalación.");
                return;
            }
            if (comprobar) {
                System.out.println("Conexion JDBC verificada.");
                System.exit(0);
            }
            mostrarLogin();
            return;
        }
        if (comprobar) {
            System.exit(1);
        }

        String clave = System.getenv("UTIL_INMOBILIARIA_DB_PASSWORD");
        if (clave == null) {
            javax.swing.JPasswordField campoClave = new javax.swing.JPasswordField(20);
            if (javax.swing.JOptionPane.showConfirmDialog(null, campoClave,
                    "Clave de PostgreSQL para la conexion anterior",
                    javax.swing.JOptionPane.OK_CANCEL_OPTION) != javax.swing.JOptionPane.OK_OPTION) {
                return;
            }
            clave = new String(campoClave.getPassword());
        }
        Conexion con = new Conexion("postgres", clave, "inmobiliaria");
        if (con.conected){
            mostrarLogin();
        } else {
            System.exit(0);
        }
    }

    private static void informarErrorConexion(boolean comprobar, String mensaje) {
        if (comprobar) {
            System.err.println(mensaje);
        } else {
            javax.swing.JOptionPane.showMessageDialog(null, mensaje);
        }
        System.exit(1);
    }

    private static void mostrarLogin() {
            if (Instancias.getInstance().pantallaLogin == null){
                Instancias.getInstance().pantallaLogin = new PantallaLogin();
            }
            Instancias.getInstance().pantallaLogin.setVisible(true);
            Datos.Procedimientos.escribirEnLog("Inicio sesión "+Calendar.getInstance().getTime().toString());
    }
    
}
