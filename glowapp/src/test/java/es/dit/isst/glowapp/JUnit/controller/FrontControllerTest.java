package es.dit.isst.glowapp.JUnit.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class FrontControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testInicioPublico() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(view().name("inicio"));
        System.out.println("✅ testInicioPublico → Vista de inicio cargada correctamente");
    }

    @Test
    public void testVistaRegistro() throws Exception {
        mockMvc.perform(get("/registro"))
            .andExpect(status().isOk())
            .andExpect(view().name("registro"));
        System.out.println("✅ testVistaRegistro → Vista de registro cargada correctamente");
    }

    @Test
    public void testVistaLogin() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk())
            .andExpect(view().name("login"));
        System.out.println("✅ testVistaLogin → Vista de login cargada correctamente");
    }

    @Test
    @WithMockUser(username = "Aitana", roles = "CLIENTE")
    public void testVistaCliente() throws Exception {
        mockMvc.perform(get("/cliente"))
            .andExpect(status().isOk())
            .andExpect(view().name("cliente/cliente"));
        System.out.println("✅ testVistaCliente → Vista de cliente cargada correctamente");
    }

    @Test
    @WithMockUser(username = "glowapp", roles = "NEGOCIO")
    public void testVistaNegocio() throws Exception {
        mockMvc.perform(get("/negocio"))
            .andExpect(status().isOk())
            .andExpect(view().name("negocio/negocio"));
        System.out.println("✅ testVistaNegocio → Vista de negocio cargada correctamente");
    }

    @Test
    @WithMockUser(username = "Aitana", roles = "CLIENTE")
    public void testBuscarPorNombre() throws Exception {
        mockMvc.perform(get("/buscar").param("nombre", "Glow"))
            .andExpect(status().isOk())
            .andExpect(view().name("inicio"));
        System.out.println("✅ testBuscarPorNombre → Búsqueda por nombre ejecutada correctamente");
    }

    @Test
    public void testInicioConFiltros() throws Exception {
        mockMvc.perform(get("/")
                .param("tipo", "PELUQUERIA")
                .param("rating", "4"))
            .andExpect(status().isOk())
            .andExpect(view().name("inicio"));
        System.out.println("✅ testInicioConFiltros → Vista con filtros cargada correctamente");
    }
}
