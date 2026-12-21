<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>GymFlow · Votre espace</title>
    <link
        href="${pageContext.request.contextPath}/assets/gymflow.css?v=40"
        rel="stylesheet" />
</head>
<body class="gf-login">
    <div class="gf-grid-bg"></div>
    <div class="gf-glow glow-a"></div>
    <div class="gf-glow glow-b"></div>

    <main class="gf-login-layout">
        <section class="gf-login-story gf-enter">
            <a class="gf-brand gf-brand-login" href="${pageContext.request.contextPath}/">
                <span class="gf-brand-mark">G<span>F</span></span>
                <span>GYM<span>FLOW</span><small>MEMBER CONTROL</small></span>
            </a>
            <span class="gf-eyebrow"><i></i> BUILT FOR THE NEXT REP</span>
            <h1>
                <span class="gf-title-line"><span>REPETE.</span></span>
                <span class="gf-title-line"><span>PROGRESSE.</span></span>
                <span class="gf-title-line"><span><em>DÉPASSE-TOI.</em></span></span>
            </h1>
            <p>Chaque parcours commence avec une décision. Aujourd’hui, tu es là.</p>
            <div class="gf-login-coordinates">
                <span>34°01' N</span>
                <span>06°50' W</span>
                <span>STUDIO 01 · RABAT</span>
            </div>
        </section>

        <section class="gf-login-card gf-enter delay-2">
            <div class="gf-login-card-head">
                <span class="gf-login-index">GF / 01</span>
                <span class="gf-live-label"><i></i> ESPACE PRIVÉ</span>
            </div>
            <div class="gf-login-title">
                <span class="gf-eyebrow">MANAGEMENT ACCESS</span>
                <h2>Bon retour<span>.</span></h2>
                <p>Connecte-toi à ton espace GymFlow.</p>
            </div>

            <c:if test="${not empty error}">
                <div class="gf-alert"><c:out value="${error}" /></div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/login">
                <label>
                    ADRESSE E-MAIL
                    <input
                        type="email"
                        name="email"
                        required
                        autocomplete="username"
                        placeholder="manager@gymflow.ma" />
                </label>
                <label>
                    MOT DE PASSE
                    <input
                        type="password"
                        name="password"
                        required
                        autocomplete="current-password"
                        placeholder="••••••••••" />
                </label>
                <button class="gf-primary gf-login-submit" type="submit">
                    Entrer dans GymFlow <span>↗</span>
                </button>
            </form>

            <p class="gf-register-link">
                Pas encore membre ?
                <a href="${pageContext.request.contextPath}/inscription">Créer un compte membre</a>
            </p>
            <a class="gf-login-home-link" href="${pageContext.request.contextPath}/">← Retour à l'accueil</a>

        </section>
    </main>

    <script>
        document.addEventListener("pointermove", function (event) {
            document.documentElement.style.setProperty("--pointer-x", event.clientX + "px");
            document.documentElement.style.setProperty("--pointer-y", event.clientY + "px");
        }, { passive: true });
    </script>
</body>
</html>
