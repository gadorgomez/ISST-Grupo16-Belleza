package es.dit.isst.glowapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.NegocioRepository;
import es.dit.isst.glowapp.repository.ServicioRepository;


@Controller
@RequestMapping("/servicios")
public class ServicioController {

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @GetMapping
    public List<Servicio> getAllServicios() {
        return (List<Servicio>) servicioRepository.findAll();
    }

    @GetMapping("/negocio/{id}")
    @ResponseBody
    public List<Servicio> getServiciosByNegocio(@PathVariable("id") Integer id) {
        return servicioRepository.findByNegocioId(id);
    }

    @PostMapping("/crear")
    public String crearServicio(@RequestParam("tipo") Servicio.TipoServicio tipo,
                                @RequestParam("precio") Double precio,
                                @RequestParam("negocioId") Integer negocioId) {

        Negocio negocio = negocioRepository.findById(negocioId).orElse(null);
        if (negocio == null) return "redirect:/";

        Servicio servicio = new Servicio();
        servicio.setTipo(tipo);
        servicio.setPrecio(precio);
        servicio.setNegocio(negocio);

        servicioRepository.save(servicio);

        return "redirect:/negocios/editar"; // o donde quieras redirigir
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarServicio(@PathVariable Integer id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_NEGOCIO"))) {
            return "redirect:/login";
        }

        String nombre = auth.getName();
        Negocio negocio = negocioRepository.findByNombre(nombre).stream().findFirst().orElse(null);

        Servicio servicio = servicioRepository.findById(id).orElse(null);
        if (servicio != null && servicio.getNegocio().getId().equals(negocio.getId())) {
            servicioRepository.deleteById(id);
        }

        return "redirect:/negocios/editar";
    }
}
