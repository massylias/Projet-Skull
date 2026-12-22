
<%--
  Created by IntelliJ IDEA.
  User: onaho
  Date: 17/12/2026
  Time: 21:49
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Historique des parties</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main style="padding:2rem;">
        <h1>Historique des parties</h1>

        <c:if test="${not empty error}">
            <p style="color:red;">${error}</p>
        </c:if>
        <c:if test="${not empty success}">
            <p style="color:green;">${success}</p>
        </c:if>

        <form action="/history" method="get" style="margin-bottom:1rem;">
            <label>ID Joueur :</label>
            <input type="number" name="playerId" value="${targetPlayerId}" min="1" required style="width:90px;">
            <button type="submit">Consulter</button>
        </form>

        <c:if test="${not empty targetPlayerId}">
            <form action="/history/delete" method="post" style="margin-bottom:1.5rem;"
                  onsubmit="return confirm('Supprimer tout l\'historique du joueur #${targetPlayerId} ?');">
                <input type="hidden" name="playerId" value="${targetPlayerId}">
                <button type="submit">Supprimer l'historique (ADMIN)</button>
            </form>
        </c:if>

        <c:choose>
            <c:when test="${empty history}">
                <p>Aucune partie enregistrée dans l'historique pour ce joueur.</p>
            </c:when>
            <c:otherwise>
                <c:forEach var="gameHist" items="${history}">
                    <section style="border:1px solid #ccc; padding:1rem; margin-bottom:1.5rem;">
                        <h2>Partie #${gameHist.idPartie}</h2>
                        <table border="1" cellpadding="6" cellspacing="0">
                            <thead>
                                <tr>
                                    <th>Joueur ID</th>
                                    <th>Score final</th>
                                    <th>Tuiles restantes</th>
                                    <th>Vainqueur</th>
                                    <th>Date de fin</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="res" items="${gameHist.resultats}">
                                    <tr>
                                        <td>${res.idJoueur}</td>
                                        <td>${res.scoreFinal}</td>
                                        <td>${res.tuilesRestantes}</td>
                                        <td>${res.estVainqueur ? 'Oui' : 'Non'}</td>
                                        <td>${res.dateFin}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>

                        <form action="/history/report" method="post" style="margin-top:0.75rem;">
                            <input type="hidden" name="idPartie" value="${gameHist.idPartie}">
                            <input type="hidden" name="targetPlayerId" value="${targetPlayerId}">
                            <input type="number" name="idJoueurSignale" placeholder="ID joueur à signaler" min="1" required>
                            <input type="text" name="raison" placeholder="Motif (suspicion de triche...)" maxlength="255" required>
                            <button type="submit">Signaler</button>
                        </form>
                    </section>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>