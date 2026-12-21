<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Mon profil" scope="request" />
<%@ include file="shell-start.jspf" %>
<section class="gf-client-profile-hero"><span class="gf-eyebrow">VOTRE ESPACE PERSONNEL</span><h2>Un profil à votre image.</h2><p>Gardez vos informations à jour pour profiter pleinement de votre expérience GymFlow.</p></section>
<section class="gf-section-head"><div><span class="gf-eyebrow">INFORMATIONS PERSONNELLES</span><h3>Modifier mon profil</h3></div></section>
<c:if test="${not empty sessionScope.userNotice}"><div class="gf-alert"><c:out value="${sessionScope.userNotice}" /></div><c:remove var="userNotice" scope="session" /></c:if>
<c:if test="${not empty errors}"><div class="gf-alert"><c:forEach var="error" items="${errors}"><p><c:out value="${error}" /></p></c:forEach></div></c:if>
<section class="gf-panel gf-client-profile-panel"><form method="post" action="${pageContext.request.contextPath}/client/profil" class="gf-form-grid">
    <label>PRÉNOM<input name="prenom" required minlength="2" maxlength="80" value="<c:out value='${membre.prenom}' />" /></label>
    <label>NOM<input name="nom" required minlength="2" maxlength="80" value="<c:out value='${membre.nom}' />" /></label>
    <label>E-MAIL<input name="email" type="email" required maxlength="150" value="<c:out value='${membre.email}' />" /></label>
    <label>TÉLÉPHONE<input name="telephone" maxlength="25" value="<c:out value='${membre.telephone}' />" /></label>
    <label>SEXE (FACULTATIF)<select name="sexe"><option value="">Non précisé</option><option value="Femme" ${membre.sexe eq 'Femme' ? 'selected' : ''}>Femme</option><option value="Homme" ${membre.sexe eq 'Homme' ? 'selected' : ''}>Homme</option></select></label>
    <div class="gf-form-actions"><button class="gf-primary" type="submit">Enregistrer <span>↗</span></button></div>
</form></section>
<%@ include file="shell-end.jspf" %>
