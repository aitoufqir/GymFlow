<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set
    var="pageTitle"
    value="Détail adhérent"
    scope="request" />
<%@ include file="shell-start.jspf" %>

<section class="gf-form-intro gf-enter">
    <a class="gf-back" href="${pageContext.request.contextPath}/membres">← Retour à l’annuaire</a>
    <span class="gf-eyebrow">
        GYMFLOW · MEMBER PROFILE #<c:out value="${membre.id}" />
    </span>
    <h2>Chaque effort<br /><em>compte.</em></h2>
</section>

<section class="gf-profile gf-enter delay-1">
    <div class="gf-profile-head">
        <div class="gf-member-avatar gf-avatar-large">
            <c:if test="${not empty membre.prenom}">
                <c:out value="${membre.prenom.substring(0, 1)}" />
            </c:if>
            <c:if test="${not empty membre.nom}">
                <c:out value="${membre.nom.substring(0, 1)}" />
            </c:if>
        </div>
        <div>
            <span class="gf-eyebrow">ADHÉRENT GYMFLOW</span>
            <h3><c:out value="${membre.prenom}" /> <c:out value="${membre.nom}" /></h3>
            <p><c:out value="${membre.email}" /></p>
        </div>
        <span class="gf-status ${membre.statut eq 'Actif' ? 'is-active' : 'is-paused'}">
            <i></i><c:out value="${membre.statut}" />
        </span>
    </div>

    <div class="gf-profile-grid">
        <div>
            <span>TÉLÉPHONE</span>
            <b><c:out value="${membre.telephone}" /></b>
        </div>
        <div>
            <span>SEXE</span>
            <b><c:out value="${empty membre.sexe ? 'Non précisé' : membre.sexe}" /></b>
        </div>
        <div>
            <span>FORFAIT</span>
            <b class="gf-plan plan-${membre.forfait.toLowerCase()}">
                <c:out value="${membre.forfait}" />
            </b>
        </div>
        <div>
            <span>INSCRIT DEPUIS</span>
            <b><c:out value="${membre.dateInscription}" /></b>
        </div>
    </div>

    <div class="gf-profile-actions">
        <a class="gf-secondary" href="${pageContext.request.contextPath}/membres">Fermer</a>
        <a class="gf-primary" href="${pageContext.request.contextPath}/membres/modifier?id=${membre.id}">
            Modifier le profil <span>↗</span>
        </a>
    </div>
</section>

<%@ include file="shell-end.jspf" %>
