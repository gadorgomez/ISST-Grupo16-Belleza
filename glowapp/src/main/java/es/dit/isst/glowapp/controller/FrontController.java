package es.dit.isst.glowapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.NegocioRepository;
import jakarta.servlet.http.HttpSession;


@Controller
public class FrontController {

    @Autowired
    private NegocioRepository negocioRepository;

    @GetMapping("/")
    public String inicio(Model model) {
        List<Negocio> negocios = negocioRepository.findAll();
        model.addAttribute("negocios", negocios);
        return "inicio";
    }

    @GetMapping("/registro")
    public String registro() {
        return "registro"; // carga registro.html
    }

    @GetMapping("/login")
    public String login() {
        return "login"; // carga registro.html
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

    
}