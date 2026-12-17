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
    <main style="padding:2rem;">
        <h1>Lobby des parties</h1>
        <c:if test="${not empty error}">
            <p style="color:red;">${error}</p>
        </c:if>

        <section style="margin-bottom:1.5rem;">
            <h2>Créer une partie</h2>
            <form action="/lobby/create" method="post" style="display:flex; gap:0.75rem; align-items:end; flex-wrap:wrap;">
                <div>
                    <label>Nombre de joueurs (3 à 6) :</label><br>
                    <input type="number" name="nbJoueurs" min="3" max="6" value="4" required style="width:90px;">
                </div>
                <div>
                    <label>Nombre d'IA (0 à 5) :</label><br>
                    <input type="number" name="nbIa" min="0" max="5" value="2" required style="width:90px;">
                </div>
                <button type="submit">Créer et rejoindre</button>
            </form>
        </section>

        <section>
            <h2>Parties disponibles</h2>
            <c:choose>
                <c:when test="${empty games}">
                    <p>Aucune partie disponible.</p>
                </c:when>
                <c:otherwise>
                    <ul>
                        <c:forEach var="game" items="${games}">
                            <li style="margin-bottom:0.75rem;">
                                <strong>Partie #${game.id}</strong> — Statut : ${game.statut}
                                (${game.nbParticipants}/${game.nbJoueurs} participants, ${game.nbIa} IA)
                                <form action="/lobby/join/${game.id}" method="post" style="display:inline; margin-left:0.5rem;">
                                    <input type="text" name="motifFleur" placeholder="Motif fleur (optionnel)" maxlength="50">
                                    <input type="text" name="motifCrane" placeholder="Motif crâne (optionnel)" maxlength="50">
                                    <button type="submit">Rejoindre</button>
                                </form>
                                <a href="/partie/${game.id}" style="margin-left:0.5rem;">Voir la table</a>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</body>
</html>