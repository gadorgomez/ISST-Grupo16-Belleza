package es.upm.dit.isst.glowapp.repository;

import org.springframework.data.repository.CrudRepository;
import es.upm.dit.isst.glowapp.model.Negocio;

public interface NegocioRepository extends CrudRepository<Negocio, Integer> {
}
