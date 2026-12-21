<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set
    var="pageTitle"
    value="${membre.id gt 0 ? 'Modifier un adhérent' : 'Nouvel adhérent'}"
    scope="request" />
<%@ include file="shell-start.jspf" %>

<section class="gf-form-intro gf-enter">
    <a class="gf-back" href="${pageContext.request.contextPath}/membres">← Retour à l’annuaire</a>
    <span class="gf-eyebrow">MEMBER PROFILE · GYMFLOW</span>
    <h2>
        <c:out value="${membre.id gt 0 ? 'Mettre à jour le profil' : 'Un nouveau départ.'}" />
    </h2>
    <p>Les bonnes habitudes commencent par une première séance.</p>
</section>

<section class="gf-form-panel gf-enter delay-1">
    <div class="gf-form-side">
        <span class="gf-form-mark">GF<span>↗</span></span>
        <b>PROGRESSE<br />À TON RYTHME.</b>
        <small>
            MEMBRE #<c:out value="${membre.id gt 0 ? membre.id : 'NOUVEAU'}" />
        </small>
    </div>

    <div class="gf-form-main">
        <c:if test="${not empty errors}">
            <div class="gf-alert">
                <b>Vérifiez les informations</b>
                <ul>
                    <c:forEach var="err" items="${errors}">
                        <li><c:out value="${err}" /></li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/membres">
            <input type="hidden" name="id" value="${membre.id}" />
            <div class="gf-form-grid">
                <label>
                    PRÉNOM
                    <input
                        name="prenom"
                        required
                        minlength="2"
                        maxlength="80"
                        value="<c:out value='${membre.prenom}' />"
                        placeholder="Ex. Yasmine" />
                </label>
                <label>
                    NOM
                    <input
                        name="nom"
                        required
                        minlength="2"
                        maxlength="80"
                        value="<c:out value='${membre.nom}' />"
                        placeholder="Ex. El Amrani" />
                </label>
                <label class="span-two">
                    E-MAIL
                    <input
                        name="email"
                        type="email"
                        required
                        maxlength="150"
                        value="<c:out value='${membre.email}' />"
                        placeholder="membre@email.com" />
                </label>
                <label>
                    TÉLÉPHONE
                    <input
                        name="telephone"
                        value="<c:out value='${membre.telephone}' />"
                        placeholder="06 12 34 56 78" />
                </label>
                <label>
                    SEXE (FACULTATIF)
                    <select name="sexe">
                        <option value="">Non précisé</option>
                        <option value="Femme" ${membre.sexe eq 'Femme' ? 'selected' : ''}>Femme</option>
                        <option value="Homme" ${membre.sexe eq 'Homme' ? 'selected' : ''}>Homme</option>
                    </select>
                </label>
                <label>
                    ABONNEMENT
                    <select name="forfait" required>
                        <option value="">Choisir une formule</option>
                        <c:forEach var="plan" items="${abonnements}">
                            <option value="${plan.nom}" ${membre.forfait eq plan.nom ? 'selected' : ''}>
                                <c:out value="${plan.nom}" /> · <c:out value="${plan.dureeMois}" /> mois
                            </option>
                        </c:forEach>
                    </select>
                </label>
                <label class="span-two">
                    STATUT
                    <select name="statut" required>
                        <option
                            value="Actif"
                            ${empty membre.statut or membre.statut eq 'Actif' ? 'selected' : ''}>
                            Actif
                        </option>
                        <option
                            value="Suspendu"
                            ${membre.statut eq 'Suspendu' ? 'selected' : ''}>
                            Suspendu
                        </option>
                    </select>
                </label>
            </div>

            <div class="gf-form-actions">
                <a class="gf-secondary" href="${pageContext.request.contextPath}/membres">Annuler</a>
                <button class="gf-primary" type="submit">
                    <c:out value="${membre.id gt 0 ? 'Enregistrer les changements' : 'Créer le profil'}" />
                    <span>↗</span>
                </button>
            </div>
        </form>
    </div>
</section>

<%@ include file="shell-end.jspf" %>
