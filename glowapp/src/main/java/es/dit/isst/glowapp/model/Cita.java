package es.upm.dit.isst.reservasbelleza.model;

import java.util.Objects;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import java.sql.Date;

@Entity
public class Cita {
    @Id 
    @GeneratedValue(strategy=GenerationType.AUTO)
    private Integer id;
    
    @Future 
    private Date fecha;
    
    private String estado; // Confirmada, Cancelada, Pendiente
    
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="ClienteID", referencedColumnName="ID")
    private Cliente cliente;

    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="NegocioID", referencedColumnName="ID")
    private Negocio negocio;
    
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="ServicioID", referencedColumnName="ID")
    private Servicio servicio;
    
    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Negocio getNegocio() { return negocio; }
    public void setNegocio(Negocio negocio) { this.negocio = negocio; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }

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
