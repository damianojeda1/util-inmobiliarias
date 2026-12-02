package inmobiliaria.contrato.dto;

import java.math.BigDecimal;

public final class PreparacionAltaContratoDTO {
    private final BigDecimal valorAlquiler;
    private final int proximoNumeroSugerido;

    public PreparacionAltaContratoDTO(BigDecimal valorAlquiler, int proximoNumeroSugerido) {
        this.valorAlquiler = valorAlquiler;
        this.proximoNumeroSugerido = proximoNumeroSugerido;
    }

    public BigDecimal getValorAlquiler() { return valorAlquiler; }
    public int getProximoNumeroSugerido() { return proximoNumeroSugerido; }
}
