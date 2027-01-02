# Roadmap de Mapeamento e Direção de Arte — Bestiário 5.5

> **Documento complementar ao** `docs/roadmap_temas_e_artes.md` (que já entregou os 18 temas, fontes locais, skins em aquarela, `CreatureArtRegistry`, `PlayerArtLightbox` e exportação PDF/Cartões).  
> **Escopo:** Mapeamento completo das **853 entradas de monstros** distribuídas em **13 livros**, pesquisa de aparência física fiel ao contexto de cada cenário, regras de estilo visual (D&D medieval fantástico vs. exceção explícita de *World of Warcraft*) e plano prático para gerar, otimizar e integrar todas as ilustrações **100% offline**.

---

## 1. Auditoria Real do Acervo (Base de Dados Atual)

| Métrica | Quantidade | Observação Técnica |
| :--- | ---: | :--- |
| **Total de fichas (`assets/monsters/*.json`)** | **853** | 13 arquivos JSON, **0 colisões de `id`** |
| **Nomes únicos de criaturas** | **787** | Base real de ilustrações únicas se reaproveitarmos variantes iguais |
| **Entradas repetidas entre livros** | **66** (em **57** nomes) | Podem compartilhar a mesma arte via campo `imageAsset` (já suportado no app!) |
| **Entradas com anomalia de nome/texto** | **0** *(corrigidas na Onda 0)* | Ver seção *Onda 0 — Higiene antes de gerar arte* |

### Distribuição por Livro e Escola Visual

| Livro (`source`) | Fichas | Escola Visual | Prioridade sugerida |
| :--- | ---: | :--- | :--- |
| **Monster Manual 2024** | 473 | **A — D&D 5.5 Clássico** | Onda 1 (ícones) + Onda 5 (completo) |
| **Arcana Unleashed Compendium** | 89 | **B — Alta Magia Arcana (Toril)** | Onda 4 |
| **World of Warcraft (2026)** | 84 | **F — Warcraft Stylized (EXCEÇÃO)** | Onda 3 |
| **FR: Adventures in Faerûn** | 42 | **B — Alta Magia / Faerûn** | Onda 2 |
| **Heroes of the Borderlands** | 42 | **A — D&D 5.5 Clássico** *(alta sobreposição com MM24)* | Onda 1 (via `imageAsset`) |
| **Welcome to the Hellfire Club** | 31 | **E — Dark Fantasy Retro Anos 80 / Upside Down** | Onda 2 |
| **Eberron: Forge of the Artificer** | 27 | **C — Noir Arcanotécnico (Eberron)** | Onda 2 |
| **Arcana Unleashed** | 23 | **B — Alta Magia Arcana (Toril)** | Onda 2 |
| **Scions of Elemental Evil** | 12 | **A — D&D 5.5 Clássico** *(alta sobreposição com MM24)* | Onda 1 (via `imageAsset`) |
| **Lorwyn: First Light** | 8 | **D — Conto de Fadas Dual (Lorwyn/Shadowmoor)** | Onda 2 |
| **Netheril's Fall** | 8 | **B — Império Flutuante Arcano (Netheril)** | Onda 2 |
| **Uni and the Hunt for the Lost Horn** | 8 | **A — D&D 5.5 Clássico** *(alta sobreposição com MM24)* | Onda 1 (via `imageAsset`) |
| **Arcana Unleashed: Deadfall** | 6 | **B — Alta Magia Arcana / Deadfall** | Onda 2 |

> **Arquivos de mapeamento individual completo (100% das 853 fichas):**
> - `docs/catalogo_artes_criaturas.md` — guia legível agrupado por livro com características físicas, escola visual, restrições (*"Evitar"*) e prompt em inglês pronto para cada criatura.
> - `docs/catalogo_artes_criaturas.csv` — planilha tabular (853 linhas) para filtrar por **Onda**, **Livro**, **Escola Visual** ou controlar o status de geração em lote.

---

## 2. Bíblia de Estilo — As 6 Escolas Visuais

Todas as artes compartilham uma base técnica comum: **ilustração digital pictórica de fantasia** sem texto, sem moldura de carta, sem números de ficha (para manter o modo *"Mostrar aos Jogadores"* livre de spoilers!), composição em **16:10** com a criatura centralizada para recortar bem tanto no banner da ficha quanto no cartão MTG/Tarô e no *lightbox* em tela cheia.

### Regra Obrigatória de Acessibilidade — Aracnofobia Zero *(EXCEÇÃO ABSOLUTA)*
- **Vale para:** **qualquer** criatura que seja uma aranha, aracnídeo ou tenha aparência/descrição semelhante a aranha — sobrepõe **todas** as escolas visuais (A, B, E e F).
- **Estilo obrigatório:** ilustração **infantil, fofa, extremamente inofensiva, bobona e cartunesca** (estilo livro infantil colorido / desenho animado amigável).
  - **Corpo:** liso, arredondado e fofinho (**zero pelos**, zero textura realista de inseto, zero quitina assustadora, zero garras/presas pingando veneno).
  - **Olhos:** **EXATAMENTE 2 olhos** grandes, redondos e expressivos (**proibido** ter 4, 6, 8 ou múltiplos olhos!).
  - **Expressão:** sorriso bobalhão, feliz e abobado (língua de fora opcional, sobrancelhas patetas, pose desajeitada/saltitante e amigável).
  - **Cenário:** iluminado, alegre e pastel (sem cavernas escuras, sem teias macabras ou crânios).
- **Escopo mapeado no catálogo (21 entradas aracnídeas + 4 elfos de Lolth):**
  - *MM2024 (6 únicas + 2 reúsos):* `mm24-giant-spider` *(reusada por `hotb-giant-spider` e `whc-giant-spider`)*, `mm24-spider`, `mm24-giant-wolf-spider`, `mm24-phase-spider`, `mm24-drider`, `mm24-ettercap`, `mm24-yochlol` *(na forma amigável/boba, nunca aranha realista)*.
  - *FR: Adventures in Faerûn (1):* `fraf-aranea`. *(Nos 4 `fraf-drow-*-of-lolth`, retratar apenas elfos humanoides — **sem** símbolos, brasões, armaduras ou mascotes de aranha.)*
  - *Arcana Unleashed: Compendium (5):* `auc-web-weaver`, `auc-cloudweb-tarantula`, `auc-frostbite-spider`, `auc-sandtrap-spider`, `auc-scorch-spider`.
  - *World of Warcraft (6):* `wow-nerubian-warrior`, `wow-nerubian-venomancer`, `wow-nerubian-crypt-fiend`, `wow-hadronox`, `wow-krikthir-the-gatewatcher`, `wow-anubarak`.
- **Proibir sempre:** realismo, fotorrealismo, pelos, cerdas, quelíceras/presas gigantes, múltiplos olhos, iluminação de terror, sombras ameaçadoras.

### Escola A — D&D 5.5 Medieval Fantástico Pictórico
- **Livros:** *Monster Manual 2024*, *Heroes of the Borderlands*, *Scions of Elemental Evil*, *Uni and the Hunt for the Lost Horn*.
- **Estética:** Pintura digital realista de fantasia medieval moderna (referência: edição 2024 do *Monster Manual*). Pinceladas orgânicas visíveis em texturas de couro, escamas, tecido gasto e pedra.
- **Iluminação e Cenário:** Criaturas integradas ao seu habitat natural (não "flutuando no branco") — caverna úmida, pântano nebuloso, ruína gótica, floresta ancestral ou deserto iluminado.
- **Evoluções da edição 2024 a respeitar:**
  - **Dragões Metálicos** mais esguios, elegantes e mitológicos (pescoços mais longos, cristas/bigodes sutis inspirados em dragões *lung*).
  - **Dragões Cromáticos** com silhuetas predatórias e elementais (Branco glacial e anguloso; Vermelho pesado e tirânico; Azul de perfil desértico esguio; Verde serpenteante de floresta; Negro esquelético e ácido).
  - **Goblinoides (Goblin, Bugbear, Hobgoblin)** agora classificados como **Fada** — orelhas mais expressivas, feições folclóricas feéricas e equipamentos rústicos, menos "orc verde genérico".
  - **Gnolls** como **Corruptores** demoníacos ligados a Yeenoghu — postura corcunda frenética, pelos sujos e cicatrizes rituais.

### Escola B — Alta Magia Arcana de Toril (Forgotten Realms & Netheril)
- **Livros:** *FR: Adventures in Faerûn*, *Arcana Unleashed*, *Arcana Unleashed: Compendium*, *Arcana Unleashed: Deadfall*, *Netheril's Fall*.
- **Estética:** D&D medieval fantástico elevado com arquitetura mística ancestral, obeliscos flutuantes, runas douradas/turquesa, fendas arcanas e névoas planares.
- **Notas críticas de lore:**
  - **Phaerimm:** cone/biruta flutuante sem olhos, boca circular cheia de dentes, 4 braços esqueléticos finos e cauda com ferrão venenoso. **Nunca** desenhar como polvo ou beholder!
  - **Magen:** constructo humanoide de aparência perfeitamente humana, pele lisa cinza-pálida ou esverdeada, casca de eletro e **sangue de mercúrio líquido** visível apenas em fendas ou ferimentos.
  - **Baelnorn:** lich élfico nobre e voluntário — pele ressecada translúcida sobre traços élficos preservados, olhos brancos brilhantes, máscaras élficas ornamentadas. **Sem** podridão grotesca de morto-vivo comum.
  - **Sarrukh:** raça criadora reptiliana antiga de Toril — humanoides serpentinos majestosos, olhos vermelhos penetrantes e escamas ornamentais imperiais.
  - **A Maldição da Ferrugem (*Rusted Wyrm, Rusted Behemoth, Queen Forfallen*):** matéria orgânica e armaduras convertidas em cascas oxidadas laranja-ferrugem, fissuras soltando vapor tóxico.

### Escola C — Eberron Noir Arcanotécnico (*NÃO é ficção científica!*)
- **Livro:** *Eberron: Forge of the Artificer*.
- **Estética:** Fantasia *noir* e *pulp* com lampiões a gás, chuva sobre torres góticas de Sharn, couro costurado, latão martelado, bronze envelhecido, vidro alquímico e runas incandescentes suaves.
- **Regra de ouro (Forjados Bélicos, Steel Defender, Homunculus):**
  - **Estrutura:** esqueleto de aço forjado, pedra ou **madeira viva (*darkwood/livewood*)** envolto em **feixes fibrosos semelhantes a raízes** embebidos em fluido alquímico (funcionando como músculos).
  - **Placas:** armadura pesada rebitada com marcas de guerra, não plástico liso ou fibra de carbono.
  - **Rosto e runas:** capacete militar esculpido, olhos como gemas/lentes arcanas e uma runa *ghulra* gravada na testa.
  - **Proibir sempre:** LEDs neon, placas eletrônicas, pistões cromados futuristas, visual *sci-fi / cyberpunk / Transformers / Exterminador*.
- **Culturas élficas de Eberron:**
  - **Vulkoori Drow (Xen'drik):** pele obsidiana com **escarificações rituais brancas** de veneno de escorpião, armadura de quitina e **iconografia exclusiva de escorpiões** (não aranhas de Lolth!).
  - **Umbragen Drow (Khyber):** elfos das sombras ligados à *Umbra* — marcas escuras que absorvem luz, olhos negros vazios ou luminescentes frios, trajes sombrios utilitários.
- **Casas Dracomarcadas:** cada casa carrega uma marca brilhante azul/esmeralda na pele (Cannith com óculos/forja; Orien com capas de viagem e raios sutis; Lyrandar com temas náuticos/aéreos; Kundarak com cofre e runas anãs; Tharashk com rastreamento/couro selvagem; Sivis com penas e pergaminhos gnômicos; Jorasco/Ghallanda com trajes halflings urbanos).

### Escola D — Conto de Fadas Dual (*Lorwyn / Shadowmoor*)
- **Livro:** *Lorwyn: First Light*.
- **Estética:** Pintura de conto de fadas celta inspirada em *Magic: The Gathering*.
  - **Lado Lorwyn (dia eterno):** cores douradas de pôr do sol, colinas musgosas, luz quente de primavera/verão.
  - **Lado Shadowmoor (noite eterna):** luar azul-esverdeado, névoa densa, paleta desbotada e inquietante, beleza sombria.
- **Anatomia específica do cenário:**
  - **Noggle:** fada travessa **com cabeça e orelhas de burro/jumento**, corpo pequeno e roupas esfarrapadas de trapaceiro.
  - **Merrow (Lorwyn):** humanoides ribeirinhos **elegantes, esguios e altivos** (comerciantes e oradores com barbatanas refinadas) — **não** são monstros peixes brutos de abismo marinho!
  - **Incarnation of Transience:** entidade mística efêmera inspirada em um **axolote** celestial/feérico translúcido.
  - **Incarnation of Vibrance:** titã feérico de pura energia orgânica, luz saturada e estação viva.

### Escola E — Dark Fantasy Retro Anos 80 / Upside Down
- **Livro:** *Welcome to the Hellfire Club*.
- **Estética:** Homenagem às capas pintadas a óleo de módulos de D&D dos anos 1980 — alto contraste dramático, iluminação avermelhada/âmbar e neblina sombria.
- **Criaturas do *Upside Down* (*Demodragon, Demodog, Demobat, Demogorgon Spawn*):** anatomia biomecânica com cabeça que se abre em **pétalas carnosas repletas de dentes**, pele acinzentada/úmida sem olhos, veias escuras e vinhas sombrias. O **Demodragon** funde isso com um dragão bicéfalo alado exalando ácido em trevas totais!
- **Monstros clássicos do módulo** (*Ankheg, Medusa, Scarecrow, Myconid*): podem seguir a estética **Escola A** (compartilhando arte com MM24) ou ganhar um leve tratamento de contraste anos 80 se você preferir uma coleção separada.

### Escola F — World of Warcraft Stylized Heroic Fantasy *(EXCEÇÃO EXPLÍCITA)*
- **Livro:** *World of Warcraft (2026)*.
- **Estética:** Pintura digital estilizada no estilo oficial de **World of Warcraft / Hearthstone** (não fotorrealismo D&D!).
  - Silhuetas robustas e exageradas, fácil leitura à distância.
  - Ombreiras (pauldrons) amplas, armas volumosas com runas esculpidas e brilho mágico saturado.
  - Paletas vibrantes icônicas: **verde vil (*fel*)** para a Legião Ardente, **azul glacial** para o Flagelo/*Scourge*, **roxo cósmico** para o Caos/*Void* e Deuses Antigos, **laranja magma** para Ragnaros e dragões negros.
- **Identidades obrigatórias de Warcraft:**
  - **Dragonflights:** Dragões Negros (escamas vulcânicas/obsidiana), Azuis (runas arcanas cristalinas), Bronze (areia dourada e ampulhetas temporais), Verdes (musgo do Sonho Esmeralda), Vermelhos (escamas rubi vitais).
  - **Murlocs:** anfíbios bípedes coloridos com barbatana dorsal, olhos esbugalhados e armas improvisadas de osso/concha.
  - **Naga:** corpo serpentino escamoso verde-azulado, cristas de coral/barbatana e estética de elfo noturno corrompido.
  - **Nerubianos:** aranhas-guerreiras gigantes em quitina egípcia escura e dourada com arquitetura de Azjol-Nerub.
  - **Faceless Ones (N'raqi):** humanoides tentaculados dos Deuses Antigos com rostos de lula e quitina violácea.
  - **Abomination & Infernal:** Abominação costurada gigante com gancho de açougueiro e nuvem verde-praga; Infernal como golem de rocha meteorítica envolto em chamas verde-fel.

---

## 3. Tabela Rápida Anti-Clichê (Erros que Mais Atrapalham a IA)

| Criatura / Grupo | Erro comum da IA | Como corrigir no prompt |
| :--- | :--- | :--- |
| **Forjados Bélicos / Steel Defender** | Robô futurista cromado com LEDs | `darkwood fibrous root muscles, riveted iron plates, alchemical fluid, glowing carved rune, zero sci-fi chrome` |
| **Homunculus Servant (Eberron)** | Boneco de plástico ou drone | `tiny cobbled brass, clay and glass alchemical automaton with parchment wings and soft arcane ember core` |
| **Baelnorn (Arcana Unleashed)** | Zumbi podre ou esqueleto maligno | `noble preserved elven lich, glowing white eyes, stately ceremonial elven mask, dignified golden-silver robes` |
| **Phaerimm (Netheril/FR)** | Beholder ou polvo voador | `cone-shaped levitating windsock body, no eyes, circular toothed maw, four spindly arms, barbed scorpion tail` |
| **Magen (Netheril)** | Ciborgue ou manequim | `flawless pale grayish-white human-shaped arcane construct, electrum shell, faint silver liquid mercury glow` |
| **Vulkoori Drow (Eberron)** | Drow de teia de aranha (Lolth) | `obsidian-skinned jungle drow, white scorpion-venom scarification patterns, giant scorpion chitin armor` |
| **Noggle (Lorwyn)** | Goblin ou gnomo comum | `mischievous small fey with long donkey ears and equine muzzle, colorful patched storybook tunic` |
| **Merrow (Lorwyn)** | Ogro-peixe abissal monstruoso | `sleek haughty river-dwelling humanoid merfolk, ornate river silks, iridescent fins, charismatic orator` |
| **Incarnation of Transience** | Anjo ou fantasma humano | `surreal luminous axolotl-inspired fey incarnation, translucent shifting petals, twilight river mist` |
| **Rusted Wyrm / Queen Forfallen** | Dragão vermelho normal | `cursed oxidized iron-orange rust husk dragon, flaking corroded plates, venting pale toxic steam` |
| **Demodragon (Hellfire Club)** | Dragão negro comum | `two-headed winged Upside-Down dragon, flower-petal jaws lined with teeth, eyeless pale-gray hide, dark vines` |
| **Goblins / Bugbears (MM24)** | Orc verde de armadura pesada | `fey-touched expressive features, oversized ears, jagged folklore attire, D&D 2024 Monster Manual style` |
| **Heróis / Chefes de Warcraft** | Retrato realista medieval cinzento | `stylized World of Warcraft Blizzard painterly art, chunky heroic silhouette, oversized pauldrons, vibrant magic glow` |
| **Dragões Metálicos (MM24)** | Lagarto atarracado genérico | `sleek elongated mythological silhouette, flowing whiskers/fins, luminous metallic sheen, regal posture` |
| **Aranhas / Aracnídeos (Drider, Ettercap, Nerubianos, Aranea, etc.)** | Aranha realista, peluda, assustadora ou com vários olhos | `EXTREMELY CUTE goofy silly children's-book cartoon, completely harmless, smooth hairless round pastel body, EXACTLY TWO big silly happy googly eyes (never more than 2 eyes), joyful goofy smile, clumsy friendly pose, bright cheerful background, NO hair, NO fangs, NO venom, NO horror, NO realism` |
| **Drow of Lolth (FR)** | Brasões, mascotes ou joias de aranha | `humanoid dark elf portrait ONLY, zero spider emblems, zero spider motifs, zero spider companions, zero cobwebs` |
| **Qualquer criatura** | Texto, logo ou estatística na arte | `no text, no watermark, no border, no UI frame, no numbers` |

---

## 4. Pipeline Técnico Offline (Integração Zero-Código no App)

O aplicativo já implementa a cascata de 5 níveis em `CreatureArtRegistry`:
1. `monster.imageUri` (foto escolhida manualmente pelo usuário no Editor via Photo Picker)
2. `monster.imageAsset` (reaproveitamento entre livros — **ideal para as 66 fichas repetidas!**)
3. `app/src/main/assets/creatures/<id>.webp` (**índice O(1) embutido no APK**)
4. `filesDir/art_packs/creatures/<id>.webp` (**pacotes externos opcionais fora do APK**)
5. Emblema vetorial dos 14 tipos oficiais (fallback automático enquanto a arte não existir)

### Especificações Obrigatórias de Imagem
- **Proporção:** `16:10` (ex.: `640×400 px`) — casa perfeitamente com o banner da ficha (`16:9`/`16:10`), com as miniaturas quadradas dos cartões (recorte central) e com o `PlayerArtLightbox` em tela cheia.
- **Formato:** **WebP** qualidade `78–80` (com fallback PNG/alpha apenas quando necessário).
- **Orçamento de tamanho:** `~45–75 KB` por retrato.
- **Nomenclatura:** exatamente `<id>.webp` (ex.: `mm24-owlbear.webp`, `wow-lich-king-arthas.webp`, `eb-steel-defender.webp`).
- **Comando de conversão em lote (ImageMagick):**
  ```bash
  convert entrada.png -resize "640x400^" -gravity center -extent 640x400 -quality 80 -define webp:method=6 "app/src/main/assets/creatures/<id>.webp"
  ```

### Estratégia APK Leve vs. Acervo Completo
| Pacote | Criaturas | Peso estimado (WebP q=80) | Onde armazenar |
| :--- | ---: | ---: | :--- |
| **Core Bundled (Onda 1)** | ~100 ícones + 66 reúsos (`imageAsset`) | **~6 MB** | `app/src/main/assets/creatures/` (dentro do APK) |
| **Pack Suplementos (Onda 2)** | ~100 únicas (FR, Eberron, Lorwyn, Netheril, AU, Hellfire) | **~6 MB** | APK (total ~12 MB) **ou** Art Pack externo |
| **Pack Warcraft (Onda 3)** | 84 stylized | **~5 MB** | Art Pack externo (`art_packs/creatures/`) ou APK opcional |
| **Pack AU Compendium (Onda 4)** | 89 únicas | **~5 MB** | Art Pack externo |
| **Pack MM2024 Completo (Ondas 5–6)** | ~414 restantes | **~24–30 MB** | Art Pack externo (mantém APK rápido no GitHub Actions!) |

> **Total completo (787 artes únicas):** ~42–50 MB em WebP `640×400`. Embutir as **~200 mais jogadas** dentro do APK mantém o download enxuto e deixa **todas as demais** prontas para copiar para `art_packs/creatures/` (ou incluir via flag de build no GitHub Actions no futuro).

---

## 5. Plano de Execução em Ondas

### Onda 0 — Higiene de Dados Antes da Arte *(CONCLUÍDA)*
- [x] Corrigir os 2 nomes truncados (e IDs) encontrados em `world_of_warcraft_2026.json`:
  - `wow-ar` (`"ar"`) → **`wow-ancient-of-war` / `Ancient of War`** (Planta Enorme, Darnassian/Druidic, ND 14)
  - `wow-arrior` (`"arrior"`) → **`wow-nerubian-warrior` / `Nerubian Warrior`** (Aberração Grande, Nerubian, ND 11)
- [x] Revisar os tamanhos dos 5 dragões adultos em `world_of_warcraft_2026.json` (`*-dragonflight-dragon` corrigidos de `"Médio"` para `"Imenso"`, compatível com `Gargantuan or Huge Dragon` e dados de vida `d20`).
- [x] Preencher `imageAsset` nas **66 entradas repetidas** apontando para o `<id>` canônico do *Monster Manual 2024* (ou *FR* para os 2 Phaerimm repetidos em *Netheril's Fall*): `HotB` (30), `WHC` (16), `Scions` (11), `Uni` (7) e `Netheril's Fall` (2).
- [x] Corrigir erro de digitação `"Halfl ing"` → `"Halfling"` em `hotb-jacko` (`heroes_of_the_borderlands.json`) e realinhar os habitats/tesouros deslocados por OCR em `monster_manual_2024.json` (`Aarakocra Aeromancer/Skirmisher`, `Aboleth`, `Bulette Pup`, `Bullywug Warrior`, `Fomorian`, `Frost Giant`, `Scarecrow` e `Scout`).

### Onda 1 — Os 157 Ícones Essenciais + 66 Reúsos (`223 fichas`) *(CONCLUÍDA — 100%)*
- **Status:** **157/157 artes da Onda 1 concluídas**, cobrindo **100%** de *Heroes of the Borderlands* (`42/42`), *Scions of Elemental Evil* (`12/12`) e *Uni and the Hunt for the Lost Horn* (`8/8`), além de **141/473** em *Monster Manual 2024* (incluindo todos os **30 Dragões** — 10 Jovens, 10 Adultos e 10 Anciões em escala *Gargantuan/Imenso*, os 4 Elementais clássicos, `mm24-imp`, `mm24-shield-guardian`, `mm24-specter` e `mm24-giant-spider` regenerada em estrito estilo infantil/bobão **Aracnofobia Zero** com exatamente 2 olhos, sem pelos e fundo ensolarado).

### Onda 2 — Suplementos Exclusivos de Cenário (`43/125 únicas concluídas — checkpoint 200 WebPs`)
- **Checkpoint geral atual do acervo:** **200 artes únicas em `app/src/main/assets/creatures/*.webp` (`8,3 MB`)**, iluminando **266 / 853 fichas no app (31,2%)** contando os 66 reúsos (`imageAsset`).
- **Livros 100% concluídos (6 de 13):** *Heroes of the Borderlands* (`42/42`), *Eberron: Forge of the Artificer* (`27/27`), *Scions of Elemental Evil* (`12/12`), *Lorwyn: First Light* (`8/8`), *Netheril's Fall* (`8/8`) e *Uni and the Hunt for the Lost Horn* (`8/8`).
- [x] *Eberron: Forge of the Artificer* (**27/27 — 100%**): Escola C (*Noir Arcanotécnico*) completa, incluindo `ebfa-steel-defender` e `ebfa-homunculus-servant` (madeira viva + bronze/ferro rebitado, zero sci-fi), `ebfa-umbragen-shadow-walker` e os dois `ebfa-vulkoori-*` com iconografia exclusiva de **escorpião** (zero aranhas).
- [x] *Lorwyn: First Light* (**8/8 — 100%**): Escola D completa (`lfl-lorwyn-giant`, `lfl-shadowmoor-giant`, `lfl-incarnation-of-transience` estilo axolote feérico, `lfl-incarnation-of-vibrance`, `lfl-merrow-*` esguios/altivos e `lfl-noggle-*` com cabeça de burro).
- [x] *Netheril's Fall* (**8/8 — 100%**, sendo 6 exclusivas + 2 reúsos): `nf-eldritch-eddy`, `nf-caldron-magen`, `nf-terran-magen`, `nf-virvos-magen` (constructos alabastro/eletro/mercúrio) e `nf-phaerimm-scout` / `nf-phaerimm-elder` (cone sem olhos, boca circular dentada, 4 braços e cauda de escorpião).
- [ ] *Welcome to the Hellfire Club* (**18/31 — faltam 13**): `whc-demodragon` e `whc-demobat` já concluídos! **Próximo ponto de retomada quando a cota renovar (~22h):** `whc-demodog`, `whc-demogorgon-spawn`, depois os 11 restantes (`whc-cultist-of-demogorgon`, `whc-corrupted-rat`, `whc-dardew`, `whc-dretch`, `whc-flizzlebin`, `whc-giant-corrupted-rat`, `whc-imp-trickster`, `whc-korex`, `whc-rilly-june`, `whc-swarm-of-corrupted-rats`, `whc-vine-blight-tangler`).
- [ ] *FR: Adventures in Faerûn* (**2/42 — faltam 40**): `Spirit Dragon`, `Deep Dragon`, `Rusted Wyrm`, `Queen Forfallen`, `Manshoon`, `Sammaster`, `Valindra Shadowmantle`, `fraf-aranea` (**Aracnofobia Zero!**) e 4 `fraf-drow-*-of-lolth` (**sem** símbolos/brasões de aranha).
- [ ] *Arcana Unleashed* (**0/23**) + *Deadfall* (**0/6**): `Taisus`, `Venger`, `Baelnorn`, `Darkenbeast`, `Groundlings`, `Abveku`, `Rendelith`, `Sarrukh`, `Szass Tam`.

### Onda 3 — World of Warcraft Stylized (`84 artes`)
- Todas na **Escola F (Blizzard Stylized)**, agrupadas por facção para manter consistência visual:
  1. Ícones/Chefes (Arthas, Illidan, Sylvanas, Thrall, Jaina, Anduin, Alleria, Ragnaros)
  2. Dragonflights (5 voos × 3 idades = 15)
  3. Legião Ardente & Caos (Demônios, Infernals, Voidwalkers, Satyrs)
  4. Nerubianos, Naga, Murlocs & Quilboar
  5. Masmorras Clássicas (Deadmines, Scarlet Monastery, Shadowfang Keep, Dire Maul, Blackfathom Deeps)

### Onda 4 — Arcana Unleashed Compendium (`89 artes`)
- Lote de alta coesão visual por famílias: Espíritos Elementais (9), Elementais Compostos (18), Golens-Armadura (4), Feras/Totens Feéricos (15), Hags (4), Plantas Despertas (7), Treants (3), Gigantes (4), Aranhas (4) e variados.

### Onda 5 — MM2024: Dragões, Corruptores, Aberrações, Mortos-vivos & Constructos (`163 restantes`)
- Foco nas criaturas de ND médio/alto e silhuetas distintas de D&D 2024.

### Onda 6 — MM2024: Bestas, Humanoides, Fadas, Plantas & Restantes (`169 restantes`)
- Lotes rápidos agrupados por bioma/animal (ex.: dinossauros juntos, felinos juntos, insetos gigantes juntos, NPCs humanoides juntos) para acelerar consistência de iluminação e cenário.

---

## 6. Fluxo Prático de Geração + Checklist de QA

1. **Filtrar o lote** em `docs/catalogo_artes_criaturas.csv` por coluna `wave` e `art_style_school`.
2. **Gerar a imagem** usando a coluna `prompt_en` + o sufixo negativo da seção 3.
3. **Validar fidelidade ao cenário (QA em 5 segundos):**
   - [ ] A criatura tem a anatomia certa do livro? (ex.: Forjado/Steel Defender sem cara de robô sci-fi; Phaerimm em cone sem olhos; Noggle com cabeça de burro; WoW estilizado).
   - [ ] Não há texto, assinatura, números de CA/PV/ND nem moldura desenhada dentro da arte?
   - [ ] O rosto/silhueta principal está centralizado (não corta no recorte quadrado `CreatureArtThumbnail` nem no banner `16:10`)?
   - [ ] O fundo remete ao habitat e não rouba contraste da criatura?
4. **Converter para WebP `640×400` (`q=80`)** nomeado exatamente `<canonical_art_id>.webp`.
5. **Salvar** em `app/src/main/assets/creatures/` (Ondas 1–2) ou no Art Pack externo (Ondas 3–6) e marcar `[x]` na planilha.
6. **Recompilar** o app: `CreatureArtRegistry` detecta automaticamente todo arquivo novo em `assets/creatures/` sem precisar alterar nenhuma linha de Kotlin!
