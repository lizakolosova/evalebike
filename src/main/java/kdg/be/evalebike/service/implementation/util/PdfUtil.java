package kdg.be.evalebike.service.implementation.util;

import com.lowagie.text.DocumentException;
import org.springframework.stereotype.Controller;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;

@Controller
public class PdfUtil {

    public static byte[] getBytes(String html) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ITextRenderer renderer = new ITextRenderer();
        renderer.setDocumentFromString(html);
        renderer.layout();

        try {
            renderer.createPDF(outputStream);
        } catch (DocumentException e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }

        return outputStream.toByteArray();
    }
}
