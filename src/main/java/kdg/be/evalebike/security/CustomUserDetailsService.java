package kdg.be.evalebike.security;

import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.repository.SuperAdminRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final AdminRepository adminRepository;
    private final SuperAdminRepository superAdminRepository;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;

    public CustomUserDetailsService(AdminRepository adminRepository,
                                    SuperAdminRepository superAdminRepository,
                                    CustomerRepository customerRepository,
                                    TechnicianRepository technicianRepository) {
        this.adminRepository = adminRepository;
        this.superAdminRepository = superAdminRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
    }

    @Override
    public UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {
        Optional<SuperAdmin> superAdmin = superAdminRepository.findByEmail(username);
        if (superAdmin.isPresent()) {
            return createUserDetails(superAdmin.get(), superAdmin.get().getRole());
        }

        Optional<Admin> admin = adminRepository.findByEmail(username);
        if (admin.isPresent()) {
            if (admin.get().getStatus() != UserStatus.APPROVED) {
                throw new DisabledException("Your Admin account is not approved yet.");
            }
            return createUserDetails(admin.get(), admin.get().getRole());
        }

        Optional<Technician> technician = technicianRepository.findByEmail(username);
        if (technician.isPresent()) {
            if (technician.get().getStatus() != UserStatus.APPROVED) {
                throw new DisabledException("Your Technician account is not approved yet.");
            }
            return createUserDetails(technician.get(), technician.get().getRole());
        }

        Optional<Customer> customer = customerRepository.findByEmail(username);
        if (customer.isPresent()) {
            return createUserDetails(customer.get(), customer.get().getRole());
        }

        throw new UsernameNotFoundException("UserAccount not found with username: " + username);
    }


//    private CustomUserDetails createUserDetails(UserAccount user, String role) {
//        String username;
//        String password;
//        Integer id;
//
//        switch (user) {
//            case SuperAdmin sa -> {
//                username = sa.getEmail();
//                password = sa.getPassword();
//                id = sa.getId();
//            }
//            case Admin a -> {
//                username = a.getEmail();
//                password = a.getPassword();
//                id = a.getId();
//            }
//            case Customer c -> {
//                username = c.getEmail();
//                password = c.getPassword();
//                id = c.getId();
//            }
//            case Technician t -> {
//                username = t.getEmail();
//                password = t.getPassword();
//                id = t.getId();
//            }
//            case null, default -> throw new IllegalArgumentException("Unknown user type");
//        }
//
//        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);
//
//        return new CustomUserDetails(id, username, password, Collections.singletonList(authority), user);
//    }


    private CustomUserDetails createUserDetails(UserAccount user, String role) {
        String username = null;
        String password = null;
        Integer id = null;

        if (user instanceof SuperAdmin) {
            SuperAdmin sa = (SuperAdmin) user;
            username = sa.getEmail();
            password = sa.getPassword();
            id = sa.getId();
        } else if (user instanceof Admin) {
            Admin a = (Admin) user;
            username = a.getEmail();
            password = a.getPassword();
            id = a.getId();
        } else if (user instanceof Customer) {
            Customer c = (Customer) user;
            username = c.getEmail();
            password = c.getPassword();
            id = c.getId();
        } else if (user instanceof Technician) {
            Technician t = (Technician) user;
            username = t.getEmail();
            password = t.getPassword();
            id = t.getId();
        } else if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        } else {
            throw new IllegalArgumentException("Unknown user type: " + user.getClass().getName());
        }

        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role);

        return new CustomUserDetails(id, username, password, Collections.singletonList(authority), user);
    }
}


