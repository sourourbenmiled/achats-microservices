"use strict";

const API = window.API_BASE;
const state = { auth: null, user: null, tab: "products" };

/* ---------------------------------------------------------------- helpers */
const $ = (sel, root = document) => root.querySelector(sel);

function el(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (k === "class") node.className = v;
    else if (k.startsWith("on")) node.addEventListener(k.slice(2), v);
    else node.setAttribute(k, v);
  }
  for (const c of children.flat()) node.append(c instanceof Node ? c : document.createTextNode(c ?? ""));
  return node;
}

function notify(message, ok = true) {
  const n = $("#notice");
  n.textContent = message;
  n.className = "notice " + (ok ? "ok" : "err");
  clearTimeout(notify.t);
  notify.t = setTimeout(() => n.classList.add("hidden"), 6000);
}

async function api(method, path, body) {
  const headers = { Accept: "application/json", Authorization: state.auth };
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const started = performance.now();
  const res = await fetch(API + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }
  const ms = Math.round(performance.now() - started);
  if (res.status === 401) { logout(); throw new Error("Session expirée ou identifiants invalides"); }
  if (!res.ok) {
    const msg = (data && data.message) || res.statusText || "Erreur";
    const err = new Error(`${res.status} - ${msg}`);
    err.status = res.status; err.data = data; err.ms = ms;
    throw err;
  }
  return { data, status: res.status, ms };
}

async function run(action, okMessage) {
  try { await action(); if (okMessage) notify(okMessage); }
  catch (e) { notify(e.message, false); }
}

/* ---------------------------------------------------------------- generic CRUD screen */
function table(columns, rows, actions) {
  const head = el("tr", {}, columns.map(c => el("th", {}, c.label)), actions ? el("th") : "");
  const body = rows.map(r => el("tr", {},
    columns.map(c => el("td", {}, String(c.get(r) ?? ""))),
    actions ? el("td", {}, actions(r)) : ""));
  return el("div", { class: "table-wrap" }, el("table", {}, el("thead", {}, head), el("tbody", {}, body)));
}

function form(fields, submitLabel, onSubmit) {
  const f = el("form", { class: "row" },
    fields.map(x => x.options
      ? el("select", { name: x.name, "aria-label": x.label }, x.options.map(o => el("option", { value: o }, o)))
      : el("input", { name: x.name, placeholder: x.label, "aria-label": x.label, type: x.type || "text", step: x.step || "any", required: x.required ? "" : null })),
    el("button", { type: "submit" }, submitLabel));
  f.addEventListener("submit", ev => {
    ev.preventDefault();
    const values = Object.fromEntries(new FormData(f).entries());
    run(async () => { await onSubmit(values); f.reset(); });
  });
  return f;
}

const num = v => (v === "" || v == null ? null : Number(v));

const screens = {
  products: {
    label: "Produits",
    async render(view) {
      const { data } = await api("GET", "/products");
      view.append(el("h2", {}, "Produits (product-service)"),
        form([
          { name: "codeProduit", label: "Code", required: true }, { name: "libelleProduit", label: "Libellé", required: true },
          { name: "prix", label: "Prix", type: "number", required: true }],
          "Ajouter", v => api("POST", "/products", { codeProduit: v.codeProduit, libelleProduit: v.libelleProduit, prix: num(v.prix) }).then(() => refresh())),
        table([
          { label: "ID", get: r => r.idProduit }, { label: "Code", get: r => r.codeProduit }, { label: "Libellé", get: r => r.libelleProduit },
          { label: "Prix", get: r => r.prix }, { label: "Stock", get: r => r.idStock ?? "-" }, { label: "Créé le", get: r => r.dateCreation }],
          data, r => [
            el("button", { class: "secondary", onclick: () => { const id = prompt("ID du stock à affecter ?"); if (id) run(async () => { await api("PUT", `/products/${r.idProduit}/stock/${id}`); await refresh(); }, "Stock affecté (Feign + Resilience4j)"); } }, "Affecter stock"),
            " ", el("button", { class: "danger", onclick: () => run(async () => { await api("DELETE", `/products/${r.idProduit}`); await refresh(); }, "Produit supprimé") }, "Supprimer")]));
    }
  },
  stocks: {
    label: "Stocks",
    async render(view) {
      const [{ data }, { data: alerts }] = await Promise.all([api("GET", "/stocks"), api("GET", "/stocks/status")]);
      view.append(el("h2", {}, "Stocks (stock-service)"),
        el("p", { class: "muted" }, `${alerts.length} stock(s) sous la quantité minimale`),
        form([{ name: "libelleStock", label: "Libellé", required: true }, { name: "qte", label: "Quantité", type: "number", required: true }, { name: "qteMin", label: "Qté min", type: "number", required: true }],
          "Ajouter", v => api("POST", "/stocks", { libelleStock: v.libelleStock, qte: num(v.qte), qteMin: num(v.qteMin) }).then(() => refresh())),
        table([{ label: "ID", get: r => r.idStock }, { label: "Libellé", get: r => r.libelleStock }, { label: "Qté", get: r => r.qte },
          { label: "Qté min", get: r => r.qteMin }, { label: "Alerte", get: r => (r.qte < r.qteMin ? "⚠ stock bas" : "OK") }],
          data, r => el("button", { class: "danger", onclick: () => run(async () => { await api("DELETE", `/stocks/${r.idStock}`); await refresh(); }, "Stock supprimé") }, "Supprimer")));
    }
  },
  suppliers: {
    label: "Fournisseurs",
    async render(view) {
      const { data } = await api("GET", "/suppliers");
      view.append(el("h2", {}, "Fournisseurs (supplier-service)"),
        form([{ name: "code", label: "Code", required: true }, { name: "libelle", label: "Libellé", required: true },
          { name: "categorieFournisseur", label: "Catégorie", options: ["ORDINAIRE", "CONVENTIONNE"] }, { name: "email", label: "Email", type: "email" }],
          "Ajouter", v => api("POST", "/suppliers", { code: v.code, libelle: v.libelle, categorieFournisseur: v.categorieFournisseur, detailFournisseur: { email: v.email || null } }).then(() => refresh())),
        table([{ label: "ID", get: r => r.idFournisseur }, { label: "Code", get: r => r.code }, { label: "Libellé", get: r => r.libelle },
          { label: "Catégorie", get: r => r.categorieFournisseur }, { label: "Email", get: r => r.detailFournisseur?.email }],
          data, r => el("button", { class: "danger", onclick: () => run(async () => { await api("DELETE", `/suppliers/${r.idFournisseur}`); await refresh(); }, "Fournisseur supprimé") }, "Supprimer")));
    }
  },
  invoices: {
    label: "Factures",
    async render(view) {
      const { data } = await api("GET", "/invoices");
      const rate = el("span", { class: "badge" }, "-");
      view.append(el("h2", {}, "Factures (invoice-service → product, supplier, payment)"),
        form([{ name: "idFournisseur", label: "ID fournisseur", type: "number", required: true }, { name: "idProduit", label: "ID produit", type: "number", required: true },
          { name: "qte", label: "Quantité", type: "number", required: true }, { name: "remise", label: "% remise", type: "number" }],
          "Créer la facture", v => api("POST", "/invoices", { idFournisseur: num(v.idFournisseur), detailsFacture: [{ idProduit: num(v.idProduit), qteCommandee: num(v.qte), pourcentageRemise: num(v.remise) ?? 0 }] }).then(() => refresh())),
        el("div", { class: "row" }, "Taux de recouvrement :", el("input", { id: "d1", type: "date", value: `${new Date().getFullYear()}-01-01` }),
          el("input", { id: "d2", type: "date", value: `${new Date().getFullYear()}-12-31` }),
          el("button", { class: "secondary", onclick: () => run(async () => { const r = await api("GET", `/invoices/recovery-rate?startDate=${$("#d1").value}&endDate=${$("#d2").value}`); rate.textContent = `${r.data} %`; }) }, "Calculer"), rate),
        table([{ label: "ID", get: r => r.idFacture }, { label: "Fournisseur", get: r => r.idFournisseur }, { label: "Montant", get: r => r.montantFacture },
          { label: "Remise", get: r => r.montantRemise }, { label: "Date", get: r => r.dateCreationFacture }, { label: "Annulée", get: r => (r.archivee ? "oui" : "non") }],
          data, r => el("button", { class: "danger", disabled: r.archivee ? "" : null, onclick: () => run(async () => { await api("PUT", `/invoices/${r.idFacture}/cancel`); await refresh(); }, "Facture annulée") }, "Annuler")));
    }
  },
  payments: {
    label: "Règlements (CQRS)",
    async render(view) {
      const { data } = await api("GET", "/payments");
      view.append(el("h2", {}, "Règlements (payment-service : CQRS + Axon)"),
        el("p", { class: "muted" }, "Écriture = commande → événement ; lecture = projection MySQL (cohérence à terme : actualisez si la ligne n'apparaît pas tout de suite)."),
        form([{ name: "idFacture", label: "ID facture", type: "number", required: true }, { name: "montantPaye", label: "Montant payé", type: "number", required: true },
          { name: "montantRestant", label: "Montant restant", type: "number", required: true }],
          "Enregistrer (commande)", v => api("POST", "/payments", { idFacture: num(v.idFacture), montantPaye: num(v.montantPaye), montantRestant: num(v.montantRestant) }).then(() => setTimeout(refresh, 600))),
        el("div", { class: "row" }, el("button", { class: "secondary", onclick: () => refresh() }, "Actualiser")),
        table([{ label: "Id", get: r => r.reglementId.slice(0, 8) + "…" }, { label: "Facture", get: r => r.idFacture }, { label: "Payé", get: r => r.montantPaye },
          { label: "Restant", get: r => r.montantRestant }, { label: "Soldé", get: r => (r.payee ? "oui" : "non") }, { label: "Date", get: r => r.dateReglement }, { label: "Annulé", get: r => (r.cancelled ? "oui" : "non") }],
          data, r => el("button", { class: "danger", disabled: r.cancelled ? "" : null, onclick: () => run(async () => { await api("POST", `/payments/${r.reglementId}/cancel?reason=annulation%20UI`); setTimeout(refresh, 600); }, "Annulation envoyée") }, "Annuler")));
    }
  },
  resilience: {
    label: "Résilience",
    async render(view) {
      const out = el("pre", {}, "Cliquez sur un scénario.");
      const scenario = (title, desc, path) => el("div", { class: "card" }, el("strong", {}, title), el("p", { class: "hint" }, desc),
        el("button", { onclick: async ev => {
          ev.target.disabled = true; out.textContent = `GET ${path} ...`;
          try { const r = await api("GET", path); out.textContent = `GET ${path}\n→ ${r.status} en ${r.ms} ms\n\n${JSON.stringify(r.data, null, 2)}`; }
          catch (e) { out.textContent = `GET ${path}\n→ ERREUR ${e.message}`; }
          ev.target.disabled = false; } }, "Lancer"));
      view.append(el("h2", {}, "Défaillances & équilibrage de charge (product-service)"),
        el("div", { class: "grid" },
          scenario("1. Disponibilité", "Arrêtez stock-service : le fallback répond (degraded=true).", "/products/resilience/availability/1"),
          scenario("2. Temps de réponse", "Endpoint lent (6 s) > timeout 5 s : peut durer ~16 s (3 tentatives).", "/products/resilience/slow"),
          scenario("3. Réponse incorrecte", "Donnée corrompue détectée puis fallback.", "/products/resilience/corrupt"),
          scenario("4. Erreur réseau", "URL mal configurée (hôte inexistant).", "/products/resilience/network/1"),
          scenario("5. Dépendance externe", "Arrêtez MySQL : fallback au lieu d'une erreur 500.", "/products/resilience/database"),
          scenario("Load balancing", "6 appels : observez les ports/hôtes des instances.", "/products/resilience/load-balancing?calls=6")),
        out);
    }
  }
};

/* ---------------------------------------------------------------- navigation / session */
async function refresh() {
  const view = $("#view");
  view.replaceChildren();
  try { await screens[state.tab].render(view); }
  catch (e) { view.replaceChildren(el("p", { class: "notice err" }, e.message)); }
}

function renderTabs() {
  const nav = $("#tabs");
  nav.replaceChildren(...Object.entries(screens).map(([key, s]) =>
    el("button", { class: key === state.tab ? "active" : "", onclick: () => { state.tab = key; renderTabs(); refresh(); } }, s.label)));
}

function showApp() {
  $("#login").classList.add("hidden");
  $("#app").classList.remove("hidden");
  $("#session").replaceChildren(el("span", { class: "muted" }, `Connecté : ${state.user} `), el("button", { class: "secondary", onclick: logout }, "Déconnexion"));
  renderTabs();
  refresh();
}

function logout() {
  state.auth = null; state.user = null;
  try { sessionStorage.removeItem("auth"); } catch { /* stockage indisponible */ }
  $("#app").classList.add("hidden");
  $("#login").classList.remove("hidden");
  $("#session").replaceChildren();
}

$("#login-form").addEventListener("submit", ev => {
  ev.preventDefault();
  const f = new FormData(ev.target);
  state.user = f.get("username");
  state.auth = "Basic " + btoa(`${state.user}:${f.get("password")}`);
  try { sessionStorage.setItem("auth", JSON.stringify({ a: state.auth, u: state.user })); } catch { /* ignoré */ }
  showApp();
});

(function init() {
  try {
    const saved = JSON.parse(sessionStorage.getItem("auth") || "null");
    if (saved) { state.auth = saved.a; state.user = saved.u; return showApp(); }
  } catch { /* ignoré */ }
  $("#login").classList.remove("hidden");
})();
