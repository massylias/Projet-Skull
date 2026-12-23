<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Skull — Partie #${gameId}</title>
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container">
        <div class="page-header">
            <div>
                <h1>Partie #${gameId}</h1>
                <p class="muted" style="margin:0.2rem 0 0;">Table de jeu en direct</p>
            </div>
            <a href="/lobby" class="btn btn-ghost">Retour au lobby</a>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>

        <c:if test="${empty sessionScope.token}">
            <div class="card card-accent" style="margin-bottom:1.25rem;">
                <p style="margin-top:0;">Vous devez être connecté pour accéder à cette partie.</p>
                <div class="form-row">
                    <a href="/login" class="btn btn-gold">Se connecter</a>
                    <a href="/register" class="btn btn-ghost">Créer un compte</a>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty game}">
            <div class="kpi-strip">
                <div class="kpi"><strong>Statut :</strong> <span class="badge badge-gold">${game.statut}</span></div>
                <div class="kpi"><strong>Phase :</strong> ${game.phase}</div>
                <div class="kpi"><strong>Manche :</strong> ${game.mancheCourante}</div>
                <div class="kpi"><strong>Enchère max :</strong> ${game.enchereMax}</div>
            </div>

            <div class="card">
                <div class="form-row">
                    <form action="/partie/${gameId}/start" method="post" style="margin:0;">
                        <button type="submit" class="btn btn-emerald">Démarrer la partie</button>
                    </form>
                    <form action="/partie/${gameId}/leave" method="post" style="margin:0;">
                        <button type="submit" class="btn btn-rose">Quitter la partie</button>
                    </form>
                </div>
            </div>

            <section class="card">
                <h2>Participants</h2>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>Position</th>
                                <th>Joueur ID</th>
                                <th>IA</th>
                                <th>A quitté</th>
                                <th>Score</th>
                                <th>Tuiles restantes</th>
                                <th>Tuiles posées</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${game.participants}">
                                <tr>
                                    <td>${p.positionTable}</td>
                                    <td><strong>#${p.idJoueur}</strong></td>
                                    <td><span class="badge">${p.estIa ? 'IA' : 'Humain'}</span></td>
                                    <td><span class="badge ${p.AQuitte ? 'badge-ko' : 'badge-ok'}">${p.AQuitte ? 'Oui' : 'Non'}</span></td>
                                    <td><strong>${p.score}</strong></td>
                                    <td>${p.tuilesRestantes}</td>
                                    <td>${p.nbTuilesPosees}</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <c:if test="${not empty game.mesTuilesPosees}">
                    <p style="margin-top:0.9rem; margin-bottom:0;">
                        <strong>Mes tuiles posées :</strong> <span class="badge badge-gold">${game.mesTuilesPosees}</span>
                    </p>
                </c:if>
            </section>

            <section class="card">
                <h2>Actions de jeu</h2>
                <div class="grid-actions">
                    <form action="/partie/${gameId}/play-tuile" method="post" class="card" style="margin:0;">
                        <h3>Poser une tuile</h3>
                        <div class="form-row">
                            <select name="typeTuile">
                                <option value="FLEUR">FLEUR</option>
                                <option value="CRANE">CRANE</option>
                            </select>
                            <button type="submit" class="btn btn-emerald">Poser</button>
                        </div>
                    </form>

                    <form action="/partie/${gameId}/bid" method="post" class="card" style="margin:0;">
                        <h3>Enchérir</h3>
                        <div class="form-row">
                            <input type="number" name="montant" min="1" placeholder="Enchère" required style="width:120px;">
                            <button type="submit" class="btn btn-gold">Enchérir</button>
                        </div>
                    </form>

                    <form action="/partie/${gameId}/defi" method="post" class="card" style="margin:0;">
                        <h3>Tenter le défi</h3>
                        <div class="form-row">
                            <input type="number" name="nombreTuiles" min="1" placeholder="Nb tuiles" required style="width:120px;">
                            <button type="submit" class="btn btn-indigo">Défier</button>
                        </div>
                    </form>

                    <form action="/partie/${gameId}/se-retirer" method="post" class="card" style="margin:0;">
                        <h3>Retrait</h3>
                        <button type="submit" class="btn btn-ghost" style="width:100%;">Se retirer de l'enchère</button>
                    </form>
                </div>
            </section>

            <section class="card">
                <h2>Signaler un joueur</h2>
                <form action="/partie/${gameId}/report" method="post" class="form-row">
                    <input type="number" name="idJoueurSignale" placeholder="ID joueur signalé" required style="width:160px;">
                    <input type="text" name="raison" placeholder="Motif (suspicion de triche...)" maxlength="255" required style="flex:1; min-width:220px;">
                    <button type="submit" class="btn btn-rose">Signaler</button>
                </form>
            </section>
        </c:if>
    </main>
</body>
</html>