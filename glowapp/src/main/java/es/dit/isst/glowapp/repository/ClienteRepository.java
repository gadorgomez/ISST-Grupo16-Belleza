package es.dit.isst.glowapp.repository;

import org.springframework.data.repository.CrudRepository;

import es.dit.isst.glowapp.model.Cliente;

import java.util.List;
//import org.springframework.stereotype.Repository;


public interface ClienteRepository extends CrudRepository<Cliente, Integer> {

    // Buscar cliente por email
    Cliente findByEmail(String email);

    // Puedes añadir otros métodos si quieres buscar por otros campos
    List<Cliente> findByNombre(String nombre);

}
