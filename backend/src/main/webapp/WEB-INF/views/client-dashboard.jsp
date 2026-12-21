<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Mon espace" scope="request" />
<%@ include file="shell-start.jspf" %>
<c:if test="${not empty sessionScope.userNotice}"><div class="gf-alert"><c:out value="${sessionScope.userNotice}" /></div><c:remove var="userNotice" scope="session" /></c:if>
<section class="gf-hero gf-hero-compact gf-enter gf-client-dashboard-hero"><div class="gf-hero-copy">
    <span class="gf-eyebrow">VOTRE ESPACE GYMFLOW</span>
    <h2>Bonjour <em><c:out value="${membre.prenom}" /></em>.</h2>
    <p>Retrouvez vos informations et votre formule d'abonnement.</p>
    <a class="gf-primary" href="${pageContext.request.contextPath}/client/profil">Mettre à jour mon profil <span>↗</span></a>
</div><div class="gf-session-card"><span class="gf-eyebrow">ABONNEMENT</span>
    <b class="gf-plan"><c:out value="${membre.forfait}" /></b>
    <small>MEMBRE DEPUIS<br /><c:out value="${membre.dateInscription}" /></small>
</div></section>
<section class="gf-dashboard-stats">
    <article class="gf-stat-card"><span>PRÉNOM</span><b><c:out value="${membre.prenom}" /></b><small>Votre compte membre</small></article>
    <article class="gf-stat-card"><span>STATUT</span><b><c:out value="${membre.statut}" /></b><small>État de votre fiche</small></article>
    <article class="gf-stat-card"><span>FORMULE</span><b><c:out value="${membre.forfait}" /></b><small><a href="${pageContext.request.contextPath}/client/abonnement">Détails de l'abonnement ↗</a></small></article>
</section>
<%@ include file="shell-end.jspf" %>
