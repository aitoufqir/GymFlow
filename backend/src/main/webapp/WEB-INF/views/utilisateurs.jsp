<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Utilisateurs" scope="request" />
<%@ include file="shell-start.jspf" %>

<section class="gf-hero gf-hero-compact gf-users-hero gf-enter">
    <div class="gf-hero-copy">
        <span class="gf-eyebrow"><i></i> CONTROL ROOM · ACCESS</span>
        <h2>Votre équipe.<br /><em>Votre espace.</em></h2>
        <p>Gérez les comptes administrateur et les comptes membres.</p>
    </div>
    <div class="gf-session-card">
        <span class="gf-live-pulse"></span>
        <b><c:out value="${activeUsers}" /></b>
        <small>SESSION(S)<br />ACTIVE(S)</small>
        <div class="gf-session-caption">Mis à jour à chaque ouverture de session</div>
    </div>
</section>

<c:if test="${not empty sessionScope.userNotice}">
    <div class="gf-alert gf-enter"><c:out value="${sessionScope.userNotice}" /></div>
    <c:remove var="userNotice" scope="session" />
</c:if>

<section class="gf-section-head gf-enter delay-1">
    <div>
        <span class="gf-eyebrow">SÉCURITÉ DE L’ÉQUIPE</span>
        <h3>Tous les comptes</h3>
    </div>
</section>

<section class="gf-user-create gf-enter delay-1">
    <div>
        <span class="gf-eyebrow">NOUVEL ACCÈS</span>
        <h3>Créer un administrateur</h3>
        <p>Le mot de passe sera stocké sous forme sécurisée.</p>
    </div>
    <form method="post" class="gf-user-form">
        <input type="hidden" name="action" value="creer" />
        <input name="nom" placeholder="Nom complet" maxlength="100" required />
        <input name="email" type="email" placeholder="Adresse e-mail" maxlength="150" required />
        <input
            name="password"
            type="password"
            placeholder="Mot de passe (8 caractères min.)"
            minlength="8"
            required />
        <button class="gf-primary" type="submit">Créer l’accès <span>↗</span></button>
    </form>
</section>

<section class="gf-user-list gf-enter delay-2">
    <c:forEach var="u" items="${users}">
        <article class="gf-user-card">
            <div class="gf-user-ident">
                <span class="gf-member-avatar">
                    <c:if test="${not empty u.nom}">
                        <c:out value="${u.nom.substring(0, 1)}" />
                    </c:if>
                </span>
                <div>
                    <b><c:out value="${u.nom}" /></b>
                    <small><c:out value="${u.email}" /></small>
                </div>
            </div>

            <form method="post" class="gf-password-form">
                <input type="hidden" name="action" value="motdepasse" />
                <input type="hidden" name="id" value="${u.id}" />
                <input
                    name="password"
                    type="password"
                    placeholder="Nouveau mot de passe"
                    minlength="8"
                    required />
                <button class="gf-secondary" type="submit">Changer le mot de passe</button>
            </form>

            <form method="post" class="gf-password-form">
                <input type="hidden" name="action" value="role" />
                <input type="hidden" name="id" value="${u.id}" />
                <select name="role" aria-label="Rôle">
                    <option value="ADMIN" ${u.role eq 'ADMIN' ? 'selected' : ''}>Administrateur</option>
                    <option value="CLIENT" ${u.role eq 'CLIENT' ? 'selected' : ''}>Membre</option>
                </select>
                <button class="gf-secondary" type="submit">Changer le rôle</button>
            </form>

            <form method="post" onsubmit="return confirm('Supprimer cet accès ?')">
                <input type="hidden" name="action" value="supprimer" />
                <input type="hidden" name="id" value="${u.id}" />
                <button class="gf-remove" type="submit" title="Supprimer">×</button>
            </form>
        </article>
    </c:forEach>
</section>

<%@ include file="shell-end.jspf" %>
