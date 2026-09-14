# Bibliotecas e Dependencias

## Decisao base

- Kotlin 2.2.x.
- Android Gradle Plugin 8.13.x ou superior compativel.
- Compose BOM.
- Material 3.
- Navigation Compose.
- Hilt no Android app.
- Room.
- DataStore Preferences.
- Coroutines e Flow.
- JUnit.
- Truth.
- Turbine.
- Robolectric.
- AndroidX Test.

Essas bibliotecas ficam aprovadas como base inicial por estarem alinhadas ao VaiVolta.

## Acrescimos previstos

- Kotlinx Serialization para seeds, import/export futuro ou fixtures de teste.

## Fora do escopo

Parser local de ingredientes e necessario. Nenhuma biblioteca especifica de parsing foi escolhida; avaliar a necessidade ao detalhar o contrato. Nao adicionar OCR, PDF, IA, ads ou billing nesta etapa.
Versoes acima sao referencias documentadas, nao uma matriz de compatibilidade verificada. Validar contra o VaiVolta e as ferramentas disponiveis antes do bootstrap.

## Politica de dependencia

Toda dependencia nova precisa justificar:

- problema que resolve;
- camada onde entra;
- impacto em testes;
- impacto em tamanho do app;
- alternativa sem dependencia;
- compatibilidade com a arquitetura Android-only.
