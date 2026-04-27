package tn.fst.tp5.adamsahli.service;

import tn.fst.tp5.adamsahli.entity.Projet;

public interface IProjetService {

    Projet addProjetAndProjetDetailAndAssign(Projet projet);

    void assignProjetDetailToProjet(Long projetId, Long projetDetailId);

    void assignProjetToEquipe(Long equipeId, Long projetId);

    Projet addProjetAndAssignExistingProjetDetail(Projet projet, Long projetDetailId);

    void desaffecterProjetDetailFromProjet(Long projetId);

    void desaffecterProjetFromEquipe(Long equipeId, Long projetId);
}
