package es.dit.isst.glowapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.NegocioRepository;
import jakarta.servlet.http.HttpSession;


@Controller
public class FrontController {

    @Autowired
    private NegocioRepository negocioRepository;

    @GetMapping("/")
    public String inicio(
        @RequestParam(required = false, defaultValue = "todos") String tipo,
        @RequestParam(required = false, defaultValue = "0") Double rating,
        Model model
    ) {
        List<Negocio> negocios = negocioRepository.findAll();

        // Filtrar por tipo de servicio (si no es "todos")
        if (!"todos".equalsIgnoreCase(tipo) && !tipo.isBlank()) {
            try {
                Servicio.TipoServicio tipoServicio = Servicio.TipoServicio.valueOf(tipo.toUpperCase());
                negocios = negocios.stream()
                    .filter(n -> n.getServicios().stream()
                        .anyMatch(s -> s.getTipo() == tipoServicio))
                    .toList();
                model.addAttribute("tipoSeleccionado", tipoServicio);
            } catch (IllegalArgumentException e) {
                // Si no es válido, se ignora
            }
        }

        // Filtrar por rating mínimo
        double ratingMinimo = rating != null ? rating : 0;
        negocios = negocios.stream()
            .filter(n -> n.getRating() != null && n.getRating() >= ratingMinimo)
            .toList();

        model.addAttribute("negocios", negocios);
        model.addAttribute("ratingSeleccionado", ratingMinimo);

        return "inicio";
    }


    @GetMapping("/registro")
    public String registro() {
        return "registro"; // carga registro.html
    }

    @GetMapping("/login")
    public String login() {
        return "login"; // carga login.html
    }

    @GetMapping("/sobreNosotros")
    public String sobreNosotros() {
        System.out.println("Cargando página sobreNosotros");
        return "sobreNosotros"; // Carga sobreNosotros.html desde templates/
    }

    @GetMapping("/contactanos")
    public String contactanos() {
        System.out.println("Cargando página Contáctanos");
        return "contactanos"; // Carga contactanos.html desde templates/
    }

    @GetMapping("/cliente")
    public String clientePanel(HttpSession session, Model model) {
        Cliente cliente = (Cliente) session.getAttribute("cliente");
        if (cliente == null) {
            return "redirect:/login";
        }
        model.addAttribute("cliente", cliente);
        return "cliente/cliente"; // Renderiza negocio.html en /templates/negocio
    }

    @GetMapping("/negocio")
    public String negocioPanel(HttpSession session, Model model) {
        Negocio negocio = (Negocio) session.getAttribute("negocio");
        if (negocio == null) {
            return "redirect:/login";
        }
        model.addAttribute("negocio", negocio);
        return "negocio/negocio"; // Renderiza negocio.html en /templates/negocio
    }

    @GetMapping("/buscar")
    public String buscarNegocios(@RequestParam("nombre") String nombre, Model model) {
        List<Negocio> negocios = negocioRepository.findByNombreContainingIgnoreCase(nombre);
        model.addAttribute("negocios", negocios);
        return "inicio"; 
    }

    @GetMapping("/cerrarSesion")
    public String cerrarSesion(HttpSession session) {
        session.invalidate(); // Invalida la sesión actual
        return "redirect:/"; // Redirige a la página de inicio
    }

}