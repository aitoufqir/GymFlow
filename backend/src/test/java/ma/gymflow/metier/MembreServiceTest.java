package ma.gymflow.metier;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.Optional;
import ma.gymflow.dao.IMembreDao;
import ma.gymflow.model.Membre;
import org.junit.jupiter.api.Test;

class MembreServiceTest {
    @Test
    void accepteUnNouveauMembreValide() throws Exception {
        MembreService service = new MembreService(fakeDao(Optional.empty()));

        assertTrue(service.validate(validMember(), true).isEmpty());
    }

    @Test
    void refuseUneAdresseEmailInvalide() throws Exception {
        Membre membre = validMember();
        membre.setEmail("pas-une-adresse");
        MembreService service = new MembreService(fakeDao(Optional.empty()));

        assertTrue(service.validate(membre, true).stream().anyMatch(error -> error.contains("e-mail")));
    }

    @Test
    void refuseUnEmailDejaUtilise() throws Exception {
        Membre existing = new Membre();
        existing.setId(7);
        MembreService service = new MembreService(fakeDao(Optional.of(existing)));

        assertFalse(service.validate(validMember(), true).isEmpty());
    }

    private Membre validMember() {
        Membre membre = new Membre();
        membre.setNom("El Amrani");
        membre.setPrenom("Yasmine");
        membre.setEmail("yasmine@example.ma");
        membre.setForfait("Mensuel");
        membre.setStatut("Actif");
        return membre;
    }

    private IMembreDao fakeDao(Optional<Membre> existing) {
        return (IMembreDao) Proxy.newProxyInstance(
                IMembreDao.class.getClassLoader(),
                new Class<?>[] {IMembreDao.class},
                (proxy, method, args) -> {
                    if ("findByEmail".equals(method.getName())) {
                        return existing;
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }
}
