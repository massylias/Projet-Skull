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
    <main style="padding:2rem;">
        <h1>Classement</h1>
        <c:if test="${not empty error}">
            <p style="color:red;">${error}</p>
        </c:if>
        <c:choose>
            <c:when test="${empty ranking}">
                <p>Aucune donnée de classement pour le moment.</p>
            </c:when>
            <c:otherwise>
                <table border="1" cellpadding="6" cellspacing="0">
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
                                <td>${status.index + 1}</td>
                                <td>${entry.idJoueur}</td>
                                <td>${entry.totalParties}</td>
                                <td>${entry.totalVictoires}</td>
                                <td>${entry.scoreMoyen}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>