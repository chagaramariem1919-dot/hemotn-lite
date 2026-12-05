// HemoTN Lite : interface web qui consomme l'API REST (/api)
const API = "/api";
const GROUPES = ["A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"];

const $ = (id) => document.getElementById(id);
let idEnEdition = null;      // null = création ; sinon id de la poche en cours de modification
let pochesAffichees = [];    // poches du centre affiché (pour remplir le formulaire)

// ---------- Appel générique à l'API REST ----------
async function appel(methode, chemin, corps) {
    const options = { method: methode, headers: {} };
    if (corps) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(corps);
    }
    const rep = await fetch(API + chemin, options);
    if (rep.status === 204) return null;              // DELETE réussi : pas de contenu
    let donnees = null;
    try { donnees = await rep.json(); } catch (e) { /* réponse sans JSON */ }
    if (!rep.ok) {
        throw new Error(donnees && donnees.erreur ? donnees.erreur : "Erreur serveur (" + rep.status + ")");
    }
    return donnees;
}

// ---------- Petits utilitaires ----------
function echapper(texte) {
    return String(texte).replace(/[&<>"']/g, c =>
        ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function dateFr(iso) {            // "2026-11-27" -> "27/11/2026"
    const [a, m, j] = iso.split("-");
    return `${j}/${m}/${a}`;
}

function aujourdhui() {           // date locale au format "2026-12-05"
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
}

function afficherMessage(texte, type) {
    const m = $("message");
    m.textContent = texte;
    m.className = "message " + type;   // "succes" ou "erreur"
    m.hidden = false;
}

// ---------- Affichage ----------
async function rafraichir() {
    const centreId = $("centre").value;
    try {
        const [stock, poches] = await Promise.all([
            appel("GET", "/stock/" + centreId),
            appel("GET", "/poches")
        ]);
        afficherStock(stock);
        afficherPoches(poches.filter(p => String(p.centre.id) === centreId));
    } catch (e) {
        afficherMessage(e.message, "erreur");
    }
}

function afficherStock(stock) {
    $("titre-stock").textContent = "Stock utilisable — " + stock.ville;
    $("seuil").textContent = stock.seuil;
    $("stock").innerHTML = stock.groupes.map(g => `
        <div class="groupe ${g.alerte ? "alerte" : "ok"}">
            <span class="nom">${g.groupe}</span>
            <span class="nombre">${g.poches}</span>
            <span class="etat">${g.alerte ? "Alerte" : "Suffisant"}</span>
        </div>`).join("");
}

function etatPoche(p) {
    if (p.expiree) return '<span class="tag expiree">Expirée</span>';
    if (p.statut === "UTILISEE") return '<span class="tag utilisee">Utilisée</span>';
    return '<span class="tag disponible">Disponible</span>';
}

function afficherPoches(poches) {
    pochesAffichees = poches;
    if (poches.length === 0) {
        $("poches").innerHTML =
            '<tr><td colspan="7" class="vide">Aucune poche dans ce centre. Ajoutez-en une avec le formulaire.</td></tr>';
        return;
    }
    $("poches").innerHTML = poches.map(p => `
        <tr>
            <td>${echapper(p.numero)}</td>
            <td><strong>${echapper(p.groupeSanguin)}</strong></td>
            <td>${p.volume} ml</td>
            <td>${dateFr(p.datePrelevement)}</td>
            <td>${dateFr(p.datePeremption)}</td>
            <td>${etatPoche(p)}</td>
            <td class="actions">
                <button class="lien" data-modifier="${p.id}">Modifier</button>
                <button class="lien danger" data-supprimer="${p.id}">Supprimer</button>
            </td>
        </tr>`).join("");
}

// ---------- Formulaire : création (POST) ou modification (PUT) ----------
function reinitialiserFormulaire() {
    idEnEdition = null;
    $("form").reset();
    $("volume").value = 450;
    $("date").value = aujourdhui();
    $("form-centre").value = $("centre").value;
    $("champ-statut").hidden = true;
    $("titre-form").textContent = "Nouvelle poche";
    $("btn-enregistrer").textContent = "Créer la poche";
    $("btn-annuler").hidden = true;
}

function remplirFormulaire(p) {
    idEnEdition = p.id;
    $("numero").value = p.numero;
    $("groupe").value = p.groupeSanguin;
    $("volume").value = p.volume;
    $("date").value = p.datePrelevement;
    $("form-centre").value = p.centre.id;
    $("statut").value = p.statut;
    $("champ-statut").hidden = false;
    $("titre-form").textContent = "Modifier la poche " + p.numero;
    $("btn-enregistrer").textContent = "Enregistrer";
    $("btn-annuler").hidden = false;
    $("message").hidden = true;
}

async function enregistrer(evenement) {
    evenement.preventDefault();
    const poche = {
        numero: $("numero").value.trim(),
        groupeSanguin: $("groupe").value,
        volume: Number($("volume").value),
        datePrelevement: $("date").value,
        centre: { id: Number($("form-centre").value) }
    };
    try {
        let resultat;
        if (idEnEdition === null) {
            resultat = await appel("POST", "/poches", poche);
            afficherMessage(`Poche ${resultat.numero} créée. Péremption calculée : ${dateFr(resultat.datePeremption)}.`, "succes");
        } else {
            poche.statut = $("statut").value;
            resultat = await appel("PUT", "/poches/" + idEnEdition, poche);
            afficherMessage(`Poche ${resultat.numero} modifiée.`, "succes");
        }
        $("centre").value = resultat.centre.id;   // on affiche le centre de la poche enregistrée
        reinitialiserFormulaire();
        await rafraichir();
    } catch (e) {
        afficherMessage(e.message, "erreur");   // message envoyé par l'API (400)
    }
}

async function supprimer(id) {
    const p = pochesAffichees.find(x => x.id === id);
    if (!confirm(`Supprimer la poche ${p.numero} ?`)) return;
    try {
        await appel("DELETE", "/poches/" + id);
        afficherMessage(`Poche ${p.numero} supprimée.`, "succes");
        if (idEnEdition === id) reinitialiserFormulaire();
        await rafraichir();
    } catch (e) {
        afficherMessage(e.message, "erreur");
    }
}

// ---------- Démarrage ----------
async function demarrer() {
    try {
        const centres = await appel("GET", "/centres");
        const options = centres
            .map(c => `<option value="${c.id}">${echapper(c.ville)} (${echapper(c.code)})</option>`)
            .join("");
        $("centre").innerHTML = options;
        $("form-centre").innerHTML = options;
        $("groupe").innerHTML = GROUPES.map(g => `<option value="${g}">${g}</option>`).join("");
        $("date").max = aujourdhui();     // pas de prélèvement dans le futur
    } catch (e) {
        afficherMessage("API injoignable : le serveur est-il lancé ?", "erreur");
        return;
    }

    $("centre").addEventListener("change", () => {
        if (idEnEdition === null) $("form-centre").value = $("centre").value;
        rafraichir();
    });
    $("form").addEventListener("submit", enregistrer);
    $("btn-annuler").addEventListener("click", reinitialiserFormulaire);
    $("poches").addEventListener("click", (e) => {
        const bouton = e.target.closest("button");
        if (!bouton) return;
        if (bouton.dataset.modifier) {
            remplirFormulaire(pochesAffichees.find(p => p.id === Number(bouton.dataset.modifier)));
        } else if (bouton.dataset.supprimer) {
            supprimer(Number(bouton.dataset.supprimer));
        }
    });

    reinitialiserFormulaire();
    await rafraichir();
}

demarrer();