package es.dit.isst.glowapp.JUnit.controller;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.NegocioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;



import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class NegocioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NegocioRepository negocioRepository;

    @Test
    @WithMockUser(username = "glowapp", roles = "NEGOCIO")
    public void testMostrarPanelNegocio() throws Exception {
        mockMvc.perform(get("/negocios/negocio"))
                .andExpect(status().isOk())
                .andExpect(view().name("negocio/negocio"));

        System.out.println("✅ testMostrarPanelNegocio → Panel de negocio cargado correctamente");
    }

    @Test
    @WithMockUser(username = "glowapp", roles = "NEGOCIO")
    public void testMostrarFormularioEditar() throws Exception {
        mockMvc.perform(get("/negocios/editar"))
                .andExpect(status().isOk())
                .andExpect(view().name("negocio/editarnegocio"));

        System.out.println("✅ testMostrarFormularioEditar → Vista de edición cargada correctamente");
    }


    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testBorrarNegocio() throws Exception {
        Negocio n = new Negocio();
        n.setNombre("GlowTest");
        n.setEmail("glowtest@example.com");
        n.setTelefono("123123123");
        n.setDireccion("Calle Prueba");
        n.setPassword("test1234");
        n = negocioRepository.save(n); // ¡IMPORTANTE! Guardarlo y obtener el ID
        assertNotNull(n);
        mockMvc.perform(post("/negocios/negocios/delete/" + n.getId() ))
            
                .andExpect(status().is3xxRedirection())

                .andExpect(redirectedUrl("/"));
                

        System.out.println("✅ testBorrarNegocio → Negocio de prueba eliminado correctamente");
    }
}
