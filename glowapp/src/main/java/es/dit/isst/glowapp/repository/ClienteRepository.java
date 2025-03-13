package es.upm.dit.isst.glowapp.repository;

import org.springframework.data.repository.CrudRepository;
import es.upm.dit.isst.glowapp.model.Cliente;

public interface ClienteRepository extends CrudRepository<Cliente, Integer> {
}
