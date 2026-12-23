<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Classement</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container">
        <div class="page-header">
            <div>
                <h1>Classement</h1>
                <p class="muted" style="margin:0.2rem 0 0;">Performances globales des joueurs.</p>
            </div>
        </div>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <c:if test="${empty sessionScope.token}">
            <div class="card card-accent" style="margin-bottom:1.25rem;">
                <p style="margin-top:0;">Vous devez être connecté pour consulter le classement.</p>
                <div class="form-row">
                    <a href="/login" class="btn btn-gold">Se connecter</a>
                    <a href="/register" class="btn btn-ghost">Créer un compte</a>
                </div>
            </div>
        </c:if>
        <div class="card">
            <c:choose>
                <c:when test="${empty ranking}">
                    <p class="muted">Aucune donnée de classement pour le moment.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Rang</th>
                                    <th>Joueur (ID)</th>
                                    <th>Parties jouées</th>
                                    <th>Victoires</th>
                                    <th>Score moyen</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="entry" items="${ranking}" varStatus="status">
                                    <tr>
                                        <td><span class="badge badge-gold">#${status.index + 1}</span></td>
                                        <td><strong>#${entry.idJoueur}</strong></td>
                                        <td>${entry.totalParties}</td>
                                        <td><span class="badge badge-ok">${entry.totalVictoires}</span></td>
                                        <td>${entry.scoreMoyen}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</body>
</html>