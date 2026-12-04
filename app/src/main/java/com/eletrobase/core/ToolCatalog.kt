package com.eletrobase.core

import kotlin.math.PI
import kotlin.math.sqrt

private fun fmt(v: Double) = String.format(java.util.Locale("pt", "BR"), "%.3f", v)
private fun result(label: String, value: Double, unit: String, formula: String, details: List<Pair<String,String>> = emptyList(), notes: List<String> = emptyList(), verdict: Verdict = Verdict.ANALITICO) =
    CalcOutput(verdict, label, fmt(value) + (if (unit.isBlank()) "" else " " + unit), details, formula, notes, notes.filter { it.startsWith("ALERTA:") }, "Equação fundamental; parâmetros e limites específicos devem ser verificados no projeto e na norma aplicável.")

object ToolCatalog {
    val all = listOf(
        Tool("ohm","Lei de Ohm","Tensão, corrente, resistência e potência","Calculadoras rápidas",
            listOf(FieldSpec("v","Tensão","V"),FieldSpec("i","Corrente","A"))) { x ->
            val v=Validators.positive("Tensão",x.required("v")); val i=Validators.positive("Corrente",x.required("i"))
            result("Resistência",v/i,"Ω","R = V / I; P = V × I",listOf("Potência" to (fmt(v*i)+" W")),listOf("Entradas em valores contínuos e positivos."))
        },
        Tool("single","Potência monofásica","P, Q e S em CA monofásica","Instalações BT e MT",
            listOf(FieldSpec("v","Tensão eficaz","V"),FieldSpec("i","Corrente eficaz","A"),FieldSpec("fp","Fator de potência","0–1"))) { x ->
            val v=Validators.positive("Tensão",x.required("v")); val i=Validators.positive("Corrente",x.required("i")); val fp=Validators.inRange("Fator de potência",x.required("fp"),0.0,1.0)
            val s=v*i; val p=s*fp; val q=s*sqrt(1-fp*fp)
            result("Potência aparente",s,"VA","S = V × I; P = S × fp; Q = S × senφ",listOf("Ativa" to (fmt(p)+" W"),"Reativa" to (fmt(q)+" var")),listOf("Sistema monofásico; valores eficazes.","Fator de potência informado pelo usuário."))
        },
        Tool("three","Potência trifásica","P, Q e S em sistema equilibrado","Instalações BT e MT",
            listOf(FieldSpec("v","Tensão entre fases","V"),FieldSpec("i","Corrente de linha","A"),FieldSpec("fp","Fator de potência","0–1"))) { x ->
            val v=Validators.positive("Tensão",x.required("v")); val i=Validators.positive("Corrente",x.required("i")); val fp=Validators.inRange("Fator de potência",x.required("fp"),0.0,1.0)
            val s=sqrt(3.0)*v*i; val p=s*fp; val q=s*sqrt(1-fp*fp)
            result("Potência aparente",s,"VA","S = √3 × Vlinha × Ilinha; P = S × fp",listOf("Ativa" to (fmt(p)+" W"),"Reativa" to (fmt(q)+" var")),listOf("Sistema trifásico equilibrado; tensão entre fases."))
        },
        Tool("pf","Fator de potência","Calcule fp a partir de P e S","Calculadoras rápidas",
            listOf(FieldSpec("p","Potência ativa","W"),FieldSpec("s","Potência aparente","VA"))) { x ->
            val p=Validators.positive("Potência ativa",x.required("p")); val s=Validators.positive("Potência aparente",x.required("s"))
            if(p>s) throw CalcException("A potência ativa não pode superar a potência aparente.")
            result("Fator de potência",p/s,"","fp = P / S",listOf("Potência reativa" to (fmt(sqrt(s*s-p*p))+" var")))
        },
        Tool("drop","Queda de tensão CA","R e X do cabo devem ser informados","Instalações BT e MT",
            listOf(FieldSpec("sys","Sistema (1 mono; 3 tri)","1 ou 3"),FieldSpec("v","Tensão nominal","V"),FieldSpec("i","Corrente","A"),FieldSpec("l","Comprimento unidirecional","m"),FieldSpec("r","Resistência do cabo","Ω/km"),FieldSpec("x","Reatância do cabo","Ω/km"),FieldSpec("fp","Fator de potência","0–1"))) { x ->
            val sys=x.required("sys"); if(sys!=1.0 && sys!=3.0) throw CalcException("Sistema deve ser 1 (mono) ou 3 (trifásico).")
            val v=Validators.positive("Tensão",x.required("v")); val i=Validators.positive("Corrente",x.required("i")); val l=Validators.positive("Comprimento",x.required("l"))/1000
            val r=Validators.inRange("Resistência",x.required("r"),0.0,Double.MAX_VALUE); val xx=Validators.inRange("Reatância",x.required("x"),0.0,Double.MAX_VALUE); val fp=Validators.inRange("Fator de potência",x.required("fp"),0.0,1.0)
            val drop=(if(sys==1.0) 2.0 else sqrt(3.0))*i*l*(r*fp+xx*sqrt(1-fp*fp))
            result("Queda de tensão",drop,"V","ΔV = k × I × L × (R × fp + X × senφ)",listOf("Queda percentual" to (fmt(drop/v*100)+" %"),"Tensão estimada na carga" to (fmt(v-drop)+" V")),listOf("ALERTA: R e X são fornecidos pelo usuário; identifique a fonte e a temperatura de referência.","ALERTA: resultado preliminar; não substitui verificação normativa completa."),Verdict.ATENCAO)
        },
        Tool("fill","Ocupação de eletroduto","Condutores circulares de mesmo diâmetro","Instalações BT e MT",
            listOf(FieldSpec("n","Quantidade de condutores","un"),FieldSpec("dc","Diâmetro externo do condutor","mm"),FieldSpec("de","Diâmetro interno útil do eletroduto","mm"),FieldSpec("lim","Limite adotado pelo usuário","%"))) { x ->
            val n=Validators.positive("Quantidade",x.required("n")); if(n%1.0!=0.0) throw CalcException("Quantidade deve ser inteira.")
            val dc=Validators.positive("Diâmetro do condutor",x.required("dc")); val de=Validators.positive("Diâmetro interno",x.required("de")); val lim=Validators.inRange("Limite",x.required("lim"),0.01,100.0)
            if(dc>=de) throw CalcException("Diâmetro do condutor deve ser menor que o diâmetro interno.")
            val pct=n*dc*dc/(de*de)*100; val ok=pct<=lim
            result("Ocupação",pct,"%","Ocupação = (Σ áreas externas / área interna útil) × 100",listOf("Área ocupada" to (fmt(n*PI*dc*dc/4)+" mm²"),"Área interna" to (fmt(PI*de*de/4)+" mm²"),"Limite informado" to (fmt(lim)+" %")),listOf("Limite informado pelo usuário; confirme o critério normativo aplicável."),if(ok) Verdict.CONFORME else Verdict.NAO_CONFORME)
        },
        Tool("ampacity","Verificação Ib ≤ In ≤ Iz","Use Iz já corrigida conforme os dados do projeto","Instalações BT e MT",
            listOf(FieldSpec("ib","Corrente de projeto (Ib)","A"),FieldSpec("inn","Corrente nominal da proteção (In)","A"),FieldSpec("iz","Capacidade corrigida do condutor (Iz)","A"))) { x ->
            val ib=Validators.positive("Ib",x.required("ib")); val inn=Validators.positive("In",x.required("inn")); val iz=Validators.positive("Iz",x.required("iz")); val ok=ib<=inn && inn<=iz
            result("Verificação Ib ≤ In ≤ Iz",if(ok)1.0 else 0.0,if(ok)"APROVADO" else "REVISAR","Ib ≤ In ≤ Iz",listOf("Ib" to (fmt(ib)+" A"),"In" to (fmt(inn)+" A"),"Iz" to (fmt(iz)+" A")),listOf("ALERTA: Iz deve ser informado já corrigido por método de instalação, temperatura, agrupamento, isolação e demais fatores aplicáveis.","ALERTA: esta verificação isolada não comprova proteção completa nem conformidade normativa."),if(ok)Verdict.ATENCAO else Verdict.NAO_CONFORME)
        }
    )
}
