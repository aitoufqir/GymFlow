package ma.gymflow.metier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import ma.gymflow.dao.IMembreDao;
import ma.gymflow.dao.IUtilisateurDao;
import ma.gymflow.model.Membre;
import ma.gymflow.model.Utilisateur;
import ma.gymflow.utils.PasswordUtil;
import org.junit.jupiter.api.Test;

class InscriptionServiceTest {
    @Test
    void inscritUnClientSansLuiDonnerLeRoleAdministrateur() throws Exception {
        AtomicReference<Utilisateur> createdUser = new AtomicReference<>();
        AtomicReference<Membre> createdMember = new AtomicReference<>();
        IUtilisateurDao userDao = userDao(Optional.empty(), createdUser, createdMember);
        InscriptionService service = new InscriptionService(userDao,
                new MembreService(memberDao(Optional.empty())));

        assertTrue(service.register(validMember(), "secret123", "secret123").isEmpty());
        assertEquals("CLIENT", createdUser.get().getRole());
        assertEquals("member@example.ma", createdUser.get().getEmail());
        assertTrue(PasswordUtil.verify("secret123", createdUser.get().getPasswordHash()));
        assertEquals("Mensuel", createdMember.get().getForfait());
    }

    @Test
    void refuseUneConfirmationDifferente() throws Exception {
        AtomicReference<Utilisateur> createdUser = new AtomicReference<>();
        InscriptionService service = new InscriptionService(
                userDao(Optional.empty(), createdUser, new AtomicReference<>()),
                new MembreService(memberDao(Optional.empty())));

        assertFalse(service.register(validMember(), "secret123", "different").isEmpty());
        assertTrue(createdUser.get() == null);
    }

    private Membre validMember() {
        Membre member = new Membre();
        member.setNom("Amrani");
        member.setPrenom("Sara");
        member.setEmail("Member@example.ma");
        member.setForfait("Mensuel");
        member.setStatut("Actif");
        return member;
    }

    private IMembreDao memberDao(Optional<Membre> existing) {
        return (IMembreDao) Proxy.newProxyInstance(IMembreDao.class.getClassLoader(),
                new Class<?>[] {IMembreDao.class}, (proxy, method, args) -> {
                    if ("findByEmail".equals(method.getName())) return existing;
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    private IUtilisateurDao userDao(Optional<Utilisateur> existing,
            AtomicReference<Utilisateur> user, AtomicReference<Membre> member) {
        return (IUtilisateurDao) Proxy.newProxyInstance(IUtilisateurDao.class.getClassLoader(),
                new Class<?>[] {IUtilisateurDao.class}, (proxy, method, args) -> {
                    if ("findByEmail".equals(method.getName())) return existing;
                    if ("createClientAccount".equals(method.getName())) {
                        user.set((Utilisateur) args[0]);
                        member.set((Membre) args[1]);
                        return null;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
