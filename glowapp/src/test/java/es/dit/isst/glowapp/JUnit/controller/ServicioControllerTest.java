package es.dit.isst.glowapp.JUnit.controller;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.model.Servicio.TipoServicio;
import es.dit.isst.glowapp.repository.NegocioRepository;
import es.dit.isst.glowapp.repository.ServicioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ServicioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @Test
    @WithMockUser(username = "glowapp", roles = "NEGOCIO")
    public void testCrearYBorrarServicio() throws Exception {
        // Buscar el negocio "GlowApp"
        Negocio negocio = negocioRepository.findByNombre("glowapp")
                .stream()
                .findFirst()
                .orElse(null);
        assertNotNull(negocio);

        // Crear servicio con precio 200€
        Servicio servicio = new Servicio();
        servicio.setTipo(TipoServicio.MASAJES);
        servicio.setPrecio(200.0);
        servicio.setNegocio(negocio);
        servicio = servicioRepository.save(servicio);
        Integer servicioId = servicio.getId();

        assertNotNull(servicioId);
        // System.out.println("✅ testCrearYBorrarServicio → Servicio creado con ID: " + servicioId);

        // Borrar servicio
        mockMvc.perform(post("/servicios/eliminar/" + servicioId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/negocios/editar"));

        // Verificar que ya no existe
        boolean existe = servicioRepository.findById(servicioId).isPresent();
        assertFalse(existe);
        System.out.println("✅ testCrearYBorrarServicio → Servicio eliminado correctamente");
    }
    @Test
    @WithMockUser(username = "glowapp", roles = "NEGOCIO")
    public void testObtenerServiciosPorNegocio() throws Exception {
        Negocio negocio = negocioRepository.findByNombre("glowapp")
                .stream()
                .findFirst()
                .orElse(null);
        assertNotNull(negocio);

        mockMvc.perform(get("/servicios/negocio/" + negocio.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))  // espera JSON
                .andExpect(jsonPath("$").isArray());  // asegura que es un array

        System.out.println("✅ testObtenerServiciosPorNegocio → Servicios del negocio visibles correctamente");
    }
    @Test
    @WithMockUser(username = "glowapp", roles = "NEGOCIO")
    public void testEliminarServicioEspecifico() throws Exception {
        Negocio negocio = negocioRepository.findByNombre("glowapp")
                .stream()
                .findFirst()
                .orElse(null);
        assertNotNull(negocio);

        // Crear servicio temporal para borrarlo
        Servicio servicio = new Servicio();
        servicio.setTipo(TipoServicio.TRATAMIENTOS);
        servicio.setPrecio(200.0);
        servicio.setNegocio(negocio);
        servicio = servicioRepository.save(servicio);
        Integer servicioId = servicio.getId();

        assertNotNull(servicioId);
        // System.out.println("✅ testEliminarServicioEspecifico → Servicio temporal creado con ID: " + servicioId);

        // Eliminar el servicio creado
        mockMvc.perform(post("/servicios/eliminar/" + servicioId))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/negocios/editar"));

        // Verificar que fue eliminado
        assertFalse(servicioRepository.findById(servicioId).isPresent());
        System.out.println("✅ testEliminarServicioEspecifico → Servicio temporal eliminado correctamente");
    }
}