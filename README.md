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
* **Área web e backoffice na app (profissionais da ULSBE):** edição de conteúdos sem programação, perfis de editor e aprovador, histórico de versões e painel de indicadores exportável para Excel.
* **Integrações:** a MyULSBE abre a CUIDAS por ligação direta, sem partilha de dados pessoais (a confirmar com a Informática da ULSBE). O SNS 24 e o 112 são só destinos de encaminhamento; a app não comunica com eles.

## Stack e estrutura do repositório

| Pasta | O que é | Tecnologia |
|---|---|---|
| `app/` | Aplicação Android do utente e do cuidador | Kotlin, Jetpack Compose, Room, Hilt, Firebase Auth (login com Google) |

* O utente entra com a conta Google (Firebase Auth). Na primeira vez é precisa internet; depois a sessão fica guardada e a app abre sem internet. A conta serve só para entrar: medicação, fotografias, tomas e contactos ficam só na base de dados Room do telemóvel.
* A app traz um pacote inicial de conteúdos (`app/app/src/main/assets/conteudo_inicial.json`). Na primeira utilização copia esse pacote para a base de dados Room e funciona sem internet.

## Identidade visual

* Fundo e superfícies `#EDEDED`, destaque e ações `#00A0EA`.
* Texto escuro sobre o azul.
* O vermelho só aparece no 112 e nos botões de apagar.

## Firebase (login com Google, configurar uma vez)

1. Em [console.firebase.google.com](https://console.firebase.google.com) criar um projeto e adicionar uma app Android com o pacote `pt.ipca.cuidas`.
2. Juntar a impressão digital SHA-1 da chave de debug (no Android Studio: Gradle > app > Tasks > android > signingReport).
3. Authentication > Sign-in method: ativar **Google**.
4. Descarregar o `google-services.json` (depois de ativar o Google) e pô-lo em `app/app/google-services.json` (não o pôr num repositório público).

## Arrancar a app Android

1. Abrir a pasta `app/` no Android Studio e esperar pela sincronização do Gradle.
2. Correr num emulador ou telemóvel com Google Play (Android 8.0 ou superior).

### Ecrãs da app

| Ecrã | Requisitos |
|---|---|
| Entrar: entrar ou registar com a conta Google (só na primeira vez, com internet) | RF02, RF28 |
| Boas vindas: privacidade, pergunta se quer leitura em voz alta, tamanho da letra | RF02, RF18 |
| Início: as secções em blocos quadrados iguais | RNF02 |
| Início: próxima toma com "Já tomei" e botão "Mostrar todos os medicamentos" | RF11 |
| A minha medicação: só as tomas de hoje ("Por tomar" e "Já tomei") e os medicamentos sem horário fixo | RF05, RF11 |
| Todos os medicamentos: em curso e terminados, com o botão "Adicionar medicamento" | RF05 |
| Adicionar medicamento: leitura do QR da receita ou escrita à mão, para que serve, horas, data de término, fotografia | RF06, RF19 |
| Lembretes: notificação com som, vibração e luz, botão "Já tomei", param depois da data de término | RF10, RF11 |
| Início: registo dos últimos 7 dias (completo, incompleto ou sem tomas) | RF11 |
| Histórico: "X de Y dias completos" nos últimos 30 dias; cada dia abre a lista dos medicamentos tomados e a hora | RF11 |
| Contactos importantes: médico, farmácia, familiares e serviços de saúde, com chamada direta; o número leva a bandeira e o indicativo do país (🇵🇹 +351 por omissão) | RF15 |
| Aprender: os temas uns por baixo dos outros (escolhe-se um) e artigos com ligações para sites oficiais | RF20 |
| Perguntas do dia a dia: percursos de sim ou não que acabam em casa, SNS 24 ou 112 | RF12 a RF15 |
| Sinais de alerta: cada cartão tem o seu botão de chamada, com o número lido do SQLite | RF17 |
| Dicionário em toda a app: qualquer palavra do dicionário aparece sublinhada e, ao tocar, abre o significado | RF16 |
| Definições: letra, leitura automática, notificações dos lembretes e apagar todos os dados | RF03, RF18 |

A leitura automática vem desligada. A app pergunta na primeira utilização e a escolha pode ser mudada nas Definições. O botão "Ouvir" está sempre no topo de cada ecrã.

### Códigos QR e ligações diretas (RF04, RF06)

| Texto do QR | O que faz |
|---|---|
| `cuidas://artigo/7` | Abre o artigo 7 |
| `cuidas://receita?n=Ramipril&d=1%20comprimido&h=08:00,20:00&p=tensao&f=2026-12-31` | Abre "Adicionar medicamento" já preenchido (`f` é a data de término, opcional) |
| Receita eletrónica do SNS (Base64 + gzip) | Lê cada linha `LRC`: código CNPEM, quantidade, horas e duração a partir da posologia |
| `{"tipo":"receita","medicamentos":[...]}` | Formato JSON, vários medicamentos no mesmo código |
| `cuidas://abrir` | Abre a app (botão na MyULSBE) |

`p` aceita `tensao`, `diabetes`, `coracao`, `colesterol`, `dor`, `estomago`, `sono` e `outro`. Se o formato das receitas mudar, só `utils/LeituraQr.kt` precisa de mudar.

## Organização do código

Arquitetura MVVM em camadas (como nas aulas): **View → ViewModel → Repositório → Room**.

```
app/app/src/main/java/pt/ipca/cuidas/
  MainActivity.kt   @AndroidEntryPoint: Scaffold com a barra de baixo, NavHost e a sealed class Screen (rotas)
  CuidasApp.kt      @HiltAndroidApp
  Helpers.kt        funções de extensão (datas em pt-PT, leitura de JSON)
  di/               AppModule (@Module/@Provides/@Singleton) e o EntryPoint dos lembretes
  models/           data classes (Medicamento, Contacto, Conteudos, RegistoDia, ...)
  data/             ResultWrapper (Loading, Success, Error)
  data/remote/      login com a conta Google (AutenticacaoRepositorio) e estado da internet (Rede)
  data/local/       Room: entidades (@Entity), DAOs (@Dao), CuidasBd (@Database), preferências e pacote inicial
  data/repository/  repositórios injetados nos ViewModels (medicamentos, tomas, contactos, conteúdos, ...)
  lembretes/        alarmes e notificações das tomas
  utils/            fotos, chamadas, sites oficiais, voz e leitura de QR
  ui/theme/         Color.kt, Type.kt, Theme.kt (CuidasTheme)
  ui/components/    componentes reutilizáveis (MyTopBar, BarraNavegacao, Ecra, Botoes, Cartao, Aviso, Texto, Locais, ...)
  ui/<ecrã>/        cada ecrã com XxxView.kt (Compose) e XxxViewModel.kt (@HiltViewModel, XxxViewState + StateFlow):
                    home, medicamentos (+ form), historico, contactos, sinaisalerta, diaadia, aprender,
                    dicionario, definicoes, boasvindas, entrar
```

* **Injeção de dependências (Hilt):** os objetos partilhados são criados no `di/AppModule.kt`. Os ViewModels recebem-nos pelo construtor (`@Inject constructor`) e os ecrãs obtêm-nos com `hiltViewModel()`.
* **Navegação:** barra de baixo com Início, Medicação e Aprender (ecrãs base, sem seta de voltar). Nos outros ecrãs a barra esconde-se e aparece o voltar na barra de topo.
* **Estado:** cada ViewModel expõe um `StateFlow<XxxViewState>` (data class). A lista de contactos usa o `ResultWrapper` (a carregar, com dados ou com erro) e uma `LazyColumn`.
* **Sealed classes:** só a `Screen` e o `ResultWrapper`. O resultado da leitura de um QR é uma data class (`QrLido`) com um enum (`TipoQr`).

## Base de dados local (Room, versão 1)

| Tabela (entidade) | Conteúdo |
|---|---|
| `medicamento` (`MedicamentoEntidade`) | nome, quantidade por toma, para que serve, fotografia, data de início, data de término |
| `horario` (`HorarioEntidade`) | horas de cada medicamento |
| `toma` (`TomaEntidade`) | tomas confirmadas (uma por horário e por dia) |
| `contacto` (`ContactoEntidade`) | contactos importantes; o SNS 24 e o 112 têm chave fixa e não se podem apagar |
| `conteudo` (`ConteudoEntidade`) | cada conteúdo aprovado com a sua versão |

Os DAOs fazem as consultas e os repositórios transformam as entidades nos modelos da app. Ao mudar de SQLite manual para Room, a app deve ser desinstalada antes de a instalar de novo.

## Pontos a confirmar com a ULSBE

* Os conteúdos e os percursos de exemplo.
* O formato do QR das receitas (SPMS).
* A ligação a partir da MyULSBE.

## Documentação

* `Proposta_de_Sistema_Grupo13_CUIDAS.pdf`: proposta de sistema completa, com o problema, os requisitos (RF01 a RF26, RNF01 a RNF14), a validação e as referências.

---

*Esta aplicação não substitui um profissional de saúde.*
