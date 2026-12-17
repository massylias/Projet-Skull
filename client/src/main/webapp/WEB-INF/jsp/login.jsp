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
    <main style="padding:2rem; max-width:400px;">
        <h1>Connexion</h1>
        <c:if test="${not empty error}">
            <p style="color:red;">${error}</p>
        </c:if>
        <form action="/login" method="post">
            <div style="margin-bottom:0.75rem;">
                <label>Email :</label><br>
                <input type="email" name="email" required style="width:100%;">
            </div>
            <div style="margin-bottom:0.75rem;">
                <label>Mot de passe :</label><br>
                <input type="password" name="password" required style="width:100%;">
            </div>
            <button type="submit">Se connecter</button>
        </form>
        <p><a href="/register">Pas encore de compte ? S'inscrire</a></p>
    </main>
</body>
</html>