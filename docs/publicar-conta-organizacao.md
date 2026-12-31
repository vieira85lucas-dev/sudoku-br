# Publicar o Sudoku BR como app novo na conta da organização

Caminho escolhido: criar um app novo no Play Console da organização, com um nome de pacote novo.
O app antigo (`dev.vieira85lucas.sudokubr`) fica na conta pessoal e não é usado. O app novo usa o pacote `com.vitepiapps.sudokubr`.

Branch com o código pronto: `monetizacao` (inclui tudo da `otimizacao` e os anúncios novos).

## Parte 1 — O que eu faço (depois que você me passar os dados)
1. Trocar o nome do pacote no código.
2. Colocar os IDs do AdMob novos (app e 4 blocos).
3. Gerar o AAB assinado pelo GitHub e te entregar.
4. Atualizar a política de privacidade se o endereço ou o nome mudarem.

## Parte 2 — AdMob (você faz, em admob.google.com)
Crie um app novo e os 4 blocos. Os IDs não são segredo, pode me mandar por aqui.

1. Apps > Adicionar app > Android > "Ainda não publicado". Nome: Sudoku BR.
2. Crie 4 blocos de anúncio nesse app:
   | Formato | Nome sugerido |
   |---|---|
   | Banner | banner_inicio_partida |
   | Intersticial | intersticial_fim_partida |
   | Premiado | premiado_dica |
   | Abertura do app | abertura_app |
3. Me mande: o ID do app (parece `ca-app-pub-XXXX~YYYY`) e os 4 IDs dos blocos (parecem `ca-app-pub-XXXX/YYYY`).
4. Depois que o app estiver publicado na Play, vincule o app do AdMob à Play (App > Configurações do app > Vincular).

## Parte 3 — Play Console da organização (você faz)
1. Criar app: nome "Sudoku BR: Lógica e Pontos", idioma padrão Português (Brasil), tipo Jogo, gratuito.
2. Perfil de pagamentos (comerciante): necessário para a assinatura. Os dados bancários e fiscais você preenche só no site do Google.
3. Painel > Configurar o app:
   - Política de privacidade: o link público (preciso saber qual é, veja abaixo).
   - Acesso ao app: todas as funções liberadas, sem login.
   - Anúncios: sim, o app tem anúncios.
   - Classificação de conteúdo: responda o questionário (jogo de quebra-cabeça, sem violência).
   - Público-alvo: adultos, 18 anos ou mais.
   - Segurança dos dados: IDs de publicidade e interações (AdMob) e compras (Play Billing).
4. Ficha da loja: textos em `docs/textos-da-loja.md`. É obrigatório ter ícone 512x512, imagem de destaque 1024x500 e pelo menos 2 capturas de tela do celular.
5. Assinatura: Monetizar > Produtos > Assinaturas. ID `remove_ads_weekly`, plano base semanal de R$ 9,99, renova sozinha.
6. Conferir o caminho para produção: se o Painel mostrar "Enviar para produção" sem exigir o teste fechado, a conta da organização está liberada. Se pedir teste fechado, me avise antes de seguir.
7. Criar versão (produção ou teste interno), enviar o AAB, aceitar o Play App Signing e enviar para revisão.
8. Antes de publicar, teste interno com a sua conta de licença para comprar a assinatura de teste.

## Informações que preciso de você
- Nome do pacote novo (não muda depois de publicado).
- Os 5 IDs do AdMob.
- O link da política de privacidade (GitHub Pages ou outro).
- Se a conta da organização exige ou não o teste fechado.
