# Respostas para "Solicitar a produção" — Sudoku BR

Antes de colar: troque tudo que está entre [colchetes] pelos números reais que só você tem (Play Console → Teste fechado → Testadores e Estatísticas). Não escreva número que você não confirmou: o Google compara as respostas com o que vê no painel.

Responda em inglês se o formulário estiver em inglês; as duas versões estão abaixo.

---

## 1. Como você recrutou os testadores?

**Português**
```
Reuni os testadores em um grupo do Google (sudoku-br-testadores) ligado à faixa de teste fechado. Divulguei o convite em [grupos de Facebook e WhatsApp, em comunidades de teste de apps no Reddit e entre amigos e familiares que jogam Sudoku]. Cada pessoa recebeu instruções de como entrar no grupo, aceitar o convite e instalar o app. Após a primeira análise do Google, ampliei o recrutamento: reativei os testadores que tinham aceitado mas pouco abriram o app e convidei [N] novas pessoas, em português e inglês, com um pedido claro de jogar com frequência e dar opinião. No fim do período tenho [N] testadores com o convite aceito.
```

**English**
```
I gathered testers in a Google Group (sudoku-br-testadores) linked to the closed testing track. I shared the invitation in [Facebook and WhatsApp groups, app-testing communities on Reddit, and among friends and family who play Sudoku]. Each person received instructions on how to join the group, accept the invitation and install the app. After Google's first review, I widened recruitment: I re-engaged testers who had accepted but opened the app rarely and invited [N] new people, in Portuguese and English, with a clear request to play regularly and give feedback. At the end of the period I have [N] testers with the invitation accepted.
```

## 2. Como os testadores usaram o app e que feedback deram?

**Português**
```
Os testadores jogaram partidas em diferentes tamanhos e níveis ([N] testadores ativos em média, [X] dias de uso por semana, segundo o painel). Recebi feedbacks por [mensagens no grupo e conversas diretas] e os organizei em um registro com mais de 24 itens. Os principais foram:
• Banner de anúncio cobrindo botões de voltar, lápis, borracha e dica no tabuleiro 12x12.
• Textos em inglês em um app em português, em várias telas (vitória, início e tutorial).
• Números das anotações pequenos e com baixo contraste, e ocupando mais que a célula.
• A dica por vídeo não entregava o número depois do anúncio.
• Pouco aproveitamento da largura da tela e da altura disponível.
• O jogo pausado mostrava o tabuleiro, permitindo espiar.
• Contadores de dicas e de segunda chance reiniciavam ao reabrir o jogo.
```

**English**
```
Testers played games on different board sizes and difficulty levels ([N] active testers on average, [X] days of use per week, according to the console). I received feedback through [group messages and direct conversations] and organized it in a log of more than 24 items. The main ones were:
• An ad banner covering the back, pencil, eraser and hint buttons on the 12x12 board.
• English text in a Portuguese app, on several screens (victory, home and tutorial).
• Pencil-note digits that were small, low-contrast and larger than their cell.
• The rewarded-video hint did not deliver the number after the ad.
• Poor use of screen width and available height.
• The paused game still showed the board, letting players peek.
• Hint and second-chance counters reset when reopening a game.
```

## 3. Que mudanças você fez com base no feedback?

**Português**
```
Lancei versões sucessivas no teste fechado (v7 em 17/11 e v8 em 21/11[, e v9 em __/12, se você subir]) corrigindo cada ponto:
• Layout que mede o conteúdo e entra em modo compacto, mais rolagem, de modo que o banner nunca cobre os botões; informações da partida movidas para a barra superior, ganhando altura.
• App em português do Brasil de fábrica em qualquer celular, tutorial "Como jogar" completo e textos revisados; espanhol adicionado.
• Anotações maiores, em negrito, cada número dentro do seu quadrinho na célula e com destaque dos números iguais ao selecionado.
• Dica corrigida: o jogador assiste ao vídeo, a dica fica pronta e, ao tocar numa célula, o número certo aparece. Limite de 3 dicas por partida.
• Tabuleiro mais largo, margens menores e teclado e botões sempre visíveis, inclusive no 12x12.
• Pausa que esconde o tabuleiro.
• Contadores de dicas e de segunda chance salvos junto com a partida.
• Sistema de pontos (VP) e níveis, tela inicial e estatísticas redesenhadas.
Cada correção foi validada em testes automatizados (mais de 250 testes) e em um APK de teste antes de ir ao Alpha.
```

**English**
```
I released successive versions on the closed track (v7 on 17 Nov and v8 on 21 Nov[, and v9 on __ Dec, if you upload it]) fixing each point:
• A layout that measures its content and switches to a compact mode, plus scrolling, so the banner never covers the buttons; match info moved to the top bar to gain height.
• The app is in Brazilian Portuguese out of the box on any phone, with a full "How to play" tutorial and revised texts; Spanish added.
• Larger, bold pencil notes, each digit inside its own slot in the cell, and highlighting of digits equal to the selected one.
• Hint fixed: the player watches the video, the hint is loaded and, on tapping a cell, the correct number appears. Limit of 3 hints per game.
• A wider board, smaller margins, and keyboard and buttons always visible, including on 12x12.
• A pause that hides the board.
• Hint and second-chance counters saved together with the game.
• A points (VP) and levels system, redesigned home and statistics screens.
Each fix was validated with automated tests (more than 250 tests) and a test APK before going to Alpha.
```

## 4. Quem é o público do app e que valor ele entrega?

**Português**
```
O Sudoku BR é um jogo de lógica gratuito, em português, para adultos que gostam de quebra-cabeças. Tem tabuleiros 9x9, 6x6 e 12x12, quatro níveis de dificuldade, tutorial, estatísticas e um sistema de pontos e níveis para dar motivo de voltar. Funciona offline, sem cadastro e sem coletar dados pessoais além do que o AdMob e o Google Play exigem. Há poucos jogos de Sudoku bem feitos em português do Brasil.
```

**English**
```
Sudoku BR is a free logic game, in Portuguese, for adults who enjoy puzzles. It has 9x9, 6x6 and 12x12 boards, four difficulty levels, a tutorial, statistics, and a points and levels system to give players a reason to return. It works offline, with no sign-up and no personal data collected beyond what AdMob and Google Play require. There are few well-made Sudoku games in Brazilian Portuguese.
```

## 5. Por que o app está pronto para produção?

**Português**
```
Os problemas relatados pelos testadores foram corrigidos e verificados nas versões seguintes. O app roda estável nas versões do teste fechado, sem [travamentos/ANRs relevantes no Android vitals — confirme no painel]. A monetização (AdMob com consentimento UMP e assinatura opcional para remover anúncios) está implementada, e a política de privacidade, a declaração de segurança dos dados e a classificação de conteúdo estão preenchidas. Pretendo acompanhar avaliações e relatórios de falhas após o lançamento e publicar atualizações regulares.
```

**English**
```
The problems reported by testers were fixed and verified in later versions. The app runs stably in the closed-test versions, with no [significant crashes/ANRs in Android vitals — confirm in the console]. Monetization (AdMob with UMP consent and an optional subscription that removes ads) is implemented, and the privacy policy, data-safety declaration and content rating are filled in. I plan to monitor reviews and crash reports after launch and release regular updates.
```

## 6. O que você vai melhorar depois do lançamento?

**Português**
```
Vou acompanhar o Android vitals e as avaliações, responder aos jogadores e priorizar correções. Planejo desafios diários e uma sequência de dias jogados para aumentar o engajamento, além de melhorias de desempenho de abertura (baseline profile).
```

**English**
```
I'll watch Android vitals and reviews, reply to players and prioritize fixes. I plan to add daily challenges and a streak of days played to increase engagement, plus startup-performance improvements (baseline profile).
```

---

## Antes de enviar, confira
- [ ] O número de testadores com convite aceito é **12 ou mais** hoje (Teste fechado → Alpha → Testadores).
- [ ] Os números entre [colchetes] são os do painel, não estimativas.
- [ ] Tudo que está dito aqui realmente aconteceu. Se algo não aconteceu (por exemplo, a v9 ou o Reddit), tire a frase.
- [ ] A política de privacidade, a segurança dos dados e a classificação de conteúdo estão preenchidas no Console.
