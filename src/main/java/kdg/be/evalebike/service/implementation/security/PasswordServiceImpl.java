//package kdg.be.evalebike.service.implementation.security;
//
//import kdg.be.evalebike.service.PasswordService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.stereotype.Service;
//
//@Service
//public class PasswordServiceImpl implements PasswordService {
//    private final BCryptPasswordEncoder passwordEncoder;
//
//    @Autowired
//    public PasswordServiceImpl(BCryptPasswordEncoder passwordEncoder) {
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    public String encode(String password) {
//        return passwordEncoder.encode(password);
//    }
//
//    public boolean matches(String rawPassword, String encodedPassword) {
//        return passwordEncoder.matches(rawPassword, encodedPassword);
//    }
//}
