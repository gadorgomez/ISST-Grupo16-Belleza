package es.dit.isst.glowapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.NegocioRepository;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@RestController
@RequestMapping("/negocios")
public class NegocioController {

    @Autowired
    private NegocioRepository negocioRepository;

    @GetMapping
    public List<Negocio> getAllNegocios() {
        return (List<Negocio>) negocioRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Negocio> getNegocioById(@PathVariable Integer id) {
        return negocioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Negocio> createNegocio(@RequestBody Negocio negocio) throws URISyntaxException {
        Negocio savedNegocio = negocioRepository.save(negocio);
        return ResponseEntity.created(new URI("/negocios/" + savedNegocio.getId())).body(savedNegocio);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Negocio> updateNegocio(@PathVariable Integer id, @RequestBody Negocio negocio) {
        return negocioRepository.findById(id)
                .map(existingNegocio -> {
                    existingNegocio.setNombre(negocio.getNombre());
                    existingNegocio.setDireccion(negocio.getDireccion());
                    existingNegocio.setTelefono(negocio.getTelefono());
                    negocioRepository.save(existingNegocio);
                    return ResponseEntity.ok(existingNegocio);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNegocio(@PathVariable Integer id) {
        negocioRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
