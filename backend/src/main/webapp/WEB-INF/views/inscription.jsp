<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="fr">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>Créer un compte | GymFlow</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/public.css?v=4" />
</head>
<body class="auth-page">
<main class="auth-card">
    <a class="public-brand" href="${pageContext.request.contextPath}/">GYM<b>FLOW</b></a>
    <p class="eyebrow">Rejoindre le club</p><h1>Créer mon compte membre</h1>
    <p class="muted">Votre espace membre est créé avec votre inscription. Le compte reçoit automatiquement le rôle CLIENT.</p>
    <c:if test="${not empty errors}"><div class="auth-error"><c:forEach var="error" items="${errors}"><p><c:out value="${error}" /></p></c:forEach></div></c:if>
    <form method="post" action="${pageContext.request.contextPath}/inscription" autocomplete="off">
        <div class="auth-grid">
            <label>PRÉNOM<input name="prenom" autocomplete="given-name" required minlength="2" maxlength="80" value="<c:out value='${membre.prenom}' />" /></label>
            <label>NOM<input name="nom" autocomplete="family-name" required minlength="2" maxlength="80" value="<c:out value='${membre.nom}' />" /></label>
            <label class="wide">E-MAIL<input type="email" name="email" autocomplete="off" required maxlength="150" value="<c:out value='${membre.email}' />" /></label>
            <label>TÉLÉPHONE<input name="telephone" autocomplete="tel" maxlength="25" value="<c:out value='${membre.telephone}' />" /></label>
            <label>SEXE (FACULTATIF)
                <select name="sexe"><option value="">Je préfère ne pas préciser</option>
                    <option value="Femme" ${membre.sexe eq 'Femme' ? 'selected' : ''}>Femme</option><option value="Homme" ${membre.sexe eq 'Homme' ? 'selected' : ''}>Homme</option>
                </select>
            </label>
            <label class="wide">ABONNEMENT
                <select name="abonnement" required>
                    <option value="">Choisir une formule</option>
                    <c:forEach var="plan" items="${abonnements}">
                        <option value="${plan.nom}" ${membre.forfait eq plan.nom or selectedAbonnement eq plan.nom ? 'selected' : ''}>
                            <c:out value="${plan.nom}" /> · <c:out value="${plan.dureeMois}" /> mois
                            <c:if test="${not empty plan.prix}"> · <c:out value="${plan.prix}" /> MAD</c:if>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <label>MOT DE PASSE<input type="password" name="password" minlength="8" required autocomplete="new-password" /></label>
            <label>CONFIRMER<input type="password" name="confirmation" minlength="8" required autocomplete="new-password" /></label>
        </div>
        <button class="public-button" type="submit">Créer mon compte</button>
    </form>
    <p class="muted">Déjà membre ? <a href="${pageContext.request.contextPath}/login">Se connecter</a></p>
</main>
</body>
</html>
