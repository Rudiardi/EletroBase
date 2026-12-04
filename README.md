# EletroBase
Aplicativo Android offline de apoio à engenharia elétrica.

## Funcionalidades
- Lei de Ohm; potência monofásica e trifásica equilibrada; fator de potência.
- Queda de tensão CA com R e X informados.
- Ocupação de eletroduto com dimensões e limite informados.
- Verificação preliminar Ib ≤ In ≤ Iz com Iz corrigida informada.
- Correntes primária/secundária de transformadores monofásicos e trifásicos.
- Estimativa trifásica de curto-circuito nos terminais do transformador usando impedância percentual de placa.
- Histórico local, memória de cálculo, premissas, alertas e pesquisa de ferramentas.
- Ícone do aplicativo baseado na arte fornecida pelo usuário.

## Compilar e testar
Requer JDK 17 e Android SDK compatível com compileSdk 34.
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Limitações de engenharia
A corrente de curto-circuito é uma estimativa no terminal secundário e assume rede primária infinita; não inclui impedância da rede, cabos, motores ou conexões. Para estudos de proteção, dimensionamento e capacidade de interrupção, calcule as impedâncias completas e cenários pertinentes. Não há tabelas normativas ou curvas de fabricantes incorporadas sem fonte/licença e validação. Resultados não representam certificação nem conformidade integral.
