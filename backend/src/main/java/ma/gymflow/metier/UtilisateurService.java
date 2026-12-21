package ma.gymflow.metier;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import ma.gymflow.dao.IUtilisateurDao;
import ma.gymflow.model.Utilisateur;
import ma.gymflow.utils.PasswordUtil;

/** Applique les règles métier et vérifie les comptes gestionnaires. */
public class UtilisateurService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final IUtilisateurDao dao;

    public UtilisateurService(IUtilisateurDao dao) {
        this.dao = dao;
    }

    public List<Utilisateur> findAll() throws SQLException {
        return dao.findAll();
    }

    /** Retourne le compte si l'adresse et le mot de passe sont corrects. */
    public Optional<Utilisateur> authenticate(String email, String password) throws SQLException {
        if (email == null || password == null || email.length() > 150 || password.length() > 200) {
            return Optional.empty();
        }
        Optional<Utilisateur> utilisateur = dao.findByEmail(email.trim().toLowerCase(Locale.ROOT));
        if (utilisateur.isPresent()
                && PasswordUtil.verify(password, utilisateur.get().getPasswordHash())) {
            return utilisateur;
        }
        return Optional.empty();
    }

    /** Valide les champs et crée un nouveau gestionnaire. */
    public String create(String nom, String email, String password) throws SQLException {
        String nomNettoye = nom == null ? "" : nom.trim();
        String emailNettoye = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (nomNettoye.isBlank() || nomNettoye.length() > 100) {
            return "Le nom est obligatoire et ne doit pas dépasser 100 caractères.";
        }
        if (emailNettoye.length() > 150 || !EMAIL.matcher(emailNettoye).matches()) {
            return "L'adresse e-mail est invalide.";
        }
        if (password == null || password.length() < 8 || password.length() > 200) {
            return "Le mot de passe doit contenir entre 8 et 200 caractères.";
        }
        if (dao.findByEmail(emailNettoye).isPresent()) {
            return "Cette adresse e-mail est déjà utilisée.";
        }
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(nomNettoye);
        utilisateur.setEmail(emailNettoye);
        utilisateur.setPasswordHash(PasswordUtil.hash(password));
        dao.create(utilisateur);
        return null;
    }

    public boolean delete(int id) throws SQLException {
        return id > 0 && dao.delete(id);
    }

    /** Vérifie le nouveau mot de passe avant de remplacer son hash. */
    public boolean changePassword(int id, String password) throws SQLException {
        if (id <= 0 || password == null || password.length() < 8 || password.length() > 200) {
            return false;
        }
        return dao.changePassword(id, PasswordUtil.hash(password));
    }

    public boolean changeRole(int id, String role) throws SQLException {
        return id > 0 && ("ADMIN".equals(role) || "CLIENT".equals(role))
                && dao.changeRole(id, role);
    }
}
