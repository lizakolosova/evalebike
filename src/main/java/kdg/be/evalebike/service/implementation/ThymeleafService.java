package kdg.be.evalebike.service.implementation;

import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Service
public class ThymeleafService {

    private final TemplateEngine templateEngine;

    public ThymeleafService(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public String process(String templateName, Map<String, Object> model) {
        Context context = new Context();
        context.setVariables(model);
        return templateEngine.process(templateName, context);
    }
}
