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
import org.springframework.web.bind.annotation.RestController;

import es.dit.isst.glowapp.model.Cita;
import es.dit.isst.glowapp.repository.CitaRepository;

@RestController
@RequestMapping("/citas")
public class CitaController {

    @Autowired
    private CitaRepository citaRepository;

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
}
