package kdg.be.evalebike.domain;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordHandler {

    public static final PasswordHandler instance = new PasswordHandler();

    protected final int ITERATIONS = 65536;
    protected final int K_L = 256;
    public String hashPassword(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, K_L);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(salt) + "$"+ Base64.getEncoder().encodeToString(hash);
        }catch (Exception e){
            System.err.println("Err encrypting password");
        }
        return "?";
    }

    public byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return salt;
    }

    public boolean checkPassword(String password, String encryptedPass) {
        String[] parts = encryptedPass.split("\\$");

        String storedSalt = parts[0];
        byte[] salt = Base64.getDecoder().decode(storedSalt);

        String hashedPass = hashPassword(password, salt);
        return hashedPass.equals(encryptedPass);
    }

}
