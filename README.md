# Videogame DS (Forge 1.20.1)

Portátil de duas telas para Minecraft Java 1.20.1 (Forge 47.x), em 3 cores: preto, azul e branco.

## Como compilar
1. Baixe o MDK oficial do Forge 1.20.1 (files.minecraftforge.net) e copie para ele as pastas `src/` e o `build.gradle` deste projeto
   (ou abra esta pasta no IntelliJ e rode `gradle wrapper --gradle-version 8.1.1` antes).
2. `./gradlew runClient` para testar, `./gradlew build` para gerar o .jar em `build/libs/`.

## Como usar no jogo
- Botão direito com o item: abre (animação da tampa). Botão direito de novo: liga as telas.
- Shift + botão direito: fecha o aparelho.
- WASD = direcional, Q / E = L / R, mouse = A B X Y e toque na tela de baixo.
- Extras: Espaço = A, Backspace = B, Enter = Start, Tab = Select, Esc = fecha a tela.

## Apps
- Câmera: visor mostra o mundo do jogo. Fotos 640x480 em `videogameds_photos/`. X abre o álbum.
- Chat de Desenho: 4 salas, desenho livre + teclado na tela, mensagens chegam para todos os jogadores com o aparelho.
- Flipbook: animação quadro a quadro com cama de cebola. Salva em `videogameds/flipbook.fnb` ao sair.

## Ajustes prováveis (não testei em jogo)
- `gen_assets.py`: se a tampa abrir para o lado errado, troque `SIGN = 1` por `-1`; ajuste `DISPLAY` para a pose na mão. Rode `python3 gen_assets.py`.
- Nomes dos apps: `HomeApp.NAMES`.
