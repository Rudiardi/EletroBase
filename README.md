# EletroBase

Caixa de ferramentas técnica de engenharia elétrica para Android — motor de cálculo offline, resultados rastreáveis e histórico local.

> Ferramenta de apoio à engenharia. Não substitui projeto, inspeção, ensaio ou a responsabilidade técnica de profissional habilitado.

## Status

Etapa 1 (fundação): motor de cálculo Kotlin, validações, conversões de unidades, histórico local em JSON e testes JVM. A interface funcional e as calculadoras da Etapa 2 serão desenvolvidas nas próximas etapas.

## Arquitetura

- `core/` — motor sem dependências de Android: modelos, validações e conversões.
- `data/` — persistência local (`filesDir/history.json`).
- `MainActivity` — ponto de entrada Android e interface inicial.
- `.github/workflows/build-apk.yml` — CI separado para testes e geração do APK.
- `gradle/wrapper/` — versão fixa do Gradle para builds reproduzíveis.

## Requisitos locais

- JDK 17.
- Android SDK com plataformas e ferramentas necessárias ao `compileSdk 34`.

## Testes

```bash
./gradlew :app:testDebugUnitTest
```

## Compilar APK debug

```bash
./gradlew :app:assembleDebug
```

O arquivo gerado fica em `app/build/outputs/apk/debug/app-debug.apk`.

## APK via GitHub Actions

O workflow é acionado em push para branches, pull requests e execução manual. Os testes e a compilação do APK são jobs independentes: uma falha de teste continua deixando o workflow vermelho, mas não impede obter o APK para diagnóstico. O APK é publicado como artifact `EletroBase-debug-apk` quando a compilação termina com sucesso.

APK debug é destinado a testes e não substitui uma versão release assinada para distribuição em loja.
