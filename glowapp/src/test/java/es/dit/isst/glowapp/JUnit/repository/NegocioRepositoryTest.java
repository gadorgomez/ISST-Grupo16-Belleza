package es.dit.isst.glowapp.JUnit.repository;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.NegocioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class NegocioRepositoryTest {

    @Autowired
    private NegocioRepository negocioRepository;

    @Test
    public void testFindByNombreExacto() {
        List<Negocio> resultados = negocioRepository.findByNombre("Dublin BarberShop");
        assertFalse(resultados.isEmpty());
        assertEquals("Dublin BarberShop", resultados.get(0).getNombre());

        System.out.println("✅ testFindByNombreExacto → Encontrado: " + resultados.get(0).getNombre());
    }

    @Test
    public void testFindByNombreConteniendo() {
        List<Negocio> resultados = negocioRepository.findByNombreContainingIgnoreCase("glow");
        assertFalse(resultados.isEmpty());

        System.out.println("✅ testFindByNombreConteniendo → Total negocios con 'glow': " + resultados.size());
    }

    @Test
    public void testFindByServicioTipo() {
        List<Negocio> resultados = negocioRepository.findByServicioTipo(Servicio.TipoServicio.PELUQUERIA);
        assertFalse(resultados.isEmpty());

        System.out.println("✅ testFindByServicioTipo → Negocios con servicio de peluquería: " + resultados.size());
    }
}

