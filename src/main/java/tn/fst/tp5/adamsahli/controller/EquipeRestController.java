package tn.fst.tp5.adamsahli.controller;

import org.springframework.web.bind.annotation.*;
import tn.fst.tp5.adamsahli.entity.Equipe;
import tn.fst.tp5.adamsahli.service.IEquipeService;

@RestController
@RequestMapping("/equipe")
public class EquipeRestController {

    private final IEquipeService equipeService;

    public EquipeRestController(IEquipeService equipeService) {
        this.equipeService = equipeService;
    }

    /** Permet de créer une équipe en base avant les cas 3 et 6 (non détaillé dans l’énoncé mais nécessaire pour tester). */
    @PostMapping("/ajouter")
    public Equipe ajouterEquipe(@RequestBody Equipe equipe) {
        return equipeService.ajouterEquipe(equipe);
    }
}
