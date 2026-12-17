<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Boutique</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main style="padding:2rem;">
        <h1>Boutique d'apparences</h1>
        <c:if test="${not empty error}">
            <p style="color:red;">${error}</p>
        </c:if>
        <c:if test="${not empty success}">
            <p style="color:green;">${success}</p>
        </c:if>

        <c:if test="${not empty transaction}">
            <section style="border:2px solid #222; padding:1rem; margin-bottom:1.5rem; max-width:420px;">
                <h2>Validation de l'achat</h2>
                <p>Opération à résoudre : <strong>${transaction.operation}</strong></p>
                <form action="/market/acheter" method="post">
                    <input type="hidden" name="idApparence" value="${selectedItemId}">
                    <input type="text" name="reponse" placeholder="Votre réponse" required>
                    <button type="submit">Valider</button>
                </form>
            </section>
        </c:if>

        <section style="margin-bottom:2rem;">
            <h2>Mes apparences</h2>
            <c:choose>
                <c:when test="${empty ownedItems}">
                    <p>Vous ne possédez pas encore d'apparence supplémentaire.</p>
                </c:when>
                <c:otherwise>
                    <div style="display:flex; flex-wrap:wrap; gap:1rem;">
                        <c:forEach var="owned" items="${ownedItems}">
                            <div style="border:1px solid #2e7d32; padding:1rem; width:220px;">
                                <h3>${owned.nom}</h3>
                                <p>${owned.description}</p>
                                <c:if test="${not empty owned.image}">
                                    <p><small>Illustration : ${owned.image}</small></p>
                                </c:if>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section>
            <h2>Catalogue disponible</h2>
            <c:choose>
                <c:when test="${empty items}">
                    <p>Aucun article disponible.</p>
                </c:when>
                <c:otherwise>
                    <div style="display:flex; flex-wrap:wrap; gap:1rem;">
                        <c:forEach var="item" items="${items}">
                            <div style="border:1px solid #ccc; padding:1rem; width:220px;">
                                <h3>${item.nom}</h3>
                                <p>${item.description}</p>
                                <p>Prix : ${item.prix}</p>
                                <form action="/market/initier/${item.id}" method="post">
                                    <button type="submit">Initier l'achat</button>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</body>
</html>