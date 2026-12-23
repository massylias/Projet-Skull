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
    <main class="container">
        <div class="page-header">
            <div>
                <h1>Historique des parties</h1>
                <p class="muted" style="margin:0.2rem 0 0;">Consultez les résultats passés ou supprimez l'historique (ADMIN).</p>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>

        <div class="card">
            <div class="form-row">
                <form action="/history" method="get" class="form-row" style="margin:0;">
                    <label>ID Joueur</label>
                    <input type="number" name="playerId" value="${targetPlayerId}" min="1" required style="width:110px;">
                    <button type="submit" class="btn btn-indigo">Consulter</button>
                </form>

                <c:if test="${not empty targetPlayerId}">
                    <form action="/history/delete" method="post" style="margin:0; margin-left:auto;"
                          onsubmit="return confirm('Supprimer tout l\'historique du joueur #${targetPlayerId} ?');">
                        <input type="hidden" name="playerId" value="${targetPlayerId}">
                        <button type="submit" class="btn btn-rose">Supprimer l'historique (ADMIN)</button>
                    </form>
                </c:if>
            </div>
        </div>

        <c:choose>
            <c:when test="${empty history}">
                <div class="card"><p class="muted" style="margin:0;">Aucune partie enregistrée dans l'historique pour ce joueur.</p></div>
            </c:when>
            <c:otherwise>
                <c:forEach var="gameHist" items="${history}">
                    <section class="card">
                        <h2>Partie #${gameHist.idPartie}</h2>
                        <div class="table-wrap">
                            <table>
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
                                            <td>#${res.idJoueur}</td>
                                            <td><strong>${res.scoreFinal}</strong></td>
                                            <td>${res.tuilesRestantes}</td>
                                            <td><span class="badge ${res.estVainqueur ? 'badge-ok' : 'badge-ko'}">${res.estVainqueur ? 'Oui' : 'Non'}</span></td>
                                            <td>${res.dateFin}</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <form action="/history/report" method="post" class="form-row" style="margin-top:0.9rem;">
                            <input type="hidden" name="idPartie" value="${gameHist.idPartie}">
                            <input type="hidden" name="targetPlayerId" value="${targetPlayerId}">
                            <input type="number" name="idJoueurSignale" placeholder="ID joueur à signaler" min="1" required style="width:180px;">
                            <input type="text" name="raison" placeholder="Motif (suspicion de triche...)" maxlength="255" required style="flex:1; min-width:220px;">
                            <button type="submit" class="btn btn-rose">Signaler</button>
                        </form>
                    </section>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>