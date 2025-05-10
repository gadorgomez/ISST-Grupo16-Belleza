package es.dit.isst.glowapp.JUnit.controller;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.NegocioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NegocioRepository negocioRepository;

    // 1. Vista principal del panel
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testAdminPanel() throws Exception {
        mockMvc.perform(get("/admin"))
               .andExpect(status().isOk())
               .andExpect(view().name("/admin/adminppal"));

        System.out.println("✅ testAdminPanel → Vista principal del panel cargada correctamente");
    }
    // 2. Listar clientes
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testListarClientes() throws Exception {
        mockMvc.perform(get("/admin/clientes"))
               .andExpect(status().isOk())
               .andExpect(view().name("/admin/admin_clientes"));

        System.out.println("✅ testListarClientes → Clientes cargados correctamente");
    }
    // 3. Listar negocios
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testListarNegocios() throws Exception {
        mockMvc.perform(get("/admin/negocios"))
               .andExpect(status().isOk())
               .andExpect(view().name("/admin/admin_negocios"));

        System.out.println("✅ testListarNegocios → Negocios cargados correctamente");
    }
    // 4. Listar citas
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testListarCitas() throws Exception {
        mockMvc.perform(get("/admin/citas"))
               .andExpect(status().isOk())
               .andExpect(view().name("/admin/admin_citas"));

        System.out.println("✅ testListarCitas → Citas cargadas correctamente");
    }
    // 5. Eliminar negocio (temporalmente creado)
    @Test
    @WithMockUser(username = "admin1", roles = "ADMIN")
    public void testEliminarNegocio() throws Exception {
        // Crear negocio temporal
        Negocio negocio = new Negocio();
        negocio.setNombre("NegocioTestTemp");
        negocio.setEmail("tempadmin@glow.com");
        negocio.setPassword(new BCryptPasswordEncoder().encode("clave123"));
        negocio.setDireccion("Calle Falsa 123");
        negocioRepository.save(negocio);

        Integer id = negocio.getId();

        // Ejecutar el test de eliminación
        mockMvc.perform(post("/admin/negocios/eliminar/" + id))
               .andExpect(status().is3xxRedirection())
               .andExpect(redirectedUrl("/admin/negocios"));
        // Verificar que ha sido eliminado realmente
        assertFalse(negocioRepository.findById(id).isPresent());

        System.out.println("✅ testEliminarNegocio → Negocio temporal eliminado correctamente");
    }
}