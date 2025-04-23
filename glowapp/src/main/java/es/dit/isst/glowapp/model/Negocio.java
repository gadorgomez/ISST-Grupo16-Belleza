package es.dit.isst.glowapp.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;


@Entity
public class Negocio {
    @Id
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Integer id;
    private String nombre;
    private String direccion;
    private String telefono;
    private String password;
    private String email;
    @Column(length = 10485760) // 10MB
    private String imagen; // URL o nombre del archivo de la imagen
    @Column(length = 500) 
    private String descripcion;

    private String horario;
    private Double rating = 0.0;

    private Double latitud;
    private Double longitud;


    @OneToMany(mappedBy="negocio", cascade=CascadeType.ALL)
    @JsonIgnore
    private List<Servicio> servicios;
    
    @OneToMany(mappedBy="negocio", cascade=CascadeType.ALL)
    @JsonIgnore
    private List<Cita> citas;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public List<Servicio> getServicios() { return servicios; }
    public void setServicios(List<Servicio> servicios) { 
        this.servicios = servicios;
        if (servicios != null) {
            for (Servicio s : servicios) {
                s.setNegocio(this); // Muy importante para mantener la relación bidireccional
            }
        }
    }
    public List<Cita> getCitas() { return citas; }
    public void setCitas(List<Cita> citas) { this.citas = citas; }

    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }   
    public void setLongitud(Double longitud) { this.longitud = longitud;}
}
