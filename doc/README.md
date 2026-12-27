# Pasta `doc/` — Livros Transcritos (D&D 5.5 / 2024)

Coloque aqui os arquivos de texto (`.txt`, `.md` ou `.json`) com as transcrições dos livros de monstros de **Dungeons & Dragons 5.5 (edição 2024)** enviados via GitHub.

## Como funciona o fluxo offline

1. **Envie os livros para esta pasta (`doc/`)** pelo GitHub (ex.: `doc/manual_dos_monstros_2024.md`).
2. **Peça a transcrição em JSON**: quando quiser, peça para converter os arquivos de `doc/` no formato padrão deste app (veja `doc/schema_monstros_dnd55.json`).
3. **Os JSONs finais ficam em `app/src/main/assets/monsters/`**: o app carrega **automaticamente** todos os arquivos `.json` colocados nessa pasta quando o APK offline é aberto ou atualizado (e também permite importar `.json` direto pelo celular!).
4. **Suas edições e monstros criados ficam salvos localmente** no banco SQLite (Room) do dispositivo, sem precisar de internet ou login.

## Estrutura aceita nos arquivos JSON

Cada arquivo em `app/src/main/assets/monsters/` pode conter:

- Um objeto de compêndio `{ "source": "...", "edition": "D&D 5.5 (2024)", "monsters": [ ... ] }`, **ou**
- Uma lista JSON `[ { ... }, { ... } ]`, **ou**
- Um único monstro `{ "id": "...", "name": "...", ... }`.

Consulte `doc/schema_monstros_dnd55.json` para o modelo completo de campos suportados pelo app.

## Dica para atualizar o APK

Ao adicionar novos arquivos JSON em `app/src/main/assets/monsters/` e gerar o APK pela sua GitHub Action, o app detecta automaticamente os monstros novos pelo campo `id`, sem apagar os seus monstros personalizados ou favoritos.
