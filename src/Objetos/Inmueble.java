/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Objetos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Damian
 */
public class Inmueble {
    private static final inmobiliaria.inmueble.service.InmueblePersistenciaService persistenciaService=new inmobiliaria.inmueble.service.InmueblePersistenciaService(new inmobiliaria.inmueble.dao.jdbc.JdbcInmueblePersistenciaDAO(),new inmobiliaria.infraestructura.jdbc.JdbcTransactionManager(new inmobiliaria.infraestructura.jdbc.LegacyConnectionProvider()));
    int id=-1;
    LinkedList<String> tipos;
    String tipoContrato;
    float montoVenta;
    float montoAlquiler;
    boolean luz;
    boolean agua;
    boolean gas;
    boolean cloaca;
    boolean pavimento;
    boolean telefonia;
    float montoEMOS;
    float montoMunicipal;
    float montoExpensas;
    String direccion;
    int idCiudad;
    int sector;
    float dimension;
    int idPropietario;
    String observacion;
    
    boolean disponible=true;
    String estadoActual;

    public Inmueble(){
        
    }
    
    public Inmueble(LinkedList<String> tipos, String tipoContrato, float montoVenta, float montoAlquiler, 
            boolean luz, boolean agua, boolean gas, boolean cloaca, boolean tel, boolean pav, String direccion,
            int idCiudad, int sector, float dimension, int idPropietario,
            float montoEMOS, float montoMunicipal, float montoExpensas) {
        this.tipos = tipos;
        this.tipoContrato = tipoContrato;
        this.montoVenta = montoVenta;
        this.montoAlquiler = montoAlquiler;
        this.luz = luz;
        this.agua = agua;
        this.gas = gas;
        this.cloaca = cloaca;
        pavimento = pav;
        telefonia = tel;
        this.direccion = direccion;
        this.idCiudad = idCiudad;
        this.sector = sector;
        this.dimension = dimension;
        this.idPropietario = idPropietario;
        this.observacion = "";
        this.montoEMOS = montoEMOS;
        this.montoMunicipal = montoMunicipal;
        this.montoExpensas = montoExpensas;
        if (estadoActual==null)
            this.estadoActual = "";
       
    }

    public LinkedList<String> getTipos() {
        return tipos;
    }

    public void setTipos(LinkedList<String> tipos) {
        this.tipos = tipos;
    }

    public String getTipoContrato() {
        return tipoContrato;
    }

    public void setTipoContrato(String tipoContrato) {
        this.tipoContrato = tipoContrato;
    }
    
    

    public float getMontoVenta() {
        return montoVenta;
    }

    public void setMontoVenta(float montoVenta) {
        this.montoVenta = montoVenta;
    }

    public float getMontoAlquiler() {
        return montoAlquiler;
    }

    public void setMontoAlquiler(float montoAlquiler) {
        this.montoAlquiler = montoAlquiler;
    }

    public boolean isLuz() {
        return luz;
    }

    public void setLuz(boolean luz) {
        this.luz = luz;
    }

    public boolean isAgua() {
        return agua;
    }
    
    public void setPavimento(boolean pav) {
        pavimento = pav;
    }

    public boolean isPavimento() {
        return pavimento;
    }
    
    public void setTelefono(boolean tel) {
        telefonia = tel;
    }

    public boolean isTelefono() {
        return telefonia;
    }

    public void setAgua(boolean agua) {
        this.agua = agua;
    }

    public boolean isGas() {
        return gas;
    }

    public void setGas(boolean gas) {
        this.gas = gas;
    }

    public boolean isCloaca() {
        return cloaca;
    }

    public void setCloaca(boolean cloaca) {
        this.cloaca = cloaca;
    }

    public int getIdCiudad() {
        return idCiudad;
    }

    public void setIdCiudad(int idCiudad) {
        this.idCiudad = idCiudad;
    }

    public int getSector() {
        return sector;
    }

    public void setSector(int sector) {
        this.sector = sector;
    }

    public float getDimension() {
        return dimension;
    }

    public void setDimension(float dimension) {
        this.dimension = dimension;
    }

    public int getIdPropietario() {
        return idPropietario;
    }

    public float getMontoEMOS() { return montoEMOS; }
    public float getMontoMunicipal() { return montoMunicipal; }
    public float getMontoExpensas() { return montoExpensas; }

    public void setIdPropietario(int idPropietario) {
        this.idPropietario = idPropietario;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    public void insertarInmueble(){
        try{id=persistenciaService.crear(datosPersistencia());}catch(Exception ex){id=-1;Datos.Procedimientos.escribirEnLog("Error creando inmueble: "+ex);}
    }
    
    public void actualizarDB(){
        try{persistenciaService.actualizarGeneral(datosPersistencia());}catch(Exception ex){Datos.Procedimientos.escribirEnLog("Error actualizando inmueble: "+ex);}
    }
    
    public void acomodarTipos(){
        try{persistenciaService.sincronizarTipos(id,new ArrayList<String>(tipos));}catch(Exception ex){Datos.Procedimientos.escribirEnLog("Error sincronizando tipos: "+ex);}
    }

    private inmobiliaria.inmueble.dto.InmueblePersistenciaDTO datosPersistencia(){return new inmobiliaria.inmueble.dto.InmueblePersistenciaDTO(id,decimal(montoAlquiler),decimal(montoVenta),direccion,observacion,decimal(dimension),sector,tipoContrato,gas,agua,cloaca,telefonia,pavimento,luz,idPropietario,idCiudad,tipoInmueble(),decimal(montoEMOS),decimal(montoExpensas),decimal(montoMunicipal),disponible,estadoActual==null?"":estadoActual,new ArrayList<String>(tipos));}
    private BigDecimal decimal(float valor){return new BigDecimal(Float.toString(valor));}
    
    private boolean pertenece(String item, LinkedList<String> lista){
        for (int i=0; i<lista.size(); i++){
            if (item.equals(lista.get(i))){
                return true;
            }
        }        
        return false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion += observacion+" ";
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    public String getEstadoActual() {
        return estadoActual;
    }

    public void setEstadoActual(String estadoActual) {
        this.estadoActual = estadoActual;
    }

    private String tipoInmueble() {
        String tipo = "";
        for (int i = 0; i < getTipos().size(); i++)
            if (i == getTipos().size() - 1)
                tipo=tipo + getTipos().get(i);
            else
                tipo=tipo + getTipos().get(i) + " - ";
        return tipo;
    }
}
