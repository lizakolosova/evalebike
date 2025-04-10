package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.service.QRService;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class QRServiceImpl implements QRService {


    @Override
    public byte[] generateQRCode(String link) {
        //+1
        return null;
    }
}
