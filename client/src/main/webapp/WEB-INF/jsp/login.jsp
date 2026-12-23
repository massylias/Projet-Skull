<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Connexion</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container-sm">
        <div class="card">
            <h1>Connexion</h1>
            <p class="muted" style="margin-top:0.25rem;">Connectez-vous pour rejoindre une table et gérer vos apparences.</p>
            <c:if test="${not empty error}">
                <div class="alert alert-error">${error}</div>
            </c:if>
            <form action="/login" method="post">
                <div class="field">
                    <label>Email</label>
                    <input type="email" name="email" required style="width:100%;">
                </div>
                <div class="field">
                    <label>Mot de passe</label>
                    <input type="password" name="password" required style="width:100%;">
                </div>
                <button type="submit" class="btn btn-gold" style="width:100%;">Se connecter</button>
            </form>
            <p class="muted" style="margin-top:1rem; margin-bottom:0;">
                Pas encore de compte ? <a href="/register">S'inscrire</a>
            </p>
        </div>
    </main>
</body>
</html>