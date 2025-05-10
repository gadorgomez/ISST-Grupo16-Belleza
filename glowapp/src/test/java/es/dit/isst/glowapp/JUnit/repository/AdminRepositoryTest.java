package es.dit.isst.glowapp.JUnit.repository;

import es.dit.isst.glowapp.model.Admin;
import es.dit.isst.glowapp.repository.AdminRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AdminRepositoryTest {

    @Autowired
    private AdminRepository adminRepository;

    @Test
    public void testFindByNombre() {
        Admin admin = adminRepository.findByNombre("admin1");
        assertNotNull(admin);
        assertEquals("admin1", admin.getNombre());

        System.out.println("✅ testFindByNombre → Admin 'admin1' encontrado con éxito.");
    }
}
