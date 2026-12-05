// Base de l'API : "/api" quand le frontend est servi par nginx (Docker) ;
// en développement local (python3 -m http.server 4200), utiliser l'URL de la Gateway.
window.API_BASE = window.API_BASE || (location.port === "4200" ? "http://localhost:8080" : "/api");
