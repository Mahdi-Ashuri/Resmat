package com.example.Resmat.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.Resmat.entities.Emprunt;
import com.example.Resmat.entities.Materiel;
import com.example.Resmat.entities.Reservation;
import com.example.Resmat.repositories.EmpruntRepositorie;
import com.example.Resmat.repositories.MaterielRepositorie;
import com.example.Resmat.repositories.ReservationRepositorie;

@Service
public class DetailMaterielService {

    private final MaterielRepositorie materielRepositorie;
    private final EmpruntRepositorie empruntRepositorie;
    private final ReservationRepositorie reservationRepositorie;

    public DetailMaterielService(MaterielRepositorie materielRepositorie,
                                 EmpruntRepositorie empruntRepositorie,
                                 ReservationRepositorie reservationRepositorie) {
        this.materielRepositorie = materielRepositorie;
        this.empruntRepositorie = empruntRepositorie;
        this.reservationRepositorie = reservationRepositorie;
    }

    public Optional<Materiel> getMateriel(Integer id) {
        return materielRepositorie.findById(id);
    }

    // Historique des emprunts de cet exemplaire (le plus récent en premier)
    public List<Emprunt> getEmprunts(Integer idMateriel) {
        return empruntRepositorie.findByMaterielIdMaterielOrderByDateRemiseDesc(idMateriel);
    }

    // L'exemplaire est-il actuellement chez un emprunteur ?
    public boolean estEnCours(Integer idMateriel) {
        return empruntRepositorie.existsByMaterielIdMaterielAndDateRetourEffectiveIsNull(idMateriel);
    }

    // Réservations acceptées de ce type qui ne sont pas terminées
    public List<Reservation> getReservationsAVenir(Integer idType) {
        return reservationRepositorie
                .findByTypeMaterielIdTypeMaterielAndAvisTrueAndDateFinAfterOrderByDateDebutAsc(
                        idType, LocalDateTime.now());
    }
}