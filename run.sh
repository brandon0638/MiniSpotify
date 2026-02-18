#!/bin/bash
# =============================================================
# MiniSpotify - Script de compilation et lancement (Linux/Ubuntu)
# =============================================================
# Usage : ./run.sh [serveur|client|admin]
# Sans argument : affiche le menu interactif

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Couleurs terminal
GREEN='\033[0;92m'
BLUE='\033[0;94m'
YELLOW='\033[0;93m'
RED='\033[0;91m'
NC='\033[0m' # No Color

echo -e "${GREEN}"
echo "============================================"
echo "      Mini Spotify - Launcher Linux        "
echo "============================================"
echo -e "${NC}"

# === CHEMINS ===
SERV_SRC="$ROOT/SpotifyServeur/src"
SERV_BIN="$ROOT/SpotifyServeur/bin"
SERV_LIB="$ROOT/SpotifyServeur/lib/jlayer-1.0.1.jar"

CLI_SRC="$ROOT/SpotifyClient/src"
CLI_BIN="$ROOT/SpotifyClient/bin"
CLI_LIB="$ROOT/SpotifyClient/lib"
CLI_JLAYER="$CLI_LIB/jlayer-1.0.1.jar"
[ ! -f "$CLI_JLAYER" ] && CLI_JLAYER="$SERV_LIB"

ADM_SRC="$ROOT/SpotifyAdmin/src"
ADM_BIN="$ROOT/SpotifyAdmin/bin"
ADM_LIB="$ROOT/SpotifyAdmin/lib"
ADM_JLAYER="$ADM_LIB/jlayer-1.0.1.jar"
[ ! -f "$ADM_JLAYER" ] && ADM_JLAYER="$SERV_LIB"

# FlatLaf (optionnel)
FLAT_JAR=$(find "$CLI_LIB" -name "flatlaf*.jar" 2>/dev/null | head -1)
FLAT_JAR_ADM=$(find "$ADM_LIB" -name "flatlaf*.jar" 2>/dev/null | head -1)

# Classpath
CLI_CP="$CLI_JLAYER"
[ -n "$FLAT_JAR" ] && CLI_CP="$CLI_CP:$FLAT_JAR"

ADM_CP="$ADM_JLAYER"
[ -n "$FLAT_JAR_ADM" ] && ADM_CP="$ADM_CP:$FLAT_JAR_ADM"

compile_all() {
    # Créer les dossiers bin
    mkdir -p "$SERV_BIN" "$CLI_BIN" "$ADM_BIN"

    # --- Serveur ---
    echo -e "${BLUE}[1/3] Compilation du Serveur...${NC}"
    javac -cp "$SERV_LIB" -d "$SERV_BIN" \
        "$SERV_SRC/MainServer.java" \
        "$SERV_SRC/ClientHandler.java" \
        "$SERV_SRC/AdminHandler.java" \
        "$SERV_SRC/MusiqueService.java"
    if [ $? -ne 0 ]; then echo -e "${RED}Erreur compilation serveur !${NC}"; exit 1; fi
    echo -e "${GREEN}✅ Serveur compilé !${NC}"

    # --- Client ---
    echo -e "${BLUE}[2/3] Compilation du Client...${NC}"
    javac -cp "$CLI_CP" -d "$CLI_BIN" \
        "$CLI_SRC/client/ServerConnection.java" \
        "$CLI_SRC/client/AudioPlayer.java" \
        "$CLI_SRC/client/ui/SpotifyColors.java" \
        "$CLI_SRC/client/ui/WrapLayout.java" \
        "$CLI_SRC/client/ui/RoundedButton.java" \
        "$CLI_SRC/client/ui/ProgressSlider.java" \
        "$CLI_SRC/client/ui/VolumeSlider.java" \
        "$CLI_SRC/client/ui/MusicCard.java" \
        "$CLI_SRC/client/ui/PlayerBar.java" \
        "$CLI_SRC/client/ui/Sidebar.java" \
        "$CLI_SRC/client/ui/MainPanel.java" \
        "$CLI_SRC/client/ui/ConnectDialog.java" \
        "$CLI_SRC/client/SpotifyClientApp.java"
    if [ $? -ne 0 ]; then echo -e "${RED}Erreur compilation client !${NC}"; exit 1; fi
    echo -e "${GREEN}✅ Client compilé !${NC}"

    # --- Admin ---
    echo -e "${BLUE}[3/3] Compilation de l'Admin...${NC}"
    javac -cp "$ADM_CP" -d "$ADM_BIN" \
        "$ADM_SRC/admin/ui/AdminColors.java" \
        "$ADM_SRC/admin/AdminConnection.java" \
        "$ADM_SRC/admin/SpotifyAdminApp.java"
    if [ $? -ne 0 ]; then echo -e "${RED}Erreur compilation admin !${NC}"; exit 1; fi
    echo -e "${GREEN}✅ Admin compilé !${NC}"

    echo -e "${GREEN}"
    echo "====================================="
    echo "  Compilation terminée avec succès ! "
    echo "=====================================${NC}"
    echo
}

run_serveur() {
    echo -e "${GREEN}Lancement du Serveur (port 5000 clients, 5001 admins)...${NC}"
    cd "$ROOT/SpotifyServeur"
    java -cp "bin:$SERV_LIB" MainServer
}

run_client() {
    echo -e "${GREEN}Lancement du Client Mini Spotify...${NC}"
    RUN_CP="$CLI_BIN:$CLI_JLAYER"
    [ -n "$FLAT_JAR" ] && RUN_CP="$RUN_CP:$FLAT_JAR"
    java -cp "$RUN_CP" client.SpotifyClientApp
}

run_admin() {
    echo -e "${GREEN}Lancement de l'interface Admin...${NC}"
    RUN_CP="$ADM_BIN:$ADM_JLAYER"
    [ -n "$FLAT_JAR_ADM" ] && RUN_CP="$RUN_CP:$FLAT_JAR_ADM"
    java -cp "$RUN_CP" admin.SpotifyAdminApp
}

# === Compilation ===
compile_all

# === Argument direct ===
if [ "$1" == "serveur" ]; then run_serveur; exit 0; fi
if [ "$1" == "client"  ]; then run_client;  exit 0; fi
if [ "$1" == "admin"   ]; then run_admin;   exit 0; fi

# === Menu interactif ===
while true; do
    echo "Que voulez-vous lancer ?"
    echo "  [1] Serveur"
    echo "  [2] Client (interface Spotify)"
    echo "  [3] Admin  (gestion musiques)"
    echo "  [4] Quitter"
    echo
    read -p "Votre choix : " choice

    case $choice in
        1) run_serveur ;;
        2) run_client  ;;
        3) run_admin   ;;
        4) exit 0      ;;
        *) echo "Choix invalide" ;;
    esac
done
