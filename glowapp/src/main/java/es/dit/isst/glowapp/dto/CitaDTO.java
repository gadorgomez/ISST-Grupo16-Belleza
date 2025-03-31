package es.dit.isst.glowapp.dto;

public class CitaDTO {
    private String clienteNombre;
    private String servicioNombre;
    private String fecha;
    private Integer hora;

    public CitaDTO(String clienteNombre, String servicioNombre, String fecha, Integer hora) {
        this.clienteNombre = clienteNombre;
        this.servicioNombre = servicioNombre;
        this.fecha = fecha;
        this.hora = hora;
    }

    // Getters y setters
    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getServicioNombre() {
        return servicioNombre;
    }

    public void setServicioNombre(String servicioNombre) {
        this.servicioNombre = servicioNombre;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public Integer getHora() {
        return hora;
    }

    public void setHora(Integer hora) {
        this.hora = hora;
    }
}
