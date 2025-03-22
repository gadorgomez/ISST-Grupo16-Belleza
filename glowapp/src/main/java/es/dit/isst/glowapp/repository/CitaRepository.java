package es.dit.isst.glowapp.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;

public interface CitaRepository extends CrudRepository<Cita, Integer> {
    List<Cita> findByCliente(Cliente cliente);
    List<Cita> findByNegocio(Negocio negocio);
    List<Cita> findByFecha(String fecha);
}
