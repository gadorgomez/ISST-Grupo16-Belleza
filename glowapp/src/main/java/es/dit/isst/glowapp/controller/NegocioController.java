package es.dit.isst.glowapp.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.NegocioRepository;


@Controller
@RequestMapping("/negocios")
public class NegocioController {

    @Autowired
    private NegocioRepository negocioRepository;

    @PostMapping("/registro")
    public String registerNegocio(@RequestParam String nombre, @RequestParam String email, @RequestParam String telefono, @RequestParam String direccion, @RequestParam String password) {
        Negocio negocio = new Negocio();
        negocio.setNombre(nombre);
        negocio.setEmail(email);
        negocio.setTelefono(telefono);
        negocio.setDireccion(direccion);
        negocio.setPassword(password);
        negocioRepository.save(negocio);
        return "redirect:/login"; // Después del registro, manda al login
    }

    @PostMapping("/perfil")
    public String loginNegocio(@RequestParam String nombre, @RequestParam String password, Model model) {

        Negocio negocio = negocioRepository.findByNombre(nombre).stream().findFirst().orElse(null);

        if (negocio != null && negocio.getPassword().equals(password)) {
            model.addAttribute("negocio", negocio); // Guardamos negocio en sesión
            return "negocio/negocio"; // Renderiza negocio.html
        } else {
            // Login fallido: redirigir o mostrar mensaje
            return "redirect:/registro"; // Redirige a registro
        }
    }

    @GetMapping("/negocios/{id}")
    public String getNegocioById(@PathVariable Integer id, Model model) {
        Optional<Negocio> negocio = negocioRepository.findById(id);
        if (negocio.isPresent()) {
            model.addAttribute("negocio", negocio.get());
            return "negocio"; // Página para mostrar información del negocio
        } else {
            return "error"; // Página de error si no se encuentra el negocio
        }
    }

    @PostMapping("/negocios/update/{id}")
    public String updateNegocio(@PathVariable Integer id,
                                @RequestParam String nombre,
                                @RequestParam String email,
                                @RequestParam String telefono,
                                Model model) {
        Optional<Negocio> optionalNegocio = negocioRepository.findById(id);
        if (optionalNegocio.isPresent()) {
            Negocio negocio = optionalNegocio.get();
            negocio.setNombre(nombre);
            negocio.setEmail(email);
            negocio.setTelefono(telefono);
            negocioRepository.save(negocio);
            model.addAttribute("negocio", negocio);
            return "negocio"; // Página para mostrar negocio actualizado
        } else {
            return "error"; // Página de error
        }
    }

    @PostMapping("/negocios/delete/{id}")
    public String deleteNegocio(@PathVariable Integer id) {
        negocioRepository.deleteById(id);
        return "redirect:/"; // Redirige a la página de inicio
    }
}
