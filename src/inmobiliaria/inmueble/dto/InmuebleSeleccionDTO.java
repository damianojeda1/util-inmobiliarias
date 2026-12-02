package inmobiliaria.inmueble.dto;

public final class InmuebleSeleccionDTO {
    private final int id;
    private final String direccion;
    private final String tipo;
    private final String piso;
    private final String departamento;

    public InmuebleSeleccionDTO(int id, String direccion, String tipo,
            String piso, String departamento) {
        this.id = id;
        this.direccion = direccion;
        this.tipo = tipo;
        this.piso = piso;
        this.departamento = departamento;
    }

    public int getId() { return id; }
    public String getDireccion() { return direccion; }
    public String getTipo() { return tipo; }
    public String getPiso() { return piso; }
    public String getDepartamento() { return departamento; }

    public String getDireccionPresentacion() {
        return "Departamento".equals(tipo)
                ? direccion + " Piso:" + piso + "-" + departamento
                : direccion;
    }
}
