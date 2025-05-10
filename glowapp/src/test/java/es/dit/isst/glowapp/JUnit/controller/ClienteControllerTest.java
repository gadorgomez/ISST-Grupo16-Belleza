package es.dit.isst.glowapp.JUnit.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.repository.ClienteRepository;

import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.stream.StreamSupport;
//Para cargar/lanzar toda la aplicación y sus componentes en un contexto de prueba
@SpringBootTest
//Para simular peticiones HTTP y respuestas en pruebas de integración
@AutoConfigureMockMvc
public class ClienteControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    @WithMockUser(username = "Aitana", roles = "CLIENTE")
    public void testMostrarEditarCliente() throws Exception {
        mockMvc.perform(get("/clientes/editar"))
               .andExpect(status().isOk())
               .andExpect(view().name("cliente/editarcliente"));

        System.out.println("✅ testMostrarEditarCliente → Vista de edición cargada correctamente");
    }
    @Test
    @WithMockUser(username = "aitana", roles = "CLIENTE")
    public void testVerNegocioDetalle() throws Exception {
        mockMvc.perform(get("/clientes/clienteppal/negocio/2"))
               .andExpect(status().isOk())
               .andExpect(view().name("cliente/negociodetalle"));
    
        System.out.println("✅ testVerNegocioDetalle → Vista de detalle del negocio 2 cargada correctamente");
    }
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testCrearClienteLuis() throws Exception {
    mockMvc.perform(post("/clientes/registro")
            .param("id","16")
            .param("nombre", "Luis")
            .param("email", "luis@test.com")
            .param("telefono", "123456789")
            .param("password", "clave"))
        
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login"));
        // Eliminar el cliente creado para evitar duplicados
            StreamSupport.stream(clienteRepository.findAll().spliterator(), false)
            .filter(c -> "luis@test.com".equals(c.getEmail()) && "Luis".equals(c.getNombre()))
            .forEach(c -> clienteRepository.deleteById(c.getId()));

    System.out.println("✅ testCrearClienteLuis → Cliente 'Luis' creado correctamente y redirigido a login");
    }
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testBorrarClienteLuis() throws Exception {
        mockMvc.perform(delete("/clientes/16"))
            .andExpect(status().isOk());

        System.out.println("✅ testBorrarClienteLuis → Cliente con ID 16 eliminado correctamente ");
    }




}
