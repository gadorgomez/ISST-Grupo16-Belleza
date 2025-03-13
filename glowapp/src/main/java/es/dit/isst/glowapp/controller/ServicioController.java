package es.dit.isst.glowapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.dit.isst.glowapp.model.Servicio;
import es.dit.isst.glowapp.repository.ServicioRepository;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@RestController
@RequestMapping("/servicios")
public class ServicioController {

    @Autowired
    private ServicioRepository servicioRepository;

    @GetMapping
    public List<Servicio> getAllServicios() {
        return (List<Servicio>) servicioRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Servicio> getServicioById(@PathVariable Integer id) {
        return servicioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Servicio> createServicio(@RequestBody Servicio servicio) throws URISyntaxException {
        Servicio savedServicio = servicioRepository.save(servicio);
        return ResponseEntity.created(new URI("/servicios/" + savedServicio.getId())).body(savedServicio);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Servicio> updateServicio(@PathVariable Integer id, @RequestBody Servicio servicio) {
        return servicioRepository.findById(id)
                .map(existingServicio -> {
                    existingServicio.setNombre(servicio.getNombre());
                    existingServicio.setPrecio(servicio.getPrecio());
                    existingServicio.setDuracion(servicio.getDuracion());
                    servicioRepository.save(existingServicio);
                    return ResponseEntity.ok(existingServicio);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServicio(@PathVariable Integer id) {
        servicioRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
