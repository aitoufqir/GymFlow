package ma.gymflow.metier;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import ma.gymflow.dao.IMembreDao;
import ma.gymflow.model.Membre;

/** Vérifie les règles métier des adhérents avant l'accès à la base. */
public class MembreService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final IMembreDao dao;

    public MembreService(IMembreDao dao) {
        this.dao = dao;
    }

    public List<Membre> findAll(String keyword) throws SQLException {
        return dao.findAll(keyword);
    }

    public Optional<Membre> findById(int id) throws SQLException {
        return dao.findById(id);
    }

    public List<String> save(Membre membre) throws SQLException {
        boolean creation = membre != null && membre.getId() == 0;
        List<String> erreurs = validate(membre, creation);
        if (!erreurs.isEmpty()) {
            return erreurs;
        }

        if (creation) {
            dao.create(membre);
        } else if (!dao.update(membre)) {
            erreurs.add("Cet adhérent n'existe plus.");
        }
        return erreurs;
    }

    public List<String> updateClientProfile(Membre membre) throws SQLException {
        List<String> errors = validate(membre, false);
        if (errors.isEmpty() && !dao.updateClientProfile(membre)) {
            errors.add("Le profil du compte n'a pas pu être mis à jour.");
        }
        return errors;
    }

    public boolean delete(int id) throws SQLException {
        return id > 0 && dao.delete(id);
    }

    /** Nettoie et valide les champs, puis retourne les erreurs à afficher. */
    public List<String> validate(Membre membre, boolean creation) throws SQLException {
        List<String> erreurs = new ArrayList<>();
        if (membre == null) {
            erreurs.add("Les informations de l'adhérent sont obligatoires.");
            return erreurs;
        }

        nettoyerChamps(membre);
        verifierNom(membre.getNom(), "nom", erreurs);
        verifierNom(membre.getPrenom(), "prénom", erreurs);
        verifierEmail(membre.getEmail(), erreurs);
        verifierTelephone(membre.getTelephone(), erreurs);

        if (!List.of("Mensuel", "Trimestriel", "Annuel").contains(membre.getForfait())) {
            erreurs.add("Choisissez un abonnement valide.");
        }
        if (!List.of("Actif", "Suspendu").contains(membre.getStatut())) {
            erreurs.add("Choisissez un statut valide.");
        }
        if (membre.getSexe() != null && !membre.getSexe().isBlank()
                && !List.of("Femme", "Homme").contains(membre.getSexe())) {
            erreurs.add("La valeur du sexe est invalide.");
        }

        if (erreurs.isEmpty()) {
            Optional<Membre> membreExistant = dao.findByEmail(membre.getEmail());
            boolean emailUtiliseParUnAutre = membreExistant.isPresent()
                    && (creation || membreExistant.get().getId() != membre.getId());
            if (emailUtiliseParUnAutre) {
                erreurs.add("Cette adresse e-mail est déjà utilisée.");
            }
        }
        return erreurs;
    }

    /** Supprime les espaces superflus et normalise l'adresse e-mail. */
    private void nettoyerChamps(Membre membre) {
        membre.setNom(nettoyer(membre.getNom()));
        membre.setPrenom(nettoyer(membre.getPrenom()));
        membre.setEmail(nettoyer(membre.getEmail()).toLowerCase(Locale.ROOT));
        membre.setTelephone(nettoyer(membre.getTelephone()));
        membre.setSexe(membre.getSexe() == null || membre.getSexe().isBlank()
                ? null : membre.getSexe().trim());
        membre.setForfait(nettoyer(membre.getForfait()));
        membre.setStatut(nettoyer(membre.getStatut()));
    }

    /** Vérifie que le nom et le prénom ont une longueur acceptée. */
    private void verifierNom(String valeur, String champ, List<String> erreurs) {
        if (valeur.length() < 2 || valeur.length() > 80) {
            String libelle = "nom".equals(champ) ? "Le nom" : "Le prénom";
            erreurs.add(libelle + " doit contenir entre 2 et 80 caractères.");
        }
    }

    /** Vérifie le format et la longueur de l'adresse e-mail. */
    private void verifierEmail(String email, List<String> erreurs) {
        if (email.length() > 150 || !EMAIL.matcher(email).matches()) {
            erreurs.add("L'adresse e-mail est invalide.");
        }
    }

    /** Vérifie le format du téléphone s'il a été renseigné. */
    private void verifierTelephone(String telephone, List<String> erreurs) {
        if (!telephone.isBlank() && !telephone.matches("^[+0-9() .-]{7,25}$")) {
            erreurs.add("Le numéro de téléphone est invalide.");
        }
    }

    /** Remplace une valeur nulle par une chaîne vide et retire ses espaces externes. */
    private String nettoyer(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }
}
