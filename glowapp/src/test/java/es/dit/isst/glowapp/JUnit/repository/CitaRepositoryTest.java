// package es.dit.isst.glowapp.JUnit.repository;

// import es.dit.isst.glowapp.model.Cita;
// import es.dit.isst.glowapp.model.Cliente;
// import es.dit.isst.glowapp.model.Negocio;
// import es.dit.isst.glowapp.repository.CitaRepository;
// import es.dit.isst.glowapp.repository.ClienteRepository;
// import es.dit.isst.glowapp.repository.NegocioRepository;

// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

// import java.util.List;
// import java.util.Optional;

// import static org.junit.jupiter.api.Assertions.*;

// @DataJpaTest
// public class CitaRepositoryTest {

//     @Autowired
//     private CitaRepository citaRepository;

//     @Autowired
//     private ClienteRepository clienteRepository;

//     @Autowired
//     private NegocioRepository negocioRepository;

//     @Test
//     public void testGuardarYLeerCita() {
//         // Cliente: Aitana (id=3)
//         Cliente cliente = new Cliente();
//         cliente.setId(3);
//         cliente.setEmail("aitana@example.com");
//         cliente.setNombre("Aitana");
//         cliente = clienteRepository.save(cliente);

//         // Negocio: Glow Beauty Salon (id=1)
//         Negocio negocio = new Negocio();
//         negocio.setId(1);
//         negocio.setEmail("glow@example.com");
//         negocio.setNombre("Glow Beauty Salon");
//         negocio = negocioRepository.save(negocio);

//         // Crear cita nueva
//         Cita cita = new Cita();
//         cita.setFecha("2025-05-15");
//         cita.setHora(12);
//         cita.setEstado("Pendiente");
//         cita.setCliente(cliente);
//         cita.setNegocio(negocio);
//         cita.setValorada(false);
//         cita.setPuntuacion(0);

//         cita = citaRepository.save(cita);
//         Optional<Cita> recuperada = citaRepository.findById(cita.getId());

//         assertTrue(recuperada.isPresent());
//         assertEquals("aitana@example.com", recuperada.get().getCliente().getEmail());
//         assertEquals("Glow Beauty Salon", recuperada.get().getNegocio().getNombre());
//     }

//     @Test
//     public void testBuscarPorClienteYFechaYNegocio() {
//         // Buscar citas reales por cliente (Aitana, ID 3)
//         Cliente cliente = clienteRepository.findById(3).orElse(null);
//         assertNotNull(cliente);

//         List<Cita> citasCliente = citaRepository.findByCliente(cliente);
//         assertFalse(citasCliente.isEmpty());

//         // Buscar citas reales por fecha exacta
//         List<Cita> citasFecha = citaRepository.findByFecha("2025-04-17");
//         assertTrue(citasFecha.size() >= 2); // hay mínimo 2 citas ese día

//         // Negocio ID 102 → Peluquería Imagen
//         Negocio negocio = negocioRepository.findById(102).orElse(null);
//         assertNotNull(negocio);

//         List<Cita> citasNegocioFecha = citaRepository.findByNegocioAndFechaStartsWith(negocio, "2025-04");
//         assertFalse(citasNegocioFecha.isEmpty());

//         List<Cita> citasPorNegocioId = citaRepository.findByNegocioId(102);
//         assertFalse(citasPorNegocioId.isEmpty());
//     }
// }

//////////////////////////////////
package es.dit.isst.glowapp.JUnit.repository;

import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.CitaRepository;
import es.dit.isst.glowapp.repository.ClienteRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class CitaRepositoryTest {
    //Para acceder a los elementos bajo pruebas usamos la anotación @Autowired
    //que inyecta automáticamente las dependencias necesarias en la clase de prueba.
    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @Test
    public void testBuscarCitasPorClienteAitana() {
        Cliente cliente = clienteRepository.findById(3).orElse(null);
        assertNotNull(cliente);

        List<Cita> citas = citaRepository.findByCliente(cliente);
        assertFalse(citas.isEmpty());

        System.out.println("✅ testBuscarCitasPorClienteAitana → Total citas encontradas: " + citas.size());    }

    @Test
    public void testBuscarCitasPorFechaExistente() {
        List<Cita> citas = citaRepository.findByFecha("2025-04-17 10:00");
        assertTrue(citas.size() >= 1);

        System.out.println("✅ testBuscarCitasPorFechaExistente → Citas para el 2025-04-17: " + citas.size());
    }

    @Test
    public void testBuscarCitasPorNegocioYFecha() {
        Negocio negocio = negocioRepository.findById(102).orElse(null); // Peluquería Imagen
        assertNotNull(negocio);

        List<Cita> citas = citaRepository.findByNegocioAndFechaStartsWith(negocio, "2025-04");
        assertFalse(citas.isEmpty());
        //Existen citas para la Peluquería Imagen en abril de 2025 con el valor esperado de 2(PRUEBA CON VALOR EXACTO)
        assertEquals(2, citas.size());
        System.out.println("✅ testBuscarCitasPorNegocioYFecha → Citas en abril para Peluquería Imagen: " + citas.size());
    }

    @Test
    public void testBuscarPorNegocioId() {
        List<Cita> citas = citaRepository.findByNegocioId(102);
        assertFalse(citas.isEmpty());

        System.out.println("✅ testBuscarPorNegocioId → Citas por ID de negocio 102(Peluqueria Imagen): " + citas.size());
    }
}

