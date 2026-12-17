<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Accueil</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main style="padding:2rem;">
        <h1>Bienvenue sur Skull</h1>
        <c:if test="${not empty email}">
            <p>Connecté en tant que <strong>${email}</strong>.</p>
        </c:if>
        <ul>
            <li><a href="/lobby">Accéder au Lobby</a></li>
            <li><a href="/ladder">Voir le Classement</a></li>
            <li><a href="/market">Visiter la Boutique</a></li>
        </ul>
    </main>
</body>
</html>