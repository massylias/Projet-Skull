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
    <main class="container">
        <div class="page-header">
            <div>
                <h1>Boutique d'apparences</h1>
                <p class="muted" style="margin:0.2rem 0 0;">Personnalisez vos tuiles et validez vos achats.</p>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>

        <c:choose>
            <c:when test="${empty sessionScope.token}">
                <div class="card card-accent" style="margin-bottom:1.25rem;">
                    <p style="margin-top:0;">Vous devez être connecté pour consulter le catalogue et vos apparences.</p>
                    <div class="form-row">
                        <a href="/login" class="btn btn-gold">Se connecter</a>
                        <a href="/register" class="btn btn-ghost">Créer un compte</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <c:if test="${not empty transaction}">
                    <section class="card card-accent" style="max-width:480px;">
                        <h2>Validation de l'achat</h2>
                        <p>Opération à résoudre : <span class="badge badge-gold">${transaction.operation}</span></p>
                        <form action="/market/acheter" method="post" class="form-row">
                            <input type="hidden" name="idApparence" value="${selectedItemId}">
                            <input type="text" name="reponse" placeholder="Votre réponse" required style="flex:1;">
                            <button type="submit" class="btn btn-emerald">Valider</button>
                        </form>
                    </section>
                </c:if>

                <section class="card card-accent">
                    <h2>Ajouter une apparence (réservé aux ADMIN)</h2>
                    <form action="/market/apparences" method="post" class="form-row" style="flex-wrap:wrap; gap:0.75rem;">
                        <input type="text" name="nom" placeholder="Nom (ex. Crâne Rubis)" required style="flex:1; min-width:180px;">
                        <input type="number" name="prix" step="0.01" min="0" placeholder="Prix" required style="width:130px;">
                        <input type="text" name="image" placeholder="Image (ex. crane-rubis.png)" required style="flex:1; min-width:180px;">
                        <input type="text" name="description" placeholder="Description" style="flex:2; min-width:220px;">
                        <button type="submit" class="btn btn-gold">Créer</button>
                    </form>
                </section>

                <section class="card">
                    <h2>Mes apparences</h2>
                    <c:choose>
                        <c:when test="${empty ownedItems}">
                            <p class="muted">Vous ne possédez pas encore d'apparence supplémentaire.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="grid-cards">
                                <c:forEach var="owned" items="${ownedItems}">
                                    <div class="card card-owned" style="margin:0; display:flex; flex-direction:column;">
                                        <span class="badge badge-ok">Possédée</span>
                                        <h3 style="margin-top:0.5rem;">${owned.nom}</h3>
                                        <p class="muted" style="flex:1;">${owned.description}</p>
                                        <c:if test="${not empty owned.image}">
                                            <p class="muted" style="font-size:0.85rem;">Illustration : ${owned.image}</p>
                                        </c:if>
                                        <form action="/market/mes-apparences/${owned.id}/retirer"
                                              method="post"
                                              style="margin-top:0.75rem;"
                                              onsubmit="return confirm('Retirer cette apparence de votre inventaire ?');">
                                            <button type="submit" class="btn btn-ghost" style="width:100%;">Retirer</button>
                                        </form>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>

                <section class="card">
                    <h2>Catalogue disponible</h2>
                    <c:choose>
                        <c:when test="${empty items}">
                            <p class="muted">Aucun article disponible.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="grid-cards">
                                <c:forEach var="item" items="${items}">
                                    <div class="card" style="margin:0; display:flex; flex-direction:column;">
                                        <span class="badge badge-gold">${item.prix} crédits</span>
                                        <h3 style="margin-top:0.55rem;">${item.nom}</h3>
                                        <p class="muted" style="flex:1;">${item.description}</p>
                                        <c:if test="${not empty item.image}">
                                            <p class="muted" style="font-size:0.85rem;">Illustration : ${item.image}</p>
                                        </c:if>
                                        <form action="/market/initier/${item.id}" method="post" style="margin-top:0.75rem;">
                                            <button type="submit" class="btn btn-gold" style="width:100%;">Initier l'achat</button>
                                        </form>
                                        <form action="/market/apparences/${item.id}/delete"
                                              method="post"
                                              style="margin-top:0.5rem;"
                                              onsubmit="return confirm('Supprimer cette apparence ainsi que ses transactions et possessions associées ?');">
                                            <button type="submit" class="btn btn-ghost" style="width:100%;">Supprimer (ADMIN)</button>
                                        </form>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:otherwise>
        </c:choose>
    </main>
</body>
</html>