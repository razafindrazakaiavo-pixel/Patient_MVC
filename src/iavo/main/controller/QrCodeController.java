package iavo.main.controller;

import iavo.main.model.User;
import iavo.main.service.PatientService;
import iavo.main.service.QrCodeService;
import src.MyRequest;
import src.MyResponse;
import src.MySession;
import src.annotation.Controller;
import src.annotation.GetMapping;
import src.annotation.UrlApi;
import java.util.Map;
import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Path;

/** Sert le QR code uniquement au médecin ou au patient concerné. */
@Controller
public class QrCodeController {
    private final PatientService patients = new PatientService();
    private final QrCodeService qrCodes = new QrCodeService();

    @GetMapping("/patient/qrcode")
    @UrlApi
    public Map<String, String> qrCode(MyRequest request, MyResponse response) throws Exception {
        MySession session = request.getSession();
        User user = session == null ? null : (User) session.get("user");
        if (user == null) {
            response.setStatus(401);
            return Map.of("erreur", "Non connecté.");
        }

        String id = request.getParameter("id");
        if (id == null || (!"MEDECIN".equals(user.role)
                && !("PATIENT".equals(user.role) && id.equals(user.patientId)))) {
            response.setStatus(403);
            return Map.of("erreur", "Accès refusé.");
        }

        try {
            if (patients.get(id) == null) {
                response.setStatus(404);
                return Map.of("erreur", "Patient introuvable.");
            }
            Path image = qrCodes.getOrCreate(id);
            response.setHeader("Cache-Control", "private, no-store");
            response.setHeader("X-Content-Type-Options", "nosniff");
            return Map.of("image", Base64.getEncoder().encodeToString(Files.readAllBytes(image)));
        } catch (IllegalArgumentException e) {
            response.setStatus(404);
            return Map.of("erreur", "Patient introuvable.");
        } catch (Exception e) {
            throw new Exception("Impossible de générer le QR code.", e);
        }
    }
}
