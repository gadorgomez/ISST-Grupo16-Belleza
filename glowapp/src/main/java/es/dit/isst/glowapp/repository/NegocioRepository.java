package es.dit.isst.glowapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import es.dit.isst.glowapp.model.Negocio;

public interface NegocioRepository extends JpaRepository<Negocio, Integer> {
    List<Negocio> findByNombre(String nombre); // Para buscar por nombre (para login)
}
