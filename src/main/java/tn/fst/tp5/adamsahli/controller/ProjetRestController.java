package tn.fst.tp5.adamsahli.controller;

import org.springframework.web.bind.annotation.*;
import tn.fst.tp5.adamsahli.entity.Projet;
import tn.fst.tp5.adamsahli.service.IProjetService;

@RestController
@RequestMapping("/projet")
public class ProjetRestController {

    private final IProjetService projetService;

    public ProjetRestController(IProjetService projetService) {
        this.projetService = projetService;
    }

    @PostMapping("/ajouter-projet-et-projet-detail")
    public Projet addProjetAndProjetDetail(@RequestBody Projet p) {
        return projetService.addProjetAndProjetDetailAndAssign(p);
    }

    @PutMapping("/affecter-projet-a-projet-details/{projet-id}/{projet-details-id}")
    public void affecterProjetDetailToProjet(
            @PathVariable("projet-id") Long projetId,
            @PathVariable("projet-details-id") Long projetDetailsId) {
        projetService.assignProjetDetailToProjet(projetId, projetDetailsId);
    }

    @PutMapping("/affecter-projet-equipe/{equipe-id}/{projet-id}")
    public void affecterProjetToEquipe(
            @PathVariable("equipe-id") Long equipeId,
            @PathVariable("projet-id") Long projetId) {
        projetService.assignProjetToEquipe(equipeId, projetId);
    }

    @PostMapping("/affecter-projet-equipe/{projet-detail-id}")
    public Projet addProjetAndAffecterProjetDetailExistant(
            @PathVariable("projet-detail-id") Long projetDetailId,
            @RequestBody Projet projet) {
        return projetService.addProjetAndAssignExistingProjetDetail(projet, projetDetailId);
    }

    @PutMapping("/desaffecter-projet-detail/{projet-id}")
    public void desaffecterProjetDetail(@PathVariable("projet-id") Long projetId) {
        projetService.desaffecterProjetDetailFromProjet(projetId);
    }

    @PutMapping("/desaffecter-projet-de-equipe/{equipe-id}/{projet-id}")
    public void desaffecterProjetDeEquipe(
            @PathVariable("equipe-id") Long equipeId,
            @PathVariable("projet-id") Long projetId) {
        projetService.desaffecterProjetFromEquipe(equipeId, projetId);
    }
}
