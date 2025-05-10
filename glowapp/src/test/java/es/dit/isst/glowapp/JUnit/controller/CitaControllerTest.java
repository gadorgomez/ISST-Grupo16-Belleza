package es.dit.isst.glowapp.JUnit.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import es.dit.isst.glowapp.repository.CitaRepository;

import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//Para cargar/lanzar toda la aplicación y sus componentes en un contexto de prueba
@SpringBootTest
//Para simular peticiones HTTP y respuestas en pruebas de integración
@AutoConfigureMockMvc
public class CitaControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CitaRepository citaRepository;

    @Test
    @WithMockUser(username = "aitana", roles = "CLIENTE")
    public void testValorarCita() throws Exception {
        // Suponemos que la cita 1902 existe y aún no está valorada
        mockMvc.perform(post("/citas/1902/valorar")
                .param("puntuacion", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clientes/miscitas"));

        System.out.println("✅ testValorarCitaReal → Cita 1902 valorada correctamente y redireccionado a /clientes/miscitas");
    }
    
    @Test
    @WithMockUser(username = "aitana", roles = "CLIENTE")
    public void testMostrarCitasCliente() throws Exception {
        mockMvc.perform(get("/citas/reservar/cita"))
               .andExpect(status().isOk())
               .andExpect(view().name("cliente/citas"));
    
        System.out.println("✅ testMostrarCitasCliente → Vista miscitas cargada correctamente");
    }
    @Test
    @WithMockUser(username = "Aitana", roles = "CLIENTE")
    public void testReservarCita() throws Exception {
        mockMvc.perform(post("/citas/reservar/cita")
                .param("id","15")
                .param("fecha", "2025-05-10")
                .param("hora", "15")
                .param("negocioId", "2")       // Asegúrate de que existe
                .param("servicioId", "3"))     // Asegúrate de que existe
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/clientes/miscitas"));
        // Eliminar la cita tras el test
        citaRepository.findAll().stream()
            .filter(c -> "2025-05-10 15:00".equals(c.getFecha()) && c.getHora() == 15)
            .forEach(c -> citaRepository.deleteById(c.getId()));

        System.out.println("✅ testReservarCita → Cita con id 15 reservada correctamente");
    }
    @Test
    @WithMockUser(username = "aitana", roles = "CLIENTE")
    public void testBorrarCita() throws Exception {
        mockMvc.perform(post("/citas/citas/borrar/15"))  // Ajusta al ID reservado para test
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/clientes/miscitas"));

        System.out.println("✅ testBorrarCita → Cita con id 15 eliminada correctamente");
    }


}
