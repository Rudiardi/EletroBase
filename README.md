# EletroBase

Caixa de ferramentas técnica de engenharia elétrica para Android — motor de cálculo offline, resultados rastreáveis e histórico local.

> Ferramenta de apoio à engenharia. Não substitui projeto, inspeção, ensaio ou a responsabilidade técnica de profissional habilitado.

## Status

Etapa 1 (fundação) concluída neste commit: motor de cálculo puro em Kotlin (independente da interface), validações, sistema de unidades, histórico local em JSON e testes JVM no CI. A UI funcional e as calculadoras da Etapa 2 chegam no próximo commit.

## Arquitetura (camadas separadas)

- `core/` — motor puro, sem dependências de Android: modelos tipados (`CalcModels`), validações (`Validators`), unidades (`Units`)
- `data/` — persistência local (`HistoryStore`, `filesDir/history.json`)
- `tools/`, `ui/`, `MainActivity` — camadas seguintes (interface e registro de ferramentas)
- `.github/workflows/build-apk.yml` — CI: testes unitários + APK debug como artifact a cada push na `main`

## Testes

`gradle :app:testDebugUnitTest` — casos de referência verificados manualmente (conversões CV/HP, série AWG, validações de faixa).

## APK via GitHub Actions

1. Push na `main` dispara o workflow **Build APK**.
2. Aba **Actions** → clique no run → artifact `EletroBase-debug-apk` (ZIP com `app-debug.apk`).
3. APK debug: instalável para testes com "fontes desconhecidas"; não serve para loja.
