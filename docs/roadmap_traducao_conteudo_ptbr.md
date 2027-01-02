# Plano Completo de Tradução do Conteúdo Interno — Bestiário 5.5 (PT-BR)

> **Objetivo:** Traduzir **100% do conteúdo interno das 853 fichas** (13 livros) para **Português Brasileiro (`pt-BR`)**, mantendo consistência rigorosa com a terminologia oficial de **Dungeons & Dragons 5ª/5.5ª Edição** (Wizards / Galápagos Brasil) e, para o livro de Azeroth, **World of Warcraft Brasil** (Blizzard).  
> **Status atual:** **Ondas 0 a 6 concluídas (100% limpo)** — **853 fichas**, **4.442 blocos** (`struct_en = 0`, `en2_core = 0`, `pdf_footers = 0`, `bad_corrupt = 0`, apenas `2` símbolos OCR residuais e `17` ocorrências de 1 token isolado), **521 títulos de blocos** traduzidos/corrigidos, **17 campos estruturados** corrigidos, **`346` trechos com rodapés/números de página/cabeçalhos de capítulo/OCR removidos**, **41 blocos de puro vazamento de PDF descartados** e nomes próprios preservados (ex.: **`Beholder`**, com `Observador` mantido nas tags de busca).  
> **Documento complementar (nomes e termos de capa):** `docs/roadmap_traducao_ptbr.md` e `docs/glossario_traducao_ptbr.csv`.

---

## 1. Diagnóstico Real do Volume (Medido nos 13 JSONs)

Total mapeado no aplicativo: **853 fichas**, **4.360 blocos de regras** e **179.603 palavras** (`1.038.538` caracteres).

| Livro (`assets/monsters/`) | Fichas | Blocos | Palavras | Prioridade |
| :--- | ---: | ---: | ---: | :--- |
| `uni_lost_horn.json` | 8 | 28 | 806 | Alta (Onda 2) |
| `lorwyn_first_light.json` | 8 | 39 | 1.213 | Alta (Onda 2) |
| `netherils_fall.json` | 8 | 46 | 1.517 | Alta (Onda 2) |
| `scions_of_elemental_evil.json` | 12 | 48 | 2.190 | Alta (Onda 2) |
| `welcome_to_the_hellfire_club.json` | 31 | 97 | 3.333 | Alta (Onda 2) |
| `heroes_of_the_borderlands.json` | 42 | 123 | 4.125 | Alta (Onda 2) |
| `eberron_forge_of_the_artificer.json` | 27 | 136 | 4.596 | Média (Onda 5) |
| `arcana_unleashed_deadfall.json` | 6 | 49 | 2.212 | Média (Onda 5) |
| `arcana_unleashed.json` | 23 | 141 | 5.203 | Média (Onda 5) |
| `fr_adventures_in_faerun.json` | 42 | 261 | 10.217 | Média (Onda 5) |
| `world_of_warcraft_2026.json` | 84 | 517 | 17.472 | Média (Onda 5 — Blizzard BR) |
| `arcana_unleashed_compendium.json` | 89 | 646 | 34.113 | Baixa (Onda 5) |
| `monster_manual_2024.json` | 473 | 2.229 | 92.606 | **Onda 0 (correção) + Ondas 3 e 4** |
| **TOTAL** | **853** | **4.360** | **179.603** | — |

**Distribuição dos 4.360 blocos:** `actions`: **2.532** • `traits`: **1.153** • `bonusActions`: **308** • `legendaryActions`: **264** • `reactions`: **103**.

**Campos extras preenchidos hoje em inglês:**

| Campo | Fichas preenchidas | Situação |
| :--- | ---: | :--- |
| `senses` | 853 / 853 | 100% em inglês + erros OCR (`darkvisi0n`, `Percepti0n`) |
| `languages` | 835 / 853 | 100% em inglês + 178 combinações únicas |
| `speed` | 853 / 853 | Em inglês + `ft.` + erros OCR (`burr0w`, `c1imb`, `f1y`, `30 fr`) |
| `skills` | 528 / 853 | Em inglês + erros OCR (`lnsight`, `+.l`, `+ll`) |
| `damageImmunities` | 330 / 853 | Em inglês + `Cold → Gold` |
| `conditionImmunities` | 324 / 853 | Em inglês |
| `resistances` | 288 / 853 | Em inglês + `Cold → Gold` |
| `subtype` | 270 / 853 | Maioria em inglês |
| `lore` | 167 / 853 | Texto livre em inglês |
| `habitat` / `treasure` | 94 / 92 | Em inglês |
| `acNote` / `legendaryNote` | 88 / 63 | Em inglês |
| `vulnerabilities` | 46 / 853 | Em inglês + `Cold → Gold` |

---

## 2. Alerta Crítico Descoberto na Auditoria (Corrigir na Onda 0 ANTES de Traduzir!)

Durante a inspeção real do `Bulette`, encontramos um problema estrutural nos dados importados do **Manual dos Monstros 2024** (`monster_manual_2024.json`): **há fichas com blocos deslocados (trocados) e 74 fichas sem nenhuma ação!**

Exemplos confirmados:
- **`mm24-bulette` (`Bulette`, CA 16, PV 52, ND 5)** contém na verdade os dados do **`Bullywug Bog Sage`** (`Multiattack: The bullywug makes two Bog Staffattacks...`).
- **`mm24-bugbear-stalker` (`Bugbear Stalker`, CA 17, PV 94, ND 3)** contém na verdade os ataques do **`Bulette`** (`Multiattack: The bulette makes two Bite attacks`).
- **`mm24-animated-armor` (`CA 18, PV 33`)** está **sem ações** — seu ataque `Slam` vazou para **`mm24-animated-broom`**.
- **`mm24-animated-flying-sword` (`CA 12, PV 27`)** está **sem ações** e com CA/PV diferentes do oficial (*HotB*: `CA 17, PV 14`).
- **`mm24-archelon`** está **sem ações** — seu `Multiattack` vazou para **`mm24-baboon`**.
- **`mm24-black-bear`** contém o ataque do **`Baboon`** (`1d4 - 1`).
- **`mm24-cultist-hierophant`** contém os ataques do **`Cyclops Sentry`**.
- **`mm24-banshee`** está **sem ações**; outras **74 fichas** do *MM2024* estão no mesmo caso.

### Erros de OCR Sistemáticos Medidos no Acervo

| Erro de OCR encontrado | Ocorrências | Correção |
| :--- | ---: | :--- |
| `Ro/[` / `Rol[` (em vez de `Roll`) | **961** | `Jogada de Ataque` |
| `spell .l` / `DC` / `OC` quebrados | **875** | `CD` / `Conjuração` |
| `Feature` / `Característica` genérico | **229** | Restaurar nome real do traço/ação pelo contexto |
| `Cold` lido como **`Gold`** em dano/resistência | **79** | `Gélido` (ou `Frio`) |
| `burr0w` / `c1imb` / `f1y` / `h0ver` | **74** | `Escavação` / `Escalada` / `Voo` / `Pairar` |
| `Percepti0n` | **61** | `Percepção` |
| `Multiattock` | **60** | `Ataques Múltiplos` |
| `darkvisi0n` | **54** | `Visão no Escuro` |
| Falta de espaço (`Staffattacks`, `ofSickness`) | **43** | Corrigir antes de traduzir |
| `l/Day` (L no lugar de 1) | **41** | `1/Dia` |
| `Clow` (em vez de `Claw`) | **21** | `Garra` |
| `lgnan` / `lnfernal` | **38** | `Ígneo` / `Infernal` |
| `30 fr` / `40 fr` (em vez de `ft.`) | **18** | Converter para metros |
| `b1indsight` / `trem0rsense` | **32** | `Percepção às Cegas` / `Sentido Sísmico` |
| `Recharge 5-5` (provável `5-6`) | **12** | Validar e padronizar `Recarga 5–6` |
| `Com mon` | **11** | `Comum` |

> **Regra de ouro:** não faz sentido traduzir uma ficha trocada ou corrompida. Primeiro corrigimos o alinhamento e o OCR na **Onda 0**, depois traduzimos tudo limpo.

---

## 3. Glossário Oficial Completo — Regras & Combate (D&D 5e / 5.5 PT-BR)

### A) Tipos de Dano (13 oficiais)
| Inglês | Português BR | Nota |
| :--- | :--- | :--- |
| Acid | **Ácido** | — |
| Bludgeoning | **Contundente** | — |
| Cold | **Gélido** *(ou **Frio**)* | Padronizar **um** só termo no app inteiro |
| Fire | **Ígneo** *(ou **Fogo**)* | `dano ígneo` / `dano de fogo` — manter único |
| Force | **Energia** | Nunca traduzir como "Força" |
| Lightning | **Elétrico** | — |
| Necrotic | **Necrótico** | — |
| Piercing | **Perfurante** | — |
| Poison | **Veneno** | — |
| Psychic | **Psíquico** | — |
| Radiant | **Radiante** | — |
| Slashing | **Cortante** | — |
| Thunder | **Trovejante** | — |

### B) Condições Oficiais (15 da edição 5.5 / 2024)
`Blinded` → **Cego** • `Charmed` → **Enfeitiçado** • `Deafened` → **Surdo** • `Exhaustion` → **Exaustão** • `Frightened` → **Amedrontado** • `Grappled` → **Agarrado** • `Incapacitated` → **Incapacitado** • `Invisible` → **Invisível** • `Paralyzed` → **Paralisado** • `Petrified` → **Petrificado** • `Poisoned` → **Envenenado** • `Prone` → **Caído** • `Restrained` → **Contido** • `Stunned` → **Atordoado** • `Unconscious` → **Inconsciente**

### C) Perícias (18 oficiais)
`Acrobatics` → **Acrobacia** • `Animal Handling` → **Lidar com Animais** • `Arcana` → **Arcanismo** • `Athletics` → **Atletismo** • `Deception` → **Enganação** • `History` → **História** • `Insight` → **Intuição** • `Intimidation` → **Intimidação** • `Investigation` → **Investigação** • `Medicine` → **Medicina** • `Nature` → **Natureza** • `Perception` → **Percepção** • `Performance` → **Atuação** • `Persuasion` → **Persuasão** • `Religion` → **Religião** • `Sleight of Hand` → **Prestidigitação** • `Stealth` → **Furtividade** • `Survival` → **Sobrevivência**

### D) Fórmulas Mecânicas de D&D 2024 (Cobrem >65% dos 4.360 blocos!)

| Padrão em inglês | Ocorrências | Padrão oficial em PT-BR |
| :--- | ---: | :--- |
| `Melee Attack Roll: +X, reach Y ft.` | 861 | **`Jogada de Ataque Corpo a Corpo: +X, alcance Y m.`** |
| `Ranged Attack Roll: +X, range A/B ft.` | 304 | **`Jogada de Ataque à Distância: +X, alcance A/B m.`** |
| `Melee or Ranged Attack Roll:` | 136 | **`Jogada de Ataque Corpo a Corpo ou à Distância:`** |
| `Hit: N (XdY + Z) <type> damage.` | 1.031 | **`Acerto: N (XdY + Z) de dano <tipo>.`** |
| `plus N (XdY) <type> damage` | 376 | **`mais N (XdY) de dano <tipo>`** |
| `DC X Strength/Dexterity/... Saving Throw` | 1.114 | **`Salvaguarda de Força/Destreza/... CD X`** *(ou `TR` — ver Decisões)* |
| `Failure:` / `Success:` / `Failure or Success:` | 748 | **`Falha:` / `Sucesso:` / `Falha ou Sucesso:`** |
| `Half damage only.` / `half as much damage` | 277 | **`Metade do dano apenas.`** / **`metade desse dano`** |
| `At Will:` / `X/Day Each:` / `X/Day:` | 340 | **`À Vontade:` / `X/Dia cada:` / `X/Dia:`** |
| `Recharge 5–6` / `Recharge 4–6` / `Recharge 6` | 154+ | **`Recarga 5–6` / `Recarga 4–6` / `Recarga 6`** |
| `Cone / Cube / Cylinder / Emanation / Line / Sphere` | 376 | **`Cone / Cubo / Cilindro / Emanação / Linha / Esfera`** |
| `Advantage` / `Disadvantage` | 402 | **`Vantagem` / `Desvantagem`** |
| `Temporary Hit Points` | 50 | **`Pontos de Vida Temporários`** |
| `Difficult Terrain` | 45 | **`Terreno Difícil`** |
| `Concentration` | 35 | **`Concentração`** |
| `Bloodied` | — | **`Ensanguentado`** |
| `in Lair` | 9+ | **`no Covil`** |
| `Costs 2 Actions` | 5+ | **`Custa 2 Ações`** |

### E) Conversão Oficial de Medidas (`ft.` → `m`)
Padrão oficial de D&D em Português Brasileiro (`5 ft. = 1,5 m`, 1 quadrado no grid):

| Inglês | PT-BR | Uso no acervo |
| :--- | :--- | ---: |
| `5 ft.` | **1,5 m** | 943x (alcance corpo a corpo) |
| `10 ft.` | **3 m** | 167x |
| `15 ft.` | **4,5 m** | 32x |
| `20 ft.` | **6 m** | 153x |
| `30 ft.` | **9 m** | 726x (deslocamento padrão) |
| `40 ft.` | **12 m** | 254x |
| `50 ft.` | **15 m** | 123x |
| `60 ft.` | **18 m** | 546x (visão no escuro) |
| `80 ft.` | **24 m** | 44x |
| `90 ft.` | **27 m** | 36x |
| `120 ft.` | **36 m** | 254x (visão no escuro superior) |

### F) Deslocamento, Sentidos e Idiomas
- **Deslocamento (`speed`):** `Fly` → **Voo** • `(hover)` → **(pairar)** • `Climb` → **Escalada** • `Swim` → **Natação** • `Burrow` → **Escavação**.
- **Sentidos (`senses`):** `Darkvision` → **Visão no Escuro** • `Blindsight` → **Percepção às Cegas** • `Tremorsense` → **Sentido Sísmico** • `Truesight` → **Visão Verdadeira** • `Passive Perception` → **Percepção Passiva** • `(unimpeded by magical darkness)` → **(não afetada por escuridão mágica)**.
- **Idiomas (`languages`):**
  - *D&D:* `Common` → **Comum** • `None` → **Nenhum** • `All` → **Todos** • `Telepathy` → **Telepatia** • `Abyssal` → **Abissal** • `Infernal` → **Infernal** • `Celestial` → **Celestial** • `Draconic` → **Dracônico** • `Elvish` → **Élfico** • `Dwarvish` → **Anão** • `Giant` → **Gigante** • `Goblin` → **Goblin** • `Gnoll` → **Gnoll** • `Orc` → **Orc** • `Sylvan` → **Silvestre** • `Undercommon` → **Subcomum** • `Primordial` → **Primordial** (`Aquan` → **Aquano**, `Auran` → **Áureo**, `Ignan` → **Ígneo**, `Terran` → **Terrano**) • `Druidic` → **Druídico** • `Common plus X other languages` → **Comum mais X outro(s) idioma(s)**.
  - *WoW (exceção Blizzard BR):* `Orcish` → **Órquico** • `Darnassian` → **Darnassiano** • `Forsaken` → **Renegados** • `Thalassian` → **Talassiano** • `Taur-ahe` → **Taur-ahe** • `Zandali` → **Zandali** • `Eredun` → **Eredun** • `Kalimag` → **Kalimag**.

### G) Top Traços, Ações, Bônus, Reações e Lendárias Mais Frequentes
| Categoria | Inglês → Português Brasileiro |
| :--- | :--- |
| **Traços** | `Magic Resistance` → **Resistência à Magia** (84x) • `Amphibious` → **Anfíbio** (50x) • `Legendary Resistance` → **Resistência Lendária** (50x+) • `Sunlight Sensitivity` → **Sensibilidade à Luz Solar** (21x) • `Siege Monster` → **Monstro de Cerco** (21x) • `Magic Weapons` → **Armas Mágicas** (20x) • `False Appearance` → **Aparência Falsa** (19x) • `Innate Spellcasting` → **Conjuração Inata** (19x) • `Illumination` → **Iluminação** (18x) • `Spider Climb` → **Escalada de Aranha** (17x) • `Demonic Restoration` → **Restauração Demoníaca** (14x) • `Pack Tactics` → **Táticas de Matilha** (13x) • `Amorphous` → **Amorfo** (11x) • `Avoidance` → **Evasão** (11x) • `Web Walker` → **Andarilho da Teia** (10x) |
| **Ações** | `Multiattack` → **Ataques Múltiplos** (469x com OCR!) • `Spellcasting` → **Conjuração** (161x) • `Bite` → **Mordida** (134x) • `Rend` → **Laceração** (84x) • `Claw` → **Garra** (59x com OCR!) • `Slam` → **Pancada** (50x) • `Hooves` → **Cascos** (14x) • `Scimitar` → **Cimitarra** (13x) • `Gore` → **Chifrada** (13x) • `Arcane Burst` → **Explosão Arcana** (12x) • `Javelin` → **Azagaia** (12x) • `Shortsword` → **Espada Curta** (12x) • `Touch` → **Toque** (10x) |
| **Ações Bônus** | `Shape-Shift` → **Mudança de Forma** (21x com OCR!) • `Misty Step` → **Passo Nebuloso** (9x) • `Teleport` → **Teleporte** (7x) • `Divine Aid` → **Auxílio Divino** (7x) • `Nimble Escape` → **Fuga Ágil** (9x com OCR!) • `Shadow Stealth` → **Furtividade nas Sombras** (6x com OCR!) • `Cunning Action` → **Ação Ardilosa** (3x) • `Charge` → **Investida** (3x com OCR!) |
| **Reações** | `Protective Magic` → **Magia Protetora** (18x) • `Parry` → **Aparar** (12x com OCR!) • `Counterspell` → **Contramágica** (6x) • `Uncanny Dodge` → **Esquiva Sobrenatural** (4x) • `Redirect Attack` → **Redirecionar Ataque** (2x) • `Shield` → **Escudo Arcano** (2x) |
| **Lendárias** | `Pounce` → **Bote** (26x) • `Strike` → **Golpe** (6x) • `Frightful Presence` → **Presença Aterradora** (4x) • `Terrifying Presence` → **Presença Aterrorizante** (3x) • `Deathly Teleport` → **Teleporte Mortal** (3x) • `Disrupt Life` → **Perturbar a Vida** (3x) • `Tail Swipe` → **Golpe de Cauda** (2x) • `Thunderclap` → **Estrondo** (2x com OCR!) |

---

## 4. Exemplo Real: Como Ficará uma Ficha Completa (Bulette Corrigido & PT-BR)

**Antes (estado atual no JSON `mm24-bulette` — ficha trocada + OCR + inglês):**
> `Speed: 30 ft., Swim 30 ft.` • `Languages: Bullywug, Common, Sylvan`  
> `Multiattack: The bullywug makes two Bog Staffattacks...`  
> `Bog Staf: Melee Attack Ro/[ +5, reach 5 ft. Hit: 7 (1d8 + 3) Bludgeoning damage...`

**Depois (após Onda 0 + tradução completa PT-BR):**
> **Bulette** *(Monstruosidade Grande, Sem Tendência — CA 17, PV 94, ND 5)*  
> **Deslocamento:** 12 m, Escavação 12 m • **Sentidos:** Visão no Escuro 18 m, Sentido Sísmico 18 m; Percepção Passiva 16  
> **Idiomas:** Nenhum • **Habitat:** Campina, Colina • **Tesouro:** Nenhum  
>
> **Ações**  
> • **Ataques Múltiplos:** O bulette realiza dois ataques de Mordida.  
> • **Mordida:** *Jogada de Ataque Corpo a Corpo:* +7, alcance 1,5 m. *Acerto:* 17 (2d12 + 4) de dano perfurante.  
> • **Salto Mortal** *(Recarga 5–6)*: O bulette salta até 9 m sem provocar Ataques de Oportunidade. *Salvaguarda de Destreza CD 15*, cada criatura em um espaço a até 1,5 m de onde o bulette aterrissar. *Falha:* 19 (3d12) de dano contundente e a criatura fica com a condição **Caído**. *Sucesso:* Metade do dano apenas.

---

## 5. Estratégia Técnica de Implantação (Segura, Leve para GitHub/APK)

Para **não inflar o repositório** (lembrando o limite recente de push no GitHub!) e **não quebrar buscas nem imagens**:

1. **Preservar `id` e arte:** nunca alterar `monster.id` nem `imageAsset` (todos os 119 WebPs + 21 aranhas seguras + 649 vetores compactados continuam ligados 1:1).
2. **Manter busca bilíngue só nos nomes:** adicionar apenas `nameEn` (curto!) em cada ficha para que procurar `"owlbear"` ou `"urso-coruja"`, `"bulette"` ou `"tubarão da terra"` encontre a criatura — sem duplicar as 179.603 palavras em inglês dentro do APK.
3. **Script híbrido em 2 etapas (alta velocidade + alta qualidade):**
   - **Etapa Automática (Python determinístico):** limpa OCR, normaliza espaços/recargas, traduz **100%** dos campos estruturados (`speed`, `senses`, `languages`, `skills`, `vulnerabilities`, `resistances`, `damageImmunities`, `conditionImmunities`, `recharge`), aplica o glossário dos 40 nomes de blocos mais comuns e converte as fórmulas fixas (`Melee Attack Roll`, `Hit:`, `Failure:/Success:`, `ft. → m`). **Não altera nenhum dado numérico (`+X`, `CD`, `XdY`, `PV`, `CA`).**
   - **Etapa Editorial (lote por lote):** traduz todas as frases descritivas, magias oficiais PT-BR, lore e traços exclusivos de cada livro com revisão natural de RPG em `pt-BR`.
4. **Validador Automático Pós-Tradução (QA):** script que verifica em cada um dos 853 monstros:
   - Todos os dados (`\d+d\d+`), bônus (`+\d+`), CDs e PV médios permaneceram **idênticos** ao original!
   - JSON válido e compatível com `Moshi` / `MonsterDto`.
   - Contagem de palavras residuais em inglês (`Melee`, `Hit:`, `Saving Throw`, `The `, `damage`, `ft.`).
   - Compilação (`compile_applet`) + teste Robolectric garantindo carregamento das 853 fichas sem erro!

---

## 6. Cronograma em 6 Ondas (Ordem Prática de Uso em Mesa)

| Onda | Escopo | Volume | Resultado |
| :--- | :--- | :--- | :--- |
| **Onda 0 — Higiene & Realinhamento** | Corrigir as **74 fichas sem ação / trocadas** do `monster_manual_2024.json` (incluindo `Bulette`, `Bugbear Stalker`, `Animated Armor`, `Animated Broom`, `Animated Flying Sword`, `Baboon`, `Archelon`, `Banshee`, `Black Bear`, `Cultist Hierophant`, `Cyclops Sentry`) + varredura OCR (`Gold→Cold`, `Ro/[`, `Multiattock`, `darkvisi0n`, `l/Day`, etc.) | 473 fichas (MM24) + limpeza global | Dados íntegros e confiáveis antes de traduzir |
| **Onda 1 — Dicionário Automático Global** | Traduzir **todos os campos estruturados** (`speed`, `senses`, `languages`, `skills`, resistências, imunidades, vulnerabilidades, condições, `subtype`, `habitat`, `treasure`, `recharge`) + fórmulas fixas (`Melee Attack Roll`, `Hit:`, `Failure:/Success:`, `ft.→m`) + top 40 ações/traços em **todos os 853 monstros de uma vez** | **853 fichas** (~60% do texto mecânico já traduzido instantaneamente!) | Salto imediato em todo o app com risco zero |
| **Onda 2 — Aventuras Prontas de Mesa** | Tradução editorial completa de `Uni`, `Lorwyn`, `Netheril`, `Scions`, `Hellfire` e `Heroes of the Borderlands` | 109 fichas • ~13.184 palavras | Campanhas iniciais **100% em PT-BR** |
| **Onda 3 — Manual dos Monstros 2024 (ND 0–5)** | Tradução editorial completa das criaturas mais comuns em campanha | ~280 fichas • ~42.000 palavras | 80% das mesas cobertas |
| **Onda 4 — Manual dos Monstros 2024 (ND 6+)** | Dragões, liches, demônios, diabos, anjos, ações lendárias e covis | ~193 fichas • ~50.600 palavras | *MM2024* **100% em PT-BR** |
| **Onda 5 — Suplementos Maiores** | `Eberron` (27), `Faerûn` (42), `Arcana Unleashed` + `Deadfall` + `Compendium` (118) e `World of Warcraft` (84 — glossário Blizzard BR) | 271 fichas • ~73.800 palavras | Acervo completo **100% em PT-BR** |
| **Onda 6 — QA Final** | Verificação de fórmulas numéricas, termos residuais EN, busca bilíngue, PDF, `compile_applet` e teste Robolectric | 853 fichas | Pronto para jogar e publicar! |

---

## 7. Três Decisões Rápidas Antes de Começar a Onda 0

1. **Unidades de distância:** usar **Metros (`1,5 m`, `9 m`, `18 m`)** — padrão oficial D&D Brasil — ou manter **Pés (`5 ft.`, `30 ft.`)**?
2. **Dois termos com variação entre 5e (2014) e 5.5 (2024):**
   - `Saving Throw`: **`Salvaguarda`** *(oficial 2024)* ou **`Teste de Resistência`** *(clássico 2014)*?
   - `Cold`: **`Gélido`** *(mais comum na tradução 5.5)* ou **`Frio`** *(clássico 2014)*?
3. **Nomes e textos bilíngues:** substituir os blocos internos diretamente por PT-BR (mantendo **`nameEn`** salvo para busca bilíngue e deixando o GitHub/APK super leve) — ok?
