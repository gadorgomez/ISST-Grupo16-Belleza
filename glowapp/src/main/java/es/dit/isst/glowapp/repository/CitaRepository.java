package es.upm.dit.isst.glowapp.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;

import es.upm.dit.isst.glowapp.model.Cita;
import es.upm.dit.isst.glowapp.model.Cliente;
import es.upm.dit.isst.glowapp.model.Negocio;

public interface CitaRepository extends CrudRepository<Cita, Integer> {
    List<Cita> findByCliente(Cliente cliente);
    List<Cita> findByNegocio(Negocio negocio);
    List<Cita> findByFecha(String fecha);
}
