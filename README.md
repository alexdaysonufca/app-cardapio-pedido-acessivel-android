# Casa do Tempero Arretado — App de Pedidos para Restaurante (Android / Kotlin)

![Android](https://img.shields.io/badge/Android-API%2029%2B-3DDC84?style=flat&logo=android&logoColor=white)
![Android Studio](https://img.shields.io/badge/Android%20Studio-IDE-3DDC84?style=flat&logo=androidstudio&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-8.7-02303A?style=flat&logo=gradle&logoColor=white)
![MVVM](https://img.shields.io/badge/MVVM-StateFlow-1976D2?style=flat)
![Room](https://img.shields.io/badge/Room-Offline--First-4285F4?style=flat&logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-2.11.0-48B983?style=flat&logo=square&logoColor=white)
![OkHttp](https://img.shields.io/badge/OkHttp-4.12.0-000000?style=flat)
![Serialization](https://img.shields.io/badge/Serialization-1.7.3-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Coil](https://img.shields.io/badge/Coil-2.7.0-2E7D32?style=flat)
![Material 3](https://img.shields.io/badge/Material-3-757575?style=flat&logo=materialdesign&logoColor=white)
![Testes](https://img.shields.io/badge/Testes-JUnit%20%2B%20Espresso-25A162?style=flat&logo=junit5&logoColor=white)
![Acessibilidade](https://img.shields.io/badge/WCAG%202.1%20AA-eMAG-005A9C?style=flat&logo=w3c&logoColor=white)
![Audiodescrição](https://img.shields.io/badge/Audiodescri%C3%A7%C3%A3o-pt--BR-6A1B9A?style=flat)
[![Release v2.0.0](https://img.shields.io/badge/Release-v2.0.0%20APK-E65100?style=flat&logo=github&logoColor=white)](https://github.com/alexdaysonufca/app-cardapio-pedido-acessivel-android/releases/tag/v2.0.0)
![Licença](https://img.shields.io/badge/License-PolyForm%20Noncommercial%201.0.0-B71C1C?style=flat)

Aplicativo Android desenvolvido em **Kotlin** com foco em **culinária típica do Ceará**, arquitetura **MVVM**, funcionamento **offline-first** (Room + Retrofit) e **acessibilidade** alinhada às diretrizes **WCAG 2.1/2.2 nível AA (W3C)** e **W3C Brasil / eMAG**, incluindo **audiodescrição de imagens em `pt-BR`**.

> **Testar agora no Android (10+):** baixe o `app-debug.apk` diretamente na [**Release v2.0.0**](https://github.com/alexdaysonufca/app-cardapio-pedido-acessivel-android/releases/tag/v2.0.0).

---

## Capturas de Tela

### Fluxo Principal
| Login e Audiodescrição | Cardápio (Todos) | Resumo do Pedido | Histórico da Mesa (Room) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_login.png" width="200" alt="Tela de login da Casa do Tempero Arretado com imagem de capa, botão de audiodescrição e campos de nome e senha da mesa" /> | <img src="docs/screenshots/02_cardapio.png" width="200" alt="Tela do cardápio com filtros por categoria, fotos reais, botão de audiodescrição e controles de quantidade" /> | <img src="docs/screenshots/03_carrinho.png" width="200" alt="Modal de resumo do pedido com itens selecionados, campo de observações, total em reais e botão confirmar pedido" /> | <img src="docs/screenshots/04_meus_pedidos.png" width="200" alt="Modal de histórico de pedidos da mesa salvo localmente no banco Room exibindo código, status, itens e valor total" /> |

### Categorias do Cardápio Cearense
| Entradas | Prato Principal | Bebidas | Sobremesas |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/02a_entradas.png" width="200" alt="Categoria Entradas exibindo Casquinha de Caranguejo Cearense e Tapioca à Moda Cearense com fotos reais" /> | <img src="docs/screenshots/02b_prato_principal.png" width="200" alt="Categoria Prato Principal exibindo Baião de Dois com Carne de Sol e Peixada Cearense com fotos reais" /> | <img src="docs/screenshots/02c_bebidas.png" width="200" alt="Categoria Bebidas exibindo Suco de Cajá Natural e Água de Coco Gelada com fotos reais" /> | <img src="docs/screenshots/02d_sobremesas.png" width="200" alt="Categoria Sobremesas exibindo Cartola Nordestina e Cocada Branca Cremosa com fotos reais" /> |

---

## Funcionalidades

* **Login da Mesa:** validação de nome do cliente (mín. 2 caracteres) e senha da mesa (mín. 4 caracteres), transporte da sessão para o cardápio e atalhos seguros para WhatsApp e Instagram.
* **Cardápio Interativo com Filtros:** 13 pratos típicos do Ceará/Nordeste organizados por categorias (*Todos*, *Entradas*, *Prato Principal*, *Bebidas* e *Sobremesas*) com `ChipGroup` e `RecyclerView` (`ListAdapter` + `DiffUtil`).
* **Imagens Reais (Coil):** carregamento assíncrono de fotos livres (Wikimedia Commons) com cache, `placeholder` e fallback local (`drawable-nodpi/meals1.png`).
* **Carrinho e Confirmação de Pedido:** controles `-` / `+`, barra inferior fixa com contagem de itens e total em BRL (`R$`), modal de resumo com campo de observações e confirmação com código do pedido.
* **Persistência Local (Room) e Histórico de Pedidos:** cardápio em cache local e histórico de pedidos da mesa salvo em SQLite (Room), mantido mesmo após fechar e reabrir o aplicativo.
* **Sincronização Offline-First (Retrofit + OkHttp + Kotlinx Serialization):** tenta sincronizar com a API REST configurada; caso esteja offline ou sem servidor ativo, exibe banner amigável com botão **Tentar novamente** e continua 100% funcional via Room.
* **Acessibilidade e Audiodescrição:**
  * Contraste mínimo **4.5:1** (texto) e **3:1** (componentes de UI, incluindo bordas de chips).
  * Alvos de toque mínimos de **48dp × 48dp** e suporte a aumento de fonte até **200%**.
  * Semântica completa para leitores de tela do Android (**TalkBack**, **Jieshuo**, **Samsung Voice Assistant**) e navegação por teclado compatível com padrões usados em **NVDA** (`accessibilityHeading`, `accessibilityLiveRegion`, `stateDescription`, rótulos contextualizados).
  * **Audiodescrição em áudio (`pt-BR`)** via `TextToSpeech` nativo na imagem de capa e em cada prato do cardápio.

---

## Requisitos de Ambiente

| Item | Versão / Requisito |
| :--- | :--- |
| **Android Studio** | Hedgehog (2023.1.1) ou superior *(compatível com AGP `8.2.2`)* |
| **JDK (Gradle JDK)** | **JDK 17** *(recomendado: `jbr-17` embutido no Android Studio)* |
| **Android SDK** | `compileSdk = 34` / `targetSdk = 34` |
| **Android mínimo** | Android 10 (`minSdk = 29`) |
| **Gradle Wrapper** | `8.7` (baixado automaticamente) |

> Todas as versões de plugins e bibliotecas estão centralizadas no Version Catalog em [`gradle/libs.versions.toml`](gradle/libs.versions.toml).

---

## Stack e Arquitetura

* **Linguagem:** Kotlin `2.0.21` + KSP `2.0.21-1.0.27`
* **Arquitetura:** MVVM (`ViewModel`, `StateFlow`, `Repository`, separação `data/local`, `data/remote`, `model`, `ui`, `util`)
* **UI:** XML + ViewBinding + Material Design 3 + *Edge-to-Edge*
* **Banco de Dados Local:** Room `2.6.1` (SQLite)
* **Rede:** Retrofit `2.11.0`, OkHttp `4.12.0`, Kotlinx Serialization `1.7.3` + `network_security_config.xml` (HTTPS por padrão)
* **Imagens:** Coil `2.7.0` + Vector Drawables
* **Testes:** JUnit 4, `kotlinx-coroutines-test`, Espresso e `espresso-accessibility`

---

## Como Clonar e Rodar

1. Clone o repositório:
   ```bash
   git clone https://github.com/alexdaysonufca/app-cardapio-pedido-acessivel-android.git
   cd app-cardapio-pedido-acessivel-android
   ```
2. Abra a pasta no **Android Studio** e aguarde o **Gradle Sync**.
   * Certifique-se em **File → Settings → Build Tools → Gradle → Gradle JDK** de que está selecionado **jbr-17 (JDK 17)**.
3. Selecione um emulador ou dispositivo físico (Android 10+) e clique em **Run ▶**.
   * **Funciona imediatamente sem servidor:** o app faz fallback automático para o banco local Room com os 13 pratos pré-cadastrados.

### Conectando a uma API REST real (opcional)
Para apontar para o seu próprio backend, altere a constante `API_BASE_URL` em [`app/build.gradle.kts`](app/build.gradle.kts):
```kotlin
buildConfigField(
    "String",
    "API_BASE_URL",
    "\"https://sua-api.com/v1/\""
)
```
Endpoints esperados (`RestaurantApiService.kt`):
* `GET menu` — retorna lista JSON de `ProductDto`
* `POST orders` — recebe `CreateOrderRequestDto` e retorna `OrderResponseDto`

---

## Como Executar os Testes e Análises

Via **Android Studio**:
* **Testes Unitários (24 testes):** clique com o botão direito em `app/src/test/java` → **Run 'All Tests'**.
* **Testes Instrumentados de Acessibilidade:** com um emulador/celular conectado, clique com o botão direito em `AccessibilityInstrumentedTest.kt` → **Run**.

Via **Terminal (Windows PowerShell)**:
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

# Testes unitários
.\gradlew.bat testDebugUnitTest

# Build Debug e Release
.\gradlew.bat assembleDebug assembleRelease

# Análise estática (Android Lint)
.\gradlew.bat lint
```

---

## Créditos das Imagens

As fotografias dos pratos carregadas via URL são provenientes do **Wikimedia Commons** sob licenças livres (Creative Commons / domínio público). Em modo offline, o aplicativo utiliza o recurso local `meals1.png` como fallback.

---

## Autor

**Antonio Alex Dayson Tomaz**
Estudante do curso de Análise e Desenvolvimento de Sistemas — Universidade Federal do Cariri (UFCA) • [GitHub (@alexdaysonufca)](https://github.com/alexdaysonufca)

---

## Licença e Citação

Este projeto é licenciado sob a **PolyForm Noncommercial License 1.0.0** — veja o arquivo [`LICENSE`](LICENSE) para detalhes.

Para citar este software em trabalhos acadêmicos ou pesquisas, utilize os metadados do arquivo [`CITATION.cff`](CITATION.cff) (ou o botão **"Cite this repository"** no GitHub).
