package es.dit.isst.glowapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;

public interface CitaRepository extends JpaRepository<Cita, Integer> {
    List<Cita> findByCliente(Cliente cliente);
    List<Cita> findByNegocio(Negocio negocio);
    List<Cita> findByFecha(String fecha);
    List<Cita> findByNegocioAndFechaStartsWith(Negocio negocio, String fecha);
    List<Cita> findByNegocioId(Integer negocioId);
    
}
