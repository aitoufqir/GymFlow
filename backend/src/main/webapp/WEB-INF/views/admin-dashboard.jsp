<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Tableau de bord" scope="request" />
<%@ include file="shell-start.jspf" %>
<div class="gf-admin-dashboard">
<section class="gf-hero gf-hero-compact gf-admin-hero gf-enter">
    <div class="gf-hero-copy"><span class="gf-eyebrow">VUE D'ENSEMBLE</span>
        <h2>Le club, <em>en mouvement.</em></h2>
        <p>Les indicateurs sont calculés à partir des données de GymFlow.</p>
        <a class="gf-primary" href="${pageContext.request.contextPath}/membres">Gérer les adhérents <span>↗</span></a>
    </div>
    <div class="gf-session-card"><span class="gf-live-pulse"></span>
        <b><c:out value="${activeUsers}" /></b><small>COMPTE(S)<br />CONNECTÉ(S)</small>
    </div>
</section>
<div class="gf-admin-stats-band">
<section class="gf-section-head"><div><span class="gf-eyebrow">STATISTIQUES</span><h3>Activité du club</h3></div></section>
<section class="gf-dashboard-stats">
    <article class="gf-stat-card"><span>ADHÉRENTS AU TOTAL</span><b><c:out value="${totalMembers}" /></b><small>Toutes les fiches enregistrées</small></article>
    <article class="gf-stat-card"><span>ADHÉRENTS ACTIFS</span><b><c:out value="${activeMembers}" /></b><small>Statut actif dans la base</small></article>
    <article class="gf-stat-card"><span>NOUVEAUX MEMBRES</span><b><c:out value="${newMembers}" /></b><small>Inscrits au cours des 30 derniers jours</small></article>
    <article class="gf-stat-card"><span>COMPTES CONNECTÉS</span><b><c:out value="${activeUsers}" /></b><small>Sessions authentifiées en cours</small></article>
</section>
</div>
<section class="gf-admin-spaces gf-enter" aria-labelledby="gf-admin-spaces-title">
    <div class="gf-admin-spaces-heading">
        <div><span class="gf-eyebrow">GYMFLOW · NOS ESPACES</span><h3 id="gf-admin-spaces-title">La salle en images</h3></div>
        <p>Les espaces d'entraînement du club, réunis sur votre tableau de bord.</p>
    </div>
    <div class="gf-admin-photo-grid">
        <article class="gf-admin-photo-card">
            <img src="${pageContext.request.contextPath}/images/musculation.jpg?v=2" alt="Espace de musculation avec haltères et équipements" />
            <div><span>01 · FORCE</span><h4>Musculation</h4></div>
        </article>
        <article class="gf-admin-photo-card">
            <img src="${pageContext.request.contextPath}/images/cardio.jpg?v=2" alt="Tapis et appareils de cardio dans la salle" />
            <div><span>02 · ENDURANCE</span><h4>Cardio training</h4></div>
        </article>
        <article class="gf-admin-photo-card">
            <img src="${pageContext.request.contextPath}/images/gallery-luxe.jpg?v=1" alt="Studio de fitness lumineux avec équipements modernes" />
            <div><span>03 · ÉNERGIE</span><h4>Studio fitness</h4></div>
        </article>
    </div>
</section>
<section class="gf-panel gf-enter"><div class="gf-panel-foot"><span>ACCÈS RAPIDES</span>
    <a href="${pageContext.request.contextPath}/membres/nouveau">Ajouter un adhérent ↗</a>
    <a href="${pageContext.request.contextPath}/utilisateurs">Comptes et rôles ↗</a>
</div></section>
</div>
<%@ include file="shell-end.jspf" %>
