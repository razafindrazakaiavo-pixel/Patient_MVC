package iavo.main.controller;

import iavo.main.model.Patient;
import iavo.main.model.PatientId;
import iavo.main.config.LocalNetwork;
import iavo.main.service.PatientService;
import src.MyRequest;
import src.MyResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import src.annotation.Controller;
import src.annotation.GetMapping;
import src.annotation.UrlApi;

/** Informations minimales accessibles sans connexion depuis le reseau local. */
@Controller
public class PatientPublicController {
    private final PatientService patients = new PatientService();

    @GetMapping("/api/patient")
    @UrlApi
    public Map<String, Object> patient(MyRequest request, MyResponse response) throws Exception {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        String id = request.getParameter("id");
        Map<String, Object> result = new LinkedHashMap<>();
        if (!PatientId.isValid(id)) {
            response.setStatus(400);
            result.put("erreur", "Identifiant patient invalide.");
            return result;
        }

        if (!LocalNetwork.contains(request.getClientAddress())) {
            response.setStatus(403);
            result.put("erreur", "Accès réservé au réseau local.");
            return result;
        }
        Patient patient = patients.get(id);
        if (patient == null) {
            response.setStatus(404);
            result.put("erreur", "Patient introuvable.");
            return result;
        }
        result.put("id", patient.id);
        result.put("nom", patient.nom);
        result.put("prenom", patient.prenom);
        result.put("date de naissance", patient.naissance);
        result.put("genre", patient.genre);
        result.put("adresse", patient.adresse);
        result.put("telephone", patient.telephone);
        return result;
    }
}




