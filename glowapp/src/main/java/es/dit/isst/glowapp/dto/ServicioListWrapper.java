package es.dit.isst.glowapp.dto;

import java.util.List;

import es.dit.isst.glowapp.model.Servicio;

public class ServicioListWrapper {
    private List<Servicio> servicios;

    public List<Servicio> getServicios() {
        return servicios;
    }

    public void setServicios(List<Servicio> servicios) {
        this.servicios = servicios;
    }
}