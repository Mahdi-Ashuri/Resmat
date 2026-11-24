package com.example.Resmat.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.Resmat.entities.Materiel;
import com.example.Resmat.entities.TypeMateriel;
import com.example.Resmat.services.DetailMaterielService;

@Controller
@RequestMapping("/materiels")
public class MaterielDetailController {

    private final DetailMaterielService detailService;

    public MaterielDetailController(DetailMaterielService detailService) {
        this.detailService = detailService;
    }

    @GetMapping("/{id:\\d+}")
    public String details(
            @PathVariable("id") Integer id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Optional<Materiel> trouve = detailService.getMateriel(id);

        if (trouve.isEmpty()) {
            redirectAttributes.addFlashAttribute("erreur", "Matériel introuvable.");
            return "redirect:/materiels";
        }

        Materiel materiel = trouve.get();
        TypeMateriel type = materiel.getTypeMateriel();

        boolean enCours = detailService.estEnCours(id);

        model.addAttribute("materiel", materiel);
        model.addAttribute("type", type);
        model.addAttribute("categorie", type.getCategorie());

        model.addAttribute("statutDisponible", materiel.isDisponible());
        model.addAttribute("statutEnCours",
                !materiel.isDisponible() && enCours);
        model.addAttribute("statutHorsService",
                !materiel.isDisponible() && !enCours);

        model.addAttribute("emprunts",
                detailService.getEmprunts(id));

        model.addAttribute("reservations",
                detailService.getReservationsAVenir(type.getIdTypeMateriel()));

        return "materiels/details";
    }
}