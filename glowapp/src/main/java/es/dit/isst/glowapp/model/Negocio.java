package es.upm.dit.isst.reservasbelleza.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Negocio {
    @Id
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Integer id;
    private String nombre;
    private String direccion;
    private String telefono;

    @OneToMany(mappedBy="negocio", cascade=CascadeType.ALL)
    private List<Servicio> servicios;
    
    @OneToMany(mappedBy="negocio", cascade=CascadeType.ALL)
    private List<Cita> citas;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public List<Servicio> getServicios() { return servicios; }
    public void setServicios(List<Servicio> servicios) { this.servicios = servicios; }
    public List<Cita> getCitas() { return citas; }
    public void setCitas(List<Cita> citas) { this.citas = citas; }
}
