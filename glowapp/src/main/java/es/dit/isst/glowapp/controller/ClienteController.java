package es.dit.isst.glowapp.controller;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.CitaRepository;
import es.dit.isst.glowapp.repository.ClienteRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @Autowired
    private CitaRepository citaRepository;

    // @Autowired
    // private ObjectMapper objectMapper;

    @GetMapping
    public List<Cliente> getAllClientes() {
        return (List<Cliente>) clienteRepository.findAll();
    }

    // @GetMapping("/{id}")
    // public ResponseEntity<Cliente> getClienteById(@PathVariable Integer id) {
    //     return clienteRepository.findById(id)
    //             .map(ResponseEntity::ok)
    //             .orElse(ResponseEntity.notFound().build());
    // }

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
        cliente.setPassword(password);
        clienteRepository.save(cliente);
        return "redirect:/login"; // Redirige a inicio
    }

    @PostMapping("/clienteppal")
    public String loginCliente(@RequestParam String nombre, @RequestParam String password, Model model, HttpSession session) {
        Cliente cliente = clienteRepository.findByNombre(nombre).stream().findFirst().orElse(null);
        if (cliente != null && cliente.getPassword().equals(password)) {
            // Login correcto: pasar datos al modelo si quieres
            model.addAttribute("cliente", cliente);
            session.setAttribute("cliente", cliente);
            return "redirect:/clientes/clienteppal"; 
        } else {
            // Login fallido: redirigir o mostrar mensaje
            return "redirect:/registro"; // Redirige a registro
        }
    }

    @GetMapping("/clienteppal")
    public String paginaCliente(HttpSession session, Model model) {
        Cliente cliente = (Cliente) session.getAttribute("cliente");
        if (cliente == null) {
            return "redirect:/login";
        }

        List<Negocio> negocios = negocioRepository.findAll();

        model.addAttribute("cliente", cliente);
        model.addAttribute("negocios", negocios);

        return "cliente/clienteppal"; // Renderiza cliente.html
    }

    @GetMapping("/perfil")
    public String verPerfilCliente(HttpSession session, Model model) {
        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente == null) {
            return "redirect:/login";
        }

        model.addAttribute("cliente", cliente);
        return "redirect:/cliente"; // Usa cliente.html para mostrar perfil
    }

    @PostMapping("/perfil")
    public String perfilCliente(@RequestParam String nombre, @RequestParam String password, Model model, HttpSession session) {
        Cliente cliente = clienteRepository.findByNombre(nombre).stream().findFirst().orElse(null);
        if (cliente != null && cliente.getPassword().equals(password)) {
            // Login correcto: pasar datos al modelo si quieres
            model.addAttribute("cliente", cliente);
            session.setAttribute("cliente", cliente);
            return "redirect:/cliente"; // Renderiza cliente.html
        } else {
            // Login fallido: redirigir o mostrar mensaje
            return "redirect:/registro"; // Redirige a registro
        }
    }


    // Mostrar formulario de edición
    @GetMapping("/editar")
    public String mostrarEditarCliente(HttpSession session, Model model) {
        Cliente cliente = (Cliente) session.getAttribute("cliente");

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
    public String editarCliente(@RequestParam Integer id,
                                @RequestParam String email,
                                @RequestParam String telefono,
                                @RequestParam String password,
                                HttpSession session, Model model) {

        Cliente cliente = clienteRepository.findById(id).orElse(null);

        if (cliente != null) {
            cliente.setEmail(email);
            cliente.setTelefono(telefono);
            cliente.setPassword(password);

            clienteRepository.save(cliente);
            session.setAttribute("cliente", cliente);
            model.addAttribute("cliente", cliente);

            return "redirect:/cliente";
        } else {
            return "redirect:/";
        }
    }

    @GetMapping("/miscitas")
    public String mostrarMisCitas(Model model, HttpSession session) {
        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente != null) {
            List<Cita> citas = citaRepository.findByCliente(cliente);
            model.addAttribute("citas", citas);
            return "cliente/citas";
        } else {
            return "redirect:/login";
        }
    }

    @GetMapping("/clienteppal/negocio/{id}")
    public String verNegocioDetalle(@PathVariable Integer id, Model model) {
        Negocio negocio = negocioRepository.findById(id).orElse(null);
        if (negocio != null) {
            model.addAttribute("negocio", negocio);
            return "cliente/negociodetalle";
        } else {
            return "redirect:/clientes/clienteppal";
        }
    }

    @GetMapping("/buscar")
    public String buscarNegocios(@RequestParam("nombre") String nombre, Model model) {
        List<Negocio> negocios = negocioRepository.findByNombreContainingIgnoreCase(nombre);
        model.addAttribute("negocios", negocios);
        return "cliente/clienteppal"; 
    }

    @GetMapping("/cliente/filtrarPorServicio")
    public String filtrarPorServicio(@RequestParam(value = "tipo", required = false) String tipo, Model model) {
        List<Negocio> negocios;
        Servicio.TipoServicio tipoSeleccionado = null;

        if (tipo == null || tipo.trim().isEmpty()) {
            negocios = negocioRepository.findAll(); // ✅ Mostrar todos
        } else {
            try {
                tipoSeleccionado = Servicio.TipoServicio.valueOf(tipo);
                negocios = negocioRepository.findByServicioTipo(tipoSeleccionado); // ✅ Buscar por tipo
            } catch (IllegalArgumentException e) {
                negocios = negocioRepository.findAll(); // 🛑 Por si llega un valor inesperado
            }
        }

        model.addAttribute("negocios", negocios);
        model.addAttribute("tipoSeleccionado", tipoSeleccionado); // 💡 para el HTML

        return "cliente/clienteppal"; // o "clienteppal" si es para cliente
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Integer id) {
        clienteRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
