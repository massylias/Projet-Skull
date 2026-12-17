<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Partie #${gameId}</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main style="padding:2rem;">
        <h1>Partie #${gameId}</h1>
        <c:if test="${not empty error}">
            <p style="color:red;">${error}</p>
        </c:if>
        <c:if test="${not empty success}">
            <p style="color:green;">${success}</p>
        </c:if>

        <c:if test="${not empty game}">
            <p>
                <strong>Statut :</strong> ${game.statut} |
                <strong>Phase :</strong> ${game.phase} |
                <strong>Manche :</strong> ${game.mancheCourante} |
                <strong>Enchère max :</strong> ${game.enchereMax}
            </p>

            <form action="/partie/${gameId}/start" method="post" style="display:inline;">
                <button type="submit">Démarrer la partie</button>
            </form>
            <form action="/partie/${gameId}/leave" method="post" style="display:inline; margin-left:0.5rem;">
                <button type="submit">Quitter la partie</button>
            </form>

            <h2>Participants</h2>
            <table border="1" cellpadding="6" cellspacing="0">
                <thead>
                    <tr>
                        <th>Position</th>
                        <th>Joueur ID</th>
                        <th>IA</th>
                        <th>A quitté</th>
                        <th>Score</th>
                        <th>Tuiles restantes</th>
                        <th>Tuiles posées</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="p" items="${game.participants}">
                        <tr>
                            <td>${p.positionTable}</td>
                            <td>${p.idJoueur}</td>
                            <td>${p.estIa ? 'Oui' : 'Non'}</td>
                            <td>${p.AQuitte ? 'Oui' : 'Non'}</td>
                            <td>${p.score}</td>
                            <td>${p.tuilesRestantes}</td>
                            <td>${p.nbTuilesPosees}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>

            <c:if test="${not empty game.mesTuilesPosees}">
                <p><strong>Mes tuiles posées :</strong> ${game.mesTuilesPosees}</p>
            </c:if>

            <h2>Actions de jeu</h2>
            <form action="/partie/${gameId}/play-tuile" method="post" style="margin-bottom:0.5rem;">
                <select name="typeTuile">
                    <option value="FLEUR">FLEUR</option>
                    <option value="CRANE">CRANE</option>
                </select>
                <button type="submit">Poser une tuile</button>
            </form>

            <form action="/partie/${gameId}/bid" method="post" style="margin-bottom:0.5rem;">
                <input type="number" name="montant" min="1" placeholder="Enchère" required>
                <button type="submit">Enchérir</button>
            </form>

            <form action="/partie/${gameId}/se-retirer" method="post" style="margin-bottom:0.5rem;">
                <button type="submit">Se retirer de l'enchère</button>
            </form>

            <form action="/partie/${gameId}/defi" method="post" style="margin-bottom:1.5rem;">
                <input type="number" name="nombreTuiles" min="1" placeholder="Nb tuiles défi" required>
                <button type="submit">Tenter le défi</button>
            </form>

            <h2>Signaler un joueur</h2>
            <form action="/partie/${gameId}/report" method="post">
                <input type="number" name="idJoueurSignale" placeholder="ID joueur signalé" required>
                <input type="text" name="raison" placeholder="Motif (suspicion de triche...)" maxlength="255" required>
                <button type="submit">Signaler</button>
            </form>
        </c:if>

        <p style="margin-top:1.5rem;"><a href="/lobby">Retour au lobby</a></p>
    </main>
</body>
</html>