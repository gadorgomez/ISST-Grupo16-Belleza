package es.dit.isst.glowapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

import es.dit.isst.glowapp.repository.ClienteRepository;

import es.dit.isst.glowapp.model.Cliente;

@Controller
public class FrontController {

    @Autowired
    private ClienteRepository clienteRepository;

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


    // @PostMapping("/clientes/login")
    // public String loginCliente(@RequestParam String email, @RequestParam String password, Model model) {
    //     Cliente cliente = clienteRepository.findByEmail(email);
    //     if (cliente != null && cliente.getPassword().equals(password)) {
    //         model.addAttribute("cliente", cliente);
    //         return "inicio"; // O a donde quieras redirigir
    //     }
    //     return "redirect:/registro"; // Si falla
    // }
}