package kdg.be.evalebike.webapi;

import kdg.be.evalebike.service.QRService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/qr")
public class BarcodeAPIController {

    private final QRService qrService;

    public BarcodeAPIController(QRService service){
        this.qrService=service;
    }

}
