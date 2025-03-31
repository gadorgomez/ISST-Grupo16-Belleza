    package es.dit.isst.glowapp.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Servicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    private TipoServicio tipo;

    private Double precio;

    @ManyToOne
    @JoinColumn(name = "negocio_id")
    private Negocio negocio;

    public enum TipoServicio {
        MANICURA_PEDICURA,
        PELUQUERIA,
        MASAJES,
        MAQUILLAJE,
        TRATAMIENTOS
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }
    public TipoServicio getTipo() { return tipo; }
    public void setTipo(TipoServicio tipo) { this.tipo = tipo; }
    public Negocio getNegocio() { return negocio; }
    public void setNegocio(Negocio negocio) { this.negocio = negocio; }
}

