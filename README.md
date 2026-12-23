# CUIDAS

**Cuidar da Utilização da Informação para Decidir e Agir em Saúde**

Aplicação móvel de literacia em saúde para utentes e cuidadores da ULS Barcelos/Esposende (ULSBE), com foco em pessoas idosas e doentes crónicos.

> Projeto Aplicado · 3.º Ano ESI · 2026/2027
> <br>Escola Superior de Tecnologia do IPCA
> <br>Entidade parceira: ULS Barcelos/Esposende, E.P.E. (ULSBE)

## Equipa

| Nome | N.º |
|---|---|
| Diogo Silva | 31504 |
| Gonçalo Rodrigues | 31507 |
| Rui Barbosa | 31509 |

## O que faz

A CUIDAS ajuda o utilizador a perceber a sua medicação e **confirma essa compreensão** com perguntas simples. Quando o utilizador erra, a aplicação explica de outra forma; se a dúvida persistir, assinala o tema como "ainda não percebi" (só no telemóvel do utilizador) para ser esclarecido na consulta.

### Princípios

1. **Conteúdo clínico fechado e pré-aprovado.** Só mostra informação de fontes oficiais (DGS, SNS 24, INFARMED, Ordem dos Farmacêuticos), revista por profissionais de saúde. Não gera respostas livres nem diagnósticos.
2. **Privacidade por desenho.** O utilizador entra com a conta Google, mas os seus dados ficam só no telemóvel. Os indicadores são sempre anónimos e agregados.

### Funcionalidades

* **App do utilizador:** a minha medicação (dose, horário e para que serve, com texto simples, pictogramas e áudio), inserção por QR da receita ou à mão, lembretes e registo de tomas, perguntas de confirmação, perguntas do dia a dia (terminam sempre em ficar em casa, ligar SNS 24 ou ligar 112), dicionário, sinais de alerta, modo acessível e cuidador, e apagar todos os dados numa só ação.
* **Área profissional dentro da app (profissionais da ULSBE):** edição de conteúdos sem programação, perfis de editor e aprovador, histórico de versões. Painel de indicadores em desenvolvimento.
* **Integrações:** a MyULSBE abre a CUIDAS por ligação direta, sem partilha de dados pessoais (a confirmar com a Informática da ULSBE). O SNS 24 e o 112 são só destinos de encaminhamento; a app não comunica com eles.

## Stack e estrutura do repositório

| Pasta | O que é | Tecnologia |
|---|---|---|
| `app/` | Aplicação Android do utente, do cuidador e dos profissionais | Kotlin, Jetpack Compose, Room, Hilt, Firebase Auth (login com Google) |

Ainda não há backend: tudo fica na base de dados Room do telemóvel e a app funciona sem internet.

## Como o sistema funciona

* O utente entra com a conta Google (Firebase Auth). Na primeira vez é precisa internet; depois a sessão fica guardada e a app abre sem internet. A conta serve só para entrar: medicação, tomas, respostas, dúvidas e contactos ficam só no Room do telemóvel. As fotografias também.
* Na primeira utilização a app copia o pacote inicial `app/app/src/main/assets/conteudo_inicial.json` para o Room.
* Os profissionais da ULSBE entram na área profissional da própria app (Definições > Área profissional). Aí escrevem conteúdos, enviam-nos para aprovação, aprovam ou rejeitam, veem o histórico de versões. O ecrã dos indicadores ainda está por fazer. Quando uma versão é aprovada, passa logo a aparecer na app.
* Os eventos anónimos (tipo, conteúdo e dia) ficam na tabela `evento` e são usados nos indicadores da área profissional.

## Identidade visual

* Fundo e superfícies `#EDEDED`, destaque e ações `#00A0EA`.
* Texto escuro sobre o azul (o branco não chega ao contraste mínimo de 4,5:1).
* Sem gradientes e sem emojis. Ícones simples do Material, todos do mesmo estilo.
* O vermelho só aparece no 112 e nos botões de apagar.

## Firebase (login com Google, configurar uma vez)

1. Em [console.firebase.google.com](https://console.firebase.google.com) criar um projeto e adicionar uma app Android com o pacote `pt.ipca.cuidas`.
2. Juntar a impressão digital SHA-1 da chave de debug (no Android Studio: Gradle > app > Tasks > android > signingReport).
3. Authentication > Sign-in method: ativar **Google**.
4. Descarregar o `google-services.json` (depois de ativar o Google) e pô-lo em `app/app/google-services.json` (não o pôr num repositório público).

## Arrancar a app Android

1. Abrir a pasta `app/` no Android Studio e esperar pela sincronização do Gradle.
2. Correr num emulador ou telemóvel com Google Play (Android 8.0 ou superior).

### Área profissional (backoffice na app)

Na primeira utilização são criadas estas contas de demonstração, todas com a palavra passe `cuidas123`:

* `editor@cuidas.pt` (editor);
* `aprovador@cuidas.pt` (aprovador);
* `admin@cuidas.pt` (os dois perfis).

Há também o **modo debug**, que entra sem palavra passe como «Modo debug», com os dois perfis. Só serve para testes.

* **Conteúdos:** artigos dos módulos, perguntas de compreensão, termos do dicionário, percursos do dia a dia e sinais de alerta (RF21).
* **Ligações oficiais:** cada artigo pode ter até 3 ligações. Só são aceites endereços HTTPS de `gov.pt`, `min-saude.pt`, `dgs.pt` e `infarmed.pt`.
* **Fluxo de aprovação (RF22):** o editor envia para aprovação e outro profissional aprova ou rejeita. Ninguém aprova uma versão escrita por si.
* **Histórico de versões (RF23).** O painel de indicadores (RF24, RF25) está em desenvolvimento.
* **Perguntas ligadas a artigos:** cada pergunta de compreensão pertence a um artigo e aparece no «Ver se percebi» desse artigo.

**Os conteúdos de exemplo têm de ser revistos e aprovados pela ULSBE antes de qualquer uso real.**

### Ecrãs da app

| Ecrã | Requisitos |
|---|---|
| Entrar: entrar ou registar com a conta Google (só na primeira vez, com internet) | RF02, RF28 |
| Boas vindas: privacidade, pergunta se quer leitura em voz alta, tamanho da letra | RF02, RF18 |
| Início: registo dos últimos 7 dias (completo, incompleto ou sem tomas), próxima toma com "Já tomei", botão "Mostrar todos os medicamentos" e as secções em blocos quadrados iguais | RNF02, RF11 |
| A minha medicação: só as tomas de hoje ("Por tomar" e "Já tomei") e os medicamentos sem horário fixo | RF05, RF11 |
| Todos os medicamentos: em curso e terminados, com o botão "Adicionar medicamento" e a quantidade à direita de cada um | RF05 |
| Adicionar medicamento: leitura do QR da receita ou escrita à mão, para que serve, horas, data de término, fotografia | RF06, RF19 |
| Histórico: "X de Y dias completos" nos últimos 30 dias; cada dia abre a lista dos medicamentos tomados e a hora | RF11 |
| Lembretes: notificação com som, vibração e luz, botão "Já tomei", param depois da data de término | RF10, RF11 |
| Ver se percebi (dentro de cada artigo, só com as perguntas desse artigo) e Ainda não percebi | RF07, RF08, RF09 |
| Perguntas do dia a dia: percursos de sim ou não que acabam em casa, SNS 24 ou 112 | RF12 a RF15 |
| Sinais de alerta: cada cartão tem o seu botão de chamada, com o número lido do SQLite | RF17 |
| Contactos importantes: médico, farmácia, familiares e serviços de saúde, com chamada direta; o número leva a bandeira e o indicativo do país (🇵🇹 +351 por omissão) | RF15 |
| Aprender: os temas uns por baixo dos outros (escolhe-se um), artigos com ligações para sites oficiais e o botão "Ver se percebi" | RF20 |
| Dicionário em toda a app: qualquer palavra do dicionário aparece sublinhada e, ao tocar, abre o significado | RF16 |
| Acompanhar (cuidador), só se o utente autorizar | RF19 |
| Definições: letra, leitura automática, cuidador, satisfação, notificações dos lembretes, apagar todos os dados, aceder à área profissional | RF03, RF18 |
| Área profissional (backoffice) no telemóvel: entrar, painel, conteúdos (criar, editar, submeter, retirar, repor), aprovações, tudo guardado no SQLite | RF01, RF21 a RF25 |

A leitura automática vem desligada. A app pergunta na primeira utilização e a escolha pode ser mudada nas Definições. O botão "Ouvir" está sempre no topo de cada ecrã.

### Códigos QR e ligações diretas (RF04, RF06)

| Texto do QR | O que faz |
|---|---|
| `cuidas://artigo/7` | Abre o artigo 7 |
| `cuidas://receita?n=Ramipril&d=1%20comprimido&h=08:00,20:00&p=tensao&f=2026-12-31` | Abre "Adicionar medicamento" já preenchido (`f` é a data de término, opcional) |
| Receita eletrónica do SNS (Base64 + gzip) | Lê cada linha `LRC`: código CNPEM, quantidade, horas e duração a partir da posologia |
| `{"tipo":"receita","medicamentos":[...]}` | Vários medicamentos no mesmo código |
| `cuidas://abrir` | Abre a app (botão na MyULSBE) |

O QR pode ser lido no ecrã "Adicionar medicamento" ou com a câmara do telemóvel. `p` aceita `tensao`, `diabetes`, `coracao`, `colesterol`, `dor`, `estomago`, `sono` e `outro`. Se o formato das receitas mudar, só `utils/LeituraQr.kt` precisa de mudar.

## Organização do código

```
app/app/src/main/java/pt/ipca/cuidas/
  MainActivity.kt   atividade única (@AndroidEntryPoint): Scaffold com a barra de baixo, NavHost com todos os ecrãs
                    e a sealed class Screen (rotas)
  CuidasApp.kt      Application com @HiltAndroidApp (arranca o Hilt)
  di/               AppModule (@Module/@Provides: base de dados, preferências, repositórios) e
                    LembretesEntryPoint (para os BroadcastReceivers irem buscar os mesmos objetos)
  Helpers.kt        funções de extensão (datas em pt-PT, leitura de JSON)
  models/           data classes (Medicamento, Contacto, Conteudos, RegistoDia, ...; backoffice/ para a área profissional)
  data/ResultWrapper.kt  Loading / Success / Error, usado na lista de contactos (LazyColumn)
  data/local/       base de dados Room (CuidasBd), entidades/ (tabelas), dao/ (consultas), dados iniciais,
                    preferências e pacote inicial de conteúdos
  data/remote/      login com a conta Google (AutenticacaoRepositorio) e estado da internet (Rede)
  data/repository/  repositórios usados pelos ViewModels (medicamentos, tomas, conteúdos, indicadores,
                    sessão e regras da área profissional, ...)
  lembretes/        alarmes e notificações das tomas
  utils/            fotos, chamadas, sites oficiais, voz e leitura de QR
  ui/theme/         Color.kt, Type.kt, Theme.kt (CuidasTheme)
  ui/components/    componentes reutilizáveis (MyTopBar, Ecra, Botoes, Cartao, Aviso, Texto, ...)
  ui/<ecrã>/        cada ecrã com XxxView.kt (Compose) e XxxViewModel.kt (XxxViewState + StateFlow):
                    home, medicamentos (+ form), historico, contactos, sinaisalerta, diaadia, aprender,
                    compreensao, dicionario, cuidador, definicoes, boasvindas, entrar, backoffice (+ components)
```

### Medicamentos da receita

A receita do SNS só traz o código CNPEM de cada medicamento, sem o nome. O medicamento fica "Medicamento <código>" e o nome escreve-se no formulário. O código CNPEM fica guardado na coluna `cnpem` da tabela `medicamento` e aparece no formulário.

## Base de dados (SQLite com Room, versão 1)

| Tabela | Conteúdo |
|---|---|
| `medicamento` | nome, quantidade por toma, para que serve, fotografia, data de início, data de término, código CNPEM (quando vem de uma receita) |
| `horario` | horas de cada medicamento |
| `toma` | tomas confirmadas (uma por horário e por dia) |
| `contacto` | contactos importantes; o SNS 24 e o 112 têm chave fixa e não se podem apagar |
| `resposta`, `duvida` | resultados das perguntas e temas "ainda não percebi" |
| `evento` | eventos anónimos, só com o dia, para os indicadores |
| `profissional` | contas da área profissional (só o sal e o resumo SHA-256 da palavra passe) |
| `conteudo` | cada conteúdo, o módulo, a versão publicada e se está ativo |
| `versao_conteudo` | versões de cada conteúdo, com as respostas, os passos e as ligações em JSON |

"Apagar todos os dados" apaga medicamentos, horários, tomas, respostas, dúvidas, eventos e contactos pessoais. Os conteúdos, as contas profissionais e os números oficiais ficam, porque não são pessoais.

## Pontos a confirmar com a ULSBE

* Os conteúdos, as perguntas e os percursos de exemplo.
* O número de tentativas antes de "ainda não percebi" (agora 2, em `ui/compreensao/PerguntasViewModel.kt`).
* O formato do QR das receitas (SPMS).
* A ligação a partir da MyULSBE.

## Documentação

* `Proposta_de_Sistema_Grupo13_CUIDAS.pdf`: proposta de sistema completa, com o problema, os requisitos (RF01 a RF26, RNF01 a RNF14), a validação e as referências.

---

*Esta aplicação não substitui um profissional de saúde.*
