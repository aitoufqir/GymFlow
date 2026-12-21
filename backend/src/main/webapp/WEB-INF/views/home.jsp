<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>GymFlow | Salle de sport</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/public.css?v=13" />
</head>
<body>
<header class="public-header">
    <a class="public-brand" href="#accueil">GYM<span>FLOW</span></a>
    <button class="nav-toggle" type="button" aria-expanded="false" aria-controls="site-nav">Menu</button>
    <nav class="public-links" id="site-nav" aria-label="Navigation principale">
        <a href="#accueil">Accueil</a><a href="#club">À propos</a>
        <a href="#activites">Activités</a><a href="#equipements">Équipements</a>
        <a href="#abonnements">Abonnements</a><a href="#galerie">Galerie</a>
        <a href="#contact">Contact</a><a href="${pageContext.request.contextPath}/login">Connexion</a>
        <a class="nav-signup" href="${pageContext.request.contextPath}/inscription">Inscription</a>
    </nav>
</header>

<main>
    <section class="hero hero-centered" id="accueil">
        <div class="hero-copy">
            <p class="eyebrow">Salle de sport mixte</p>
            <h1>Progressez.<br /><em>À votre rythme.</em></h1>
            <p class="hero-description">Musculation, cardio et cours collectifs dans un même espace. Choisissez votre formule et commencez votre parcours avec GymFlow.</p>
            <div class="hero-actions">
                <a class="public-button" href="${pageContext.request.contextPath}/inscription">Rejoindre GymFlow <span>→</span></a>
                <a class="text-link" href="#club">Découvrir la salle ↓</a>
            </div>
        </div>
        <div class="hero-photo-wrap" aria-hidden="true">
            <img class="hero-image" src="${pageContext.request.contextPath}/images/hero-gym.jpg?v=2" alt="" />
            <span class="photo-caption">GYMFLOW · ESPACE DE FITNESS</span>
        </div>
    </section>

    <section class="intro-section" id="club">
        <div class="intro-photo"><img src="${pageContext.request.contextPath}/images/equipements.jpg?v=2" alt="Disques et barre de musculation" /></div>
        <div class="intro-copy">
            <p class="eyebrow">À propos de GymFlow</p>
            <h2>Un club ouvert à toutes et à tous.</h2>
            <p>GymFlow rassemble les femmes et les hommes autour d'un objectif commun : bouger, progresser et prendre soin de soi. La salle réunit des espaces d'entraînement, du matériel adapté et des formules selon votre rythme.</p>
            <div class="club-facts"><span><b>01</b> Musculation</span><span><b>02</b> Cardio</span><span><b>03</b> Cours collectifs</span></div>
            <a class="text-link" href="#activites">Voir nos activités <span>→</span></a>
        </div>
    </section>

    <section class="activities-section" id="activites">
        <div class="section-title">
            <div><p class="eyebrow">Nos activités</p><h2>Choisissez votre entraînement.</h2></div>
            <p>Des activités variées pour construire une routine qui vous ressemble.</p>
        </div>
        <div class="activity-grid">
            <article class="activity-card"><img src="${pageContext.request.contextPath}/images/musculation.jpg?v=2" alt="Rangée d'haltères dans l'espace musculation" /><div><span>01 · FORCE</span><h3>Musculation</h3><p>Haltères et équipements pour travailler à votre rythme.</p></div></article>
            <article class="activity-card"><img src="${pageContext.request.contextPath}/images/cardio.jpg?v=2" alt="Tapis de course et appareils cardio dans la salle" /><div><span>02 · ENDURANCE</span><h3>Cardio training</h3><p>Tapis et appareils cardio pour garder le mouvement.</p></div></article>
            <article class="activity-card"><img src="${pageContext.request.contextPath}/images/fitness.jpg?v=3" alt="Studio Pilates élégant avec appareils de reformer" /><div><span>03 · ÉNERGIE</span><h3>Fitness collectif</h3><p>Des séances en groupe pour s'entraîner ensemble.</p></div></article>
        </div>
    </section>

    <section class="equipment-section" id="equipements">
        <div class="equipment-copy"><p class="eyebrow">Nos équipements</p><h2>Du matériel pour chaque séance.</h2><p>Des poids libres, des machines de renforcement et des appareils cardio composent les espaces d'entraînement.</p>
            <ul><li>Haltères et poids libres</li><li>Machines de musculation</li><li>Tapis de course et appareils cardio</li><li>Espace d'accompagnement et de coaching</li></ul>
        </div>
        <img src="${pageContext.request.contextPath}/images/musculation.jpg?v=2" alt="Haltères alignés dans l'espace de musculation" />
    </section>

    <section class="subscriptions" id="abonnements">
        <div class="subscriptions-heading">
            <div><p class="eyebrow">Nos abonnements</p><h2>Une formule selon votre rythme.</h2></div>
            <p>Les formules disponibles sont chargées depuis la base de données. Choisissez-en une lors de votre inscription.</p>
        </div>
        <div class="plan-list">
            <c:forEach var="plan" items="${abonnements}">
                <article class="plan"><div><span class="plan-duration"><c:out value="${plan.dureeMois}" /> MOIS</span><h3><c:out value="${plan.nom}" /></h3>
                    <c:if test="${not empty plan.prix}"><p><c:out value="${plan.prix}" /> MAD</p></c:if>
                    <c:if test="${empty plan.prix}"><p>Tarif disponible à l'accueil</p></c:if></div>
                    <a href="${pageContext.request.contextPath}/inscription?abonnement=${plan.nom}">Choisir <span>→</span></a>
                </article>
            </c:forEach>
        </div>
    </section>

    <section class="gallery-section" id="galerie">
        <div class="section-title gallery-heading"><div><p class="eyebrow">La galerie</p><h2>Un aperçu de l'entraînement.</h2></div><p>Des espaces et du matériel pour bouger toute la semaine.</p></div>
        <div class="gallery-grid" aria-label="Galerie photos GymFlow">
            <figure class="gallery-photo gallery-photo-featured"><img src="${pageContext.request.contextPath}/images/hero-gym.jpg?v=2" alt="Salle de cardio lumineuse et équipée" /><figcaption>Espace cardio</figcaption></figure>
            <figure class="gallery-photo"><img src="${pageContext.request.contextPath}/images/cardio.jpg?v=2" alt="Tapis et appareils cardio" /><figcaption>Entraînement cardio</figcaption></figure>
            <figure class="gallery-photo"><img src="${pageContext.request.contextPath}/images/fitness.jpg?v=3" alt="Studio Pilates élégant avec appareils de reformer" /><figcaption>Studio fitness</figcaption></figure>
            <figure class="gallery-photo"><img src="${pageContext.request.contextPath}/images/equipements.jpg?v=2" alt="Disques et barre de musculation" /><figcaption>Poids libres</figcaption></figure>
            <figure class="gallery-photo"><img src="${pageContext.request.contextPath}/images/gallery-luxe.jpg?v=1" alt="Salle de sport haut de gamme avec vue sur la ville" /><figcaption>Un espace pour progresser</figcaption></figure>
        </div>
    </section>

    <section class="contact-section" id="contact">
        <div><p class="eyebrow">Contact</p><h2>Venez découvrir GymFlow.</h2><p>Passez à l’accueil pour découvrir le club et obtenir les informations pratiques.</p></div>
        <div class="contact-card"><span>GYMFLOW · ACCUEIL</span><p>Renseignements et inscriptions sur place.</p><a class="public-button" href="${pageContext.request.contextPath}/inscription">S'inscrire <span>→</span></a></div>
    </section>
</main>

<footer class="public-footer"><a class="public-brand" href="#accueil">GYM<span>FLOW</span></a><span>Salle de sport mixte</span><div><a href="${pageContext.request.contextPath}/login">Espace membre</a><a href="${pageContext.request.contextPath}/inscription">Inscription</a></div></footer>
<script src="${pageContext.request.contextPath}/js/script.js?v=2" defer></script>
</body>
</html>
