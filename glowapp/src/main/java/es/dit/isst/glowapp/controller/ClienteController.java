package es.dit.isst.glowapp.controller;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.dit.isst.glowapp.model.Admin;
import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.AdminRepository;
import es.dit.isst.glowapp.repository.CitaRepository;
import es.dit.isst.glowapp.repository.ClienteRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;


import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // @Autowired
    // private ObjectMapper objectMapper;

    @GetMapping
    public List<Cliente> getAllClientes() {
        return (List<Cliente>) clienteRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Cliente> createCliente(@RequestBody Cliente cliente) throws URISyntaxException {
        Cliente savedCliente = clienteRepository.save(cliente);
        return ResponseEntity.created(new URI("/clientes/" + savedCliente.getId())).body(savedCliente);
    }

    @PostMapping("/registro")
    public String registerCliente(@RequestParam String nombre, @RequestParam String email, @RequestParam String telefono, @RequestParam String password) {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setEmail(email);
        cliente.setTelefono(telefono);
        cliente.setPassword(passwordEncoder.encode(password));
        clienteRepository.save(cliente);
        return "redirect:/login"; // Redirige a inicio
    }

    // @PostMapping("/clienteppal")
    // public String loginCliente(@RequestParam String nombre, @RequestParam String password, Model model, HttpSession session) {
    //     // ✅ Comprobar si es admin
    //     Admin admin = adminRepository.findByNombre(nombre);
    //     if (admin != null && admin.getPassword().equals(password)) {
    //         session.setAttribute("usuario", "admin");
    //         return "redirect:/admin";
    //     }

    //     // 🧑 Login como cliente normal
    //     Cliente cliente = clienteRepository.findByNombre(nombre).stream().findFirst().orElse(null);
    //     if (cliente != null && passwordEncoder.matches(password, cliente.getPassword())) {
    //         model.addAttribute("cliente", cliente);
    //         session.setAttribute("cliente", cliente);
    //         return "redirect:/clientes/clienteppal";
    //     } else {
    //         return "redirect:/registro";
    //     }
    // }

    @GetMapping("/clienteppal")
    public String mostrarVistaCliente(
        @RequestParam(required = false, defaultValue = "todos") String filtro,
        @RequestParam(required = false, defaultValue = "0") Double rating,
        @RequestParam(required = false, defaultValue = "todos") String servicio,
        Model model
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);

        List<Negocio> negocios;

        if ("favoritos".equalsIgnoreCase(filtro)) {
            Cliente clienteCompleto = clienteRepository.findById(cliente.getId()).orElse(null);
            negocios = clienteCompleto != null ? clienteCompleto.getFavoritos() : List.of();
        } else {
            negocios = negocioRepository.findAll();
        }

        // 🔎 Filtrar por rating
        double ratingMinimo = rating != null ? rating : 0;
        negocios = negocios.stream()
            .filter(n -> n.getRating() != null && n.getRating() >= ratingMinimo)
            .toList();

        // 🎯 Filtrar por tipo de servicio (si no es 'todos')
        if (!"todos".equalsIgnoreCase(servicio)) {
            String finalServicio = servicio.toUpperCase();
            negocios = negocios.stream()
                .filter(n -> n.getServicios().stream()
                    .anyMatch(s -> s.getTipo().name().equalsIgnoreCase(finalServicio)))
                .toList();
        }

        model.addAttribute("negocios", negocios);
        model.addAttribute("filtro", filtro);
        model.addAttribute("ratingSeleccionado", ratingMinimo);
        model.addAttribute("servicioSeleccionado", servicio);
        return "cliente/clienteppal";
    }

    @GetMapping("/perfil")
    public String verPerfilCliente(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);

        if (cliente == null) {
            return "redirect:/login";
        }

        model.addAttribute("cliente", cliente);
        return "redirect:/cliente"; // Usa cliente.html para mostrar perfil
    }

    @PostMapping("/perfil")
    public String perfilCliente(@RequestParam String nombre, @RequestParam String password, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);
        if (cliente != null && cliente.getPassword().equals(password)) {
            // Login correcto: pasar datos al modelo si quieres
            model.addAttribute("cliente", cliente);
            return "redirect:/cliente"; // Renderiza cliente.html
        } else {
            // Login fallido: redirigir o mostrar mensaje
            return "redirect:/registro"; // Redirige a registro
        }
    }


    // Mostrar formulario de edición
    @GetMapping("/editar")
    public String mostrarEditarCliente( Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);

        if (cliente == null) {
            return "redirect:/login";
        }

        // Recuperar cliente actualizado de la BBDD por si acaso
        Cliente clienteBD = clienteRepository.findById(cliente.getId()).orElse(null);
        if (clienteBD != null) {
            model.addAttribute("cliente", clienteBD);
            return "cliente/editarcliente";
        } else {
            return "redirect:/";
        }
    }

    // Procesar cambios del cliente
    @PostMapping("/editar")
    public String editarCliente(@RequestParam String email, @RequestParam String telefono, @RequestParam String password, Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);

        if (cliente != null) {
            cliente.setEmail(email);
            cliente.setTelefono(telefono);
            cliente.setPassword(password);

            clienteRepository.save(cliente);
            model.addAttribute("cliente", cliente);

            return "redirect:/cliente";
        } else {
            return "redirect:/";
        }
    }

    @GetMapping("/miscitas")
    public String mostrarMisCitas(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);

        if (cliente != null) {
            List<Cita> todas = citaRepository.findByCliente(cliente);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            List<Cita> pendientes = todas.stream()
                .filter(c -> {
                    try {
                        LocalDateTime fechaHora = LocalDateTime.parse(c.getFecha(), formatter);
                        return fechaHora.isAfter(LocalDateTime.now());
                    } catch (Exception e) {
                        return true; // Si no se puede parsear, la tratamos como pendiente
                    }
                })
                .toList();

            List<Cita> realizadas = todas.stream()
                .filter(c -> {
                    try {
                        LocalDateTime fechaHora = LocalDateTime.parse(c.getFecha(), formatter);
                        return fechaHora.isBefore(LocalDateTime.now());
                    } catch (Exception e) {
                        return false;
                    }
                })
                .toList();

            model.addAttribute("citasPendientes", pendientes);
            model.addAttribute("citasRealizadas", realizadas);
            return "cliente/citas";
        } else {
            return "redirect:/login";
        }
    }


    @GetMapping("/clienteppal/negocio/{id}")
    public String verNegocioDetalle(@PathVariable Integer id, Model model) {
        Negocio negocio = negocioRepository.findById(id).orElse(null);
        if (negocio == null) {
            return "redirect:/clientes/clienteppal";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            String nombreCliente = auth.getName();
            Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);
            if (cliente != null) {
                model.addAttribute("cliente", cliente);
            }
        }

        model.addAttribute("negocio", negocio);
        return "cliente/negociodetalle";
    }

    @GetMapping("/buscar")
    public String buscarNegocios(@RequestParam("nombre") String nombre, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);
        if (cliente == null) return "redirect:/login";

        List<Negocio> negocios = negocioRepository.findByNombreContainingIgnoreCase(nombre);
        model.addAttribute("negocios", negocios);
        return "cliente/clienteppal"; 
    }

    @PostMapping("/favoritos/agregar/{id}")
    public String agregarAFavoritos(@PathVariable Integer id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente clienteEnSesion = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);
        if (clienteEnSesion == null) return "redirect:/login";

        // 🔁 Recargar el cliente desde la BBDD
        Cliente cliente = clienteRepository.findById(clienteEnSesion.getId()).orElse(null);
        Negocio negocio = negocioRepository.findById(id).orElse(null);

        if (cliente != null && negocio != null && !cliente.getFavoritos().contains(negocio)) {
            cliente.getFavoritos().add(negocio);
            clienteRepository.save(cliente);
        }

        return "redirect:/clientes/clienteppal/negocio/" + id;
    }

    @PostMapping("/favoritos/eliminar/{id}")
    public String eliminarDeFavoritos(@PathVariable Integer id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente clienteEnSesion = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);
        if (clienteEnSesion == null) return "redirect:/login";

        // 🔁 Recargar el cliente desde la base de datos para evitar LazyInitializationException
        Cliente cliente = clienteRepository.findById(clienteEnSesion.getId()).orElse(null);
        Negocio negocio = negocioRepository.findById(id).orElse(null);

        if (cliente != null && negocio != null && cliente.getFavoritos().contains(negocio)) {
            cliente.getFavoritos().remove(negocio);
            clienteRepository.save(cliente);
        }

        return "redirect:/clientes/clienteppal/negocio/" + id;
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Integer id) {
        clienteRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
