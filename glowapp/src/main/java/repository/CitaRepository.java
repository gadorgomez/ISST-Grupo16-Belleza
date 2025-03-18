package repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import model.Cita;
import model.Cliente;
import model.Negocio;

public interface CitaRepository extends CrudRepository<Cita, Integer> {
    List<Cita> findByCliente(Cliente cliente);
    List<Cita> findByNegocio(Negocio negocio);
    List<Cita> findByFecha(String fecha);
}
