/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Datos;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;

/**
 *
 * @author Damian
 */
public class Procedimientos {    
    private static final inmobiliaria.inmueble.service.SectorService SECTOR_SERVICE =
            new inmobiliaria.inmueble.service.SectorService(
                    new inmobiliaria.inmueble.dao.jdbc.JdbcSectorDAO(),
                    new inmobiliaria.infraestructura.jdbc.JdbcTransactionManager(
                            new inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider()));
    private static final inmobiliaria.geografia.service.GeografiaService GEOGRAFIA_SERVICE =
            new inmobiliaria.geografia.service.GeografiaService(
                    new inmobiliaria.geografia.dao.jdbc.JdbcGeografiaDAO(),
                    new inmobiliaria.infraestructura.jdbc.JdbcTransactionManager(
                            new inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider()));
    private static final inmobiliaria.persona.service.SelectorPersonaService SELECTOR_PERSONA_SERVICE =
            new inmobiliaria.persona.service.SelectorPersonaService(
                    new inmobiliaria.persona.dao.jdbc.JdbcSelectorPersonaDAO(),
                    new inmobiliaria.infraestructura.jdbc.JdbcTransactionManager(
                            new inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider()));
        //Funciones de inicializacion
    public static int obtenerUltimo(String campo, String tabla){
        int ultimoId = -1;
        String consultaUltimo = "select MAX("+campo+") from inmobiliaria."+tabla+";";
        java.sql.ResultSet ultimo = ProcedimientosSQL.SqlMetodo.runQuery(consultaUltimo);
        try {
            while (ultimo.next()){
                ultimoId = ultimo.getInt(1);
            }
        }
        catch  (java.sql.SQLException ex){
            System.out.println("ex : "+ex.toString());
            Datos.Procedimientos.escribirEnLog("Error obtener ultimo \n"+ex.toString());
        }
        return ultimoId;
    }    
    
    public static int obtenerPrimero(String campo, String tabla){
        int ultimoId = -1;
        String consultaUltimo = "select MIN("+campo+") from inmobiliaria."+tabla+";";
        java.sql.ResultSet ultimo = ProcedimientosSQL.SqlMetodo.runQuery(consultaUltimo);
        try {
            if (ultimo.next()){
                ultimoId = ultimo.getInt(1);
            }
        }
        catch  (java.sql.SQLException ex){
            System.out.println("ex : "+ex.toString());
            Datos.Procedimientos.escribirEnLog("Error obtenerPrimero \n"+ex.toString());
        }
        return ultimoId;
    }
    
    public static boolean isNumber(String string) {
        try {
            Float.parseFloat(string);
        } catch (Exception e) {
            Datos.Procedimientos.escribirEnLog("Error en linea 59 en isNumber de la Procedimientos: "+e.toString());
            return false;
        }
        return true;
    }  
    
    public static float Redondear(float numero,int digitos) {
        int cifras=(int) Math.pow(10,digitos);
        return Float.parseFloat(Double.toString(Math.rint(numero*cifras)/cifras));
    }; 
    
    public static double Redondear(double numero,int digitos) {
        int cifras=(int) Math.pow(10,digitos);
        return Math.rint(numero*cifras)/cifras;
    }; 
    
    public static String truncar(Float numero){
        return String.format("%1$.2f",numero).replace(',', '.');
    }
    
    public static int perteneceATabla(Object elem, javax.swing.JTable tbl, int columna){
        for (int i=0; i<tbl.getRowCount(); i++){
            if (tbl.getValueAt(i, columna).equals(elem))
                return i;
        }
        return -1;
    }
    
    public static String remplazarCaracter(String palabra){
      return palabra.replaceAll("\'", "''");
    }
    
    public static String completaConCero(String palabra, int Cantidad){
        for (int i = palabra.length(); i < Cantidad; i++)
            palabra = "0"+palabra;
        return palabra;
    }
    
    public static String unificarCifra(float numero, int cantidad){
        String cifra = Float.toString(numero);
        String parteDecimal = cifra.substring(cifra.indexOf("."), cifra.length());
        if (parteDecimal.length() == 2)
            cifra = cifra+"0";
        String cifrafinal= cifra.replace(".", "");
        cifrafinal= completaConCero(cifrafinal,cantidad);
        return cifrafinal;
    }
    
    public static String completaConEspacios(String palabra, int tamaño, String posicion){
        if (palabra.length()>tamaño)
            return palabra.substring(0, tamaño);
        else{
            if (posicion.equals("Derecha"))
                for (int i = palabra.length(); i < tamaño; i++)
                    palabra = palabra+" ";
            else
                for (int i = palabra.length(); i < tamaño; i++)
                    palabra = palabra+" ";
        }
        return palabra;
    }
    
    public static void escribirEnLog(String mensaje) {
        if (Boolean.getBoolean("util.inmobiliaria.debug")) {
            System.err.println(mensaje);
        }
        try (FileWriter fichero = new FileWriter(System.getProperty("user.dir") + "/logExep.txt", true)) {
            fichero.write(mensaje + System.lineSeparator());
        } catch (IOException ex) {
            System.err.println("No se pudo escribir en logExep.txt: " + ex.getMessage());
        }
    }

    public static void escribirEnLog(String mensaje, Throwable error) {
        StringWriter detalle = new StringWriter();
        error.printStackTrace(new PrintWriter(detalle));
        escribirEnLog(mensaje + System.lineSeparator() + detalle);
    }
    
    public static void llenarCBAlicuota(javax.swing.JComboBox cbA){
        cbA.removeAllItems();
        cbA.addItem("21.0");
        cbA.addItem("10.5");
    } 
    
    public static void llenarCBSector(javax.swing.JComboBox cbCat){
        cbCat.removeAllItems();
        try {
            for (inmobiliaria.inmueble.dto.SectorDTO sector : SECTOR_SERVICE.listar()) {
                cbCat.addItem(new Objetos.Tripla(
                        sector.getId(), null, sector.getNombre()));
            }
        } catch (inmobiliaria.inmueble.service.SectorException ex) {
            Datos.Procedimientos.escribirEnLog(ex.toString());
        }            
    }    
    
    public static void llenarCBPersona(javax.swing.JComboBox cbProv, String tipo){
        cbProv.removeAllItems();
        try {
            for(inmobiliaria.persona.dto.PersonaSeleccionDTO persona:
                    SELECTOR_PERSONA_SERVICE.listarTodosDelTipo(tipo))
                cbProv.addItem(new Objetos.Tripla(persona.getId(),null,persona.getNombre()));
        } catch (inmobiliaria.persona.service.SelectorPersonaException ex) {
            Datos.Procedimientos.escribirEnLog(ex.toString());
        }            
    }    
    
    public static Objetos.Tripla obtenerLocDeId(int idLoc){
        try {
            inmobiliaria.geografia.dto.GeografiaItemDTO item=GEOGRAFIA_SERVICE.buscarLocalidad(idLoc);
            return item==null?null:new Objetos.Tripla(item.getId(),"",item.getNombre());
        } catch (inmobiliaria.geografia.service.GeografiaException ex) {
            Datos.Procedimientos.escribirEnLog(ex.toString());
        }       
        return null;
    }
    
    public static Objetos.Tripla obtenerProvDeId(int idLoc){
        try {
            inmobiliaria.geografia.dto.GeografiaItemDTO item=GEOGRAFIA_SERVICE.buscarProvinciaDeLocalidad(idLoc);
            return item==null?null:new Objetos.Tripla(item.getId(),"",item.getNombre());
        } catch (inmobiliaria.geografia.service.GeografiaException ex) {
            Datos.Procedimientos.escribirEnLog(ex.toString());
        }       
        return null;
    }
    
    public static void llenarCBProvincia(javax.swing.JComboBox cbProvincia){
        cbProvincia.removeAllItems();
        try {
            for(inmobiliaria.geografia.dto.GeografiaItemDTO item:GEOGRAFIA_SERVICE.listarProvincias())
                cbProvincia.addItem(new Objetos.Tripla(item.getId(),null,item.getNombre()));
        } catch (inmobiliaria.geografia.service.GeografiaException ex) {
            Datos.Procedimientos.escribirEnLog(ex.toString());
        }            
    }    
    
    public static void llenarCBLocalidad(javax.swing.JComboBox cbLocalidad, int codigoProvincia){
        cbLocalidad.removeAllItems();
        try {
            for(inmobiliaria.geografia.dto.GeografiaItemDTO item:GEOGRAFIA_SERVICE.listarLocalidades(codigoProvincia))
                cbLocalidad.addItem(new Objetos.Tripla(item.getId(),null,item.getNombre()));
        } catch (inmobiliaria.geografia.service.GeografiaException ex) {
            Datos.Procedimientos.escribirEnLog(ex.toString());
        }          
    }    

    public static void seleccionarRioCuarto(javax.swing.JComboBox<?> provincias,
            javax.swing.JComboBox<?> localidades) {
        if (seleccionarPorNombre(provincias, "Córdoba", "Cordoba")) {
            seleccionarPorNombre(localidades, "Río Cuarto", "Rio Cuarto");
        }
    }

    private static boolean seleccionarPorNombre(javax.swing.JComboBox<?> combo, String nombre,
            String nombreSinTilde) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            String opcion = combo.getItemAt(i).toString().trim();
            if (nombre.equalsIgnoreCase(opcion) || nombreSinTilde.equalsIgnoreCase(opcion)) {
                combo.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }

}
