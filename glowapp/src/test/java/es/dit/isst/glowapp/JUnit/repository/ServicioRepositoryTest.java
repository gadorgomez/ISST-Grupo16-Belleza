package es.dit.isst.glowapp.JUnit.repository;

import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.model.Servicio.TipoServicio;
import es.dit.isst.glowapp.repository.ServicioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ServicioRepositoryTest {

    @Autowired
    private ServicioRepository servicioRepository;

    @Test
    public void testFindByTipoServicioPeluqueria() {
        List<Servicio> servicios = servicioRepository.findByTipo(TipoServicio.PELUQUERIA);
        assertFalse(servicios.isEmpty());

        System.out.println("✅ testFindByTipoServicioPeluqueria → Servicios de Peluqueria encontrados: " + servicios.size());
    }

    @Test
    public void testFindByNegocioId() {
        List<Servicio> servicios = servicioRepository.findByNegocioId(2);
        assertFalse(servicios.isEmpty());

        System.out.println("✅ testFindByNegocioId → Servicios del negocio con ID 2: " + servicios.size());
    }
}
