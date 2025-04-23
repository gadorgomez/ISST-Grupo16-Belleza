package es.dit.isst.glowapp.controller;


import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import es.dit.isst.glowapp.dto.ServicioListWrapper;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.NegocioRepository;
import jakarta.servlet.http.HttpSession;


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

        double[] coordenadas = obtenerCoordenadasDesdeDireccion(direccion);
        if (coordenadas != null) {
            negocio.setLatitud(coordenadas[0]);
            negocio.setLongitud(coordenadas[1]);
        }

        return "redirect:/login"; // Después del registro, manda al login
    }

    @PostMapping("/perfil")
    public String loginNegocio(@RequestParam String nombre, @RequestParam String password, Model model, HttpSession session) {

        Negocio negocio = negocioRepository.findByNombre(nombre).stream().findFirst().orElse(null);

        if (negocio != null && negocio.getPassword().equals(password)) {
            model.addAttribute("negocio", negocio); 
            session.setAttribute("negocio", negocio); // Guardamos negocio en sesión
            return "redirect:/negocios/negocio"; // Renderiza negocio.html
        } else {
            // Login fallido: redirigir o mostrar mensaje
            return "redirect:/registro"; // Redirige a registro
        }
    }

    @GetMapping("/negocio")
    public String mostrarNegocio(HttpSession session, Model model) {
        Negocio sesionNegocio = (Negocio) session.getAttribute("negocio");

        if (sesionNegocio != null) {
            // Recargar desde la base de datos para evitar lazy init
            Negocio negocio = negocioRepository.findById(sesionNegocio.getId()).orElse(null);

            if (negocio != null) {
                negocio.getServicios().size(); // 🔥 fuerza la carga de los servicios
                model.addAttribute("negocio", negocio);
                return "negocio/negocio";
            }
        }
        return "redirect:/login";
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

    @GetMapping("/editar")
    public String mostrarFormularioEditar(HttpSession session, Model model) {
        Negocio negocioSession = (Negocio) session.getAttribute("negocio");
        if (negocioSession == null) {
            return "redirect:/login";
        }
        // Volver a cargar el negocio completo desde BBDD para evitar problemas Lazy
        Optional<Negocio> negocioOptional = negocioRepository.findById(negocioSession.getId());
        if (negocioOptional.isPresent()) {
            Negocio negocio = negocioOptional.get();
            // Forzar carga de servicios (Lazy Initialization)
            negocio.getServicios().size(); // Esto inicializa la colección
            model.addAttribute("negocio", negocio);
            return "negocio/editarnegocio";
        } else {
            return "redirect:/";
        }
    }

    @PostMapping("/editar")
    public String editarNegocio(@RequestParam Integer id,
                                @RequestParam String direccion,
                                @RequestParam String telefono,
                                @RequestParam String email,
                                @RequestParam String password,
                                @RequestParam(required = false) MultipartFile imagenFile,
                                @RequestParam(required = false) String descripcion,
                                @RequestParam(required = false) String horario,
                                @ModelAttribute ServicioListWrapper serviciosWrapper,
                                Model model, HttpSession session) {
        // Verificar si el negocio está en sesión
        Negocio negocioSession = (Negocio) session.getAttribute("negocio");
        if (negocioSession == null) {
            return "redirect:/login";
        }
        // Buscar el negocio
        Negocio negocio = negocioRepository.findById(id).orElse(null);
        if (negocio != null) {
            negocio.setDireccion(direccion);
            negocio.setTelefono(telefono);
            negocio.setEmail(email);
            negocio.setPassword(password);
            // negocio.setImagen(imagenFile);
            negocio.setDescripcion(descripcion);
            negocio.setHorario(horario);

            // Obtener coordenadas de la dirección
            double[] coordenadas = obtenerCoordenadasDesdeDireccion(direccion);
            if (coordenadas != null) {
                negocio.setLatitud(coordenadas[0]);
                negocio.setLongitud(coordenadas[1]);
            }

            // Convertir imagen a base64 si se sube
            if (imagenFile != null && !imagenFile.isEmpty()) {
                try {
                    byte[] bytes = imagenFile.getBytes();
                    String base64Image = Base64.getEncoder().encodeToString(bytes);
                    negocio.setImagen(base64Image);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            // Actualizar servicios directamente con tu modelo
            List<Servicio> serviciosForm = serviciosWrapper.getServicios();
            if (serviciosForm != null) {
                for (Servicio s : serviciosForm) {
                    s.setNegocio(negocio); // Relación bidireccional
                }
                negocio.setServicios(serviciosForm);
            }
            negocioRepository.save(negocio);
            model.addAttribute("negocio", negocio); // Actualizamos en sesión
            session.setAttribute("negocio", negocio); // Actualizamos en sesión
            return "redirect:/negocios/negocio";
        } else {
            return "redirect:/";
        }
    }

    @GetMapping("/negociosubi")
    @ResponseBody
    public List<Negocio> obtenerNegociosConUbicacion() {
        return negocioRepository.findAll().stream()
            .filter(n -> n.getLatitud() != null && n.getLongitud() != null)
            .toList();
    }

    private double[] obtenerCoordenadasDesdeDireccion(String direccion) {
        try {
            String url = "https://nominatim.openstreetmap.org/search?q=" +
                         direccion.replace(" ", "+") + "&format=json&limit=1";
    
            RestTemplate restTemplate = new RestTemplate();
    
            // Establecer User-Agent (requerido por Nominatim)
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.add("User-Agent", "GlowApp/1.0 (contacto@glowapp.com)");
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
    
            org.springframework.http.ResponseEntity<String> response = restTemplate.exchange(
                url,
                org.springframework.http.HttpMethod.GET,
                entity,
                String.class
            );
    
            JSONArray json = new JSONArray(response.getBody());
            if (!json.isEmpty()) {
                JSONObject resultado = json.getJSONObject(0);
                double lat = resultado.getDouble("lat");
                double lon = resultado.getDouble("lon");
                return new double[]{lat, lon};
            }
        } catch (Exception e) {
            System.err.println("Error al geocodificar: " + e.getMessage());
        }
    
        return null;
    }

    @PostMapping("/negocios/delete/{id}")
    public String deleteNegocio(@PathVariable Integer id) {
        negocioRepository.deleteById(id);
        return "redirect:/"; // Redirige a la página de inicio
    }

}
