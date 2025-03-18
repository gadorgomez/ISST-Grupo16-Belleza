package repository;

import org.springframework.data.repository.CrudRepository;

import model.Cliente;

public interface ClienteRepository extends CrudRepository<Cliente, Integer> {
}
