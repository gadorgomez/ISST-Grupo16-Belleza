package es.dit.isst.glowapp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.dit.isst.glowapp.dto.CitaDTO;
import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.CitaRepository;
import es.dit.isst.glowapp.repository.ClienteRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;
import es.dit.isst.glowapp.repository.ServicioRepository;


import org.springframework.security.core.Authentication;


@Controller
@RequestMapping("/citas")
public class CitaController {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ObjectMapper objectMapper;  

    @Autowired
    private NegocioRepository negocioRepository;

    @Autowired
    private ServicioRepository servicioRepository; 

    @Autowired
    private es.dit.isst.glowapp.service.EmailService emailService;

    @PostMapping("/{id}/valorar")
    public String valorarCita(@PathVariable Integer id, @RequestParam Integer puntuacion) {
        Cita cita = citaRepository.findById(id).orElse(null);

        if (cita != null && !Boolean.TRUE.equals(cita.getValorada())) {
            cita.setPuntuacion(puntuacion);
            cita.setValorada(true);
            citaRepository.save(cita);

            // Recalcular rating del negocio
            Negocio negocio = cita.getNegocio(); // Asumiendo que Cita tiene relación con Negocio

            List<Cita> citasNegocio = negocio.getCitas();

            List<Cita> citasValoradas = citasNegocio.stream()
                .filter(c -> Boolean.TRUE.equals(c.getValorada()))
                .toList();

            if (!citasValoradas.isEmpty()) {
                double suma = citasValoradas.stream().mapToInt(Cita::getPuntuacion).sum();
                double media = suma / citasValoradas.size();
                negocio.setRating(media);
                negocioRepository.save(negocio);
            }
        }

        return "redirect:/clientes/miscitas"; // O a donde prefieras redirigir
    }

    @GetMapping("/reservar/{id}")
    public String mostrarCalendarioReservas(@PathVariable Integer id, Model model) throws JsonProcessingException {
        Negocio negocio = negocioRepository.findById(id).orElse(null);
        if (negocio != null) {
            List<Cita> citas = citaRepository.findByNegocio(negocio);

            List<CitaDTO> citasDTO = citas.stream()
                .map(cita -> new CitaDTO(
                        cita.getCliente() != null ? cita.getCliente().getNombre() : "Sin cliente",
                        cita.getServicio() != null ? cita.getServicio().getTipo().name().replace("_", " ") : "",
                        cita.getFecha(),
                        cita.getHora()
                ))
                .toList();

            String citasJson = objectMapper.writeValueAsString(citasDTO); // Convertimos a JSON
            model.addAttribute("negocio", negocio);
            model.addAttribute("citasJson", citasJson); // Ahora sí, como JSON

            return "citas/reservacita";
        } else {
            return "redirect:/clientes/clienteppal";
        }
    }

    @GetMapping("/reservacita")
    public String reservaCita(Model model) throws Exception {
        //List<Cita> citas = (List<Cita>) citaRepository.findAll();// fetch citas from the database
        List<Cita> citas =  citaRepository.findAll();// fetch citas from the database
        String citasJson = objectMapper.writeValueAsString(citas);
        model.addAttribute("citasJson", citasJson);
        return "citas/reservacita";
    }

    @GetMapping("/reservar/cita")
    public String mostrarCitas(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);

        List<Cita> citas = citaRepository.findByCliente(cliente);
        model.addAttribute("citas", citas);
        return "cliente/citas";
    }

    @PostMapping("/citas/borrar/{id}")
    public String borrarCita(@PathVariable Integer id) {
        citaRepository.deleteById(id);
        return "redirect:/clientes/miscitas"; // Vuelve a recargar la lista de citas
    }
    
   
   
    @PostMapping("/reservar/cita")
    public String reservarCita(@RequestParam Integer negocioId,
                               @RequestParam String fecha,
                               @RequestParam String hora, // <-- String, ya no Integer
                               @RequestParam("servicioId") Integer servicioId,
                               Model model) {
        Integer horaInt = Integer.parseInt(hora); // conversión segura
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"))) {
            return "redirect:/login";
        }
        String nombreCliente = auth.getName(); // Este es el username
        Cliente cliente = clienteRepository.findByNombre(nombreCliente).stream().findFirst().orElse(null);
    
        Negocio negocio = negocioRepository.findById(negocioId).orElse(null);
        if (negocio != null) {
            Cita cita = new Cita();
            cita.setCliente(cliente);
            cita.setNegocio(negocio);
            cita.setFecha(fecha + " " + hora + ":00");
            cita.setHora(horaInt);
            cita.setEstado("Pendiente");
    
            Servicio servicio = servicioRepository.findById(servicioId).orElse(null);
            cita.setServicio(servicio);
    
            citaRepository.save(cita);

            // Enviar correo al cliente
            String asunto = "🧾 Confirmación de tu cita en GlowApp";
            String html = """
            <!DOCTYPE html>
            <html lang="es">
            <head>
            <meta charset="UTF-8">
            <style>
                body { font-family: Arial, sans-serif; background-color: #f7f7f7; padding: 20px; color: #333; }
                .card {
                max-width: 500px; margin: auto; background: #fff; padding: 20px;
                border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);
                }
                .logo {
                text-align: center;
                margin-bottom: 20px;
                }
                .logo img {
                width: 120px;
                }
                .details {
                font-size: 16px;
                }
                .footer {
                margin-top: 20px;
                font-size: 13px;
                color: #777;
                text-align: center;
                }
            </style>
            </head>
            <body>
            <div class="card">
                <div class="logo">
                <h1 style="font-size: 24px; color:rgb(0, 0, 0);">GlowApp</h1>
                </div>
                <h2 style="text-align:center;">¡Tu cita ha sido confirmada! </h2>
                <div class="details">
                <p><strong>Cliente:</strong> %s</p>
                <p><strong>Negocio:</strong> %s</p>
                <p><strong>Servicio:</strong> %s</p>
                <p><strong>Fecha:</strong> %s</p>
                <p><strong>Hora:</strong> %s:00</p>
                </div>
                <div class="footer">
                Gracias por confiar en GlowApp. ¡Te esperamos! ✨
                </div>
            </div>
            </body>
            </html>
            """.formatted(
                    cliente.getNombre(),
                    negocio.getNombre(),
                    servicio != null ? servicio.getTipo() + " - " + servicio.getPrecio() + "€" : "Sin servicio",
                    fecha,
                    horaInt
            );

            try {
                emailService.enviarCorreoHtml(cliente.getEmail(), asunto, html);
                System.out.println("Email destinatario: " + cliente.getEmail());
                System.out.println("Se ha enviado correctamente");
            } catch (Exception e) {
                System.err.println("Error al enviar el email: " + e.getMessage());
            }

            return "redirect:/clientes/miscitas";
        }
        return "redirect:/clientes/clienteppal";
    }

    @GetMapping("/reserva/{id}")
    public String mostrarReserva(@PathVariable Integer id, Model model) {
        Negocio negocio = negocioRepository.findById(id).orElse(null);
        if (negocio != null) {
            model.addAttribute("negocio", negocio);
            return "citas/reserva"; // Asegúrate de que el archivo esté en templates/citas/reserva.html
        } else {
            return "redirect:/clientes/clienteppal";
        }
    }

    @GetMapping("/horasDisponibles")
    @ResponseBody
    public List<Integer> obtenerHorasDisponibles(@RequestParam Integer negocioId,
                                                @RequestParam String fecha) {
        Negocio negocio = negocioRepository.findById(negocioId).orElse(null);
        if (negocio == null) {
            return List.of(); // lista vacía si no hay negocio
        }

        List<Cita> citas = citaRepository.findByNegocioAndFechaStartsWith(negocio, fecha);

        // Todas las horas posibles
        List<Integer> todasHoras = java.util.stream.IntStream.rangeClosed(10, 20).boxed().toList();

        // Horas ocupadas
        List<Integer> ocupadas = citas.stream()
            .filter(c -> c.getHora() != null)
            .map(Cita::getHora)
            .toList();

        // Devolvemos solo las horas que están libres
        return todasHoras.stream()
            .filter(h -> !ocupadas.contains(h))
            .toList();
    }


    @GetMapping("/negocio/citas")
    public String verCitasDelNegocio(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_NEGOCIO"))) {
            return "redirect:/login";
        }

        String nombre = auth.getName();
        Negocio negocio = negocioRepository.findByNombre(nombre).stream().findFirst().orElse(null);

        if (negocio == null) {
            return "redirect:/";
        }

        List<Cita> citasDelNegocio = citaRepository.findByNegocioId(negocio.getId());

        List<CitaDTO> citasDTO = citasDelNegocio.stream()
            .map(c -> new CitaDTO(
                c.getCliente() != null ? c.getCliente().getNombre() : "Sin cliente",
                c.getServicio() != null ? c.getServicio().getTipo().name().replace("_", " ") : "",
                c.getFecha(),
                c.getHora()
            ))
            .toList();

        model.addAttribute("citas", citasDTO);
        model.addAttribute("negocio", negocio);
        return "citas/citasnegocio";
    }

}
