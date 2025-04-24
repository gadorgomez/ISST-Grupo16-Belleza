package es.dit.isst.glowapp;

import java.util.stream.StreamSupport;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.model.Admin;
import es.dit.isst.glowapp.repository.AdminRepository;
import es.dit.isst.glowapp.repository.CitaRepository;
import es.dit.isst.glowapp.repository.ClienteRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;
import es.dit.isst.glowapp.repository.ServicioRepository;

import org.springframework.boot.web.servlet.FilterRegistrationBean;

@SpringBootApplication
// @ComponentScan({"es.dit.isst.glowapp", "controller", "repository", "model"})
// @EntityScan({"model"})
public class GlowappApplication {

	public static void main(String[] args) {
		SpringApplication.run(GlowappApplication.class, args);
	}

    @Bean
    public CommandLineRunner testAdmin(AdminRepository adminRepository, BCryptPasswordEncoder encoder) {
        return args -> {
            Admin admin = adminRepository.findByNombre("admin1");
            if (admin == null) {
                System.out.println("❌ Admin no encontrado.");
            } else {
                System.out.println("✅ Admin: " + admin.getNombre());
                System.out.println("Hash guardado: " + admin.getPassword());
                System.out.println("¿Contraseña válida (admin123)? " + encoder.matches("admin123", admin.getPassword()));
            }
        };
    }

	@Bean
    CommandLineRunner initData(ClienteRepository clienteRepository, NegocioRepository negocioRepository, ServicioRepository servicioRepository, CitaRepository citaRepository) {
        return args -> {
            // --- Comprobar y crear Cliente Pedro ---
            if (clienteRepository.findByEmail("pedro@example.com") == null) {
                Cliente cliente1 = new Cliente();
                cliente1.setNombre("Pedro");
                cliente1.setEmail("pedro@example.com");
                cliente1.setTelefono("123456789");
                cliente1.setPassword("1234");
                clienteRepository.save(cliente1);
            }

            // --- Comprobar y crear Cliente Maria ---
            if (clienteRepository.findByEmail("maria@example.com") == null) {
                Cliente cliente2 = new Cliente();
                cliente2.setNombre("Maria");
                cliente2.setEmail("maria@example.com");
                cliente2.setTelefono("987654321");
                cliente2.setPassword("abcd");
                clienteRepository.save(cliente2);
            }

            // --- Comprobar y crear Negocio ---
            if (negocioRepository.findByNombre("Glow Beauty Salon").isEmpty()) {
                Negocio negocio1 = new Negocio();
                negocio1.setNombre("Glow Beauty Salon");
                negocio1.setDireccion("Calle Falsa 123");
                negocio1.setEmail("glow@example.com");
                negocio1.setTelefono("111222333");
                negocio1.setPassword("glowpass");
                negocioRepository.save(negocio1);

                // Crear Servicios SOLO si negocio no existía
                Servicio servicio1 = new Servicio();
                servicio1.setTipo(Servicio.TipoServicio.PELUQUERIA);
                servicio1.setPrecio(15.0);
                servicio1.setNegocio(negocio1);
                servicioRepository.save(servicio1);

                Servicio servicio2 = new Servicio();
                servicio2.setTipo(Servicio.TipoServicio.MANICURA_PEDICURA);
                servicio2.setPrecio(20.0);
                servicio2.setNegocio(negocio1);
                servicioRepository.save(servicio2);

                // Crear cita para Pedro el 23 de marzo a las 12:00
                Cliente clientePedro = clienteRepository.findByEmail("pedro@example.com");
                if (clientePedro != null) {
                    Servicio servicioCorte = StreamSupport.stream(servicioRepository.findAll().spliterator(), false)
                        .filter(s -> s.getTipo() == Servicio.TipoServicio.PELUQUERIA)
                        .findFirst().orElse(null);
                    Cita citaPedro = new Cita();
                    citaPedro.setFecha("2025-03-23 12:00");
                    citaPedro.setEstado("Confirmada");
                    citaPedro.setCliente(clientePedro);
                    citaPedro.setNegocio(negocio1);
                    citaPedro.setServicio(servicioCorte);
                    citaRepository.save(citaPedro);
                }

                // Crear cita solo si negocio recién creado
                Cliente cliente1 = clienteRepository.findByEmail("pedro@example.com");
                if (cliente1 != null) {
                    Cita cita1 = new Cita();
                    cita1.setFecha("2025-03-20");
                    cita1.setEstado("Confirmada");
                    cita1.setCliente(cliente1);
                    cita1.setNegocio(negocio1);
                    cita1.setServicio(servicio1);
                    citaRepository.save(cita1);
                }
            }
        };
    }

}
