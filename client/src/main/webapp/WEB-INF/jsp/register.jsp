<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Inscription</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container-sm">
        <div class="card">
            <h1>Inscription</h1>
            <p class="muted" style="margin-top:0.25rem;">Créez votre compte joueur.</p>
            <c:if test="${not empty error}">
                <div class="alert alert-error">${error}</div>
            </c:if>
            <form action="/register" method="post">
                <div class="field">
                    <label>Email</label>
                    <input type="email" name="email" required style="width:100%;">
                </div>
                <div class="field">
                    <label>Mot de passe (8 caractères min.)</label>
                    <input type="password" name="password" minlength="8" required style="width:100%;">
                </div>
                <button type="submit" class="btn btn-emerald" style="width:100%;">Créer le compte</button>
            </form>
            <p class="muted" style="margin-top:1rem; margin-bottom:0;">
                Déjà un compte ? <a href="/login">Se connecter</a>
            </p>
        </div>
    </main>
</body>
</html>