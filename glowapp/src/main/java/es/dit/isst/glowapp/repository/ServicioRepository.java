package es.dit.isst.glowapp.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.model.Servicio.TipoServicio;


public interface ServicioRepository extends CrudRepository<Servicio, Integer> {
    List<Servicio> findByTipo(TipoServicio tipo); 
    List<Servicio> findByNegocioId(Integer negocioId);
}
