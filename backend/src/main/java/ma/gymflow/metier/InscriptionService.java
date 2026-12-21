package ma.gymflow.metier;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import ma.gymflow.dao.IUtilisateurDao;
import ma.gymflow.model.Membre;
import ma.gymflow.model.Utilisateur;
import ma.gymflow.utils.PasswordUtil;

/** Valide puis crée ensemble le compte client et sa fiche membre. */
public class InscriptionService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final IUtilisateurDao utilisateurDao;
    private final MembreService membreService;

    public InscriptionService(IUtilisateurDao utilisateurDao, MembreService membreService) {
        this.utilisateurDao = utilisateurDao;
        this.membreService = membreService;
    }

    public List<String> register(Membre membre, String password, String confirmation)
            throws SQLException {
        List<String> errors = new ArrayList<>(membreService.validate(membre, true));
        if (membre == null) {
            return errors;
        }
        membre.setEmail(membre.getEmail().trim().toLowerCase(Locale.ROOT));
        if (membre.getNom().length() + membre.getPrenom().length() > 98) {
            errors.add("Le nom et le prénom sont trop longs.");
        }
        if (membre.getSexe() != null && !membre.getSexe().isBlank()
                && !List.of("Femme", "Homme").contains(membre.getSexe())) {
            errors.add("Choisissez une valeur valide pour le sexe.");
        }
        if (password == null || password.length() < 8 || password.length() > 200) {
            errors.add("Le mot de passe doit contenir au moins 8 caractères.");
        } else if (!password.equals(confirmation)) {
            errors.add("Les deux mots de passe ne correspondent pas.");
        }
        if (errors.isEmpty() && utilisateurDao.findByEmail(membre.getEmail()).isPresent()) {
            errors.add("Cette adresse e-mail possède déjà un compte.");
        }
        if (!errors.isEmpty()) {
            return errors;
        }

        Utilisateur user = new Utilisateur();
        user.setNom(membre.getPrenom() + " " + membre.getNom());
        user.setEmail(membre.getEmail());
        user.setRole("CLIENT");
        user.setPasswordHash(PasswordUtil.hash(password));
        utilisateurDao.createClientAccount(user, membre);
        return List.of();
    }
}
