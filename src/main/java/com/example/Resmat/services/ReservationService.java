package com.example.Resmat.services;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Resmat.entities.Reservation;
import com.example.Resmat.entities.TypeMateriel;
import com.example.Resmat.entities.Utilisateur;
import com.example.Resmat.repositories.EmpruntRepositorie;
import com.example.Resmat.repositories.MaterielRepositorie;
import com.example.Resmat.repositories.ReservationRepositorie;
import com.example.Resmat.repositories.TypeMaterielRepositorie;
import com.example.Resmat.repositories.UtilisateurRepositorie;
/*Dans cette classe, j'ai ajouté la logique de vérification.
Le système compare le nombre d'exemplaires disponibles avec le nombre de réservations acceptées sur la même période.
Si le nombre de réservations dépasse la capacité disponible, le système bloque l'opération et affiche un message d'erreur.
J'utilise aussi la méthode estDisponible pour vérifier si un matériel peut être réservé pendant une période donnée.
*/
@Service
public class ReservationService {

    private final ReservationRepositorie reservationRepositorie;
    private final TypeMaterielRepositorie typeMaterielRepositorie;
    private final UtilisateurRepositorie utilisateurRepositorie;
    private final MaterielRepositorie materielRepositorie;
    private final EmpruntRepositorie empruntRepositorie;

    // Format des dates dans les messages d'erreur
    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ReservationService(
            ReservationRepositorie reservationRepositorie,
            TypeMaterielRepositorie typeMaterielRepositorie,
            UtilisateurRepositorie utilisateurRepositorie,
            MaterielRepositorie materielRepositorie,
            EmpruntRepositorie empruntRepositorie) {

        this.reservationRepositorie = reservationRepositorie;
        this.typeMaterielRepositorie = typeMaterielRepositorie;
        this.utilisateurRepositorie = utilisateurRepositorie;
        this.materielRepositorie = materielRepositorie;
        this.empruntRepositorie = empruntRepositorie;
    }

    // Règle commune (US-3.5 et US-5.4)
    public boolean estDisponible(Integer idType,
                                 LocalDateTime debut,
                                 LocalDateTime fin) {

        long exemplaires =
                materielRepositorie.countByTypeMaterielIdTypeMateriel(idType);

        if (exemplaires == 0) {
            return false;
        }

        long reserves =
                reservationRepositorie.countAccepteesSurPeriode(
                        idType,
                        debut,
                        fin);

        return reserves < exemplaires;
    }

    public List<Reservation> getAllReservations() {
        return reservationRepositorie.findAll();
    }

    public Optional<Reservation> getReservationById(Integer id) {
        return reservationRepositorie.findById(id);
    }

    public List<Reservation> getReservationsParEmprunteur(Integer idUtilisateur) {
        return reservationRepositorie.findByEmprunteurIdUtilisateur(idUtilisateur);
    }

    public List<Reservation> getReservationsParGestionnaire(Integer idGestionnaire) {
        return reservationRepositorie.findByGestionnaireIdUtilisateur(idGestionnaire);
    }

    public List<Reservation> getReservationsParTypeMateriel(Integer idTypeMateriel) {
        return reservationRepositorie.findByTypeMaterielIdTypeMateriel(idTypeMateriel);
    }

    public List<Reservation> getReservationsParPeriode(
            LocalDateTime debut,
            LocalDateTime fin) {

        return reservationRepositorie.findByDateDebutBetween(debut, fin);
    }

    public List<Reservation> getReservationsEnAttente() {
        return reservationRepositorie.findByAvisIsNull();
    }

    public List<Reservation> getReservationsAcceptees() {
        return reservationRepositorie.findByAvisTrue();
    }

    public List<Reservation> getReservationsRefusees() {
        return reservationRepositorie.findByAvisFalse();
    }

    public List<Reservation> getReservationsAccepteesSansEmprunt() {
        return reservationRepositorie.findAccepteesSansEmprunt();
    }

    // Création ou modification d'une demande
    @Transactional
    public Reservation saveReservation(Reservation reservation) {

        boolean nouvelle = reservation.getIdReservation() == 0;

        if (!nouvelle) {
            Reservation existante =
                    reservationRepositorie.findById(
                            reservation.getIdReservation())
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "Réservation introuvable."));

            if (existante.getAvis() != null) {
                throw new IllegalStateException(
                        "Une réservation déjà traitée ne peut plus être modifiée.");
            }

            reservation.setDateResa(existante.getDateResa());
        }

        if (reservation.getDateDebut() == null
                || reservation.getDateFin() == null) {

            throw new IllegalArgumentException(
                    "Les dates de début et de fin sont obligatoires.");
        }

        if (!reservation.getDateFin().isAfter(
                reservation.getDateDebut())) {

            throw new IllegalArgumentException(
                    "La date de fin doit être après la date de début.");
        }

        if (nouvelle
                && reservation.getDateDebut()
                        .toLocalDate()
                        .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La date de début ne peut pas être dans le passé.");
        }

        if (reservation.getTypeMateriel() == null) {
            throw new IllegalArgumentException(
                    "Le type de matériel est obligatoire.");
        }

        if (reservation.getEmprunteur() == null) {
            throw new IllegalArgumentException(
                    "L'emprunteur est obligatoire.");
        }

        TypeMateriel type =
                typeMaterielRepositorie
                        .findById(
                                reservation.getTypeMateriel()
                                        .getIdTypeMateriel())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Type de matériel introuvable."));

        Utilisateur emprunteur =
                utilisateurRepositorie
                        .findById(
                                reservation.getEmprunteur()
                                        .getIdUtilisateur())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Emprunteur introuvable."));

        if (!type.isAuCatalogue()) {
            throw new IllegalStateException(
                    "Ce type de matériel n'est pas disponible au catalogue.");
        }

        Duration dureeDemandee =
                Duration.between(
                        reservation.getDateDebut(),
                        reservation.getDateFin());

        if (dureeDemandee.compareTo(
                Duration.ofDays(
                        type.getDureeMaxEmprunt())) > 0) {

            throw new IllegalArgumentException(
                    "La durée demandée dépasse la durée maximale d'emprunt ("
                            + type.getDureeMaxEmprunt()
                            + " jours).");
        }

        // ===== US-3.5 =====

        Integer idType = type.getIdTypeMateriel();

        if (materielRepositorie
                .countByTypeMaterielIdTypeMateriel(idType) == 0) {

            throw new IllegalStateException(
                    "Aucun exemplaire n'est enregistré pour « "
                            + type.getNom()
                            + " » : il ne peut pas être réservé pour le moment.");
        }

        if (!estDisponible(
                idType,
                reservation.getDateDebut(),
                reservation.getDateFin())) {

            throw new ConflitReservationException(
                    "Aucun exemplaire de « "
                            + type.getNom()
                            + " » n'est disponible du "
                            + reservation.getDateDebut()
                                    .format(FORMAT_DATE)
                            + " au "
                            + reservation.getDateFin()
                                    .format(FORMAT_DATE)
                            + " : tous les exemplaires sont déjà réservés. "
                            + "Choisissez d'autres dates.");
        }

        // ===================

        reservation.setTypeMateriel(type);
        reservation.setEmprunteur(emprunteur);

        if (nouvelle) {
            reservation.setDateResa(LocalDateTime.now());
            reservation.setAvis(null);
            reservation.setMotivationAvis(null);
            reservation.setGestionnaire(null);
        }

        return reservationRepositorie.save(reservation);
    }

    // Décision du gestionnaire
    @Transactional
    public Reservation traiterReservation(
            Integer idReservation,
            Integer idGestionnaire,
            boolean accepte,
            String motivation) {

        Reservation reservation =
                reservationRepositorie
                        .findById(idReservation)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Réservation introuvable."));

        if (reservation.getAvis() != null) {
            throw new IllegalStateException(
                    "Cette réservation a déjà été traitée.");
        }

        Utilisateur gestionnaire =
                utilisateurRepositorie
                        .findById(idGestionnaire)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Gestionnaire introuvable."));

        String role = gestionnaire.getRole();

        if (!UtilisateurService.ROLE_GESTIONNAIRE.equals(role)
                && !UtilisateurService.ROLE_ADMIN.equals(role)) {

            throw new IllegalStateException(
                    "Seul un gestionnaire peut traiter une réservation.");
        }

        if (accepte) {

            Integer idType =
                    reservation.getTypeMateriel()
                            .getIdTypeMateriel();

            if (!estDisponible(
                    idType,
                    reservation.getDateDebut(),
                    reservation.getDateFin())) {

                throw new IllegalStateException(
                        "Plus de matériel de ce type disponible sur cette période.");
            }

        } else if (motivation == null
                || motivation.isBlank()) {

            throw new IllegalArgumentException(
                    "Une motivation est obligatoire pour un refus.");
        }

        reservation.setGestionnaire(gestionnaire);
        reservation.setAvis(accepte);
        reservation.setMotivationAvis(motivation);

        return reservationRepositorie.save(reservation);
    }

    @Transactional
    public void deleteReservation(Integer id) {

        if (!reservationRepositorie.existsById(id)) {
            throw new IllegalArgumentException(
                    "Réservation introuvable.");
        }

        if (empruntRepositorie
                .existsByReservationIdReservation(id)) {

            throw new IllegalStateException(
                    "Suppression impossible : un emprunt est lié à cette réservation.");
        }

        reservationRepositorie.deleteById(id);
    }
}