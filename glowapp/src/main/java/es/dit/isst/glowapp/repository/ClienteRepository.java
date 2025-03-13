package es.dit.isst.glowapp.repository;

import org.springframework.data.repository.CrudRepository;
import es.dit.isst.glowapp.model.Cliente;

public interface ClienteRepository extends CrudRepository<Cliente, Integer> {
}
