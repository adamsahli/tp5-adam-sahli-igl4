package tn.fst.tp5.adamsahli.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.tp5.adamsahli.entity.Equipe;
import tn.fst.tp5.adamsahli.repository.EquipeRepository;

@Service
public class EquipeServiceImpl implements IEquipeService {

    private final EquipeRepository equipeRepository;

    public EquipeServiceImpl(EquipeRepository equipeRepository) {
        this.equipeRepository = equipeRepository;
    }

    @Override
    @Transactional
    public Equipe ajouterEquipe(Equipe equipe) {
        equipe.setId(null);
        return equipeRepository.save(equipe);
    }
}
