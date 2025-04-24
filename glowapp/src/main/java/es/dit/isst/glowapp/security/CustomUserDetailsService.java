package es.dit.isst.glowapp.security;

import java.util.List;
import es.dit.isst.glowapp.model.Admin;
import es.dit.isst.glowapp.model.Cliente;
import es.dit.isst.glowapp.model.Negocio;
import es.dit.isst.glowapp.repository.AdminRepository;
import es.dit.isst.glowapp.repository.ClienteRepository;
import es.dit.isst.glowapp.repository.NegocioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private NegocioRepository negocioRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Primero buscar admin
        Admin admin = adminRepository.findByNombre(username);
        if (admin != null) {
            return new UserDetailsImpl(admin.getNombre(), admin.getPassword(), "ROLE_ADMIN");
        }

        // Luego cliente
        List<Cliente> clientes = clienteRepository.findByNombre(username);
        if (clientes != null && !clientes.isEmpty()) {
            Cliente cliente = clientes.get(0);
            return new UserDetailsImpl(cliente.getNombre(), cliente.getPassword(), "ROLE_CLIENTE");
        }

        // Luego negocio
        List<Negocio> negocios = negocioRepository.findByNombre(username);
        if (negocios != null && !negocios.isEmpty()) {
            Negocio negocio = negocios.get(0);
            return new UserDetailsImpl(negocio.getNombre(), negocio.getPassword(), "ROLE_NEGOCIO");
        }

        throw new UsernameNotFoundException("Usuario no encontrado: " + username);
    }

}

