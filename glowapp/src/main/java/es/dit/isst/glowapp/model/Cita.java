package es.dit.isst.glowapp.model;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Future;


@Entity
public class Cita {
    @Id 
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Integer id;
    
    @Future 
    private String fecha;
    
    private String estado; // Confirmada, Cancelada, Pendiente

    private Integer hora; // Hora de la cita

    private Integer puntuacion; // valores del 1 al 5

    private Boolean valorada = false; // para saber si ya se valoró o no
    
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="ClienteID", referencedColumnName="ID")
    @JsonIgnore
    private Cliente cliente;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="NegocioID", referencedColumnName="ID")
    @JsonIgnore
    private Negocio negocio;
    
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="ServicioID", referencedColumnName="ID")
    @JsonIgnore
    private Servicio servicio;
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Negocio getNegocio() { return negocio; }
    public void setNegocio(Negocio negocio) { this.negocio = negocio; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }
    public Integer getPuntuacion() { return puntuacion; }
    public void setPuntuacion(Integer puntuacion) { this.puntuacion = puntuacion; }
    public Boolean getValorada() { return valorada; }
    public void setValorada(Boolean valorada) { this.valorada = valorada; }
    public Integer getHora() { return hora; }
    public void setHora(Integer hora) { this.hora = hora; }


    @Override
    public int hashCode() { return Objects.hash(id, fecha, estado, cliente, negocio, servicio); }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Cita cita = (Cita) obj;
        return Objects.equals(id, cita.id) && Objects.equals(fecha, cita.fecha) &&
               Objects.equals(estado, cita.estado) && Objects.equals(cliente, cita.cliente) &&
               Objects.equals(negocio, cita.negocio) && Objects.equals(servicio, cita.servicio);
    }
}
