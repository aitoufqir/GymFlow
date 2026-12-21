<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Adhérents" scope="request" />
<%@ include file="shell-start.jspf" %>

<section class="gf-hero gf-members-hero gf-enter">
    <div class="gf-hero-copy">
        <span class="gf-eyebrow"><i></i> MEMBER MANAGEMENT · STUDIO 01</span>
        <h2>
            <span class="gf-title-line"><span>La discipline</span></span>
            <span class="gf-title-line"><span>crée <em>la différence.</em></span></span>
        </h2>
        <p>Un espace simple pour suivre chaque parcours et faire grandir votre communauté.</p>
        <a class="gf-primary" href="${pageContext.request.contextPath}/membres/nouveau">
            <span>＋</span> Ajouter un adhérent
        </a>
    </div>

    <div class="gf-count-card">
        <b><c:out value="${total}" /></b>
        <span>RÉSULTAT(S)<br />DANS L’ANNUAIRE</span>
    </div>

    <div class="gf-hero-index">01 <span>/</span> 03</div>
</section>

<section class="gf-section-head gf-enter delay-1">
    <div>
        <span class="gf-eyebrow">VOTRE COMMUNAUTÉ</span>
        <h3>Annuaire des adhérents</h3>
    </div>
    <span class="gf-section-note"><i></i> DONNÉES À JOUR</span>
</section>

<section class="gf-panel gf-enter delay-2">
    <form class="gf-search" method="get" action="${pageContext.request.contextPath}/membres">
        <span class="gf-search-icon">⌕</span>
        <input
            type="search"
            name="q"
            value="<c:out value='${q}' />"
            placeholder="Rechercher un nom, un e-mail ou un téléphone…" />
        <button type="submit">Rechercher <span>↗</span></button>
    </form>

    <div class="gf-table-wrap">
        <table class="gf-table">
            <thead>
                <tr>
                    <th>ADHÉRENT</th>
                    <th>FORFAIT</th>
                    <th>INSCRIPTION</th>
                    <th>STATUT</th>
                    <th></th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="m" items="${membres}">
                    <tr>
                        <td>
                            <div class="gf-member">
                                <span class="gf-member-avatar">
                                    <c:if test="${not empty m.prenom}">
                                        <c:out value="${m.prenom.substring(0, 1)}" />
                                    </c:if>
                                    <c:if test="${not empty m.nom}">
                                        <c:out value="${m.nom.substring(0, 1)}" />
                                    </c:if>
                                </span>
                                <span>
                                    <b><c:out value="${m.prenom}" /> <c:out value="${m.nom}" /></b>
                                    <small><c:out value="${m.email}" /></small>
                                </span>
                            </div>
                        </td>
                        <td>
                            <span class="gf-plan plan-${m.forfait.toLowerCase()}">
                                <c:out value="${m.forfait}" />
                            </span>
                        </td>
                        <td class="gf-date"><c:out value="${m.dateInscription}" /></td>
                        <td>
                            <span class="gf-status ${m.statut eq 'Actif' ? 'is-active' : 'is-paused'}">
                                <i></i><c:out value="${m.statut}" />
                            </span>
                        </td>
                        <td>
                            <div class="gf-actions">
                                <a href="${pageContext.request.contextPath}/membres/details?id=${m.id}">
                                    Ouvrir ↗
                                </a>
                                <a
                                    href="${pageContext.request.contextPath}/membres/modifier?id=${m.id}"
                                    title="Modifier">✎</a>
                                <form method="post" action="${pageContext.request.contextPath}/membres">
                                    <input type="hidden" name="action" value="supprimer" />
                                    <input type="hidden" name="id" value="${m.id}" />
                                    <button
                                        type="submit"
                                        onclick="return confirm('Supprimer cet adhérent ?')"
                                        title="Supprimer">×</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty membres}">
                    <tr>
                        <td colspan="5" class="gf-empty">
                            <span>∅</span>
                            <b>Aucun adhérent trouvé</b>
                            <small>Essayez une autre recherche ou ajoutez un nouveau membre.</small>
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>

    <div class="gf-panel-foot">
        <span>GYMFLOW MEMBERS</span>
        <span><c:out value="${total}" /> résultat(s)</span>
    </div>
</section>

<%@ include file="shell-end.jspf" %>
