package inmobiliaria.facturacion.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class DatosPreparacionReciboAlquilerDTO {
    private final int idContrato;
    private final String tipoInmueble, direccion, piso, departamento;
    private final String nombreInquilino, documentoInquilino;
    private final BigDecimal importe, recargo, expensas, municipal, emos, saldo;
    private final LocalDate proximoCobro;
    private final int mesesAbonados, mesesTotal;

    public DatosPreparacionReciboAlquilerDTO(int idContrato, String tipoInmueble,
            String direccion, String piso, String departamento, String nombreInquilino,
            String documentoInquilino, BigDecimal importe, BigDecimal recargo,
            BigDecimal expensas, BigDecimal municipal, BigDecimal emos, BigDecimal saldo,
            LocalDate proximoCobro, int mesesAbonados, int mesesTotal) {
        this.idContrato=idContrato; this.tipoInmueble=tipoInmueble;
        this.direccion=direccion; this.piso=piso; this.departamento=departamento;
        this.nombreInquilino=nombreInquilino; this.documentoInquilino=documentoInquilino;
        this.importe=importe; this.recargo=recargo; this.expensas=expensas;
        this.municipal=municipal; this.emos=emos; this.saldo=saldo;
        this.proximoCobro=proximoCobro; this.mesesAbonados=mesesAbonados;
        this.mesesTotal=mesesTotal;
    }
    public int getIdContrato(){return idContrato;} public String getTipoInmueble(){return tipoInmueble;}
    public String getDireccion(){return direccion;} public String getPiso(){return piso;}
    public String getDepartamento(){return departamento;} public String getNombreInquilino(){return nombreInquilino;}
    public String getDocumentoInquilino(){return documentoInquilino;} public BigDecimal getImporte(){return importe;}
    public BigDecimal getRecargo(){return recargo;} public BigDecimal getExpensas(){return expensas;}
    public BigDecimal getMunicipal(){return municipal;} public BigDecimal getEmos(){return emos;}
    public BigDecimal getSaldo(){return saldo;} public LocalDate getProximoCobro(){return proximoCobro;}
    public int getMesesAbonados(){return mesesAbonados;} public int getMesesTotal(){return mesesTotal;}
}
