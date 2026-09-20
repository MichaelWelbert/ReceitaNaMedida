# Bibliotecas e Dependencias

Status: revisado para arquitetura IA-first.

## Base Android

- Kotlin 2.2.x.
- Android Gradle Plugin 8.13.x ou superior compativel.
- Compose BOM.
- Material 3.
- Navigation Compose.
- Hilt no Android app.
- DataStore Preferences.
- Room para historico/snapshots se a persistencia relacional continuar justificavel.
- Coroutines e Flow.
- JUnit.
- Truth.
- Turbine.
- Robolectric.
- AndroidX Test.
- Google Mobile Ads SDK (legacy) para App Open, intersticial e banners/MREC.
- Google User Messaging Platform (UMP) para consentimento antes de requisitar anuncios.

## Necessarias Para IA-First

- Kotlinx Serialization para contrato JSON, fixtures e mapeamento do schema.
- Cliente HTTP a definir para chamar o backend, como Ktor Client ou Retrofit/OkHttp.

Escolher cliente HTTP no marco IA-3, avaliando simplicidade, testes, interceptors, timeout e compatibilidade com Hilt.

## Nao Necessarias Como Base

- Biblioteca pesada de parsing local de ingredientes.
- Banco local amplo de medidas/densidades.
- SDK de provedor de IA no APK.
- SDK de OCR/PDF antes do marco multimodal.
- Billing, login e nuvem nesta fase.

## Politica de Dependencia

Toda dependencia nova precisa justificar:

- problema que resolve;
- camada onde entra;
- impacto em testes;
- impacto em tamanho do app;
- alternativa sem dependencia;
- compatibilidade com Android-only;
- risco de expor segredo ou acoplar o app a provedor externo.
