# Plano de Ação v2 — OrderMealsRestaurantVersion1 (Tempero Arretado)

> **Regras de Execução:**
> - Nenhuma etapa será executada automaticamente. Cada etapa só será iniciada após a **autorização explícita do usuário** e concluída com validação antes de avançar para a próxima.
> - **Git atômico:** ao final de cada etapa validada, realizar um **commit Git atômico** contendo exclusivamente as alterações daquela etapa, com mensagem padronizada (Conventional Commits).

---

## Visão Geral das Etapas (v2)

| Etapa | Título | Status |
| :--- | :--- | :--- |
| **Etapa 1** | Version Catalog (`libs.versions.toml`) e Atualização de Gradle/AGP/Kotlin/SDK | Concluída |
| **Etapa 2** | Persistência Local com Room (Cache do Cardápio e Histórico de Pedidos) | Pendente de autorização |
| **Etapa 3** | Integração com Backend Remoto (API REST com Retrofit ou Firebase Firestore) | Pendente de autorização |
| **Etapa 4** | Imagens Reais por Prato (Coil) e Otimização de Ícones (Vector Drawables/WebP) | Pendente de autorização |
| **Etapa 5** | Acessibilidade (WCAG 2.1/2.2 AA — W3C & W3C Brasil / eMAG) | Pendente de autorização |
| **Etapa 6** | Testes Automatizados da v2 (Coroutines, Mappers, Repositórios, ViewModel e Acessibilidade) | Pendente de autorização |
| **Etapa 7** | Revisão Final, ProGuard/R8 e Validação Completa da v2 | Pendente de autorização |

> **Por que esta ordem?** Migrar primeiro para o **Version Catalog** e atualizar Kotlin/AGP/KSP (Etapa 1) evita retrabalho ao introduzir Room, Retrofit/Firebase e Coil nas etapas seguintes, garantindo compatibilidade de plugins e bibliotecas desde o início.

---

## Etapa 1 — Version Catalog (`libs.versions.toml`) e Atualização de Gradle/AGP/Kotlin/SDK

**Objetivo:** Centralizar a gestão de dependências no padrão moderno do Android Studio e atualizar a stack base (Gradle, AGP, Kotlin, KSP e SDK alvo).

### Ações
1. Criar `gradle/libs.versions.toml` organizando `[versions]`, `[libraries]` e `[plugins]`.
2. Migrar `build.gradle.kts` (raiz) e `app/build.gradle.kts` para consumir todos os plugins e dependências via `libs.*`.
3. Atualizar Gradle Wrapper, AGP, Kotlin (compatível com KSP) e bibliotecas AndroidX/Material já presentes no projeto.
4. Atualizar `compileSdk` e `targetSdk` (ex.: API 35, conforme SDK instalado localmente no Android Studio) e verificar compatibilidade de *edge-to-edge*.
5. Validar `gradlew testDebugUnitTest assembleDebug` e realizar o **commit atômico da Etapa 1** (`build(v2-etapa-1): migra para Version Catalog e atualiza dependencias e SDK`).

### Critério de Conclusão
- 100% das dependências gerenciadas por `gradle/libs.versions.toml`, sem versões soltas nos `.gradle.kts`.
- Build e testes unitários existentes passando integralmente.

---

## Etapa 2 — Persistência Local com Room (Cache do Cardápio e Histórico de Pedidos)

**Objetivo:** Garantir funcionamento *offline-first*, persistindo o cardápio em cache local e salvando os pedidos confirmados no dispositivo.

### Ações
1. Adicionar Room (`room-runtime`, `room-ktx`, `room-compiler` via KSP) no `libs.versions.toml` e `app/build.gradle.kts`.
2. Criar entidades em `data/local/entity/`:
   - `ProductEntity` (incluindo campos `imageUrl: String?` e `imageAudioDescription: String` já preparados para as Etapas 4 e 5).
   - `OrderEntity` e `OrderItemEntity` (com relacionamento 1:N e status do pedido: `PENDING`, `SENT`, `CONFIRMED`).
3. Criar DAOs (`ProductDao`, `OrderDao`), `AppDatabase` e mappers (`Entity` <-> `Domain`).
4. Evoluir `MenuRepository` para trabalhar com `Flow<List<Product>>` (lendo do Room com carga inicial automática caso o banco esteja vazio) e criar `OrderRepository` para persistir e listar pedidos da mesa.
5. Adicionar acesso rápido ao **Histórico de Pedidos da Mesa** na tela do cardápio (visualização dos pedidos já enviados na sessão).
6. Validar build e realizar o **commit atômico da Etapa 2** (`feat(v2-etapa-2): adiciona persistencia local com Room e historico de pedidos`).

### Critério de Conclusão
- Cardápio carregado reativamente via Room (`Flow`) e pedidos confirmados permanecem salvos mesmo após fechar e reabrir o app.

---

## Etapa 3 — Integração com Backend Remoto (API REST ou Firebase Firestore)

**Objetivo:** Conectar o aplicativo a uma fonte remota para sincronizar o cardápio e enviar pedidos reais, mantendo o Room como cache local (*offline-first*).

> **Decisão necessária antes de iniciar a Etapa 3:** Escolher a stack de backend desejada:
> - **Opção A (API REST):** Retrofit + OkHttp + Kotlinx Serialization (ou Moshi), ideal se houver/for criado um servidor backend próprio.
> - **Opção B (Firebase):** Cloud Firestore (com `google-services.json`), ideal para backend serverless sem servidor próprio.

### Ações
1. Declarar `<uses-permission android:name="android.permission.INTERNET" />` no `AndroidManifest.xml` e configurar `network_security_config.xml` (HTTPS obrigatório em produção).
2. Adicionar dependências da opção escolhida no `libs.versions.toml` e implementar `RemoteMenuDataSource` e `RemoteOrderDataSource` + DTOs e mappers.
3. Integrar sincronização *offline-first* no `MenuRepository` e `OrderRepository`:
   - Busca remota atualiza o cache do Room; em caso de falha de rede, o app continua operando com o cache local e exibe aviso amigável.
   - Envio de pedido grava localmente e sincroniza com o backend, atualizando o status (`PENDING` -> `SENT`).
4. Evoluir `MenuUiState` para suportar estados de carregamento e erro (`isLoading`, `errorMessage`, botão de tentar novamente / *pull-to-refresh*).
5. Validar build e realizar o **commit atômico da Etapa 3** (`feat(v2-etapa-3): integra sincronizacao remota do cardapio e envio de pedidos`).

### Critério de Conclusão
- Fluxo funcional tanto online quanto offline, com tratamento explícito de carregamento, erro de rede e retentativa.

---

## Etapa 4 — Imagens Reais por Prato (Coil) e Otimização de Recursos Gráficos

**Objetivo:** Substituir o placeholder único `meals1.png` por imagens reais por prato com carregamento assíncrono eficiente e otimizar os ícones do app.

### Ações
1. Adicionar **Coil** (`io.coil-kt:coil`) via `libs.versions.toml`.
2. Atualizar `Product` / `ProductEntity` / catálogo com URLs reais (ou assets específicos por prato) mantendo `fallbackImageRes` para modo offline/erro e `imageAudioDescription` descritivo para cada imagem.
3. Atualizar `ProductAdapter` para carregar imagens com Coil (`load(product.imageUrl)` com `crossfade(true)`, `placeholder`, `error` e cache em memória/disco).
4. Substituir os PNGs sem densidade (`icon_whatsapp.png`, `icon_instagram.png`) por **Vector Drawables** (`ic_whatsapp.xml`, `ic_instagram.xml`) e otimizar `meals1.png` (formato WebP em pasta de densidade apropriada ou fallback leve).
5. Validar visual/build e eliminar os avisos `IconLocation` do Android Lint; realizar o **commit atômico da Etapa 4** (`feat(v2-etapa-4): adiciona carregamento de imagens com Coil e otimiza icones`).

### Critério de Conclusão
- Cada prato exibe sua própria imagem com carregamento fluido, fallback seguro e zero avisos `IconLocation` no Lint.

---

## Etapa 5 — Acessibilidade (WCAG 2.1/2.2 AA — W3C & W3C Brasil / eMAG, Leitores de Tela e Audiodescrição)

**Objetivo:** Adequar o aplicativo às diretrizes internacionais **WCAG 2.1/2.2 nível AA (W3C)** e às recomendações do **W3C Brasil / eMAG** (e Lei Brasileira de Inclusão), garantindo uso pleno com **leitores de tela do Android (TalkBack, Jieshuo, Voice Assistant)**, compatibilidade semântica/teclado alinhada a **leitores de tela como NVDA** e **audiodescrição de imagens**.

### Ações
1. **Perceptível (Contraste, Tipografia e Audiodescrição de Imagens):**
   - Auditar e ajustar contraste de cores para no mínimo **4.5:1** (texto normal) e **3:1** (texto grande e controles de UI) nos modos claro e escuro (ex.: revisar `@color/dark_gray`, `@color/orange1` e contraste de chips/cards).
   - Garantir suporte a **aumento de fonte até 200%** (`sp`, `minHeight` em vez de alturas fixas que cortam texto, `maxLines` seguro e rolagem adequada).
   - **Audiodescrição de imagens:**
     - Elaborar descrições ricas e objetivas (`imageAudioDescription`) para a imagem de capa e para cada prato do cardápio (cores, apresentação, ingredientes visíveis e disposição no prato, seguindo boas práticas de audiodescrição em `pt-BR`).
     - Expor a audiodescrição via `contentDescription` da imagem para leitura automática pelos leitores de tela.
     - Implementar componente de **Audiodescrição em áudio (`AudioDescriptionPlayer` usando `TextToSpeech` nativo do Android em `pt-BR`)** com botão acessível de reproduzir/parar nos cards de pratos e na tela inicial, permitindo ouvir a audiodescrição mesmo sem leitor de tela ativo, com gerenciamento seguro de ciclo de vida (`onPause`/`onDestroy`).
   - Marcar elementos puramente decorativos (divisores, espaçadores) com `importantForAccessibility="no"`.
2. **Operável (Alvos de Toque, Foco e Navegação por Leitores de Tela e Teclado):**
   - Garantir área tocável mínima de **48dp × 48dp** em todos os controles interativos (ajustando os botões `-` e `+` em `product_item.xml` e `cart_item.xml`, atualmente em `40dp`/`36dp`).
   - Garantir árvore de acessibilidade (`AccessibilityNodeInfo`) limpa, papéis semânticos corretos, `stateDescription` explícito nos filtros (`ChipGroup`) e ações customizadas (`AccessibilityActionCompat`) nos cards para leitura fluida em **TalkBack**, **Jieshuo**, **Samsung Voice Assistant** e ambientes compatíveis com **NVDA** (como navegação por teclado físico `Tab`/setas/`Enter`/`Esc`, emuladores/espelhamento acessível ou eventual WebView).
   - Respeitar a preferência do sistema para redução de animações.
3. **Compreensível (Semântica, Cabeçalhos e Feedback Dinâmico):**
   - Marcar títulos de seção com `android:accessibilityHeading="true"` (cabeçalho do cardápio, título da categoria, resumo do pedido).
   - Configurar `android:accessibilityLiveRegion="polite"` / anúncios acessíveis para mudanças dinâmicas (filtro de categoria aplicado, atualização do total do carrinho, mensagens de erro e confirmação do pedido).
   - Garantir rótulos claros, contextualizados (ex.: *"Aumentar quantidade de Acarajé, atual: 1"*) e em português natural (alinhado às diretrizes do W3C Brasil / eMAG).
4. **Robusto e Verificação:**
   - Validar todas as telas com checklist do **Accessibility Scanner**, regras de acessibilidade do Android Lint e roteiro de navegação por leitor de tela + teclado.
   - Validar build e realizar o **commit atômico da Etapa 5** (`feat(v2-etapa-5): adequa acessibilidade WCAG/W3C Brasil, leitores de tela e audiodescricao`).

### Critério de Conclusão
- Zero violações críticas de contraste, alvos de toque (< 48dp), rótulos ausentes ou cortes com fonte ampliada.
- Navegação completa por leitores de tela e teclado do login até a confirmação do pedido, com audiodescrição funcional em `pt-BR` para todas as imagens informativas.

---

## Etapa 6 — Testes Automatizados da v2

**Objetivo:** Garantir confiabilidade da nova camada assíncrona (Coroutines/Flow, Room, sincronização remota, mappers) e das garantias de acessibilidade.

### Ações
1. Adicionar `kotlinx-coroutines-test` (e `turbine` opcionalmente para testes de `StateFlow`/`Flow`) em `libs.versions.toml`.
2. Atualizar `MenuViewModelTest` para cobrir fluxos assíncronos (`Loading`, `Success`, `Error`, `retry`, seleção de categoria e confirmação de pedido).
3. Criar testes unitários para:
   - Mappers (`DTO` <-> `Entity` <-> `Domain`).
   - `MenuRepository` e `OrderRepository` (cenários online com sucesso, falha de rede com fallback para cache e sincronização de pedidos).
4. Configurar checagens automatizadas de acessibilidade (`espresso-accessibility` / `AccessibilityChecks.enable()`) nos testes instrumentados.
5. Validar `gradlew testDebugUnitTest` e realizar o **commit atômico da Etapa 6** (`test(v2-etapa-6): adiciona testes unitarios da v2 e checagens de acessibilidade`).

### Critério de Conclusão
- Suíte completa de testes unitários passando sem flaky tests e testes instrumentados preparados com validação de acessibilidade.

---

## Etapa 7 — Revisão Final, ProGuard/R8 e Validação Completa da v2

**Objetivo:** Auditar qualidade, performance, segurança, acessibilidade e prontidão para release da v2.

### Ações
1. Revisar regras em `app/proguard-rules.pro` (garantir compatibilidade com R8 para DTOs/Retrofit/Firebase, Room e Coil) e validar build de release (`gradlew assembleRelease` ou verificação de shrinker).
2. Executar a bateria completa: `gradlew lint testDebugUnitTest assembleDebug`.
3. Auditar o relatório do Lint (0 erros, zero `UnusedResources`, zero `IconLocation`, zero alertas críticos de acessibilidade, revisão de `Overdraw` e segurança no `AndroidManifest.xml`).
4. Validar o fluxo ponta a ponta (online, offline e com TalkBack/fonte ampliada): Login -> Cardápio com imagens reais -> Filtros -> Carrinho -> Envio de Pedido -> Histórico de Pedidos.
5. Atualizar o status de todas as etapas neste arquivo, realizar o **commit atômico da Etapa 7** (`chore(v2-etapa-7): conclui revisao final e validacao completa da v2`) e emitir o parecer final.

### Critério de Conclusão
- Build verde, todos os testes aprovados, Lint e checklist WCAG/W3C Brasil limpos, histórico Git atômico e parecer final entregue.
