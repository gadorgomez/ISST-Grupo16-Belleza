package es.dit.isst.glowapp.controller;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.repository.ClienteRepository;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteRepository clienteRepository;

    @GetMapping
    public List<Cliente> getAllClientes() {
        return (List<Cliente>) clienteRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> getClienteById(@PathVariable Integer id) {
        return clienteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cliente> createCliente(@RequestBody Cliente cliente) throws URISyntaxException {
        Cliente savedCliente = clienteRepository.save(cliente);
        return ResponseEntity.created(new URI("/clientes/" + savedCliente.getId())).body(savedCliente);
    }

    @PostMapping("/registro")
    public String registerCliente(@RequestParam String nombre, @RequestParam String email, @RequestParam String telefono, @RequestParam String password) {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setEmail(email);
        cliente.setTelefono(telefono);
        cliente.setPassword(password);
        clienteRepository.save(cliente);
        return "redirect:/login"; // Redirige a inicio
    }

    @PostMapping("/perfil")
    public String loginCliente(@RequestParam String nombre, @RequestParam String password, Model model) {
        Cliente cliente = clienteRepository.findByNombre(nombre).stream().findFirst().orElse(null);

        if (cliente != null && cliente.getPassword().equals(password)) {
            // Login correcto: pasar datos al modelo si quieres
            model.addAttribute("cliente", cliente);
            return "cliente/cliente"; // Renderiza cliente.html
        } else {
            // Login fallido: redirigir o mostrar mensaje
            return "redirect:/registro"; // Redirige a registro
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Cliente> updateCliente(@PathVariable Integer id, @RequestBody Cliente cliente) {
        return clienteRepository.findById(id)
                .map(existingCliente -> {
                    existingCliente.setNombre(cliente.getNombre());
                    existingCliente.setEmail(cliente.getEmail());
                    existingCliente.setTelefono(cliente.getTelefono());
                    existingCliente.setPassword(cliente.getPassword());
                    clienteRepository.save(existingCliente);
                    return ResponseEntity.ok(existingCliente);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Integer id) {
        clienteRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
