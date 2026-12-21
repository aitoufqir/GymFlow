<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Mon abonnement" scope="request" />
<%@ include file="shell-start.jspf" %>
<section class="gf-hero gf-hero-compact gf-client-plan-hero"><div class="gf-hero-copy"><span class="gf-eyebrow">VOTRE FORMULE</span>
    <h2><em><c:out value="${membre.forfait}" /></em></h2><p>Durée : <c:out value="${membre.abonnementDureeMois}" /> mois.</p>
    <c:if test="${not empty membre.abonnementPrix}"><p>Tarif : <c:out value="${membre.abonnementPrix}" /> MAD.</p></c:if>
    <p>Inscription enregistrée le <c:out value="${membre.dateInscription}" />.</p>
    <p>Pour toute question sur votre formule, contactez l'accueil du club.</p>
    <a class="gf-primary" href="mailto:contact@gymflow.ma">Contacter le club <span>↗</span></a>
</div><div class="gf-session-card"><span class="gf-eyebrow">STATUT</span><b><c:out value="${membre.statut}" /></b></div></section>
<%@ include file="shell-end.jspf" %>
