# Plano de Ação — OrderMealsRestaurantVersion1 (Tempero Arretado)

> **Regras de Execução:**
> - Nenhuma etapa será executada automaticamente. Cada etapa só será iniciada após a **autorização explícita do usuário** e concluída com validação antes de avançar para a próxima.
> - **Git atômico:** ao final de cada etapa validada, realizar um **commit Git atômico** contendo exclusivamente as alterações daquela etapa, com mensagem clara e padronizada (Conventional Commits).

---

## Visão Geral das Etapas

| Etapa | Título | Status |
| :--- | :--- | :--- |
| **Etapa 1** | Higienização, Correção de Bugs Críticos e Build | Concluída |
| **Etapa 2** | Modelo de Dados, Arquitetura (MVVM) e Repositório do Cardápio | Pendente de autorização |
| **Etapa 3** | Cardápio Funcional (`RecyclerView`, `Adapter` e Filtros) | Pendente de autorização |
| **Etapa 4** | Fluxo de Login da Mesa e Sessão do Cliente | Pendente de autorização |
| **Etapa 5** | Carrinho de Compras e Fluxo de Pedido | Pendente de autorização |
| **Etapa 6** | UI/UX, Padronização, Testes Automatizados e Configuração | Pendente de autorização |
| **Etapa 7** | Revisão Final e Validação Completa | Pendente de autorização |

---

## Etapa 1 — Higienização, Correção de Bugs Críticos e Build

**Objetivo:** Eliminar erros de compilação, falhas de runtime, problemas básicos de segurança e código morto para deixar o projeto íntegro e compilando sem erros.

### Ações
1. Corrigir `app/src/main/res/values/dimens.xml` (remover `largura_elemento` sem unidade).
2. Corrigir espaços em branco antes de `#` em `red2` e `brown1` no `app/src/main/res/values/colors.xml`.
3. Corrigir `setTextColor(R.color.dark_gray)` em `RestaurantMainMenu.kt` usando `ContextCompat.getColor` / `getColor` e remover `@SuppressLint("ResourceAsColor")`.
4. Corrigir o ícone do WhatsApp (`@drawable/icon_whatsapp`) e o atributo `tools:context=".MainActivity"` em `activity_main.xml`.
5. Ajustar `AndroidManifest.xml` alterando `RestaurantMainMenu` para `android:exported="false"`.
6. Limpar `app/build.gradle.kts` removendo o bloco depreciado/duplicado `viewBinding { enable = true }` e a propriedade `buildToolsVersion`.
7. Remover código morto (`RestaurantMenu.kt`, `activity_restaurant_menu.xml` e o `"Botão 1"` de teste em `activity_restaurant_main_menu.xml`), preservando o conteúdo dos pratos para uso na Etapa 2.
8. Inicializar o repositório Git (caso ainda não exista) e realizar o **commit atômico da Etapa 1** (ex.: `fix(etapa-1): higieniza projeto e corrige bugs criticos de build`).

### Critério de Conclusão
- Projeto compila com sucesso (`assembleDebug`) sem erros de AAPT2 ou Kotlin.
- Commit atômico da Etapa 1 registrado no Git.

---

## Etapa 2 — Modelo de Dados, Arquitetura (MVVM) e Repositório do Cardápio

**Objetivo:** Estruturar a base arquitetural do aplicativo separando dados, regras de negócio e interface.

### Ações
1. Evoluir `model/Product.kt` com:
   - `id: String`
   - `name: String`
   - `description: String`
   - `preparationTimeMinutes: Int`
   - `priceInCents: Int` (ou `BigDecimal`, evitando `String` para permitir cálculos seguros)
   - `category: ProductCategory` (`enum class`: `STARTER`, `MAIN_COURSE`, `DRINKS`, `DESSERTS`)
   - `imageRes: Int`
2. Criar modelos complementares: `CartItem`, `Order` e `TableSession`.
3. Criar `data/MenuRepository.kt` populado com os pratos reais do *Tempero Arretado* (incluindo os rascunhados anteriormente + itens para todas as categorias).
4. Adicionar dependências de Lifecycle/ViewModel (`lifecycle-viewmodel-ktx`, `activity-ktx`) em `app/build.gradle.kts`.
5. Criar `ui/menu/MenuViewModel.kt` usando `StateFlow` para gerenciar a categoria selecionada e a lista filtrada de produtos.
6. Realizar o **commit atômico da Etapa 2** após validação do build (ex.: `feat(etapa-2): estrutura modelos de dominio, repositorio e MenuViewModel`).

### Critério de Conclusão
- Camada de domínio e dados compilando e desacoplada das `Activities`.
- Commit atômico da Etapa 2 registrado no Git.

---

## Etapa 3 — Cardápio Funcional (`RecyclerView`, `Adapter` e Filtros)

**Objetivo:** Tornar a tela de cardápio totalmente funcional, responsiva e com filtragem real de produtos.

### Ações
1. Construir o layout `app/src/main/res/layout/product_item.xml` com Material 3 (`MaterialCardView`, imagem do prato, nome, descrição, tempo de preparo, preço formatado em `R$` e controles de quantidade `-` / `+`).
2. Criar `ui/menu/ProductAdapter.kt` usando `ListAdapter` + `DiffUtil` e `ViewBinding`.
3. Refatorar `activity_restaurant_main_menu.xml`:
   - Remover o `NestedScrollView` ao redor do `RecyclerView`.
   - Configurar o `RecyclerView` com largura/altura responsivas (`0dp` com constraints) e visível.
   - Substituir os botões manuais de categoria por `ChipGroup` (`singleSelection = true`) dentro do `HorizontalScrollView` (ou botões padronizados controlados por uma única função).
4. Refatorar `RestaurantMainMenu.kt`:
   - Eliminar a duplicação de código nos listeners e a variável redundante `clicked`.
   - Inicializar a tela com a categoria **"Todos"** visualmente selecionada.
   - Observar o `MenuViewModel` para atualizar a lista e o título da seção reativamente.
5. Realizar o **commit atômico da Etapa 3** após validação do build (ex.: `feat(etapa-3): implementa cardapio funcional com RecyclerView e filtros`).

### Critério de Conclusão
- Ao abrir o cardápio, todos os pratos são exibidos corretamente; clicar em cada categoria filtra a lista em tempo real com destaque visual consistente.
- Commit atômico da Etapa 3 registrado no Git.

---

## Etapa 4 — Fluxo de Login da Mesa e Sessão do Cliente

**Objetivo:** Garantir entrada validada do cliente e transporte dos dados da mesa para o fluxo de pedido.

### Ações
1. Modernizar `activity_main.xml` com Material 3 (`TextInputLayout`/`TextInputEditText`, `MaterialButton`, `image_Cover` com proporção responsiva em vez de `410dp` fixos).
2. Implementar validação dos campos (`Nome do cliente` e `Senha da mesa`) em `MainActivity.kt`, exibindo mensagens de erro nos campos quando inválidos.
3. Passar os dados da `TableSession` (nome do cliente e mesa) para `RestaurantMainMenu` e exibir um resumo discreto no cabeçalho.
4. Adicionar clique nos contatos (WhatsApp e Instagram) via `Intent` seguro (com tratamento caso o app externo não esteja instalado).
5. Realizar o **commit atômico da Etapa 4** após validação do build (ex.: `feat(etapa-4): adiciona validacao de login da mesa e sessao do cliente`).

### Critério de Conclusão
- Não é possível entrar no cardápio com campos inválidos; os dados informados aparecem corretamente na sessão do cardápio.
- Commit atômico da Etapa 4 registrado no Git.

---

## Etapa 5 — Carrinho de Compras e Fluxo de Pedido

**Objetivo:** Entregar a funcionalidade principal de um aplicativo de pedidos de restaurante.

### Ações
1. Expandir o gerenciamento de estado para incluir o carrinho (adicionar item, incrementar/decrementar quantidade, remover item, calcular total de itens e valor total).
2. Adicionar barra fixa inferior (ou `ExtendedFloatingActionButton`) em `RestaurantMainMenu` mostrando quantidade de itens e total do pedido quando o carrinho não estiver vazio.
3. Criar tela/modal de **Resumo do Pedido** (lista de itens selecionados, edição de quantidade, campo de observações do cliente, total geral e botão **"Confirmar Pedido"**).
4. Exibir confirmação do pedido com resumo e opção de iniciar um novo pedido (limpando o carrinho).
5. Realizar o **commit atômico da Etapa 5** após validação do build (ex.: `feat(etapa-5): implementa carrinho de compras e confirmacao de pedido`).

### Critério de Conclusão
- Usuário consegue montar um pedido completo a partir do cardápio, revisar valores e confirmar o envio sem inconsistências de cálculo.
- Commit atômico da Etapa 5 registrado no Git.

---

## Etapa 6 — UI/UX, Padronização, Testes Automatizados e Configuração

**Objetivo:** Elevar a qualidade técnica, acessibilidade, manutenibilidade e cobertura de testes do projeto.

### Ações
1. Extrair todas as strings hardcoded dos XMLs e arquivos Kotlin para `strings.xml` e padronizar nomenclaturas de IDs/recursos em `snake_case`.
2. Revisar `themes.xml` e `values-night/themes.xml` (cores semânticas, contraste no modo claro/escuro, `contentDescription` e suporte a *edge-to-edge*).
3. Escrever testes unitários (JUnit) cobrindo:
   - Validação de entrada da tela de login.
   - Filtragem de produtos por categoria no `MenuViewModel`.
   - Cálculos de subtotal, total e manipulação de itens no carrinho.
4. Revisar configurações do Gradle (alinhamento de JVM 17, `minSdk`, possibilidade de Version Catalog `libs.versions.toml`).
5. Realizar o **commit atômico da Etapa 6** após validação do build e dos testes (ex.: `test(etapa-6): padroniza UI/recursos e adiciona testes unitarios`).

### Critério de Conclusão
- Todos os testes unitários passando, recursos padronizados e UI consistente em diferentes tamanhos de tela e temas.
- Commit atômico da Etapa 6 registrado no Git.

---

## Etapa 7 — Revisão Final e Validação Completa

**Objetivo:** Auditar todo o projeto após as implementações e garantir prontidão para entrega/evolução.

### Ações
1. Executar build completo (`gradlew assembleDebug`), testes unitários (`gradlew testDebugUnitTest`) e análise estática (`gradlew lint`).
2. Revisar todos os arquivos modificados e criados verificando:
   - Ausência de bugs, crashes ou warnings críticos.
   - Ausência de código morto, strings hardcoded ou recursos quebrados.
   - Conformidade com boas práticas de Kotlin, Android e segurança (`AndroidManifest.xml`).
3. Validar o fluxo ponta a ponta: Login -> Cardápio -> Filtros -> Seleção de Itens -> Carrinho -> Confirmação do Pedido.
4. Atualizar o status de todas as etapas neste plano e emitir o **parecer final de revisão** com eventuais recomendações futuras (ex.: persistência com Room ou integração com API/Firebase).
5. Realizar o **commit atômico da Etapa 7** com eventuais ajustes finais de revisão e atualização do plano (ex.: `chore(etapa-7): conclui revisao final e validacao completa`).

### Critério de Conclusão
- Build verde, testes aprovados, lint limpo de erros críticos, parecer final entregue e histórico Git limpo com commits atômicos por etapa.
