package tn.fst.tp5.adamsahli;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.tp5.adamsahli.entity.Domaine;
import tn.fst.tp5.adamsahli.entity.Equipe;
import tn.fst.tp5.adamsahli.entity.Projet;
import tn.fst.tp5.adamsahli.entity.ProjetDetail;
import tn.fst.tp5.adamsahli.repository.EquipeRepository;
import tn.fst.tp5.adamsahli.repository.ProjetDetailRepository;
import tn.fst.tp5.adamsahli.repository.ProjetRepository;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProjetRestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProjetRepository projetRepository;

    @Autowired
    private ProjetDetailRepository projetDetailRepository;

    @Autowired
    private EquipeRepository equipeRepository;

    @Test
    void cas1_addProjetAndProjetDetail() throws Exception {
        Projet body = new Projet();
        body.setSujet("ERP Migration");
        ProjetDetail d = new ProjetDetail();
        d.setDescription("Phase 1");
        d.setTechnologie("Spring");
        d.setCout(10_000L);
        d.setDateDebut(new Date());
        body.setProjetDetail(d);

        mockMvc.perform(
                        post("/projet/ajouter-projet-et-projet-detail")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.sujet").value("ERP Migration"))
                .andExpect(jsonPath("$.projetDetail.id").exists())
                .andExpect(jsonPath("$.projetDetail.description").value("Phase 1"));

        assertThat(projetRepository.count()).isEqualTo(1);
        assertThat(projetDetailRepository.count()).isEqualTo(1);
    }

    @Test
    void cas2_assignProjetDetailToExistingProjet() throws Exception {
        Projet p = new Projet();
        p.setSujet("P");
        p = projetRepository.save(p);

        ProjetDetail d = new ProjetDetail();
        d.setDescription("D");
        d.setTechnologie("Java");
        d.setCout(1L);
        d.setDateDebut(new Date());
        d = projetDetailRepository.save(d);

        mockMvc.perform(
                        put("/projet/affecter-projet-a-projet-details/{projet-id}/{projet-details-id}",
                                p.getId(), d.getId()))
                .andExpect(status().isOk());

        Projet reloaded = projetRepository.findById(p.getId()).orElseThrow();
        assertThat(reloaded.getProjetDetail()).isNotNull();
        assertThat(reloaded.getProjetDetail().getId()).isEqualTo(d.getId());
    }

    @Test
    void cas3_assignProjetToEquipe() throws Exception {
        Equipe e = new Equipe();
        e.setNom("Alpha");
        e.setDomaine(Domaine.SIM);
        e = equipeRepository.save(e);
        Long equipeId = e.getId();

        Projet p = new Projet();
        p.setSujet("P");
        p = projetRepository.save(p);

        mockMvc.perform(put("/projet/affecter-projet-equipe/{equipe-id}/{projet-id}", equipeId, p.getId()))
                .andExpect(status().isOk());

        assertThat(projetRepository.findById(p.getId()).orElseThrow().getEquipes())
                .anyMatch(eq -> eq.getId().equals(equipeId));
    }

    @Test
    void cas4_addProjetAndAssignExistingDetail() throws Exception {
        ProjetDetail d = new ProjetDetail();
        d.setDescription("Existant");
        d.setTechnologie("JEE");
        d.setCout(5L);
        d.setDateDebut(new Date());
        d = projetDetailRepository.save(d);

        Projet body = new Projet();
        body.setSujet("Nouveau projet");

        mockMvc.perform(
                        post("/projet/affecter-projet-equipe/{projet-detail-id}", d.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("Nouveau projet"))
                .andExpect(jsonPath("$.projetDetail.description").value("Existant"));

        assertThat(projetRepository.count()).isEqualTo(1);
    }

    @Test
    void cas5_desaffecterProjetDetail() throws Exception {
        Projet p = new Projet();
        p.setSujet("P");
        ProjetDetail d = new ProjetDetail();
        d.setDescription("D");
        d.setTechnologie("T");
        d.setCout(1L);
        d.setDateDebut(new Date());
        p.setProjetDetail(d);
        p = projetRepository.save(p);

        mockMvc.perform(put("/projet/desaffecter-projet-detail/{projet-id}", p.getId()))
                .andExpect(status().isOk());

        Projet reloaded = projetRepository.findById(p.getId()).orElseThrow();
        assertThat(reloaded.getProjetDetail()).isNull();
        assertThat(projetDetailRepository.findById(d.getId())).isPresent();
        assertThat(projetDetailRepository.findById(d.getId()).orElseThrow().getProjet()).isNull();
    }

    @Test
    void cas6_desaffecterProjetFromEquipe() throws Exception {
        Equipe e = new Equipe();
        e.setNom("E");
        e.setDomaine(Domaine.NIDS);
        e = equipeRepository.save(e);
        Long equipeId = e.getId();

        Projet p = new Projet();
        p.setSujet("P");
        p.getEquipes().add(e);
        p = projetRepository.save(p);

        mockMvc.perform(
                        put("/projet/desaffecter-projet-de-equipe/{equipe-id}/{projet-id}", equipeId, p.getId()))
                .andExpect(status().isOk());

        assertThat(projetRepository.findById(p.getId()).orElseThrow().getEquipes())
                .noneMatch(eq -> eq.getId().equals(equipeId));
    }

    @Test
    void ajouterEquipe_viaRest() throws Exception {
        Equipe body = new Equipe();
        body.setNom("Alpha");
        body.setDomaine(Domaine.ERPBI);

        mockMvc.perform(
                        post("/equipe/ajouter")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nom").value("Alpha"));

        assertThat(equipeRepository.count()).isEqualTo(1);
    }
}
