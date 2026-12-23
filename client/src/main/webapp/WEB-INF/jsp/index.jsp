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
    <main class="container">
        <div class="card card-accent" style="padding:2rem;">
            <span class="badge badge-gold">Jeu de bluff & d'enchères</span>
            <h1 style="margin-top:0.65rem; font-size:2.2rem;">Bienvenue sur Skull</h1>
            <p class="muted" style="max-width:620px;">
                Posez vos fleurs, cachez vos crânes, faites monter les enchères et tentez le défi pour remporter la partie.
            </p>
            <c:if test="${not empty email}">
                <p style="margin-top:0.75rem;">Connecté en tant que <span class="badge badge-ok">${email}</span></p>
            </c:if>
            <div class="form-row" style="margin-top:1.25rem;">
                <a href="/lobby" class="btn btn-gold">Accéder au Lobby</a>
                <a href="/ladder" class="btn btn-indigo">Voir le Classement</a>
                <a href="/market" class="btn btn-emerald">Visiter la Boutique</a>
                <a href="/history" class="btn btn-cyan">Historique</a>
            </div>
        </div>
    </main>
</body>
</html>