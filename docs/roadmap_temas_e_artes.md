# Roadmap Mestre — Temas Visuais, Tipografia, Artes & Exportação PDF (Bestiário 5.5)

> **Objetivo:** Alinhar e elevar o **Bestiário 5.5** (`Monstros-2024`, app Android nativo em Kotlin/Jetpack Compose) ao mesmo padrão de suntuosidade, leitura rápida, tipografia editorial, skins ilustradas e exportação em PDF/cartões do **`Forja-2024`** — com estética digna de um *Tomo de Monstros Ilustrado*, sem perder velocidade de busca/rolagem em mesa e sem quebrar dados nem regras de D&D 5.5 (2024).

> **Ordem de prioridade obrigatória:**
> 1. **Interface / Usabilidade de bolso primeiro** (contraste real Claro × Escuro, 2 eixos independentes, fontes com pesos verdadeiros, leitura imediata do *stat block*, 4 cantos sem bloquear toque nem texto).
> 2. **Piloto visual completo de 2 temas flagships** (`tomo_classico` + `dragoes_masmorras`) antes de expandir para os demais.
> 3. **Retratos de criaturas, fallback elegante e modo "Mostrar aos Jogadores"** (sem vazar estatísticas).
> 4. **PDF A4 ilustrado e Cartões de Encontro** com tema independente do tema do app.
> 5. **Expansão gradual dos demais temas + pacotes de arte otimizados** (WebP/lazy loading, controlando peso do APK).

---

## 1. Diagnóstico Comparativo Real (`Forja-2024` × `Bestiário 5.5`)

Inspeção feita diretamente sobre o código, assets binários e histórico Git dos dois repositórios.

| Dimensão | `Forja-2024` (Referência) | `Bestiário 5.5` / `Monstros-2024` (Atual) | Lacuna / Ação |
| --- | --- | --- | --- |
| **Stack & Build** | React 19 + TS + Tailwind v4 + Vite 8 + PWA/Capacitor (`jspdf`) | **Android nativo**: Kotlin 2.4.21, AGP 9.1.1, Compose BOM 2026.06.01, Material 3, Room 2.7.0, DataStore 1.1.7, Coil 2.7.0, Moshi 1.15.2 (`minSdk 24`, `targetSdk 36`) | Implementar nativamente em Compose (`CompositionLocal` + `Canvas` + `PdfDocument`); não portar CSS/HTML. |
| **Eixos de Tema** | **2 eixos independentes**: Claro/Escuro × **14 `ThemePalette`** agrupados em 5 `ThemeGroup` + override por ficha | **1 eixo apenas**: `ThemeMode` (`SYSTEM`, `LIGHT` "Pergaminho", `DARK` "Obsidiana") com paleta fixa carmesim + ouro em `Color.kt` / `Theme.kt` | Adicionar `BestiaryThemePalette` + `ThemeGroup` em `UserPreferences` (DataStore) sem perder `ThemeMode`. |
| **Skins Ilustradas** | `THEME_SKINS` com `page-bg.webp` + 4 adesivos RGBA (`corner-tl/tr/bl/br.webp`) + `pdf-a4-bg.jpg`; fallback SVG vetorial em `ThemeBackdrop.tsx` | Sem camadas de skin nem adesivos de canto. Apenas 3 JPGs fixos em `res/drawable/` | Criar `ThemeSkinRegistry` (Compose) com fundo WebP leve + 4 adesivos de canto + fallback vetorial `Canvas`/`ImageVector`. |
| **Posicionamento Seguro** | `pointer-events-none select-none`, `showCorners={view !== 'planner'}` para nunca duplicar; cantos ancorados em `SheetHeaderRibbon` / `PlannerWorkspace` com `pb-16 sm:pb-24` | Sem ornamentos de canto | Renderizar `corner_*` em camada `Box` decorativa atrás do conteúdo ou fora da área clicável, respeitando `WindowInsets.safeDrawing` e sem interceptar cliques/scroll. |
| **Tipografia** | `@fontsource`: *Cormorant Garamond* (600/700), *Plus Jakarta Sans* (400/500/600/700), *JetBrains Mono* (400/500/600) — pesos reais | `cinzel.ttf` (33 KB), `inter.ttf` (66 KB), `lora.ttf` (47 KB) — **TODAS estáticas sem tabela `fvar`**, registradas só como `FontWeight.Normal` em `Type.kt` | Adicionar pesos reais (Bold/SemiBold/Italic ou TTF variável) **e** corrigir o glifo `✦` (ausente nas 3 fontes, usado nas Ações Lendárias em `MonsterDetailScreen.kt:493`)! |
| **Dados & Compêndio** | Criaturas avulsas para Forma Selvagem/Familiar | **853 monstros** em **13 JSONs** (`2.4 MB` total; `monster_manual_2024.json`: 473; `arcana_unleashed_compendium.json`: 89; `world_of_warcraft_2026.json`: 84; `fr_adventures_in_faerun.json`: 42; `heroes_of_the_borderlands.json`: 42; `welcome_to_the_hellfire_club.json`: 31; `eberron_forge_of_the_artificer.json`: 27; `arcana_unleashed.json`: 23; `scions_of_elemental_evil.json`: 12; `lorwyn_first_light.json`: 8; `netherils_fall.json`: 8; `uni_lost_horn.json`: 8; `arcana_unleashed_deadfall.json`: 6). `habitat` em 89, `lore` em 167, **0 com imagem**, **0 IDs duplicados**. | Schema já é ótimo (`doc/schema_monstros_dnd55.json`). Falta apenas suporte **opcional** a `imageId`/`imageUri` + migração Room v1→v2 segura. |
| **Artes de Criaturas** | `src/assets/creatures/` + `creatureArt.ts` (2/50 concluídas: `aranha.webp` 640×480 53 KB, `escorpiao.webp` 39 KB) + `ImageLightbox.tsx` | **0 retratos de criaturas.** Os 3 JPGs existentes são: `ic_bestiary_crest_1798394357894.jpg` (1024×1024, 378 KB), `img_compendium_hero_1798394370385.jpg` (1376×768, 819 KB) e `img_empty_bestiary_1798394357433.jpg` (1200×896, 741 KB) — **~2.0 MB em JPG não otimizado**. | Converter os 3 JPGs para WebP (~250–350 KB total), criar fallback vetorial por **tipo oficial (14 tipos)**, sistema de retratos lazy + Lightbox "Mostrar aos Jogadores". |
| **Exportação / PDF** | `PdfExportModal.tsx` + `pdfSheetGenerator.ts` (`jspdf`, cache `'forja-theme-bg'`, override de tema independente, cartões MTG/Tarô, `decorStyle` vetorial) | **Apenas JSON** (copiar/salvar `.json` em `LibraryJsonScreen` e `MonsterDetailScreen`). Zero PDF, zero impressão, zero cartão de encontro. | Implementar gerador nativo `android.graphics.pdf.PdfDocument` + `PrintManager` + `FileProvider` para Ficha A4 e Cartões de Encontro (MTG/Tarô) com tema independente. |
| **Roadmap Visual Prévio** | `doc/12_artes_status_e_pendentes.md` e `doc/13_guia_artes_temas_e_pdf.md` | **Inexistente.** A pasta `doc/` guarda exclusivamente livros transcritos (`6.1 MB`) + `README.md` + `schema_monstros_dnd55.json`. | Este documento (`docs/roadmap_temas_e_artes.md`) é a fonte única de verdade visual, mantendo `doc/` intacta para compêndios. |

### 1.1 Avaliação Visual dos Assets Atuais do `Monstros-2024`

Os 3 arquivos em `app/src/main/res/drawable/` **são artes prontas** (não placeholders):

- **`ic_bestiary_crest_1798394357894.jpg`** (1024×1024, 378 KB) — Brasão geométrico dourado de dragão sobre d20 carmesim (fundo escuro sólido; usado em `ic_launcher_foreground.xml`). Possui o número `"20"` dentro da imagem (aceitável no ícone do app, mas **não reutilizar** como ornamento de tema).
- **`img_compendium_hero_1798394370385.jpg`** (1376×768, 819 KB) — Cena pintada de alto nível: bestiário aberto com grifo e dragão cuspindo fogo, d20 dourado, vela, pena e tinteiro sobre mesa de madeira. **Atenção:** contém texto em inglês nas lombadas (`BESTIARY`, `FOLKLORE`, `ARCANA`) e assinatura discreta no canto inferior direito; além disso pesa 819 KB. Manter por enquanto otimizando para WebP (q=80, ~95–130 KB) ou substituir na Onda 3 por arte sem texto e intercambiável por tema.
- **`img_empty_bestiary_1798394357433.jpg`** (1200×896, 741 KB) — Ilustração em tinta + aquarela de tomo encadernado com lupa e pergaminho sobre papel creme. **Esteticamente alinhada ao padrão aquarela do `Forja-2024`!** Porém está em JPG opaco (fundo creme sólido, fica "quadrado" no modo Escuro). Na Onda 1/3, converter para WebP e aplicar recorte RGBA transparente ou moldura tonal suave no modo Escuro.

### 1.2 Pontos Fortes a Preservar (Não Quebrar)

- Busca/filtros instantâneos em memória (`BestiaryViewModel.kt`) com normalização NFD (ignora acentos/hífens), busca por `ND x` / `CR x`, traços, ações, tags e habitat.
- Agrupamento alfabético A–Z recolhível com `rememberSaveable` e `stickyHeader` em `BestiaryListScreen.kt`.
- Opção de **Cartões compactos** (`compact_cards` no DataStore).
- *Stat block* D&D 2024 em `MonsterDetailScreen.kt` já cobre: CA + nota, Iniciativa + passiva, PV + dados de vida + **tracker rápido de PV**, Deslocamento, Habitat, Tesouro, **tabela 6 atributos com MOD e TESTE lado a lado**, Perícias, Vulnerabilidades, Resistências, Imunidades a Dano/Condição, Sentidos, Idiomas, ND + XP + XP no covil + BP, Características, Ações, Ações Bônus, Reações, **Ações Lendárias com pips clicáveis** e Notas/Ecologia + tags.
- `SourceBookPalette` completo para todos os **13 livros** (`MM24`, `FR:AF`, `EB:FA`, `AU`, `AU:D`, `AU:C`, `LFL`, `NF`, `SEE`, `UNI`, `WHC`, `HotB`, `WoW`) com variantes Clara e Escura.

### 1.3 Distribuição Real dos 14 Tipos de Criatura (853 Monstros)

Serve para priorizar o fallback vetorial e os lotes de arte:

| Tipo Oficial (`Dnd55Rules.TYPES`) | Qtd. | Prioridade de Lote |
| --- | ---: | --- |
| Humanoide | 139 | Lote 1 (alta frequência) |
| Besta | 91 | Lote 1 (alta frequência + reaproveitável do `Forja-2024`) |
| Corruptor | 81 | Lote 2 |
| Monstruosidade | 78 | Lote 1 (icônicos de D&D) |
| Dragão | 77 | Lote 1 (vitrine do Bestiário) |
| Elemental | 73 | Lote 2 |
| Morto-vivo | 62 | Lote 1 (clássicos de masmorra) |
| Fada | 62 | Lote 2 |
| Aberração | 51 | Lote 2 |
| Constructo | 49 | Lote 3 |
| Planta | 37 | Lote 3 |
| Gigante | 24 | Lote 2 |
| Celestial | 21 | Lote 3 |
| Gosma | 8 | Lote 3 |

---

## 2. Riscos Técnicos e Mitigações Obrigatórias

| Risco | Impacto | Mitigação |
| --- | --- | --- |
| **Alteração de schema Room sem migration** (`BestiaryDatabase.kt` está em `version = 1, exportSchema = false`) | Crash na abertura do app para quem já tem o APK instalado ou perda de favoritos/monstros criados (`CUSTOM`). | Criar `MIGRATION_1_2` explícita (`ALTER TABLE monsters ADD COLUMN imageAsset TEXT` e `ADD COLUMN imageUri TEXT` — **nunca** `fallbackToDestructiveMigration()`), ativar `exportSchema = true` se viável, e manter campos opcionais/nullable no `MonsterDto` para compatibilidade com JSONs antigos. |
| **Sobrescrita de dados no `syncBundledAssets`** (`MonsterRepository.kt:78–139`) | `syncBundledAssets(overwriteModified = false)` já preserva `isFavorite` e `isModified`, mas apaga monstros de compêndio não modificados que sumirem do JSON. | Não mexer nos arquivos de `app/src/main/assets/monsters/` durante mudanças visuais. Se adicionar `imageAsset`, resolver por **convenção de `id`** primeiro (sem exigir editar os 853 registros JSON). |
| **Peso do APK** (`app/build.gradle.kts` tem `isMinifyEnabled = false` e `isCrunchPngs = false`) | Embutir 18 skins completas + 853 retratos inflaria o APK para **> 60–90 MB** facilmente. | 1) Converter JPGs existentes para WebP (~1.6 MB economizados). 2) Orçamento rígido por tema: **≤ 200 KB** para skin do app (1 fundo + 4 cantos) + **≤ 220 KB** para `pdf_a4_bg.jpg` (18 temas completos ≈ **7.5 MB**). 3) Retratos de criaturas: manter **lotes selecionados/flagships** no APK (~50–80 monstros icônicos em 512×384 ou 640×480 WebP q=76 ≈ **2.5–4 MB**) + permitir **imagens locais do usuário** (`imageUri` via Storage Access Framework) ou **pacotes de arte opcionais** importáveis via `.zip` na pasta interna do app. |
| **Tipografia falsa (faux-bold / faux-italic)** + **glifos faltando** | `cinzel.ttf`, `inter.ttf` e `lora.ttf` são estáticas (só Regular 400) e não têm o glifo `✦` (usado em `MonsterDetailScreen.kt:493`). | Trocar por `Font` com pesos explícitos (Regular/Medium/SemiBold/Bold/Italic) ou **variable TTFs**; substituir `"✦"` texto por `Icons.Rounded.AutoAwesome` / vetor `Canvas`. |
| **Queda de FPS na rolagem de 853 itens** | Pintar textura de fundo/adesivos dentro de cada `MonsterCard` causa *overdraw* e travamentos em celulares intermediários. | Renderizar `page_bg.webp` e 4 `corner_*.webp` **uma única vez** na camada de fundo da tela (fora da `LazyColumn`), usar `key = { it.id }` e `contentType` na `LazyColumn`, e carregar miniaturas de criatura com Coil (`size(160)`, `crossfade(true)`, cache de memória/disco automático). |
| **Bloqueio de toque / cobertura de texto pelos 4 cantos** | Adesivos decorativos no topo/base podem interceptar cliques em botões da `TopAppBar`, `NavigationBar` ou chips de filtro. | Sempre renderizar cantos em `Box` **sem `.clickable` nem `pointerInput`**, respeitar `WindowInsets.safeDrawing`, usar `alpha` reduzida no modo Escuro (`0.38–0.55f` para cantos, `0.14–0.22f` para `page_bg.webp`) e nunca duplicar cantos dentro do `stat block` + fundo global. |
| **Quebra do build no Google AI Studio / GitHub Actions** | `app/build.gradle.kts` exige `signingConfigs` de `release` e `debugConfig` intactos; CI roda `gradle --no-daemon assembleDebug` em API 36. | Nunca alterar `signingConfigs`, `applicationId`, `minSdk` ou `Theme.MyApplication` (sem motivo). Sempre testar `./gradlew testDebugUnitTest assembleDebug` antes de publicar. |

---

## 3. Arquitetura Visual Alvo (Android / Jetpack Compose)

Espelhando os pontos mais fortes do `Forja-2024`, adaptados de forma idiomática para Compose:

```text
app/src/main/java/com/example/
├── data/
│   └── local/
│       └── UserPreferences.kt        # + paletteId (String), pdfThemeId (String?), showPlayerArtName (Boolean)
├── ui/
│   ├── theme/
│   │   ├── BestiaryThemePalette.kt   # Enum/sealed + ThemeGroup (5 grupos) + 18 paletas Claro/Escuro
│   │   ├── BestiaryTypography.kt     # Trio tipográfico por tema (Display / Body / StatMono) + pesos reais
│   │   ├── BestiaryThemeSkin.kt      # SkinAssets (pageBg, cornerTl/Tr/Bl/Br, pdfBgA4, cardBg, borderStyle, emblemStyle)
│   │   ├── Theme.kt                  # BestiaryTheme(themeMode, palette) provendo ColorScheme + BestiaryColors + BestiaryTypography
│   │   └── ThemeBackdrop.kt          # Camada decorativa atrás do Scaffold (page_bg + 4 cantos OU fallback Canvas vetorial)
│   ├── components/
│   │   ├── StatEmblems.kt            # Escudo heráldico da CA, medalhão de ND, divisória temática, moldura de retrato
│   │   ├── CreatureArt.kt            # Lookup por id / imageUri + lazy Coil + fallback vetorial por tipo (14 tipos)
│   │   ├── PlayerArtLightbox.kt      # Modal fullscreen "Mostrar aos Jogadores" (pinch-to-zoom, ZERO vazamento de stats)
│   │   └── ThemePickerSheet.kt       # Seletor agrupado por ThemeGroup com swatches duplos (Claro/Escuro) e preview
│   └── export/
│       ├── EncounterPdfGenerator.kt  # android.graphics.pdf.PdfDocument — Ficha A4 ilustrada (margens seguras, tema independente)
│       ├── MonsterCardPdfGenerator.kt# Cartões de Encontro MTG (63×88 mm) e Tarô (70×120 mm) com frente/verso
│       └── PdfExportSheet.kt         # Modal de exportação: formato + tema independente + mostrar/ocultar arte e lore
```

### 3.1 Regras de Leitura Rápida em Mesa (*Stat Block* D&D 2024)

1. **Hierarquia instantânea no topo da ficha** (acima da dobra no celular):
   - **Banner do monstro**: Nome em fonte *Display* (título hero), subtítulo *itálico* (`Tamanho Tipo (subtipo), Tendência`), emblema de **ND** em destaque no canto direito + selo da fonte (`MM24`, etc.).
   - **Faixa de Combate 2024**: **Escudo da CA** (forma vetorial temática + nota curta) | **Iniciativa** (bônus grande + `(passiva)` menor) | **PV** (valor grande clicável p/ tracker rápido + dados de vida).
   - **Botão "Mostrar Arte" (ícone de olho/imagem)** visível no banner **somente quando houver arte ou com fallback artístico** — abre o `PlayerArtLightbox` em tela cheia com fundo escuro fosco e **nenhum número de combate** (toggle opcional para exibir ou esconder o nome da criatura!).
   - **Deslocamento** em linha própria com ícones sutis (`caminhar`, `voar`, `nadar`, `escalar`, `escavar` se presentes).
2. **Tabela 6 Atributos (FOR/DES/CON/INT/SAB/CAR)** com `tabular-nums` (`fontFeatureSettings = "tnum"`):
   - Mantém o padrão 2024 já implementado (2 colunas: `FOR/DES/CON` e `INT/SAB/CAR`), destacando visualmente **TESTE** quando houver proficiência em salvaguarda (cor de acento + negrito real + ponto indicador discreto).
3. **Bloco Secundário Escaneável**:
   - **Perícias**, **Vulnerabilidades**, **Resistências**, **Imunidades a Dano/Condição**, **Sentidos**, **Idiomas** e **ND / XP / XP no covil / BP** — rótulos em *bold* na cor de acento (`statHeaderText`), números em `StatMono` tabular.
4. **Seções de Combate com Cadência Clara**:
   - **Características**, **Ações**, **Ações Bônus**, **Reações**, **Ações Lendárias** (pips vetoriais interativos em vez de `✦` textual), cada uma com divisória temática vetorial e espaçamento respirável. Destacar *Recarga 5–6* / *Multiataque* com pequena pílula discreta.

### 3.2 Equilíbrio entre Suntuosidade e Desempenho (Celular de Bolso)

- **Dois eixos sempre independentes:** `ThemeMode` (`Sistema / Claro / Escuro`) × `BestiaryThemePalette` (18 temas).
- **Modo Escuro nunca usa cinza genérico:** cada tema define `bgDark`, `surfaceCardDark` e `surfaceAltDark` matizados na cor do tema (ex.: verde-floresta profundo `#0B1510`, vinho-obsidiana `#140A0D`, índigo-astral `#0B0E1A`).
- **`page_bg.webp`:** opacidade `0.42–0.52` no Claro e `0.14–0.22` (com `ColorFilter` de leve escurecimento) no Escuro + gradiente vertical sutil garantindo contraste **WCAG AA ≥ 4.5:1** em todos os textos.
- **4 adesivos de canto (`corner_tl/tr/bl/br.webp`):**
  - Na tela **Bestiário / Favoritos / Acervo**: exibidos atrás do conteúdo no `ThemeBackdrop` (com recorte seguro abaixo da barra de status e acima da `NavigationBar`).
  - Na tela **Detalhe do Monstro**: **não duplicar** — cantos superiores ancorados ao card do banner (`header`), cantos inferiores discretos no rodapé da ficha; `ThemeBackdrop` mostra apenas `page_bg.webp` sem cantos duplicados (mesmo padrão do `Forja-2024`).
- **Tema `limpo`:** zero `page_bg`, zero `corner_*`, zero ornamento pesado — referência ultrarrápida e econômica de bateria.

### 3.3 Estratégia de Retratos, Fallback & Lightbox

1. **Resolução em cascata (`resolveMonsterArt(monster)`):**
   1. `monster.imageUri` (arte personalizada anexada pelo mestre via SAF no aparelho).
   2. `monster.imageAsset` (override explícito vindo do JSON, ex.: `"dragao-vermelho-anciao"`).
   3. Convenção automática por `id`: `assets/creatures/<id>.webp` (sem precisar editar os 853 JSONs!).
   4. Pacote externo opcional em `filesDir/art_packs/creatures/<id>.webp`.
   5. **Fallback elegante por tipo oficial** (14 tipos de `Dnd55Rules.TYPES`): brasão vetorial + textura de fundo sutil na cor do tipo + moldura do tema ativo (nada de caixa cinza vazia!).
2. **Armazenamento no Android:**
   - **Recomendado:** `app/src/main/assets/themes/<id>/...` e `app/src/main/assets/creatures/<id>.webp` carregados via Coil (`"file:///android_asset/..."`). Vantagens: mantém nomes com hífen idênticos aos `id`s dos JSONs, permite checagem de existência em `O(1)` via índice gerado/carregado no startup (`AssetManager.list("creatures")`), e evita `resources.getIdentifier` lento e frágil.
   - Manter apenas `ic_launcher_*` e o fallback de app icon em `res/drawable/`.
3. **Molduras temáticas de retrato:**
   - Lista (cards): miniatura opcional **48×48 dp** (modo normal) ou **oculta** (modo compacto, preservando velocidade máxima).
   - Detalhe: retrato em destaque `16:10` ou `4:3` com moldura geométrica/chanfrada/arqueada segundo o tema e **toque para abrir `PlayerArtLightbox`** (zoom pinça 1×–3×, duplo toque, botão toggle "Mostrar nome", fundo `#070709`).

### 3.4 Exportação PDF A4 & Cartões de Encontro (Nativo Android)

- **Engine:** `android.graphics.pdf.PdfDocument` + `Canvas` + `StaticLayout` (100% offline, zero biblioteca pesada extra!).
- **Cache de fundo:** decodificar `pdf_a4_bg.jpg` (1240×1754) uma única vez por exportação; desenhar antes dos cards com faixa de rodapé limpa.
- **Tema independente:** `PdfExportSheet` permite escolher **qualquer um dos 18 temas** independente do tema atual do app (ex.: imprimir um Dragão Branco com o tema *Geleira & Tundra* mantendo o app em *Tomo Clássico*).
- **Modos de exportação:**
  1. **Ficha A4 Ilustrada** (1 página por monstro, margens de segurança de **14–16 mm** / 12%–88% larg × 12%–85% alt para **zero texto sobreposto às bordas pintadas**, opção de incluir retrato em 4:3 e lore).
  2. **Cartão de Encontro — Tamanho MTG (63×88 mm)** ou **Tarô (70×120 mm)** (grade 3×3 ou 2×2 em A4 com linhas pontilhadas de corte, frente ilustrada/resumo + verso *stat block* compacto).
  3. **Pacote de Sessão** (exportar todos os **Favoritos** em um único PDF!).
- **Compartilhar / Imprimir:** `FileProvider` para abrir/enviar o PDF via Intent **e** `PrintManager` para impressão direta.

---

## 4. Checklist Técnico de Evolução de Código

### Fase A — Fundação de Temas (Onda 0)
- [ ] Adicionar `paletteId` (`String`, default `"tomo_classico"` ou `"limpo"`) e `pdfThemeId` (`String?`) em `UserPreferences.kt` (DataStore).
- [ ] Criar `BestiaryThemePalette.kt` com `ThemeGroup` (5 grupos) e as **18 paletas** com cores reais de **Modo Claro** e **Modo Escuro** (incluindo `surfaceCard`, `surfaceAlt`, `statRule`, `statHeaderText`, `goldAccent`/`secondaryAccent`, `badgeBg`, `badgeText`, `glow`).
- [ ] Atualizar `BestiaryTheme(...)` em `Theme.kt` para receber `themeMode` **e** `palette` independentemente.
- [ ] Atualizar `BestiaryTypography.kt` / `Type.kt` com **pesos reais** (Bold, SemiBold, Italic) para as fontes empacotadas + **fonte numérica/ND tabular**; substituir `"✦"` literal por ícone vetorial em `MonsterDetailScreen.kt:493`.
- [ ] Criar `ThemePickerSheet.kt` agrupado por `ThemeGroup`, com preview visual (swatches Claro/Escuro) e ligar em `LibraryJsonScreen.kt` (substituindo o único bloco de 3 chips) + atalho rápido na `TopAppBar` / menu se desejado.

### Fase B — Skins 4 Cantos & Molduras (Onda 1)
- [ ] Criar `BestiaryThemeSkin.kt` (`pageBgAsset`, `cornerTl/Tr/Bl/BrAsset`, `pdfBgA4Asset`, `cardBorderColor`, `cardBgColor`, `frameStyle`, `acEmblemStyle`, `dividerStyle`).
- [ ] Criar `ThemeBackdrop.kt` (renderiza `page_bg.webp` atenuado no Dark + 4 `corner_*.webp` quando `showCorners = true`, ou fallback vetorial em `Canvas` quando o tema ainda não tiver arte).
- [ ] Integrar `ThemeBackdrop` em `BestiaryApp.kt` (`showCorners = currentRoute != ROUTE_DETAIL`).
- [ ] Criar `StatEmblems.kt`: escudo heráldico da CA (`AcShield`), medalhão de ND (`CrMedallion`), divisórias vetoriais por estilo (`dividerStyle`) e moldura temática de card/retrato.
- [ ] Converter os 3 JPGs de `res/drawable/` para `.webp` (meta: reduzir de ~2.0 MB para ~300–350 KB total) e adaptar `img_empty_bestiary` no modo Escuro.

### Fase C — Retratos & Lightbox "Mostrar aos Jogadores" (Onda 2)
- [ ] Criar migration Room `MIGRATION_1_2` adicionando `imageAsset TEXT` e `imageUri TEXT` (nullable) em `MonsterEntity.kt` + campos opcionais no `MonsterDto.kt` / `Monster.kt`.
- [ ] Criar `CreatureArt.kt` com índice em memória de `assets/creatures/*.webp`, fallback vetorial para os **14 tipos oficiais** e suporte a URI local escolhida pelo usuário em `MonsterEditorScreen.kt`.
- [ ] Criar `PlayerArtLightbox.kt` (fullscreen sem *stat block*, pinch-to-zoom, duplo toque, toggle "Exibir nome").
- [ ] Adicionar miniatura opcional nos cards não-compactos de `CommonComponents.kt` e retrato clicável no banner de `MonsterDetailScreen.kt`.

### Fase D — Exportação PDF A4 & Cartões de Encontro (Onda 3)
- [ ] Configurar `FileProvider` no `AndroidManifest.xml` + `res/xml/file_paths.xml`.
- [ ] Implementar `EncounterPdfGenerator.kt` (A4 pintado com margens seguras de 14–16 mm, zero texto sobre borda, cabeçalho/tabela/ações bem paginados).
- [ ] Implementar `MonsterCardPdfGenerator.kt` (MTG 63×88 mm e Tarô 70×120 mm, frente/verso com marcas de corte).
- [ ] Criar `PdfExportSheet.kt` (tema independente dos 18, opção de incluir retrato/lore, modo único ou **todos os Favoritos**) e plugar no menu de `MonsterDetailScreen.kt` e na aba `FavoritesScreen.kt`.

---

## 5. Catálogo Mestre — 18 Temas (Biomas, Planos & Tipos de Criaturas)

> **Nota de tipografia (OFL / PT-BR):**
> - **[Empacotada]**: já existe em `app/src/main/res/font/` — *Cobertura PT-BR (`áàâãéêíóôõúçÁÀÂÃÉÊÍÓÔÕÚÇ—–•×÷±°½¼¾`) verificada no arquivo binário!* ⚠️ Precisam de pesos adicionais (Bold/SemiBold/Italic ou variable TTF).
> - **[Nova OFL]**: Google Fonts gratuitas (licença SIL OFL 1.1) com excelente suporte a Latin Extended / PT-BR. **Recomendação de peso:** baixar apenas os pesos necessários em `.ttf` otimizado (ou `variable`) e reutilizar trios entre temas próximos para manter `res/font/` abaixo de ~2.5–3.0 MB!
> - **Números / ND / Dados:** sempre aplicar `fontFeatureSettings = "tnum"` (algarismos tabulares) para alinhamento impecável nas tabelas de atributos, CA, PV e Iniciativa.

### Grupos (`ThemeGroup`)
1. **Padrão** (4): `limpo`, `tomo_classico`, `dragoes_masmorras`, `naturalista`
2. **Biomas & Selvagem** (4): `floresta_feerica`, `selva_ancestral`, `deserto_ruinas`, `underdark`
3. **Elementais & Climas** (3): `geleira_tundra`, `vulcanico_elemental`, `mares_abissal`
4. **Sombrio & Horror** (3): `pantano_necromancia`, `horror_gotico`, `noite_sombras`
5. **Planos & Arcano** (4): `infernal_avernus`, `celestial_superiores`, `grimorio_arcano`, `aberrante_astral`

---

### Tabela Resumo — Paletas Reais (Claro × Escuro, hex)

| # | ID | Nome | Grupo | Claro: Fundo / Card / Acento / Secundário / Texto / Borda | Escuro: Fundo / Card / Acento / Secundário / Texto / Borda | Status Skin / PDF |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | `limpo` | **Padrão Limpo** | Padrão | `#F5F4F0` / `#FFFFFF` / `#7F1D1D` / `#6B7280` / `#1B1917` / `#DEDBD2` | `#0F1115` / `#171A21` / `#E05A55` / `#9CA3AF` / `#F1F2F4` / `#2A303C` | N/A (minimalista) |
| 2 | `tomo_classico` | **Tomo Clássico / Pergaminho** | Padrão | `#F6F0E2` / `#FDF9EE` / `#8A1C1C` / `#9A6B26` / `#1F1812` / `#D6C6A8` | `#16120D` / `#221B14` / `#E36B63` / `#E0B166` / `#F3ECE0` / `#4A3B2B` | ⭐ **Piloto 1** |
| 3 | `dragoes_masmorras` | **Dragões & Masmorras** | Padrão | `#F7EFE6` / `#FFF9F2` / `#991B1B` / `#B45309` / `#201410` / `#D6B48F` | `#140B09` / `#23130F` / `#EF4444` / `#F59E0B` / `#FAF0E6` / `#5C2A1E` | ⭐ **Piloto 2** |
| 4 | `naturalista` | **Caderno do Naturalista** | Padrão | `#F2EEE3` / `#FAF7EE` / `#3F5A36` / `#8B5E34` / `#232018` / `#C9BE9F` | `#131510` / `#1E2118` / `#8FB37B` / `#D4A36A` / `#EFECE2` / `#404636` | ⏳ Pendente |
| 5 | `floresta_feerica` | **Floresta Feérica** | Biomas & Selvagem | `#EEF5EE` / `#F9FCF5` / `#166534` / `#A16207` / `#132318` / `#8FA87C` | `#0B1510` / `#13241A` / `#4ADE80` / `#FACC15` / `#ECFDF5` / `#33593D` | ⏳ Lote 2 *(insp. `elfico` do Forja)* |
| 6 | `selva_ancestral` | **Selva Ancestral** | Biomas & Selvagem | `#F1F3E6` / `#FAFBF2` / `#115E59` / `#B45309` / `#171F14` / `#93A373` | `#0D150D` / `#162315` / `#2DD4BF` / `#F59E0B` / `#F0F7EC` / `#385232` | ⏳ Pendente |
| 7 | `deserto_ruinas` | **Deserto & Ruínas** | Biomas & Selvagem | `#F8F0E1` / `#FFFBF2` / `#B45309` / `#0F766E` / `#291C10` / `#D8BF96` | `#18120B` / `#261C11` / `#F59E0B` / `#2DD4BF` / `#FBF3E4` / `#594225` | ⏳ Pendente |
| 8 | `underdark` | **Subterrâneo / Underdark** | Biomas & Selvagem | `#EDEAF3` / `#F7F5FB` / `#5B21B6` / `#0891B2` / `#1A1526` / `#B4A9CC` | `#0C0A14` / `#161224` / `#A78BFA` / `#22D3EE` / `#F2EFFB` / `#3D315C` | ⏳ Lote 2 |
| 9 | `geleira_tundra` | **Geleira & Tundra** | Elementais & Climas | `#ECF4FA` / `#F8FCFF` / `#0369A1` / `#475569` / `#0F1F2E` / `#9FC2DE` | `#09131C` / `#10202E` / `#38BDF8` / `#94A3B8` / `#EEF7FD` / `#284A66` | ⏳ Lote 2 |
| 10 | `vulcanico_elemental` | **Vulcânico & Elemental** | Elementais & Climas | `#F9EFE8` / `#FFF8F2` / `#C2410C` / `#EAB308` / `#24130B` / `#DDA988` | `#160C08` / `#26140D` / `#FB923C` / `#FDE047` / `#FFF1E6` / `#5E2F1B` | ⏳ Pendente |
| 11 | `mares_abissal` | **Mares & Abissal** | Elementais & Climas | `#E9F3F5` / `#F5FBFC` / `#0F766E` / `#1D4ED8` / `#0D2026` / `#95BFC7` | `#071418` / `#0E2329` / `#2DD4BF` / `#60A5FA` / `#E8F8FA` / `#1F4A54` | ⏳ Pendente |
| 12 | `pantano_necromancia` | **Pântano & Necromancia** | Sombrio & Horror | `#EEF1E6` / `#F7F9F2` / `#4D7C0F` / `#581C87` / `#1A1F14` / `#A6B38B` | `#0D110A` / `#171E12` / `#A3E635` / `#C084FC` / `#EEF3E6` / `#3B4D28` | ⏳ Pendente |
| 13 | `horror_gotico` | **Horror Gótico / Ravenloft** | Sombrio & Horror | `#F2EAEB` / `#FBF5F6` / `#881337` / `#475569` / `#1F1215` / `#C7A3AC` | `#0D0709` / `#1B0F13` / `#FB7185` / `#94A3B8` / `#F9ECEF` / `#4D2431` | ⏳ Lote 2 |
| 14 | `noite_sombras` | **Noite & Sombras** | Sombrio & Horror | `#ECEFF4` / `#F6F8FB` / `#334155` / `#6366F1` / `#111827` / `#B4C0D0` | `#090B11` / `#121622` / `#94A3B8` / `#818CF8` / `#E8EDF5` / `#2B3347` | ⏳ Pendente |
| 15 | `infernal_avernus` | **Infernal / Avernus** | Planos & Arcano | `#F6EBE7` / `#FCF5F2` / `#9F1239` / `#EA580C` / `#23100E` / `#CCA299` | `#150908` / `#24100E` / `#F43F5E` / `#FB923C` / `#FCECE8` / `#592520` | ⏳ Lote 2 |
| 16 | `celestial_superiores` | **Celestial / Planos Superiores** | Planos & Arcano | `#FAF7EC` / `#FFFDF5` / `#A16207` / `#0284C7` / `#231C0B` / `#D8C692` | `#141109` / `#211C0E` / `#FACC15` / `#7DD3FC` / `#FEF9E7` / `#52441E` | ⏳ Pendente |
| 17 | `grimorio_arcano` | **Grimório Arcano** | Planos & Arcano | `#EFF1FA` / `#F9FAFE` / `#3730A3` / `#0284C7` / `#14172E` / `#AEB6DE` | `#0B0D1B` / `#141930` / `#818CF8` / `#38BDF8` / `#EEF0FD` / `#323C6E` | ⏳ Pendente |
| 18 | `aberrante_astral` | **Aberrante / Plano Astral** | Planos & Arcano | `#EEF3F7` / `#F7FBFC` / `#0D9488` / `#9333EA` / `#101E24` / `#98BAC4` | `#081016` / `#101E28` / `#2DD4BF` / `#D8B4FE` / `#EAF7FA` / `#274B56` | ⏳ Pendente |

---

### Detalhamento Completo dos 18 Temas (Tipografia, Vetores, 4 Quinas & PDF)

#### 1. `limpo` — Padrão Limpo *(Padrão)*
- **Trio Tipográfico:** Display `Inter` **[Empacotada, adicionar SemiBold/Bold]** · Corpo `Inter` **[Empacotada]** · Números/ND `JetBrains Mono` **[Nova OFL, ~110 KB]**.
- **Vetores:** Cards `14.dp`, borda fina `1.dp`, divisória linear simples, escudo CA geométrico minimalista e medalhão ND quadrado arredondado.
- **4 Quinas / PDF:** Sem ornamentos (`pageBg = null`, `corners = null`). PDF A4 limpo, ótimo para impressão econômica em preto & branco ou tablet com bateria baixa.

#### 2. `tomo_classico` — Tomo Clássico / Pergaminho *(Padrão · ⭐ Piloto 1)*
- **Trio Tipográfico:** Display `Cinzel` **[Empacotada, adicionar Bold]** · Corpo `Lora` **[Empacotada, adicionar Bold/Italic]** · Números/ND `JetBrains Mono` **[Nova OFL]** (ou `Inter` tabular em campos pequenos).
- **Vetores:** Borda dupla dourada-envelhecida (`1.5.dp` + filete interno), divisória com losango central e pontas afinadas estilo *Monster Manual 2024*, escudo CA heráldico carmesim/ouro, medalhão ND em selo de cera octogonal.
- **4 Quinas (aquarela delicada):** TL pena e tinteiro sobre iluminura; TR vela acesa e selo de cera vermelho sem letras; BL pilha de tomos encadernados em couro; BR ampulheta de latão e bússola.
- **PDF A4:** Papel pergaminho creme suave, moldura iluminura fina + filetes dourados nas margens externas (0 texto).

#### 3. `dragoes_masmorras` — Dragões & Masmorras *(Padrão · ⭐ Piloto 2)*
- **Trio Tipográfico:** Display `Cinzel Decorative` **[Nova OFL, ~45 KB — só para títulos curtos!]** / fallback `Cinzel` · Corpo `Source Sans 3` **[Nova OFL, variable]** · Números/ND `Barlow Condensed` **[Nova OFL, Bold — leitura ultra-rápida de CA/PV/ND]**.
- **Vetores:** Cantos chanfrados (efeito placa de pedra/forja), divisória com escama estilizada + faixas carmesim-douradas, escudo CA facetado tipo escudo de torre, medalhão ND em losango dracônico.
- **4 Quinas (aquarela + tinta):** TL filhote de dragão vermelho enrolado em coluna de pedra; TR silhueta de asas/dragão dourado e brasas; BL arca de tesouro discreta e moedas; BR garras estilizadas e arco de masmorra.
- **PDF A4:** Pedra clara lavada + escamas sutis nos 4 cantos + filete carmesim queimado.

#### 4. `naturalista` — Caderno do Naturalista *(Padrão)*
- **Trio Tipográfico:** Display `IM Fell English SC` **[Nova OFL, ~70 KB]** *(checar glifos PT-BR antes; fallback `Cormorant Garamond`)* · Corpo `EB Garamond` **[Nova OFL]** · Números/ND `IBM Plex Mono` **[Nova OFL]**.
- **Vetores:** Borda tipo ficha de herbário/campo com cantos de etiqueta, divisória tracejada fina à bico de pena, escudo CA tipo selo botânico, medalhão ND circular tipo carimbo de expedição.
- **4 Quinas:** TL lupa de latão e folhas prensadas; TR pena de coruja e frasco de tinta sépia; BL inseto/borboleta desenhada em bico de pena e caderno; BR cordão, bússola e raminho seco.
- **PDF A4:** Papel algodão quente com manchas de aquarela bem leves e croquis botânicos exclusivamente nas bordas.

#### 5. `floresta_feerica` — Floresta Feérica *(Biomas & Selvagem)*
- **Trio Tipográfico:** Display `Cormorant Garamond` **[Nova OFL, 600/700 — par com o `Forja-2024`!]** · Corpo `Plus Jakarta Sans` **[Nova OFL]** · Números/ND `JetBrains Mono` **[Nova OFL]**.
- **Vetores:** Borda dupla musgo/madeira com pequenos brotos nos vértices, divisória com vinha sinuosa e folhas, escudo CA em folha/escudo de carvalho, medalhão ND em bolota/selo élfico.
- **4 Quinas:** TL galho com hera, bolotas e fada sentada; TR ramo florido e grilo flautista; BL coruja e esquilo entre samambaias; BR ouriço, raposa e cogumelos suaves *(mesma família visual do `elfico` do Forja!)*.
- **PDF A4:** Moldura botânica de aquarela leve com miolo marfim amplo e galhos finos só nos cantos.

#### 6. `selva_ancestral` — Selva Ancestral *(Biomas & Selvagem)*
- **Trio Tipográfico:** Display `Marcellus` **[Nova OFL, ~35 KB]** · Corpo `Nunito Sans` **[Nova OFL]** · Números/ND `Space Mono` **[Nova OFL]**.
- **Vetores:** Borda escalonada (inspirada em templos/pirâmides antigas), divisória em barra geométrica jade/ouro, escudo CA em placa de jade talhada, medalhão ND em disco solar.
- **4 Quinas:** TL cipós e máscara de pedra musgosa; TR tucano/ave exótica e folhas de monstera; BL samambaia gigante e ídolo de pedra; BR raízes antigas e pequenas orquídeas douradas.
- **PDF A4:** Bordas de pedra coberta de musgo e folhagens tropicais em verde-jade e ocre suave.

#### 7. `deserto_ruinas` — Deserto & Ruínas *(Biomas & Selvagem)*
- **Trio Tipográfico:** Display `Cinzel` **[Empacotada]** · Corpo `Lato` **[Nova OFL]** · Números/ND `Barlow Condensed` **[Nova OFL]**.
- **Vetores:** Cantos cortados em degrau árido/arenito, divisória com sol estilizado e filete turquesa, escudo CA tipo broquel de bronze, medalhão ND octogonal em lápis-lazúli/ouro.
- **4 Quinas:** TL arco de arenito e cacto/tamareira; TR sol em eclipse e escaravelho dourado; BL ânfora quebrada e dunas; BR bússola de latão, obelisco pequeno e areia dourada.
- **PDF A4:** Tom areia muito claro, ornamentos geométricos dourados e turquesa nos cantos.

#### 8. `underdark` — Subterrâneo / Underdark *(Biomas & Selvagem)*
- **Trio Tipográfico:** Display `Philosopher` **[Nova OFL, ~40 KB]** · Corpo `Inter` **[Empacotada]** · Números/ND `JetBrains Mono` **[Nova OFL]**.
- **Vetores:** Borda facetada tipo cristal/basalto, divisória com filamento bioluminescente, escudo CA cristalino, medalhão ND em geodo violeta/ciano.
- **4 Quinas:** TL estalactites e teia delicada; TR cristais violeta/ciano brilhantes; BL cogumelos bioluminescentes gigantes; BR pedras úmidas, esporos e fenda abissal.
- **PDF A4:** Versão clara com névoa lavanda/ciano baixíssima nas bordas e cogumelos iluminados estritamente nas quinas.

#### 9. `geleira_tundra` — Geleira & Tundra *(Elementais & Climas)*
- **Trio Tipográfico:** Display `Spectral` **[Nova OFL, SemiBold/Bold]** · Corpo `Plus Jakarta Sans` **[Nova OFL]** · Números/ND `IBM Plex Mono` **[Nova OFL]**.
- **Vetores:** Cantos em faceta de gelo (`8.dp` chanfrado), divisória com floco hexagonal fino, escudo CA de cristal azul-prata, medalhão ND em estrela glacial de 6 pontas.
- **4 Quinas:** TL pingentes de gelo e cristais azul-claros; TR floco de neve intrincado e aurora sutil; BL coruja-das-neves e raposa-do-ártico; BR pinheiro nevado e estilhaços translúcidos.
- **PDF A4:** Branco-gelo muito limpo com aquarela azul-céu e prata apenas nas quinas.

#### 10. `vulcanico_elemental` — Vulcânico & Elemental *(Elementais & Climas)*
- **Trio Tipográfico:** Display `Cinzel` **[Empacotada]** · Corpo `Source Sans 3` **[Nova OFL]** · Números/ND `Barlow Condensed` **[Nova OFL]**.
- **Vetores:** Borda angular basalto + filete brasa, divisória com chamas/rachaduras de magma sutis, escudo CA em placa de obsidiana com rebites laranja, medalhão ND em brasa incandescente.
- **4 Quinas:** TL fênix pequena e fagulhas douradas; TR salamandra de fogo em pedra escura; BL rochas vulcânicas rachadas com brilho âmbar; BR fumaça suave e runa elemental sem texto.
- **PDF A4:** Papel cinza-quente claríssimo, basaltos e brasas delicadas confinadas nos 4 cantos.

#### 11. `mares_abissal` — Mares & Abissal *(Elementais & Climas)*
- **Trio Tipográfico:** Display `Cormorant Garamond` **[Nova OFL]** · Corpo `Nunito Sans` **[Nova OFL]** · Números/ND `Space Mono` **[Nova OFL]**.
- **Vetores:** Cantos arredondados suaves com arco de onda, divisória com ondulação náutica/tridente central, escudo CA em concha/brasão naval, medalhão ND em bússola náutica.
- **4 Quinas:** TL ondas em aquarela e tentáculo discreto de polvo; TR rosa dos ventos sem letras e espuma; BL corais, conchas e peixes luminosos; BR âncora antiga com algas.
- **PDF A4:** Azul-sal bem pálido com moldura náutica/coralina fina nas extremidades.

#### 12. `pantano_necromancia` — Pântano & Necromancia *(Sombrio & Horror)*
- **Trio Tipográfico:** Display `Vollkorn SC` **[Nova OFL, ~55 KB]** · Corpo `Lora` **[Empacotada]** · Números/ND `IBM Plex Mono` **[Nova OFL]**.
- **Vetores:** Borda irregular/gasta com cantos côncavos, divisória com ossos cruzados minimalistas / galho seco, escudo CA de ferro oxidado, medalhão ND em selo de cera verde-musgo/roxo.
- **4 Quinas:** TL salgueiro seco e névoa verde-pálida; TR lanterna espectral e mariposas; BL vitória-régia escura, sapo e bolhas; BR crânio coberto de musgo e cogumelos pálidos.
- **PDF A4:** Pergaminho esverdeado muito claro com névoa sutil e vegetação palustre nas quinas.

#### 13. `horror_gotico` — Horror Gótico / Ravenloft *(Sombrio & Horror)*
- **Trio Tipográfico:** Display `UnifrakturMaguntia` *(⚠️ testar legibilidade; preferir `Cormorant Garamond` Bold ou `Playfair Display` **[Nova OFL]** para leitura de bolso!)* · Corpo `Lora` **[Empacotada]** · Números/ND `JetBrains Mono` **[Nova OFL]**.
- **Vetores:** Cantos em arco ogival gótico, divisória tipo grade de ferro forjado com rosa ao centro, escudo CA em brasão pontiagudo vinho/ardósia, medalhão ND em selo de sangue seco.
- **4 Quinas:** TL corvo em grade de ferro e teia fina; TR morcegos e lua cheia nebulosa; BL candelabro derretido com chama pálida; BR rosas secas e ramo espinhoso.
- **PDF A4:** Papel cinza-rosado quase branco, arcos góticos e névoa vinho-acinzentada nas margens.

#### 14. `noite_sombras` — Noite & Sombras *(Sombrio & Horror)*
- **Trio Tipográfico:** Display `Philosopher` **[Nova OFL]** · Corpo `Inter` **[Empacotada]** · Números/ND `JetBrains Mono` **[Nova OFL]**.
- **Vetores:** Borda fina prateada com duplo vértice, divisória em lua crescente dupla, escudo CA prateado sombrio, medalhão ND em disco lunar eclipsado.
- **4 Quinas:** TL galho retorcido e corvos em voo; TR eclipse lunar prateado e névoa; BL gato preto e lanterna apagada/tênue; BR fumaça prateada e penas escuras.
- **PDF A4:** Fundo branco-azulado de névoa fria, silhuetas monocromáticas suaves de lua e corvos nas quinas.

#### 15. `infernal_avernus` — Infernal / Avernus *(Planos & Arcano)*
- **Trio Tipográfico:** Display `Cinzel` **[Empacotada]** · Corpo `Source Sans 3` **[Nova OFL]** · Números/ND `Barlow Condensed` **[Nova OFL]**.
- **Vetores:** Borda metálica pontiaguda com elos estilizados, divisória tipo corrente + lança simétrica, escudo CA angular carmesim/bronze queimado, medalhão ND em brasão invertido/hexágono de fogo.
- **4 Quinas:** TL chifres estilizados e correntes de ferro em brasa; TR selo geométrico abstrato (zero texto!) e fumaça; BL brasas de Avernus e pedras rachadas; BR garras infernais e fumo dourado.
- **PDF A4:** Papel pergaminho chamuscado **levíssimo** (centro totalmente limpo), correntes e brasas nos cantos.

#### 16. `celestial_superiores` — Celestial / Planos Superiores *(Planos & Arcano)*
- **Trio Tipográfico:** Display `Cormorant Garamond` **[Nova OFL]** · Corpo `Lora` **[Empacotada]** · Números/ND `IBM Plex Mono` **[Nova OFL]**.
- **Vetores:** Borda fina dourada com arcos solares nos cantos, divisória com raios/auréola simétrica, escudo CA alado dourado/marfim, medalhão ND em estrela radiante de 8 pontas.
- **4 Quinas:** TL asas/penas brancas iluminadas e filete de ouro; TR halo solar e nuvens em aquarela dourada; BL pomba/coruja branca serena; BR lírios brancos e pequenas estrelas.
- **PDF A4:** Marfim luminoso com aquarela dourada e azul-celeste bem suave nas quinas.

#### 17. `grimorio_arcano` — Grimório Arcano *(Planos & Arcano)*
- **Trio Tipográfico:** Display `Cinzel` **[Empacotada]** · Corpo `Plus Jakarta Sans` **[Nova OFL]** · Números/ND `JetBrains Mono` **[Nova OFL]**.
- **Vetores:** Borda com pequenos nós rúnicos nos cantos, divisória com círculo geométrico/olho estelar central, escudo CA em selo arcano hexagonal, medalhão ND em círculo constelado.
- **4 Quinas:** TL coruja sábia com pena e brilho índigo; TR tomo flutuante com aura ciano (zero runas legíveis/texto); BL gato astral entre estrelas; BR astrolábio de latão e cristais azuis.
- **PDF A4:** Papel marfim-azulado bem limpo com anéis geométricos finos dourados/índigo nos cantos.

#### 18. `aberrante_astral` — Aberrante / Plano Astral *(Planos & Arcano)*
- **Trio Tipográfico:** Display `Syne` *(ou `Marcellus` **[Nova OFL]** — preferir `Marcellus` pela legibilidade em PT-BR)* · Corpo `Inter` **[Empacotada]** · Números/ND `Space Mono` **[Nova OFL]**.
- **Vetores:** Borda com arcos assimétricos suaves / órbitas finas, divisória em elipse astral com ponto central, escudo CA em portal/olho geométrico, medalhão ND orbital.
- **4 Quinas:** TL olho místico estilizado em nebulosa teal; TR anéis orbitais e cristal flutuante magenta/ciano; BL tentáculos etéreos finos e esporos luminosos; BR constelação espiral e fenda astral sutil.
- **PDF A4:** Fundo branco-pérola com aquarela teal + magenta bem diluída e órbitas finas nas margens.

> **Dica de orçamento de fontes (APK enxuto):** Consolidando apenas **~5–6 famílias novas** (`Cormorant Garamond`, `Plus Jakarta Sans`, `JetBrains Mono`, `Barlow Condensed`, `Source Sans 3`, `Marcellus` / `Philosopher`) somadas às **3 já empacotadas** (`Cinzel`, `Lora`, `Inter` com pesos completos), os 18 temas terão identidade própria com ~1.8–2.4 MB em `res/font/` — e 100% offline!

---

## 6. Convenção Exata de Assets & Prompts Prontos

### 6.1 Estrutura de Pastas e Especificações Técnicas

```text
app/src/main/assets/
├── themes/
│   └── <id>/                    # Ex.: tomo_classico, dragoes_masmorras, floresta_feerica...
│       ├── page_bg.webp         # 720×960, WebP q=78 (~35–65 KB) — fundo aquarela sutil (RGB)
│       ├── corner_tl.webp       # máx. 320px larg., WebP RGBA transparente q=82 (~22–45 KB)
│       ├── corner_tr.webp       # máx. 320px larg., WebP RGBA transparente q=82 (~22–45 KB)
│       ├── corner_bl.webp       # máx. 320px larg., WebP RGBA transparente q=82 (~22–45 KB)
│       ├── corner_br.webp       # máx. 320px larg., WebP RGBA transparente q=82 (~22–45 KB)
│       ├── pdf_a4_bg.jpg        # 1240×1754 (3:4 / A4 150 DPI), JPEG q=82 (~140–220 KB)
│       └── card_bg.webp         # (opcional, Onda 3) 750×1050, WebP q=80 (~45–75 KB) — Cartões de Encontro
└── creatures/
    └── <monster-id>.webp        # 640×480 (4:3) ou 600×800 (3:4), WebP q=76–80 (~30–65 KB)
                                 # Ex.: goblim.webp, dragao-vermelho-anciao.webp, observador.webp
```

*(Nomes de arquivos sempre em `snake_case` ou `kebab-case` ASCII sem acentos/espaços; para `creatures/`, o nome **deve bater exatamente** com o campo `id` do monstro no JSON.)*

### 6.2 Regras Invioláveis de Qualidade Visual
1. **ZERO texto, letras, runas legíveis, números ou marcas d'água dentro das imagens** (evita erros de grafia e mantém tudo 100% dinâmico em PT-BR).
2. **Transparência RGBA real nos 4 `corner_*.webp`** — fundo realmente vazio (não branco nem creme!).
3. **Miolo central 100% vazio no `pdf_a4_bg.jpg`:** o retângulo de **12% a 88% de largura** e **12% a 85% de altura** deve ser papel uniforme muito claro, sem caixas, linhas, sombras nem silhuetas.
4. **Coesão estilística:** todas as artes de monstros devem seguir **um único guia visual oficial** no app (recomendação abaixo).

### 6.3 Prompt Base — Fundo A4 Pintado (e Base para Recorte dos 4 Cantos)

Troque apenas os campos entre `[COLCHETES]`:

```text
A printable A4 fantasy TTRPG monster bestiary page border background illustration in delicate hand-painted watercolor and fine sepia ink style.
Theme: [NOME DO TEMA E PALETA DE CORES].

CRITICAL COMPOSITION RULES:
- The ENTIRE central rectangle (from 12% to 88% width and 12% to 85% height) MUST be completely EMPTY, plain, uniform very pale smooth paper with NO boxes, NO lines, NO text, NO letters, NO numbers, NO watermarks, NO runes, NO symbols inside the center.
- ALL illustrations must stay strictly inside the OUTER BORDER margins so nothing gets covered by the monster stat block.
- Upper-left corner: [ELEMENTO TL].
- Upper-right corner: [ELEMENTO TR].
- Bottom-left corner: [ELEMENTO BL].
- Bottom-right corner: [ELEMENTO BR].
- Clean delicate watercolor edges against the pale paper background (easy to isolate as transparent RGBA corner stickers).
- ZERO text anywhere in the image.
- Aspect ratio 3:4, print-ready 150 DPI feel, luminous refined fantasy book aesthetic.
```

### 6.4 Prompts Prontos — Temas Flagships

#### `tomo_classico` (Piloto 1)
- **Theme:** `Classic Illustrated Bestiary Tome — warm antique parchment cream (#F6F0E2), deep crimson accents (#8A1C1C), and burnished antique gold (#9A6B26)`
- **TL:** `a fine feathered quill resting beside a small glass inkpot and delicate gilded manuscript corner scrollwork`
- **TR:** `a brass candle holder with a warm lit taper candle and a plain unengraved crimson wax seal`
- **BL:** `a neat small stack of leather-bound antique books with gold clasps and silk ribbon bookmark`
- **BR:** `a tiny brass hourglass and antique pocket compass with no numbers or markings`

#### `dragoes_masmorras` (Piloto 2)
- **Theme:** `Dragons & Dungeons — pale warm stone wash (#F7EFE6), crimson dragon scales (#991B1B), burnished gold (#B45309), and subtle charcoal dungeon stone edges`
- **TL:** `a stylized miniature red dragon curled around a carved stone corner pillar with subtle embers`
- **TR:** `a small golden dragon wing silhouette unfurling beside antique stone archway carvings`
- **BL:** `a small iron-bound treasure chest slightly ajar showing subtle gold coins against stone`
- **BR:** `curved dragon claw marks, faint dungeon bricks, and tiny gold sparks strictly along the edge`

#### `floresta_feerica` (Lote 2)
- **Theme:** `Fey Forest — soft sage and moss watercolor (#EEF5EE), forest green (#166534), warm gold acorns (#A16207), pale ivory paper`
- **TL:** `curving mossy oak branch with ivy leaves, golden acorns, and a tiny woodland fairy sitting quietly`
- **TR:** `delicate leafy vine with soft blossoms and a tiny flute-playing cricket perched on a twig`
- **BL:** `a small spotted owl and squirrel nestled among ferns and moss`
- **BR:** `a gentle hedgehog and young red fox peering softly through small forest mushrooms`

#### `horror_gotico` (Lote 2)
- **Theme:** `Gothic Horror / Ravenloft — pale misty rose-slate wash (#F2EAEB), dark burgundy (#881337), iron slate (#475569)`
- **TL:** `wrought-iron gothic gate scrollwork, delicate cobweb, and a perched black raven`
- **TR:** `pale full moon veiled by thin watercolor mist and three tiny distant bat silhouettes`
- **BL:** `an antique melted candelabra with dim warm flame and trailing wax`
- **BR:** `dried dark burgundy roses, thorny vines, and cracked gothic stone arch corner`

#### `infernal_avernus` (Lote 2)
- **Theme:** `Infernal / Avernus — very pale ash parchment (#F6EBE7), blood crimson (#9F1239), ember orange (#EA580C), forged iron charcoal`
- **TL:** `dark forged iron chains with tiny glowing ember sparks curving strictly along the top-left edge`
- **TR:** `stylized obsidian horn ornament and subtle rising watercolor smoke wisps`
- **BL:** `cracked volcanic basalt stones with thin glowing amber lava veins along the bottom margin`
- **BR:** `scorched crimson banner ribbon with no text, dark iron links, and faint golden ash`

#### `underdark` (Lote 2)
- **Theme:** `Underdark / Subterranean — very pale mist lavender (#EDEAF3), deep violet (#5B21B6), bioluminescent cyan (#0891B2), dark slate stone`
- **TL:** `hanging cave stalactites with delicate gossamer spider silk strands strictly in the corner`
- **TR:** `clusters of glowing violet and cyan quartz crystals emerging from dark slate`
- **BL:** `a small cluster of whimsical bioluminescent teal and violet cave mushrooms on mossy rock`
- **BR:** `dark mineral rocks, faint floating cyan spores, and glowing subterranean moss`

### 6.5 Prompt Padrão — Artes de Monstros Coesas (Estilo Único!)

Existem **2 caminhos estéticos** já representados nos nossos dois repositórios — **escolha apenas UM** para manter o Bestiário 100% coeso:

- **Opção A (Recomendada para máxima sinergia com `Forja-2024/creatures/aranha.webp` e `img_compendium_hero`):** *Pintura Fantástica de Bestiário (640×480, 4:3)*
  ```text
  Epic high-fantasy tabletop RPG bestiary illustration of a [NOME/DESCRIÇÃO DA CRIATURA EM INGLÊS],
  dynamic three-quarter pose in its natural [HABITAT/AMBIENTE],
  rich painterly digital illustration style with dramatic cinematic lighting, crisp silhouette,
  detailed textures matching a classic illustrated monster manual,
  cohesive earthy shadows and glowing focal highlights.
  NO text, NO letters, NO numbers, NO watermarks, NO UI frames, NO borders, NO stat blocks.
  Aspect ratio 4:3.
  ```
- **Opção B (Sinergia máxima com `img_empty_bestiary` e skins de aquarela):** *Tinta & Aquarela de Tomo Naturalista (600×800, 3:4 ou 640×480, 4:3)*
  ```text
  Hand-painted fantasy field-guide bestiary illustration of a [NOME/DESCRIÇÃO DA CRIATURA EM INGLÊS],
  delicate fine dark sepia ink linework filled with luminous layered watercolor washes,
  full body clearly visible with expressive anatomy, subtle natural background vignette fading softly
  into warm pale parchment paper (#F6F0E2).
  Museum naturalist sketchbook quality, NO text, NO labels, NO numbers, NO borders, NO signatures.
  ```

---

## 7. Plano de Execução em Ondas (Onda 0 → Onda 4)

| Onda | Escopo | Entregáveis & Critério de Pronto |
| --- | --- | --- |
| **Onda 0 — Fundação** | Arquitetura 2 eixos, tipografia real e higiene de assets | `BestiaryThemePalette` (18 temas Claro/Escuro), `ThemePickerSheet` agrupado, pesos reais das fontes + correção do `✦`, conversão dos 3 JPGs existentes para WebP (~1.6 MB economizados). **Zero quebra de busca/compêndio.** |
| **Onda 1 — Piloto Visual (2 Temas)** | `ThemeBackdrop`, 4 cantos, `StatEmblems` + 2 temas flagships | Skins completas (Claro/Escuro, `page_bg` + 4 `corner_*`) para **`tomo_classico`** e **`dragoes_masmorras`**, escudo da CA, medalhão de ND, divisórias vetoriais, `CreatureArt` com **fallback vetorial dos 14 tipos** e `PlayerArtLightbox`. Testado em celular pequeno e tablet. |
| **Onda 2 — PDF A4 & Cartões** | Exportação nativa `PdfDocument` | `EncounterPdfGenerator` (A4 pintado com margens seguras de 14–16 mm + `tomo_classico` e `dragoes_masmorras` `pdf_a4_bg.jpg`), `MonsterCardPdfGenerator` (MTG/Tarô), `PdfExportSheet` com **tema independente** e exportação de Favoritos. |
| **Onda 3 — Expansão dos Temas** | Restantes 15 temas ilustrados | Lote A (5 temas prioritários): `floresta_feerica`, `underdark`, `geleira_tundra`, `horror_gotico`, `infernal_avernus`. Lote B (5 temas): `naturalista`, `selva_ancestral`, `deserto_ruinas`, `vulcanico_elemental`, `mares_abissal`. Lote C (5 temas): `pantano_necromancia`, `noite_sombras`, `celestial_superiores`, `grimorio_arcano`, `aberrante_astral`. |
| **Onda 4 — Artes de Criaturas** | Migration Room v1→v2 + lotes de retratos WebP | Migration `MIGRATION_1_2` (`imageAsset`/`imageUri`), upload local de retrato no editor, **Lote 1 (~30 monstros icônicos de MM 2024: Dragões, Mortos-vivos, Goblinoides, Bestas — reaproveitando `aranha.webp` e `escorpiao.webp` do `Forja-2024`!)**, **Lote 2 (~50 monstros)** + suporte opcional a pacote `.zip` externo para não inflar o APK. |

### 7.1 Checklist de Verificação Obrigatória ao Final de Cada Onda

```bash
./gradlew testDebugUnitTest assembleDebug
```

Antes de concluir cada entrega:
- [ ] Testes unitários (Room migration, `BestiaryThemePalette` com 18 temas × 2 modos, resolução de arte/fallback, busca/filtros) passando 100%.
- [ ] Contraste **WCAG AA** verificado manualmente no **Modo Claro** e no **Modo Escuro** para cada tema ativado.
- [ ] Nenhum adesivo de canto com fundo opaco, sobrepondo botões/chips ou duplicado entre `ThemeBackdrop` e `MonsterDetailScreen`.
- [ ] `PlayerArtLightbox` aberto em tela cheia **não vaza nenhum número** (CA, PV, ND, atributos, ataques).
- [ ] PDF A4 e Cartões de Encontro gerados offline com **zero texto sobre as ilustrações**, acentos PT-BR perfeitos e margens seguras de corte/impressão.
- [ ] Tamanho do APK (`app/build/outputs/apk/debug/app-debug.apk`) monitorado a cada lote de assets (meta de crescimento controlado).
- [ ] `doc/` intacta (somente compêndios/schema), `signingConfigs` e `applicationId` intactos.
