package inmobiliaria.contrato.dto;

public final class EvaluacionEliminacionContratoDTO {
    private final int id, comprobantes, importes, garantes, inquilinosAdicionales;
    private final String estado;
    public EvaluacionEliminacionContratoDTO(int id,String estado,int comprobantes,int importes,int garantes,int adicionales){
        this.id=id;this.estado=estado;this.comprobantes=comprobantes;this.importes=importes;this.garantes=garantes;this.inquilinosAdicionales=adicionales;
    }
    public boolean existe(){return id>0;}public int getId(){return id;}public String getEstado(){return estado;}
    public int getComprobantes(){return comprobantes;}public int getImportes(){return importes;}
    public int getGarantes(){return garantes;}public int getInquilinosAdicionales(){return inquilinosAdicionales;}
    public boolean tieneHistoriaAlquiler(){return comprobantes>0||importes>0;}
    public boolean esVentaRealizada(){return "Realizado".equalsIgnoreCase(estado==null?"":estado.trim());}
}
