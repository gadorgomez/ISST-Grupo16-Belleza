package es.dit.isst.glowapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;

public interface NegocioRepository extends JpaRepository<Negocio, Integer> {
    List<Negocio> findByNombre(String nombre); // Para buscar por nombre (para login)
    List<Negocio> findByNombreContainingIgnoreCase(String nombre); // Para buscar por nombre (para el buscador)
    @Query("SELECT DISTINCT n FROM Negocio n JOIN n.servicios s WHERE s.tipo = :tipo")
    List<Negocio> findByServicioTipo(@Param("tipo") Servicio.TipoServicio tipo);
    
}
