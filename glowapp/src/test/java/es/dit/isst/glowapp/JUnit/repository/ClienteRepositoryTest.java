package es.dit.isst.glowapp.JUnit.repository;

import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.repository.ClienteRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clienteRepository;

    @Test
    public void testFindById() {
        Cliente cliente = clienteRepository.findById(3).orElse(null);
        assertNotNull(cliente);
        assertEquals("aitana@example.com", cliente.getEmail());

        System.out.println("✅ testFindById → Cliente con ID 3 encontrado: " + cliente.getNombre());
    }

    @Test
    public void testFindByEmail() {
        Cliente cliente = clienteRepository.findByEmail("aitana@example.com");
        assertNotNull(cliente);
        assertEquals("Aitana", cliente.getNombre());

        System.out.println("✅ testFindByEmail → Cliente con email 'aitana@example.com' es: " + cliente.getNombre());
    }

    @Test
    public void testFindByNombre() {
        List<Cliente> clientes = clienteRepository.findByNombre("Aitana");
        assertFalse(clientes.isEmpty());

        Cliente primero = clientes.get(0);
        assertEquals("aitana@example.com", primero.getEmail());

        System.out.println("✅ testFindByNombre → Se ha encontrado correctamente el cliente con nombre 'Aitana' " );
    }
}

