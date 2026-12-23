<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Lobby</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container">
        <div class="page-header">
            <div>
                <h1>Lobby des parties</h1>
                <p class="muted" style="margin:0.2rem 0 0;">Créez une nouvelle table ou rejoignez une partie ouverte.</p>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>

        <c:if test="${empty sessionScope.token}">
            <div class="card card-accent" style="margin-bottom:1.25rem;">
                <p style="margin-top:0;">Vous devez être connecté pour consulter le lobby et rejoindre une partie.</p>
                <div class="form-row">
                    <a href="/login" class="btn btn-gold">Se connecter</a>
                    <a href="/register" class="btn btn-ghost">Créer un compte</a>
                </div>
            </div>
        </c:if>

        <section class="card card-accent">
            <h2>Créer une partie</h2>
            <form action="/lobby/create" method="post" class="form-row">
                <div class="field" style="margin:0;">
                    <label>Joueurs (3 à 6)</label>
                    <input type="number" name="nbJoueurs" min="3" max="6" value="4" required style="width:110px;">
                </div>
                <div class="field" style="margin:0;">
                    <label>IA (0 à 5)</label>
                    <input type="number" name="nbIa" min="0" max="5" value="2" required style="width:110px;">
                </div>
                <button type="submit" class="btn btn-gold">Créer et rejoindre</button>
            </form>
        </section>

        <section class="card">
            <h2>Parties disponibles</h2>
            <c:choose>
                <c:when test="${empty games}">
                    <p class="muted">Aucune partie disponible.</p>
                </c:when>
                <c:otherwise>
                    <ul class="list-clean">
                        <c:forEach var="game" items="${games}">
                            <li class="list-item">
                                <div>
                                    <strong>Partie #${game.id}</strong>
                                    <span class="badge badge-gold" style="margin-left:0.4rem;">${game.statut}</span>
                                    <div class="muted" style="font-size:0.9rem; margin-top:0.2rem;">
                                        ${game.nbParticipants}/${game.nbJoueurs} participants • ${game.nbIa} IA
                                    </div>
                                </div>
                                <div class="form-row">
                                    <form action="/lobby/join/${game.id}" method="post" class="form-row" style="margin:0;">
                                        <input type="text" name="motifFleur" placeholder="Motif fleur" maxlength="50" style="width:140px;">
                                        <input type="text" name="motifCrane" placeholder="Motif crâne" maxlength="50" style="width:140px;">
                                        <button type="submit" class="btn btn-emerald">Rejoindre</button>
                                    </form>
                                    <a href="/partie/${game.id}" class="btn btn-indigo">Voir la table</a>
                                </div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</body>
</html>