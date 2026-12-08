# TuronCraft Cosmetics (Standalone · Java 21 · Spigot / Paper 1.21+)

Standalone New Year Cosmetics plugin branded for **TURONCRAFT** with 100% Uzbek (Latin) player-facing localization.

## Build `.jar` (Java 21 Required)
1. Ensure **JDK 21** and **Apache Maven** are installed (`java -version`).
2. Run `mvn clean package` (or `build-jar.bat` on Windows / `./build-jar.sh` on Linux/macOS).
3. Copy `target/TuronCraftCosmetics-1.0.0.jar` into your server `plugins/` folder.

### Automatic GitHub `.jar` Build
Upload this folder to a GitHub repository — `.github/workflows/build-jar.yml` compiles `TuronCraftCosmetics-1.0.0.jar` on Java 21 automatically in Actions.

## Commands
- `/kosmetika` (`/bezak`) — Open New Year Cosmetics GUI
- `/kosmetika yechish` — Disable all active cosmetics
- `/kosmetika ber <o‘yinchi> <nomi|hammasi>` — Grant cosmetic (Admin)
- `/kosmetika qaytayuklash` — Reload `lang.yml` and `config.yml` (Admin)
