package com.eletrobase.core

/**
 * Catálogo comercial inicial do EletroBase.
 *
 * Os itens representam referências de mercado fornecidas para o projeto,
 * não limites normativos nem indicação automática de dimensionamento.
 * Dados que dependem de fabricante, placa, classe de tensão ou norma aplicável
 * devem ser confirmados antes do uso em projeto.
 */
data class CatalogGroup(
    val id: String,
    val title: String,
    val unit: String,
    val values: List<CatalogValue>,
    val note: String = ""
)

data class CatalogValue(
    val value: String,
    val label: String = value,
    val metadata: String = ""
)

object CommercialCatalog {
    private fun values(raw: String): List<CatalogValue> =
        raw.split("|").filter { it.isNotBlank() }.map { CatalogValue(it) }

    val groups: List<CatalogGroup> = listOf(
        CatalogGroup("voltage_dc", "Tensões CC", "V", values("12|24|48|110|125|220|400|600|800|1000|1500"), "Classes de aplicação distintas; confirmar polaridade, isolamento e sistema."),
        CatalogGroup("voltage_ac_bt", "Tensões CA BT", "V", values("110|115|120|127|208|220|230|240|254|380|400|440|480|660|690|1000"), "Não pressupõe combinação fase-neutro/fase-fase nem disponibilidade local."),
        CatalogGroup("voltage_mt", "Tensões MT", "kV", values("2,3|3,3|4,16|6,6|11,4|11,9|13,2|13,8|22|23,1|24,2|25|34,5|36,2")),
        CatalogGroup("voltage_at", "Tensões AT", "kV", values("69|88|138|230|345|500|765")),
        CatalogGroup("cable_metric", "Seções métricas de condutores", "mm²", values("0,5|0,75|1,0|1,5|2,5|4|6|10|16|25|35|50|70|95|120|150|185|240|300|400|500|630|800|1000"), "A seção disponível não determina, sozinha, a capacidade de condução."),
        CatalogGroup("cable_awg", "Bitolas AWG", "AWG", values("18|16|14|12|10|8|6|4|2|1|1/0|2/0|3/0|4/0")),
        CatalogGroup("cable_kcmil", "Bitolas kcmil/MCM", "kcmil", values("250|300|336,4|350|397,5|400|477|500|556,5|600|636|750|795|954|1000")),
        CatalogGroup("aac", "Condutores CA/AAC", "", listOf(
            CatalogValue("4 AWG","4 AWG — Rose"), CatalogValue("2 AWG","2 AWG — Iris"),
            CatalogValue("1/0 AWG","1/0 AWG — Poppy"), CatalogValue("2/0 AWG","2/0 AWG — Aster"),
            CatalogValue("3/0 AWG","3/0 AWG — Phlox"), CatalogValue("4/0 AWG","4/0 AWG — Oxlip"),
            CatalogValue("266,8 kcmil","266,8 kcmil — Daisy"), CatalogValue("336,4 kcmil","336,4 kcmil — Tulip")
        )),
        CatalogGroup("acsr", "Condutores CAA/ACSR", "", listOf(
            CatalogValue("4 AWG","4 AWG — Swan"), CatalogValue("2 AWG","2 AWG — Sparrow"),
            CatalogValue("1/0 AWG","1/0 AWG — Raven"), CatalogValue("2/0 AWG","2/0 AWG — Quail"),
            CatalogValue("3/0 AWG","3/0 AWG — Pigeon"), CatalogValue("4/0 AWG","4/0 AWG — Penguin"),
            CatalogValue("266,8 kcmil","266,8 kcmil — Partridge"), CatalogValue("336,4 kcmil","336,4 kcmil — Linnet")
        )),
        CatalogGroup("multiplexed", "Cabos multiplexados BT", "mm²", values("10|16|25|35|50|70|95|120"), "Configurações típicas: 1×1+1, 2×1+1 e 3×1+1; validar catálogo."),
        CatalogGroup("insulation_bt", "Classes de isolação BT", "", values("450/750 V|0,6/1 kV")),
        CatalogGroup("insulation_mt", "Classes de isolação MT", "", values("3,6/6 kV|6/10 kV|8,7/15 kV|12/20 kV|15/25 kV|20/35 kV")),
        CatalogGroup("conduit_pvc", "Eletrodutos PVC/PEAD — DN", "mm", values("16|20|25|32|40|50|60|75|85|110"), "DN não equivale ao diâmetro interno útil."),
        CatalogGroup("duct_pead", "Dutos PEAD subterrâneos", "mm", values("40|50|63|75|90|100|110|125|140|160|200"), "Confirmar diâmetro interno e classe do duto."),
        CatalogGroup("conduit_metal", "Eletrodutos metálicos", "pol", listOf("1/2|15 mm","3/4|20 mm","1|25 mm","1.1/4|32 mm","1.1/2|40 mm","2|50 mm","2.1/2|65 mm","3|80 mm","4|100 mm","5|125 mm","6|150 mm").map { val p=it.split("|"); CatalogValue(p[0], "${p[0]} — ${p[1]}") }),
        CatalogGroup("cable_tray_width", "Eletrocalhas — larguras", "mm", values("50|75|100|150|200|250|300|400|500|600")),
        CatalogGroup("cable_tray_height", "Eletrocalhas — alturas", "mm", values("25|50|75|100")),
        CatalogGroup("profiled", "Perfilados", "mm", values("38×38|38×76"), "Espessuras citadas: #14, #16, #18 e #20."),
        CatalogGroup("mcb_current", "Minidisjuntores — correntes", "A", values("2|4|6|10|13|16|20|25|32|40|50|63|70|80|100|125")),
        CatalogGroup("mccb_current", "Disjuntores caixa moldada — correntes", "A", values("16|20|25|32|40|50|63|80|100|125|160|200|225|250|315|350|400|500|630|800|1000|1250|1600")),
        CatalogGroup("acb_current", "Disjuntores caixa aberta — correntes", "A", values("800|1000|1250|1600|2000|2500|3200|4000|5000|6300")),
        CatalogGroup("breaker_poles", "Polos de disjuntores", "", values("1P|2P|3P|4P")),
        CatalogGroup("breaker_curves", "Curvas de disparo", "", values("B|C|D|K|Z"), "Faixas de disparo dependem da norma e da linha do fabricante."),
        CatalogGroup("mcb_icu", "Capacidade de interrupção MCB", "kA", values("3|4,5|6|10|15|25")),
        CatalogGroup("mccb_icu", "Capacidade de interrupção MCCB", "kA", values("15|18|25|35|36|50|65|70|85|100")),
        CatalogGroup("rcd_current", "DR/IDR — correntes nominais", "A", values("25|40|63|80|100|125")),
        CatalogGroup("rcd_sensitivity", "DR/IDR — sensibilidade", "mA", values("10|30|100|300|500")),
        CatalogGroup("rcd_type", "DR/IDR — tipos", "", values("AC|A|F|B")),
        CatalogGroup("spd_class", "DPS — classes", "", values("Classe I|Classe II|Classe III|Classe I + II")),
        CatalogGroup("spd_uc_ac", "DPS — Uc CA", "V", values("175|275|320|385|420|440")),
        CatalogGroup("spd_uc_dc", "DPS — Uc CC/FV", "V", values("600|1000|1500")),
        CatalogGroup("spd_in", "DPS — corrente nominal In", "kA", values("5|10|15|20|30|40")),
        CatalogGroup("spd_imax", "DPS — corrente máxima Imax", "kA", values("15|20|30|40|45|60|65|80|100")),
        CatalogGroup("spd_iimp", "DPS — corrente de impulso Iimp", "kA", values("12,5|25|50")),
        CatalogGroup("fuse_link_h", "Elos fusíveis tipo H", "", values("1H|2H|3H|5H|8H")),
        CatalogGroup("fuse_link_k", "Elos fusíveis tipo K", "", values("1K|2K|3K|5K|6K|8K|10K|12K|15K|20K|25K|30K|40K|50K|65K|80K|100K|140K|200K")),
        CatalogGroup("fuse_link_t", "Elos fusíveis tipo T", "", values("6T|8T|10T|12T|15T|20T|25T|30T|40T|50T|65T|80T|100T|140T|200T")),
        CatalogGroup("diazed", "Fusíveis Diazed", "A", values("2|4|6|10|16|20|25|35|50|63")),
        CatalogGroup("nh_fuse", "Fusíveis NH", "A", values("16|20|25|32|35|40|50|63|80|100|125|160|200|224|250|300|315|355|400|500|630|800|1000|1250"), "Tamanhos físicos e classes gG/aM devem ser selecionados separadamente."),
        CatalogGroup("transformer_single", "Transformadores monofásicos", "kVA", values("5|10|15|25|37,5|50|75|100")),
        CatalogGroup("transformer_pole", "Transformadores trifásicos aéreos", "kVA", values("15|30|45|75|112,5|150|225|300")),
        CatalogGroup("transformer_power", "Transformadores industriais", "kVA", values("300|500|750|1000|1250|1500|2000|2500|3000|3750|5000")),
        CatalogGroup("transformer_secondary_3ph", "Tensões secundárias trifásicas", "V", values("220/127|380/220|440/254|480/277|690/400")),
        CatalogGroup("transformer_secondary_1ph", "Tensões secundárias monofásicas", "V", values("220/110|240/120|254/127")),
        CatalogGroup("transformer_vector", "Grupos de ligação", "", values("Dyn1|Dyn11|Yyn0|Dd0"), "Grupo vetorial depende do projeto e da placa."),
        CatalogGroup("transformer_impedance", "Impedância percentual de referência", "%", values("3,5|4,0|4,5|5,0|5,5|6,0"), "Faixas por potência são apenas referências preliminares; usar impedância de placa."),
        CatalogGroup("motor_cv", "Potências de motores", "CV", values("0,16|0,25|0,33|0,5|0,75|1|1,5|2|3|4|5|6|7,5|10|12,5|15|20|25|30|40|50|60|75|100|125|150|175|200|250|300|350|400|450|500")),
        CatalogGroup("motor_kw", "Potências IEC de motores", "kW", values("0,12|0,18|0,25|0,37|0,55|0,75|1,1|1,5|2,2|3,0|3,7|4,0|5,5|7,5|9,2|11|15|18,5|22|30|37|45|55|75|90|110|132|150|160|185|200|220|250|260|300|315|355|370")),
        CatalogGroup("motor_poles", "Motores — polos (60 Hz)", "", values("2|4|6|8"), "Velocidades síncronas: 3600, 1800, 1200 e 900 rpm, respectivamente."),
        CatalogGroup("capacitor_cell", "Capacitores — células", "kvar", values("0,5|1|1,5|2|2,5|3|5|7,5|10|12,5|15|20|25|30|40|50")),
        CatalogGroup("capacitor_bank", "Bancos automáticos de capacitores", "kvar", values("15|25|30|45|50|60|75|90|100|120|150|200|250|300")),
        CatalogGroup("ct_secondary", "TC — secundário", "A", values("1|5")),
        CatalogGroup("ct_primary", "TC — primário", "A", values("5|10|15|20|25|30|40|50|60|75|80|100|120|150|200|250|300|400|500|600|800|1000|1200|1500|2000|2500|3000|4000|5000")),
        CatalogGroup("pt_secondary", "TP — secundário", "V", values("115|66,4"), "66,4 V é aproximação de 115/√3."),
        CatalogGroup("ground_rod_diameter", "Hastes de aterramento — diâmetros", "pol", values("1/2|5/8|3/4"), "Equivalentes métricos variam conforme construção e fabricante."),
        CatalogGroup("ground_rod_length", "Hastes de aterramento — comprimentos", "m", values("1,50|2,00|2,40|3,00"))
    )

    val breakerCurrentOptions: List<FieldOption> =
        listOf("mcb_current", "mccb_current", "acb_current")
            .flatMap { options(it) }
            .distinctBy { it.value }
            .sortedBy { it.value.toDoubleOrNull() ?: Double.MAX_VALUE }

    val transformerRatingOptions: List<FieldOption> =
        listOf("transformer_single", "transformer_pole", "transformer_power")
            .flatMap { options(it) }
            .distinctBy { it.value }
            .sortedBy { it.value.replace(',', '.').toDoubleOrNull() ?: Double.MAX_VALUE }

    val impedanceOptions: List<FieldOption> = options("transformer_impedance")

    fun group(id: String): CatalogGroup? = groups.firstOrNull { it.id == id }

    fun options(id: String): List<FieldOption> =
        group(id)?.values?.map { FieldOption(it.value, it.label) }.orEmpty()

    private fun voltsFromKv(value: String): String =
        (value.replace(',', '.').toDouble() * 1000.0).toLong().toString()

    val voltageOptions: List<FieldOption> =
        listOf("voltage_dc", "voltage_ac_bt").flatMap { options(it) }.map {
            FieldOption(it.value, "${it.label} V")
        } + listOf("voltage_mt", "voltage_at").flatMap { id ->
            options(id).map { item ->
                FieldOption(voltsFromKv(item.value), "${item.label} kV")
            }
        }
}
