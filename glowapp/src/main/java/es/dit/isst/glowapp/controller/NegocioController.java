package es.dit.isst.glowapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.DeleteMapping;
// import org.springframework.web.bind.annotation.PutMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.http.ResponseEntity;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.NegocioRepository;

import java.util.Optional;

@Controller
public class NegocioController {

    @Autowired
    private NegocioRepository negocioRepository;

    @GetMapping("/negocios/register")
    public String showRegisterForm() {
        return "registro"; // Muestra el formulario de registro (registro.html)
    }

    @PostMapping("/negocios/register")
    public String registerNegocio(@RequestParam String nombre,
                                  @RequestParam String email,
                                  @RequestParam String telefono,
                                  @RequestParam String password,
                                  Model model) {
        Negocio negocio = new Negocio();
        negocio.setNombre(nombre);
        negocio.setEmail(email);
        negocio.setTelefono(telefono);
        negocio.setPassword(password);
        
        negocioRepository.save(negocio);

        model.addAttribute("negocio", negocio);
        return "inicio"; // Redirige a la página de inicio (inicio.html)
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
