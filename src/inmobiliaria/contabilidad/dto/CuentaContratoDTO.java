package inmobiliaria.contabilidad.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CuentaContratoDTO {
    private final CabeceraCuentaContratoDTO cabecera;
    private final List<MovimientoContratoDTO> movimientos;

    public CuentaContratoDTO(CabeceraCuentaContratoDTO cabecera,
            List<MovimientoContratoDTO> movimientos) {
        this.cabecera = cabecera;
        this.movimientos = Collections.unmodifiableList(
                new ArrayList<MovimientoContratoDTO>(movimientos));
    }

    public CabeceraCuentaContratoDTO getCabecera() { return cabecera; }
    public List<MovimientoContratoDTO> getMovimientos() { return movimientos; }
}
