# EletroBase
Aplicativo Android offline de apoio à engenharia elétrica.

## Etapas implementadas
- Fundação Android em Kotlin e Jetpack Compose.
- Motor de cálculos independente da interface, validações e conversões.
- Histórico local de cálculos.
- Calculadoras: Lei de Ohm; potência monofásica; potência trifásica equilibrada; fator de potência; queda de tensão CA com R/X informados; ocupação de eletroduto com dimensões informadas; verificação preliminar Ib ≤ In ≤ Iz com Iz já corrigida e informada.
- Memória de cálculo com fórmula, premissas, alertas e fonte/limitações.
- GitHub Actions separado para testes e APK.

## Compilar
JDK 17 e Android SDK compatível com compileSdk 34.
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
APK: app/build/outputs/apk/debug/app-debug.apk.

## Limitações técnicas
Não incorpora tabelas normativas de ampacidade, limites de ocupação, curvas de proteção ou dados de fabricantes sem fonte/licença e validação. O usuário informa os parâmetros e deve conferir a referência técnica aplicável. Resultados preliminares não representam certificação nem conformidade integral.

## Próximas etapas
Projetos e agrupamento de cálculos; exportação PDF/CSV; proteção, curto-circuito, transformadores e distribuição; fotovoltaico, aterramento, máquinas e subestações; ferramentas de campo, biblioteca técnica e assistente.