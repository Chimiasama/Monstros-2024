# Roadmap de Tradução PT-BR — Bestiário 5.5

> **Escopo:** Mapeamento completo dos **853 monstros** (13 livros) e de todos os **termos mecânicos e de interface** para Português do Brasil (`pt-BR`), seguindo as convenções oficiais de **Dungeons & Dragons 5ª/5.5ª Edição** (Wizards/Galápagos Brasil) e, como exceção explícita de cenário, **World of Warcraft Brasil** (Blizzard pt-BR).  
> **Planilha individual completa:** `docs/glossario_traducao_ptbr.csv` (853 linhas com nome EN, sugestão PT-BR, origem da regra, status de revisão, habitat/tesouro PT-BR).  
> **Conteúdo interno (ações, traços, sentidos, OCR e fichas deslocadas):** `docs/roadmap_traducao_conteudo_ptbr.md`.  
> **Observação:** Este documento é apenas o **mapeamento e plano de implantação** — nenhum dado do app foi alterado ainda.

---

## 1. Diagnóstico Atual do Acervo (O que já está em PT-BR vs. Inglês)

| Campo / Camada | Situação Atual | Observação |
| :--- | :--- | :--- |
| **Interface do App (UI)** | ~95% em `pt-BR` | Rótulos principais já traduzidos em `strings.xml` e Composables; alguns badges internos e títulos de livros permanecem em inglês. |
| **Tipos Oficiais (14)** | **100% em `pt-BR`** | `Aberração`, `Besta`, `Celestial`, `Constructo`, `Corruptor`, `Dragão`, `Elemental`, `Fada`, `Gigante`, `Gosma`, `Humanoide`, `Monstruosidade`, `Morto-vivo`, `Planta`. |
| **Tamanhos (7)** | **100% em `pt-BR`** | `Miúdo`, `Pequeno`, `Médio`, `Grande`, `Enorme`, `Imenso`, `Pequeno ou Médio`. |
| **Tendências (`alignment`)** | **~99% em `pt-BR`** | 2 exceções em inglês (`Fiend, Or Undead; Neutral`, `Fey, Or Fiend (Your Choice); Neutral`). |
| **Nomes dos Monstros (`name`)** | **100% em Inglês** | 853 fichas (787 nomes únicos). |
| **Subtipos (`subtype`)** | **Maioria em Inglês** | 71 variantes (`Demon`, `Devil`, `Chromatic`, `Metallic`, `Goblinoid`, `Lycanthrope`, `Wizard`, `Elf`, `Halfling`, etc.) + erros de OCR. |
| **Habitats (`habitat`)** | **100% em Inglês** | `Underdark`, `Abyss`, `Nine Hells`, `Feywild`, `Forest`, `Swamp`, `Coastal`, `Arctic`, etc. + erros de OCR. |
| **Tesouros (`treasure`)** | **100% em Inglês** | `None`, `Any`, `Armaments`, `Relics`, `Arcana`, `Implements`, `Individual` + erros de OCR. |
| **Traços, Ações e Descrições** | **Maioria em Inglês** | Blocos completos (`traits`, `actions`, `bonusActions`, `reactions`, `legendaryActions`) copiados dos livros em inglês. |

### Erros de OCR / Parsing Encontrados Durante a Auditoria (Corrigir na Onda 0)
- **Subtipos:** `Cith` → `Gith`, `Cenie` → `Genie`, `Dinosau` → `Dinosaur`, `ou Pequeno` (vazou do campo `size` `"Pequeno ou Médio"`).
- **Habitats:** `Crassland` → `Grassland` (*Campina*), `U nderdark` → `Underdark` (*Subterrâneo*).
- **Tesouros:** `lndividual` / `I nd ivid ua I` → `Individual`, `lmplements` / `I mplements` → `Implements` (*Implementos*), `Arm a ments` → `Armaments` (*Armamentos*), `Arcan a` → `Arcana` (*Arcano*).
- **Estatísticas:** `mm24-animated-flying-sword` consta com **CA 12 / PV 27** no JSON do *MM2024* (oficial D&D 5.5 em *HotB* é **CA 17 / PV 14**).

---

## 2. Glossário Oficial de Termos Mecânicos — D&D 5e / 5.5 PT-BR

### Bloco de Estatísticas e Combate
| Inglês | Português Brasileiro (Oficial D&D) | Sigla / Nota |
| :--- | :--- | :--- |
| Armor Class | **Classe de Armadura** | **CA** |
| Hit Points | **Pontos de Vida** | **PV** |
| Challenge Rating | **Nível de Desafio** | **ND** |
| Initiative | **Iniciativa** | — |
| Speed | **Deslocamento** | `walk` / `fly` (voo) / `swim` (natação) / `climb` (escalada) / `burrow` (escavação) |
| Saving Throws | **Testes de Resistência** | **TR** (For, Des, Con, Int, Sab, Car) |
| Skills | **Perícias** | Acrobacia, Arcanismo, Atletismo, Atuação, Enganação, Furtividade, História, Intimidação, Intuição, Investigação, Lidar com Animais, Medicina, Natureza, Percepção, Persuasão, Prestidigitação, Religião, Sobrevivência |
| Damage Resistances | **Resistências a Dano** | — |
| Damage Immunities | **Imunidades a Dano** | — |
| Damage Vulnerabilities | **Vulnerabilidades a Dano** | — |
| Condition Immunities | **Imunidades a Condição** | — |
| Senses | **Sentidos** | *Darkvision* (Visão no Escuro), *Blindsight* (Percepção às Cegas), *Tremorsense* (Sentido Sísmico), *Truesight* (Visão Verdadeira), *Passive Perception* (Percepção Passiva) |
| Languages | **Idiomas** | *Common* (Comum), *Abyssal* (Abissal), *Infernal* (Infernal), *Draconic* (Dracônico), *Undercommon* (Subcomum), *Elvish* (Élfico), *Dwarvish* (Anão), *Telepathy* (Telepatia) |
| Alignment | **Tendência** | *Lawful/Neutral/Chaotic* (Leal/Neutro/Caótico) • *Good/Neutral/Evil* (Bom/Neutro/Mau) • *Unaligned* (Sem Tendência) |
| Traits / Actions / Bonus Actions / Reactions / Legendary Actions | **Traços / Ações / Ações Bônus / Reações / Ações Lendárias** | — |
| Habitat / Treasure | **Habitat / Tesouro** | Novos campos icônicos da edição 2024 |

### Subtipos, Habitats e Tesouros
| Categoria | Inglês → Português Brasileiro Oficial |
| :--- | :--- |
| **Subtipos** | `Demon` → **Demônio** • `Devil` → **Diabo** • `Yugoloth` → **Yugoloth** • `Chromatic` → **Cromático** • `Metallic` → **Metálico** • `Goblinoid` → **Goblinoide** • `Lycanthrope` → **Licantropo** • `Shapechanger` → **Metamorfo** • `Titan` → **Titã** • `Angel` → **Anjo** • `Genie` → **Gênio** • `Wizard` → **Mago** • `Cleric` → **Clérigo** • `Human` → **Humano** • `Elf` → **Elfo** • `Halfling` → **Halfling** • `Dinosaur` → **Dinossauro** • `Beholder` → **Observador** • `swarm of Tiny fey` → **enxame de fadas miúdas** |
| **Habitats** | `Arctic` → **Ártico** • `Coastal` → **Costeiro** • `Desert` → **Deserto** • `Forest` → **Floresta** • `Grassland` → **Campina** • `Hill` → **Colina** • `Mountain` → **Montanha** • `Swamp` → **Pântano** • `Underdark` → **Subterrâneo** • `Underwater` → **Subaquático** • `Urban` → **Urbano** • `Any` → **Qualquer** • `Planar (Abyss)` → **Planar (Abismo)** • `Planar (Nine Hells)` → **Planar (Nove Infernos)** • `Planar (Feywild)` → **Planar (Faéria)** • `Planar (Shadowfell)` → **Planar (Sombral)** • `Planar (Beastlands)` → **Planar (Terras das Feras)** • `Planar (Lower/Upper Planes)` → **Planar (Planos Inferiores/Superiores)** |
| **Tesouros** | `None` → **Nenhum** • `Any` → **Qualquer** • `Armaments` → **Armamentos** • `Relics` → **Relíquias** • `Arcana` → **Arcano** • `Implements` → **Implementos** • `Individual` → **Individual** |

### Livros (`source`) — Como Exibir na UI
Manter a identificação original reconhecível com subtítulo/rótulo amigável em PT-BR (ou sigla curta nos chips):
- `Monster Manual 2024` → **Manual dos Monstros (2024)** *(chip: MM24)*
- `FR: Adventures in Faerûn` → **Reinos Esquecidos: Aventuras em Faerûn** *(chip: Faerûn)*
- `Eberron: Forge of the Artificer` → **Eberron: Forja do Artífice** *(chip: Eberron)*
- `Arcana Unleashed` / `Compendium` / `Deadfall` → **Arcana Desencadeada** *(manter marca comercial ou subtítulo PT-BR)*
- `World of Warcraft (2026)` → **World of Warcraft (2026)** *(mantido)*
- `Heroes of the Borderlands` → **Heróis das Fronteiras** *(Starter Set 2025)*
- `Welcome to the Hellfire Club` → **Bem-vindo ao Hellfire Club**
- `Scions of Elemental Evil` → **Herdeiros do Mal Elemental**
- `Uni and the Hunt for the Lost Horn` → **Uni e a Busca pelo Chifre Perdido**
- `Lorwyn: First Light` / `Netheril's Fall` → **Lorwyn: Primeira Luz** / **A Queda de Netheril**

---

## 3. Diretrizes de Nomes — D&D PT-BR vs. World of Warcraft PT-BR

### A) Clássicos Oficiais de D&D (Wizards / Galápagos Brasil)
- **Traduzidos oficialmente:** `Owlbear` → **Urso-Coruja**, `Beholder` → **Observador**, `Mind Flayer` → **Devorador de Mentes**, `Displacer Beast` → **Besta Deslocadora**, `Carrion Crawler` → **Rastejador de Carniça**, `Gelatinous Cube` → **Cubo Gelatinoso**, `Mimic` → **Mímico**, `Rust Monster` → **Monstro da Ferrugem**, `Umber Hulk` → **Hulk Umbral**, `Hell Hound` → **Cão Infernal**, `Blink Dog` → **Cão Teleportador**, `Pit Fiend` → **Senhor das Profundezas**, `Purple Worm` → **Verme Púrpura**, `Wight` → **Criatura Tumular**, `Wraith` → **Aparição**, `Treant` → **Ente**, `Ghoul` → **Carniçal**, `Ghast` → **Lívido**, `Imp` → **Diabrete**, `Sprite` → **Duende**, `Stirge` → **Estirge**, `Green/Night/Sea Hag` → **Bruxa Verde / da Noite / do Mar**, `Dragon Turtle` → **Tartaruga-Dragão**, `Helmed Horror` → **Horror de Elmo**, `Shield Guardian` → **Guardião do Escudo**, `Animated Flying Sword` → **Espada Voadora Animada**.
- **Mantidos como no original (termos consagrados em PT-BR):** `Aboleth`, `Ankheg`, `Arcanaloth`, `Balor`, `Banshee`, `Bulette`, `Dracolich`, `Drider`, `Ettercap`, `Ettin`, `Goblin`, `Hobgoblin`, `Bugbear`, `Gnoll`, `Kobold`, `Kraken`, `Lich`, `Nothic`, `Rakshasa`, `Slaad`, `Tarrasque`, `Troll`, `Worg`, `Xorn`, `Yugoloth`.
- **Dragões (ordem PT-BR):** `[Idade] [Cor] Dragon` → `Dragão [Cor] [Idade]` (ex.: `Ancient Red Dragon` → **Dragão Vermelho Ancião**, `Copper Dragon Wyrmling` → **Filhote de Dragão de Cobre**).

### B) Exceção Oficial: World of Warcraft (Blizzard Brasil)
- **Heróis e chefes icônicos:** `Sylvanas Windrunner` → **Sylvana Correventos**, `Alleria Windrunner` → **Alleria Correventos**, `Jaina Proudmoore` → **Jaina Proudmore**, `Lich King Arthas` → **Arthas, o Lich Rei**, `Illidan Stormrage` → **Illidan Tempesfúria**, `Anduin Wrynn` → **Anduin Wrynn**, `Thrall` → **Thrall**, `Ragnaros` → **Ragnaros**, `Anub'arak` → **Anub'arak**.
- **Criaturas e facções:** `Abomination` → **Abominação**, `Dreadlord` → **Senhor do Medo**, `Faceless One` → **Sem-rosto**, `Ancient of War` → **Anciente da Guerra**, `Arcanist Doan` → **Arcanista Doan**, `Infernal` → **Infernal**, `Murloc` → **Murloc**, `Quilboar` → **Quilboar** *(Javali-espinho apenas como descrição)*, `Voidwalker` → **Emissário do Caos** *(conferir edição do livro)*, `Scarlet Crusade` → **Cruzada Escarlate**, `The Deadmines` → **Mina Morta**, `Dire Maul` → **Gládio Cruel**.

---

## 4. Esquema Técnico de Implantação (Sem Quebrar o App Offline)

### Princípio de Ouro: **Campos Bilíngues (Nunca Apagar o Inglês!)**
Para permitir busca nos dois idiomas, fácil revisão futura e compatibilidade com os IDs de arte (`mm24-owlbear.webp`, `ic_vec_*.xml`), **nunca** altere os campos `id` nem apague o nome original:

```kotlin
// Evolução sugerida no modelo Monster (e JSON DTO + Room migration v+1)
val name: String,          // Nome exibido (hoje EN -> migrável via preferência)
val namePt: String = "",   // Novo: nome oficial/aprovado em PT-BR
val nameEn: String = "",   // Novo: nome original em inglês (sempre preservado!)
val habitatPt: String = "",
val treasurePt: String = "",
val subtypePt: String = ""
```

- **Preferência do usuário (`UserPreferences`):** seletor simples nas configurações (*Acervo JSON / Preferências*):
  - **Português (Brasil)** *(padrão após implantação — ex.: `Urso-Coruja`)*
  - **Bilíngue (PT • EN)** *(ideal para mestres que consultam livros em inglês — ex.: `Urso-Coruja (Owlbear)`)*
  - **Inglês Original** *(ex.: `Owlbear`)*
- **Busca unificada:** `BestiaryViewModel.matchesQuery()` passa a pesquisar tanto `namePt` quanto `nameEn`, então digitar `"urso"`, `"owlbear"`, `"observador"` ou `"beholder"` encontra o mesmo monstro instantaneamente!
- **Agrupamento A–Z e Galeria:** ordena e agrupa pela letra inicial do idioma selecionado (normalizando acentos: `Árvore Desperta` → letra `A`).
- **Artes & PDF:** `CreatureArtRegistry` continua usando `monster.id` (zero impacto nos WebPs e vetores!), e `MonsterCardPdfGenerator` / `PlayerArtLightbox` respeitam automaticamente o idioma escolhido!

### Plano em 5 Ondas
1. **Onda 0 — Higiene dos JSONs:** corrigir os erros de OCR listados na Seção 1 (`Cith`, `Cenie`, `Dinosau`, `Crassland`, `lndividual`, `lmplements`, `ou Pequeno` em `subtype` e CA/PV de `mm24-animated-flying-sword`).
2. **Onda 1 — Esquema Bilíngue + Termos Fixos:** adicionar `namePt`, `nameEn`, `subtypePt`, `habitatPt`, `treasurePt`, preferência de idioma e traduzir **100%** dos habitats, tesouros, subtipos, 2 tendências em inglês e cabeçalhos de ficha.
3. **Onda 2 — Revisão e Injeção dos 853 Nomes (`glossario_traducao_ptbr.csv`):** validar/ajustar as linhas marcadas como `REVISAR` no CSV (principalmente suplementos novos *Arcana Unleashed*, *Hellfire*, *Lorwyn*, *Eberron* e *WoW*) e importar automaticamente nos 13 JSONs via script offline.
4. **Onda 3 — Tradução dos Blocos de Regras (Traços/Ações):** traduzir por ondas começando pelos **mais usados em mesa** (*HotB*, *Scions*, *Uni*, *MM2024* ND 0–5), depois suplementos e *MM2024* ND alto — mantendo um glossário consistente de termos de dano, condições e recarga (`Recharge 5-6` → `Recarga 5–6`).
5. **Onda 4 — QA Final:** testar busca bilíngue, agrupamento A–Z com acentos, Galeria, Lightbox sem spoilers, exportação PDF em PT-BR e `compile_applet` limpo.
