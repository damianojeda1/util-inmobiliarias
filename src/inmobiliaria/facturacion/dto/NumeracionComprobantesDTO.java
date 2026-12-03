package inmobiliaria.facturacion.dto;

public final class NumeracionComprobantesDTO {
    private final int reciboAlquiler;
    private final int reciboGeneral;
    private final int liquidacion;

    public NumeracionComprobantesDTO(int reciboAlquiler, int reciboGeneral,
            int liquidacion) {
        this.reciboAlquiler = reciboAlquiler;
        this.reciboGeneral = reciboGeneral;
        this.liquidacion = liquidacion;
    }

    public int getReciboAlquiler() { return reciboAlquiler; }
    public int getReciboGeneral() { return reciboGeneral; }
    public int getLiquidacion() { return liquidacion; }
}
