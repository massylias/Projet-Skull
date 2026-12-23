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
    <main class="container">
        <div class="page-header">
            <h1>Mon Profil</h1>
        </div>
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <c:if test="${not empty player}">
            <div class="card card-accent">
                <div class="kpi-strip">
                    <div class="kpi"><strong>Email :</strong> ${player.email}</div>
                    <c:if test="${not empty player.role}">
                        <div class="kpi"><strong>Rôle :</strong> <span class="badge badge-gold">${player.role}</span></div>
                    </c:if>
                </div>
                <div class="form-row">
                    <a href="/lobby" class="btn btn-gold">Accéder au Lobby</a>
                    <a href="/ladder" class="btn btn-indigo">Voir le Classement</a>
                    <a href="/market" class="btn btn-emerald">Visiter la Boutique</a>
                    <a href="/history" class="btn btn-cyan">Mon Historique</a>
                </div>
            </div>
        </c:if>
    </main>
</body>
</html>