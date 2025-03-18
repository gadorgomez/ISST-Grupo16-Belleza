package es.dit.isst.glowapp.repository;

import org.springframework.data.repository.CrudRepository;

import es.dit.isst.glowapp.model.Negocio;

public interface NegocioRepository extends CrudRepository<Negocio, Integer> {
}
