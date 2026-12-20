# BSVNX 1.1 — utilitário Android

Projeto Android Studio em Kotlin, mínimo Android 11 (API 30).

## Recursos
- Atividade inicial em orientação horizontal.
- Permissão de sobreposição Android e bolha flutuante arrastável.
- Abrir/fechar painel.
- Temporizador manual de 10 segundos.
- `FLAG_SECURE` aplicado somente à janela do painel BSVNX quando a privacidade está ativa.

## Limites
Este app não altera Brawl Stars, não injeta código, não automatiza partidas e não oferece ESP, aimbot, auto-farm ou evasão de anti-cheat. A opção `FLAG_SECURE` protege somente a janela deste app; não oculta outros aplicativos nem garante que o painel fique invisível em toda forma de gravação.

## Compilar
Abra o projeto no Android Studio, aguarde a sincronização do Gradle e use Build > Build APK(s).

## APK pelo GitHub Actions
O workflow `.github/workflows/build-apk.yml` compila o APK em nuvem a cada push para `main` ou manualmente em Actions > Build BSVNX APK > Run workflow. Baixe o artefato `BSVNX-debug-APK` quando a execução terminar.