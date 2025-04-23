package es.dit.isst.glowapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import es.dit.isst.glowapp.model.Admin;

public interface AdminRepository extends JpaRepository<Admin, String> {
    Admin findByNombre(String nombre);
}
