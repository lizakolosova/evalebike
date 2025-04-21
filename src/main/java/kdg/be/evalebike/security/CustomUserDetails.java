package kdg.be.evalebike.security;

import kdg.be.evalebike.domain.UserAccount;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;;

@Getter
public class CustomUserDetails extends org.springframework.security.core.userdetails.User {
    private final Integer id;
    private final UserAccount user;  // This will hold the actual user (Admin, Customer, etc.)

    public CustomUserDetails(Integer id, String username, String password,
                             Collection<? extends GrantedAuthority> authorities, UserAccount user) {
        super(username, password, authorities);
        this.id = id;
        this.user = user;
    }

}



