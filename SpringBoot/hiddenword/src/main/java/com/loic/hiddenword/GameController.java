package com.loic.hiddenword;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RequestParam;

import com.loic.hiddenword.Service.Game;
import com.loic.hiddenword.Service.Gerergame;

import java.util.Map;
import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;


@CrossOrigin(origins = {
    "http://127.0.0.1:5500",
    "http://localhost:5500",
    "http://127.0.0.1:5501",
    "http://localhost:5501",
    "https://loic-laksh.github.io"
})

@RestController
public class GameController {
    
    @Autowired
    private Gerergame gerergame;

    
    @PostMapping("/api/renseignement")
    public  Map<String, String> Lancement(@RequestBody Map<String, String> json) throws Exception {
        Map<String, String> reponse = new HashMap<>();
        String nomJoueur = json.get("Nom");

        if (nomJoueur == null || nomJoueur.isBlank() || nomJoueur.length() > 30) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Le nom du joueur doit contenir entre 1 et 30 caractères");
        }

        int nbTours;
        try {
            nbTours = Integer.parseInt(json.get("NombreDeTour"));
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'élément doit être un entier");
        }
        if (nbTours>=1 && nbTours<=3 ){
            reponse.put("Nombre de tours", String.valueOf(nbTours));
        }

        else{
            throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Le nombre de tours doit être entre 1 et 3 ! " );
        
        }

        int idpartie = gerergame.creerPartie(nomJoueur, nbTours);
        reponse.put("nom du Joueur", nomJoueur);
        
        reponse.put("idpartie", String.valueOf(idpartie));
    
        return reponse;
    }

    @PostMapping("/api/renseignementmulti")
    public  Map<String, String> LancementMultijoueurPartie(@RequestBody Map<String, String> json) throws Exception {
        Map<String, String> reponse = new HashMap<>();
        String nomJoueur1 = json.get("nomJoueur1");
        String nomJoueur2 = json.get("nomJoueur2");
        if (nomJoueur1 == null || nomJoueur1.isBlank() || nomJoueur1.length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom du joueur 1 doit contenir entre 1 et 30 caractères");
        }

        if (nomJoueur2 == null || nomJoueur2.isBlank() || nomJoueur2.length() > 30) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Le nom du joueur 2 doit contenir entre 1 et 30 caractères");
        }
        int nbTours;
        try {
            nbTours = Integer.parseInt(json.get("NombreDeTour"));
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'élément doit être un entier");
        }

        if (nbTours>=1 && nbTours<=3 ){
            reponse.put("Nombre de tours", String.valueOf(nbTours));
        }
        else{
            throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "Le nombre de tours doit être entre 1 et 3 ! " );

        }

        int idpartie =gerergame.creerPartieMulti(nomJoueur1, nomJoueur2, nbTours);
        reponse.put("nom du Joueur 1", nomJoueur1);
        reponse.put("nom du Joueur 2", nomJoueur2);
        reponse.put("Nombre de tours", String.valueOf(nbTours));
        reponse.put("idpartie", String.valueOf(idpartie));


        return reponse;
    }

    @PostMapping("/api/verifier")
    public  String[] essai (@RequestBody Map<String, String> json) throws Exception {
        String essai = json.get("essai");
        if (essai == null || !essai.matches("[a-z]{5}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot doit contenir exactement 5 lettres minuscules" );
        }
        int idpartie;

        try {
            idpartie = Integer.parseInt(json.get("idpartie"));
        }
        catch (NumberFormatException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "L'élément doit être un entier"
            );
        }
        Game partie = gerergame.getPartie(idpartie);
        int nbTours = partie.getNbTour();
        String[] reponse =partie.essai(essai, nbTours);

        return reponse;
    }
            @PostMapping("/api/vainqueur")
    public  boolean vainqeur (@RequestBody Map<String, String> json) throws Exception {
        String essai = json.get("essai");
        if (essai == null || !essai.matches("[a-z]{5}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le mot doit contenir exactement 5 lettres minuscules" );
        }

        int idpartie;

        try {
            idpartie = Integer.parseInt(json.get("idpartie"));
        }
        catch (NumberFormatException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "L'élément doit être un entier"
            );
        }
        Game partie = gerergame.getPartie(idpartie);
        boolean reponse =partie.vainqueur(essai);

        return reponse;
    }

        @GetMapping("/api/score")
    public int Envoiscore(@RequestParam int idpartie) {
        Game partie = gerergame.getPartie(idpartie);
        return partie.getPoint();
    }
            @GetMapping("/api/scorej1")
    public int Envoiscorej1(@RequestParam int idpartie) {
        Game partie = gerergame.getPartie(idpartie);
        return partie.getPointJoueur1();
    }

            @GetMapping("/api/scorej2")
    public int Envoiscorej2(@RequestParam int idpartie) {
        Game partie = gerergame.getPartie(idpartie);
        return partie.getPointJoueur2();
    }

            @GetMapping("/api/reset")
    public void reset(@RequestParam int idpartie) {
        Game partie = gerergame.getPartie(idpartie);
        partie.resetScore();
    }
                @GetMapping("/api/motsecret")
    public String motsecret(@RequestParam int idpartie) {
        Game partie = gerergame.getPartie(idpartie);
        return partie.getMotSecret();
    }


            @PostMapping("/api/existe")
    public boolean existe(@RequestBody Map<String, String> body) {
        String essai = body.get("essai");

        if (essai == null || !essai.matches("[a-z]{5}")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Le mot doit contenir exactement 5 lettres minuscules"
            );
        }

        int idpartie;

        try {
            idpartie = Integer.parseInt(body.get("idpartie"));
        }
        catch (NumberFormatException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "L'élément doit être un entier"
            );
        }
        Game partie = gerergame.getPartie(idpartie);
        return partie.motExiste(essai);
    }

}

