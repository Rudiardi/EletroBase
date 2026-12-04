# EletroBase
Aplicativo Android offline de apoio à engenharia elétrica.

## Funcionalidades
- Calculadoras elétricas com memória de cálculo, premissas e alertas.
- Listas suspensas para parâmetros com valores usuais (tensões nominais e tipo de sistema), sempre com "Personalizado" como última opção.
- Entradas personalizadas preservam validação numérica e aceitam vírgula decimal.
- Correntes de transformadores e estimativa de curto-circuito trifásico nos terminais secundários.
- Histórico local de cálculos.

## Build e publicação
Requer JDK 17 e Android SDK compatível com compileSdk 34.
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
O workflow executa testes antes da compilação, publica o APK como artifact e, ao receber uma tag `v*`, anexa o APK a uma GitHub Release. Versão: 0.3.0.

## Limitações técnicas
As listas apresentam valores nominais usuais; confirme sempre placa, projeto e padrão da concessionária. O cálculo de curto-circuito simplificado assume rede primária infinita e não inclui impedâncias a montante, cabos, motores ou conexões. Os resultados não certificam conformidade normativa.
