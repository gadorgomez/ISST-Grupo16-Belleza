package es.dit.isst.glowapp.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import es.dit.isst.glowapp.model.Servicio;


public interface ServicioRepository extends CrudRepository<Servicio, Integer> {
    List<Servicio> findByNombre(String nombre);
}
