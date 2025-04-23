package es.dit.isst.glowapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import es.dit.isst.glowapp.repository.CitaRepository;
import es.dit.isst.glowapp.repository.ClienteRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;
import es.dit.isst.glowapp.repository.ServicioRepository;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private CitaRepository citaRepository;

    // Vista principal del panel
    @GetMapping("")
    public String admin(HttpSession session) {
        String usuario = (String) session.getAttribute("usuario");

        if ("admin".equals(usuario)) {
            return "/admin/adminppal";
        } else {
            return "redirect:/"; // o redirect:/ si lo prefieres
        }
    }

    @GetMapping("/clientes")
    public String listarClientes(Model model, HttpSession session) {
        if (!"admin".equals(session.getAttribute("usuario"))) {
            return "redirect:/login";
        }

        model.addAttribute("clientes", clienteRepository.findAll());
        return "/admin/admin_clientes";
    }

    @GetMapping("/negocios")
    public String listarNegocios(Model model, HttpSession session) {
        if (!"admin".equals(session.getAttribute("usuario"))) {
            return "redirect:/login";
        }

        model.addAttribute("negocios", negocioRepository.findAll());
        return "/admin/admin_negocios";
    }

    @GetMapping("/citas")
    public String listarCitas(Model model, HttpSession session) {
        if (!"admin".equals(session.getAttribute("usuario"))) {
            return "redirect:/login";
        }
        model.addAttribute("citas", citaRepository.findAll());
        return "/admin/admin_citas";
    }
    
    @PostMapping("/clientes/eliminar/{id}")
    public String eliminarCliente(@PathVariable Integer id, HttpSession session) {
        if (!"admin".equals(session.getAttribute("usuario"))) {
            return "redirect:/login";
        }

        clienteRepository.deleteById(id);
        return "redirect:/admin/clientes";
    }

    @PostMapping("/negocios/eliminar/{id}")
    public String eliminarNegocio(@PathVariable Integer id, HttpSession session) {
        if (!"admin".equals(session.getAttribute("usuario"))) {
            return "redirect:/login";
        }
        negocioRepository.deleteById(id);
        return "redirect:/admin/negocios";
    }

    @PostMapping("/citas/eliminar/{id}")
    public String eliminarCita(@PathVariable Integer id, HttpSession session) {
        if (!"admin".equals(session.getAttribute("usuario"))) {
            return "redirect:/login";
        }
        citaRepository.deleteById(id);
        return "redirect:/admin/citas";
    }

    @GetMapping("/negocios/ver/{id}")
    public String verNegocioAdmin(@PathVariable Integer id, Model model, HttpSession session) {
        if (!"admin".equals(session.getAttribute("usuario"))) {
            return "redirect:/login";
        }

        var negocio = negocioRepository.findById(id).orElse(null);
        model.addAttribute("negocio", negocio);
        return "/admin/adminnegociodetalle";
    }
    

}

