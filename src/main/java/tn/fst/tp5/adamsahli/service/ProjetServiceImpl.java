package tn.fst.tp5.adamsahli.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.tp5.adamsahli.entity.Equipe;
import tn.fst.tp5.adamsahli.entity.Projet;
import tn.fst.tp5.adamsahli.entity.ProjetDetail;
import tn.fst.tp5.adamsahli.repository.EquipeRepository;
import tn.fst.tp5.adamsahli.repository.ProjetDetailRepository;
import tn.fst.tp5.adamsahli.repository.ProjetRepository;

@Service
public class ProjetServiceImpl implements IProjetService {

    private final ProjetRepository projetRepository;
    private final ProjetDetailRepository projetDetailRepository;
    private final EquipeRepository equipeRepository;

    public ProjetServiceImpl(
            ProjetRepository projetRepository,
            ProjetDetailRepository projetDetailRepository,
            EquipeRepository equipeRepository) {
        this.projetRepository = projetRepository;
        this.projetDetailRepository = projetDetailRepository;
        this.equipeRepository = equipeRepository;
    }

    @Override
    @Transactional
    public Projet addProjetAndProjetDetailAndAssign(Projet projet) {
        ProjetDetail detail = projet.getProjetDetail();
        if (detail == null) {
            throw new IllegalArgumentException("Le corps doit contenir un projetDetail");
        }
        detail.setId(null);
        projet.setId(null);
        projet.setProjetDetail(null);
        detail.setProjet(null);
        Projet saved = projetRepository.save(projet);
        detail.setProjet(saved);
        saved.setProjetDetail(detail);
        return projetRepository.save(saved);
    }

    @Override
    @Transactional
    public void assignProjetDetailToProjet(Long projetId, Long projetDetailId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable: " + projetId));
        ProjetDetail detail = projetDetailRepository.findById(projetDetailId)
                .orElseThrow(() -> new EntityNotFoundException("ProjetDetail introuvable: " + projetDetailId));
        unlinkProjetDetailIfNeeded(detail, projet);
        unlinkProjetDetailIfNeeded(projet);
        projet.setProjetDetail(detail);
        projetRepository.save(projet);
    }

    @Override
    @Transactional
    public void assignProjetToEquipe(Long equipeId, Long projetId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new EntityNotFoundException("Equipe introuvable: " + equipeId));
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable: " + projetId));
        projet.setEquipe(equipe);
        projetRepository.save(projet);
    }

    @Override
    @Transactional
    public Projet addProjetAndAssignExistingProjetDetail(Projet projet, Long projetDetailId) {
        ProjetDetail detail = projetDetailRepository.findById(projetDetailId)
                .orElseThrow(() -> new EntityNotFoundException("ProjetDetail introuvable: " + projetDetailId));
        projet.setId(null);
        projet.setProjetDetail(null);
        Projet saved = projetRepository.save(projet);
        unlinkProjetDetailIfNeeded(detail, saved);
        unlinkProjetDetailIfNeeded(saved);
        saved.setProjetDetail(detail);
        return projetRepository.save(saved);
    }

    @Override
    @Transactional
    public void desaffecterProjetDetailFromProjet(Long projetId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable: " + projetId));
        ProjetDetail detail = projet.getProjetDetail();
        if (detail != null) {
            projet.setProjetDetail(null);
            detail.setProjet(null);
            projetRepository.save(projet);
            projetDetailRepository.save(detail);
        }
    }

    @Override
    @Transactional
    public void desaffecterProjetFromEquipe(Long equipeId, Long projetId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new EntityNotFoundException("Projet introuvable: " + projetId));
        Equipe equipe = projet.getEquipe();
        if (equipe == null || !equipe.getId().equals(equipeId)) {
            throw new IllegalStateException("Ce projet n'est pas affecté à l'équipe " + equipeId);
        }
        projet.setEquipe(null);
        projetRepository.save(projet);
    }

    private void unlinkProjetDetailIfNeeded(ProjetDetail detail, Projet futureProjet) {
        Projet current = detail.getProjet();
        if (current != null && !current.getId().equals(futureProjet.getId())) {
            current.setProjetDetail(null);
            projetRepository.save(current);
        }
    }

    private void unlinkProjetDetailIfNeeded(Projet projet) {
        if (projet.getProjetDetail() != null) {
            ProjetDetail current = projet.getProjetDetail();
            projet.setProjetDetail(null);
            projetDetailRepository.save(current);
            projetRepository.save(projet);
        }
    }
}
