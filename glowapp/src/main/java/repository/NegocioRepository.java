package repository;

import org.springframework.data.repository.CrudRepository;

import model.Negocio;

public interface NegocioRepository extends CrudRepository<Negocio, Integer> {
}
