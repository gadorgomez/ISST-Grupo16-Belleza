package es.dit.isst.glowapp.controller;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.CitaRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;

@RestController
@RequestMapping("/citas")
public class CitaController {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @GetMapping
    public List<Cita> getAllCitas() {
        return (List<Cita>) citaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cita> getCitaById(@PathVariable Integer id) {
        return citaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cita> createCita(@RequestBody Cita cita) throws URISyntaxException {
        Cita savedCita = citaRepository.save(cita);
        return ResponseEntity.created(new URI("/citas/" + savedCita.getId())).body(savedCita);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cita> updateCita(@PathVariable Integer id, @RequestBody Cita cita) {
        return citaRepository.findById(id)
                .map(existingCita -> {
                    existingCita.setFecha(cita.getFecha());
                    existingCita.setEstado(cita.getEstado());
                    existingCita.setCliente(cita.getCliente());
                    existingCita.setNegocio(cita.getNegocio());
                    existingCita.setServicio(cita.getServicio());
                    citaRepository.save(existingCita);
                    return ResponseEntity.ok(existingCita);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCita(@PathVariable Integer id) {
        citaRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/citas/{id}/valorar")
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

        return "redirect:/clientes/clienteppal"; // O a donde prefieras redirigir
    }
}
