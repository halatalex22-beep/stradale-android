# Stradale Mobile (Android / Kotlin)

Recriação mobile em **Kotlin + Jetpack Compose** do jogo de gestão de concessionária, negociação e coleção de carros **Stradale** (`stradale.shop`).

## Funcionalidades

- **Vendas (Swipe estilo Tinder + Negociação)**:
  - Arraste os cards de clientes para a direita (**ACEITAR**) ou esquerda (**DISPENSAR**), com selos animados e botão **Voltar** para recuperar clientes dispensados.
  - Indicadores de margem de mercado, risco de calote e compatibilidade com seu estoque.
  - Modal de negociação com slider de preço dinâmico (equilibrando **Lucro potencial** vs. **Chance de fechar**), além dos boosts **IPVA Pago (+15% chance)** e **Super Lucro (1,5× lucro)**.
- **Mercado, Estoque e Coleção**:
  - Catálogo com os 6 carros iniciais (`Audi A3 Sportback 1.6`, `BMW 320i`, `Mini Cooper S Supercharged`, `Volvo C30 T5 R-Design`, `Mercedes-Benz B180`, `VW Golf GTI 1.8T Sapão`), clássicos, esportivos e supercarros lendários — incluindo a **Ferrari Purosangue (2026, 725 cv)** e modelos **Car Pass** (Koenigsegg Jesko Attack, Bugatti Chiron SS, McLaren Senna, Pagani Zonda R).
  - Gerenciamento de **Estoque** com flutuação de avaliação de mercado, envio para **Coleção** e venda rápida (`-20%`).
- **Loja & Equipe**:
  - Gráfico de evolução do **Patrimônio**, contratação de **Funcionários** (renda passiva + bônus de fechamento) e loja de pacotes com **Pistões**.
- **Ranking & Pista de Prêmios**:
  - Ranking geral de concessionárias ordenado por patrimônio e **Desafio de 50 vendas / Pista de Prêmios** (Interlagos & Le Mans) com recompensas de caixa, Pistões e carros bônus.
- **Salvamento Local**:
  - Persistência automática com Jetpack **DataStore** + `kotlinx.serialization`.

## Como gerar ou baixar o APK

### Pelo GitHub Actions (mais rápido)
1. Acesse a aba **Actions** deste repositório no GitHub.
2. Abra a execução mais recente do workflow **Android CI & Debug APK**.
3. Baixe o artefato **`stradale-debug-apk`** e instale o `app-debug.apk` no seu celular Android.

### Localmente com Android Studio / Gradle
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
O APK será gerado em `app/build/outputs/apk/debug/app-debug.apk`.
