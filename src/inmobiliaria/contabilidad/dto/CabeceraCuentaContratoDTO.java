package inmobiliaria.contabilidad.dto;

public final class CabeceraCuentaContratoDTO {
    private final String tipoInmueble;
    private final String direccion;
    private final String propietario;
    private final String tipoDocumentoPropietario;
    private final String numeroDocumentoPropietario;
    private final String telefonoPropietario;
    private final String inquilino;
    private final String numeroDocumentoInquilino;

    public CabeceraCuentaContratoDTO(String tipoInmueble, String direccion, String propietario,
            String tipoDocumentoPropietario, String numeroDocumentoPropietario,
            String telefonoPropietario, String inquilino, String numeroDocumentoInquilino) {
        this.tipoInmueble = tipoInmueble;
        this.direccion = direccion;
        this.propietario = propietario;
        this.tipoDocumentoPropietario = tipoDocumentoPropietario;
        this.numeroDocumentoPropietario = numeroDocumentoPropietario;
        this.telefonoPropietario = telefonoPropietario;
        this.inquilino = inquilino;
        this.numeroDocumentoInquilino = numeroDocumentoInquilino;
    }

    public String getTipoInmueble() { return tipoInmueble; }
    public String getDireccion() { return direccion; }
    public String getPropietario() { return propietario; }
    public String getTipoDocumentoPropietario() { return tipoDocumentoPropietario; }
    public String getNumeroDocumentoPropietario() { return numeroDocumentoPropietario; }
    public String getTelefonoPropietario() { return telefonoPropietario; }
    public String getInquilino() { return inquilino; }
    public String getNumeroDocumentoInquilino() { return numeroDocumentoInquilino; }
}
