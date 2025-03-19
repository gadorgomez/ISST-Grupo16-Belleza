package es.dit.isst.glowapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import es.dit.isst.glowapp.model.Negocio;
import jakarta.servlet.http.HttpSession;
// import es.dit.isst.glowapp.model.Negocio;
// import es.dit.isst.glowapp.repository.ClienteRepository;
// import es.dit.isst.glowapp.repository.NegocioRepository;


@Controller
public class FrontController {

    @GetMapping("/")
    public String inicio() {
        return "inicio"; // carga inicio.html
    }

    // @GetMapping("/cliente/login")
    // public String loginClienteForm() {
    //     return "cliente/login"; // templates/cliente/login.html
    // }

    // @GetMapping("/cliente/registro")
    // public String registroClienteForm() {
    //     return "cliente/registro"; // templates/cliente/registro.html
    // }

    // @GetMapping("/negocio/login")
    // public String loginNegocioForm() {
    //     return "negocio/login"; // templates/negocio/login.html
    // }

    // @GetMapping("/negocio/registro")
    // public String registroNegocioForm() {
    //     return "negocio/registro"; // templates/negocio/registro.html
    // }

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



    // @GetMapping("/cliente")
    // public String panelCliente(@ModelAttribute("cliente") Cliente cliente, Model model) {
    //     model.addAttribute("cliente", cliente);
    //     return "cliente/cliente"; // Renderiza cliente.html
    // }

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