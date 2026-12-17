<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Profil</title>
</head>
<body>
<%@ include file="header.jspf" %>
<main style="padding:2rem;">
    <h1>Mon Profil</h1>
    <c:if test="${not empty error}">
        <p style="color:red;">${error}</p>
    </c:if>
    <c:if test="${not empty player}">
        <ul>
            <li><strong>Email :</strong> ${player.email}</li>
            <c:if test="${not empty player.role}">
                <li><strong>Rôle :</strong> ${player.role}</li>
            </c:if>
        </ul>
    </c:if>
    <p>
        <a href="/lobby">Accéder au Lobby</a> |
        <a href="/ladder">Voir le Classement</a> |
        <a href="/market">Visiter la Boutique</a>
    </p>
</main>
</body>
</html>