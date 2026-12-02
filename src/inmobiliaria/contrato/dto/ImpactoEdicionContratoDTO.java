package inmobiliaria.contrato.dto;

public final class ImpactoEdicionContratoDTO {
    private final int cantidadImportesHistoricos;
    private final int cantidadComprobantes;

    public ImpactoEdicionContratoDTO(int cantidadImportesHistoricos, int cantidadComprobantes) {
        this.cantidadImportesHistoricos = cantidadImportesHistoricos;
        this.cantidadComprobantes = cantidadComprobantes;
    }

    public int getCantidadImportesHistoricos() { return cantidadImportesHistoricos; }
    public int getCantidadComprobantes() { return cantidadComprobantes; }
    public boolean tieneHistoriaContable() {
        return cantidadImportesHistoricos > 0 || cantidadComprobantes > 0;
    }
}
