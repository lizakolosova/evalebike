package kdg.be.evalebike;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.JdbcConnectionDetails;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Map;

@SpringBootApplication
public class EVaLeBikeApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(EVaLeBikeApplication.class, args);
        System.out.println("Loaded JdbcConnectionDetails beans:");
        Map<String, JdbcConnectionDetails> beans = ctx.getBeansOfType(JdbcConnectionDetails.class);
        beans.forEach((name, bean) -> System.out.println(name + ": " + bean.getClass().getName()));
    }
}

