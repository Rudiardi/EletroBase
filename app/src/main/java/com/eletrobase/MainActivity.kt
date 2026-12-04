package com.eletrobase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.core.*
import com.eletrobase.data.CalcRecord
import com.eletrobase.data.HistoryStore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy=Color(0xFF0B1120)
private val Panel=Color(0xFF111827)
private val Variant=Color(0xFF1E293B)
private val Edge=Color(0xFF26334D)
private val Amber=Color(0xFFF59E0B)
private val Cyan=Color(0xFF38BDF8)
private val Ink=Color(0xFFF1F5F9)
private val Muted=Color(0xFF94A3B8)
private val Green=Color(0xFF10B981)
private val Red=Color(0xFFEF4444)
private val Yellow=Color(0xFFFBBF24)

class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        val store=HistoryStore(applicationContext)
        setContent { MaterialTheme(colorScheme=darkColorScheme(primary=Amber,onPrimary=Navy,secondary=Cyan,background=Navy,surface=Panel,surfaceVariant=Variant,onSurface=Ink,onSurfaceVariant=Muted,outline=Edge,error=Red)){ App(store) } }
    }
}

@Composable
private fun App(store:HistoryStore){
    var page by remember { mutableStateOf("Ferramentas") }
    var selected by remember { mutableStateOf<Tool?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val history=remember(refresh){store.load().sortedByDescending{it.timestamp}}
    Scaffold(containerColor=Navy,bottomBar={
        NavigationBar(containerColor=Panel){
            listOf("Ferramentas","Histórico").forEach { label ->
                NavigationBarItem(selected=page==label,onClick={page=label;selected=null},
                    icon={Text(if(label=="Ferramentas") "▦" else "◷",fontSize=20.sp)},label={Text(label)})
            }
        }
    }) { inset ->
        Column(Modifier.fillMaxSize().padding(inset)){
            Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=14.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
                Column {
                    Text("EletroBase",color=Ink,style=MaterialTheme.typography.headlineSmall)
                    Text("ENGENHARIA ELÉTRICA  •  OFFLINE",color=Green,style=MaterialTheme.typography.labelSmall)
                }
                Text("MOTOR "+ENGINE_VERSION,color=Muted,style=MaterialTheme.typography.labelSmall)
            }
            when {
                selected!=null -> Calculator(selected!!,{selected=null}) { tool,raw,out ->
                    val summary=raw.entries.joinToString(" • "){it.key+": "+it.value}
                    val now=System.currentTimeMillis()
                    store.append(CalcRecord(now,now,tool.id,tool.title,summary,out.primaryLabel+": "+out.primaryValue))
                    refresh++
                }
                page=="Ferramentas" -> Home { selected=it }
                else -> History(history){store.clear();refresh++}
            }
        }
    }
}

@Composable
private fun Home(onSelect:(Tool)->Unit){
    var search by remember { mutableStateOf("") }
    val list=ToolCatalog.all.filter{it.title.contains(search,true)||it.subtitle.contains(search,true)||it.group.contains(search,true)}
    Column(Modifier.fillMaxSize()){
        OutlinedTextField(value=search,onValueChange={search=it},modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp),
            label={Text("Buscar cálculo ou ferramenta")},singleLine=true,
            colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Amber,unfocusedBorderColor=Edge))
        Text("FERRAMENTAS DISPONÍVEIS",color=Muted,style=MaterialTheme.typography.labelSmall,modifier=Modifier.padding(start=20.dp,top=16.dp,bottom=8.dp))
        LazyColumn(contentPadding=PaddingValues(horizontal=16.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
            items(list){tool->
                OutlinedCard(onClick={onSelect(tool)},modifier=Modifier.fillMaxWidth(),
                    colors=CardDefaults.outlinedCardColors(containerColor=Panel),border=BorderStroke(1.dp,Edge),shape=MaterialTheme.shapes.small){
                    Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){
                        Surface(color=Variant,shape=MaterialTheme.shapes.small){Text("∑",color=Amber,fontSize=22.sp,modifier=Modifier.padding(12.dp))}
                        Column(Modifier.weight(1f).padding(start=14.dp)){
                            Text(tool.title,color=Ink,style=MaterialTheme.typography.titleMedium)
                            Text(tool.subtitle,color=Muted,style=MaterialTheme.typography.bodySmall)
                            Text(tool.group.uppercase(Locale("pt","BR")),color=Cyan,style=MaterialTheme.typography.labelSmall)
                        }
                        Text("›",color=Amber,fontSize=28.sp)
                    }
                }
            }
            if(list.isEmpty()) item{Text("Nenhuma ferramenta encontrada.",color=Muted,modifier=Modifier.padding(16.dp))}
        }
    }
}

@Composable
private fun Calculator(tool:Tool,onBack:()->Unit,onSave:(Tool,Map<String,String>,CalcOutput)->Unit){
    val values=remember(tool.id){mutableStateMapOf<String,String>().apply{tool.fields.forEach{put(it.key,"")}}}
    val selectedOptions=remember(tool.id){mutableStateMapOf<String,String>()}
    val expandedOptions=remember(tool.id){mutableStateMapOf<String,Boolean>()}
    var result by remember(tool.id){mutableStateOf<CalcOutput?>(null)}
    var error by remember(tool.id){mutableStateOf<String?>(null)}
    var saved by remember(tool.id){mutableStateOf(false)}
    Column(Modifier.fillMaxSize()){
        Row(Modifier.fillMaxWidth().padding(horizontal=12.dp),verticalAlignment=Alignment.CenterVertically){
            TextButton(onClick=onBack){Text("‹ VOLTAR",color=Amber)}
            Text(tool.title,color=Ink,style=MaterialTheme.typography.titleLarge)
        }
        LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(horizontal=16.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            item{
                TechCard("DADOS DE ENTRADA"){
                    tool.fields.forEach{field->
                        if(field.options.isNotEmpty()){
                            val selected=selectedOptions[field.key] ?: ""
                            val custom=selected=="__custom__"
                            val selectedLabel=field.options.firstOrNull{it.value==selected}?.label ?: ""
                            Box(Modifier.fillMaxWidth().padding(top=7.dp)){
                                OutlinedTextField(
                                    value=if(custom) values[field.key] ?: "" else selectedLabel,
                                    onValueChange={if(custom){values[field.key]=it;result=null;error=null;saved=false}},
                                    modifier=Modifier.fillMaxWidth().clickable{expandedOptions[field.key]=true},
                                    readOnly=!custom,label={Text(field.label)},singleLine=true,
                                    suffix={if(field.unit.isNotBlank()) Text(field.unit,color=Cyan,fontFamily=FontFamily.Monospace)},
                                    trailingIcon={TextButton(onClick={expandedOptions[field.key]=true}){Text("▾",color=Cyan)}},
                                    keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),
                                    colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Amber,unfocusedBorderColor=Edge,focusedLabelColor=Amber,cursorColor=Amber))
                                DropdownMenu(expanded=expandedOptions[field.key]==true,onDismissRequest={expandedOptions[field.key]=false}){
                                    field.options.forEach{option->
                                        DropdownMenuItem(text={Text(option.label)},onClick={
                                            selectedOptions[field.key]=option.value;values[field.key]=option.value
                                            expandedOptions[field.key]=false;result=null;error=null;saved=false
                                        })
                                    }
                                    DropdownMenuItem(text={Text("Personalizado",color=Amber)},onClick={
                                        selectedOptions[field.key]="__custom__";values[field.key]=""
                                        expandedOptions[field.key]=false;result=null;error=null;saved=false
                                    })
                                }
                            }
                        }else{
                            OutlinedTextField(value=values[field.key]?: "",onValueChange={values[field.key]=it;result=null;error=null;saved=false},
                                modifier=Modifier.fillMaxWidth().padding(top=7.dp),label={Text(field.label)},
                                suffix={Text(field.unit,color=Cyan,fontFamily=FontFamily.Monospace)},singleLine=true,
                                keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),
                                colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Amber,unfocusedBorderColor=Edge,focusedLabelColor=Amber,cursorColor=Amber))
                        }
                    }
                }
            }
            item{
                Button(onClick={
                    try{result=tool.compute(Inputs(values.toMap()));error=null;saved=false}
                    catch(e:CalcException){result=null;error=e.message?: "Verifique os dados informados."}
                    catch(_:Exception){result=null;error="Não foi possível concluir o cálculo. Revise os valores."}
                },modifier=Modifier.fillMaxWidth().heightIn(min=52.dp),colors=ButtonDefaults.buttonColors(containerColor=Amber,contentColor=Navy)){
                    Text("CALCULAR")
                }
            }
            if(error!=null)item{Text(error!!,color=Red,modifier=Modifier.padding(8.dp))}
            result?.let{out->
                item{
                    TechCard("RESULTADO  •  "+out.verdict.rotulo){
                        Text(out.primaryLabel,color=Muted,style=MaterialTheme.typography.labelMedium)
                        Text(out.primaryValue,color=Ink,fontFamily=FontFamily.Monospace,fontSize=28.sp)
                        out.details.forEach{pair->
                            Row(Modifier.fillMaxWidth().padding(vertical=3.dp),horizontalArrangement=Arrangement.SpaceBetween){
                                Text(pair.first,color=Muted)
                                Text(pair.second,color=Cyan,fontFamily=FontFamily.Monospace)
                            }
                        }
                        out.alerts.forEach{Text("• "+it,color=Yellow,style=MaterialTheme.typography.bodySmall)}
                    }
                }
                item{
                    TechCard("MEMÓRIA DE CÁLCULO"){
                        Text("FÓRMULA",color=Cyan,style=MaterialTheme.typography.labelMedium)
                        Text(out.formula,color=Ink)
                        Spacer(Modifier.height(6.dp))
                        Text("PREMISSAS",color=Cyan,style=MaterialTheme.typography.labelMedium)
                        out.premises.forEach{Text("• "+it,color=Muted,style=MaterialTheme.typography.bodySmall)}
                        Spacer(Modifier.height(6.dp))
                        Text("FONTE E LIMITAÇÕES",color=Cyan,style=MaterialTheme.typography.labelMedium)
                        Text(out.source,color=Muted,style=MaterialTheme.typography.bodySmall)
                    }
                }
                item{
                    OutlinedButton(onClick={onSave(tool,values.toMap(),out);saved=true},modifier=Modifier.fillMaxWidth().heightIn(min=50.dp),border=BorderStroke(1.dp,Amber)){
                        Text(if(saved)"SALVO NO HISTÓRICO" else "SALVAR NO HISTÓRICO",color=Amber)
                    }
                }
            }
        }
    }
}

@Composable
private fun TechCard(title:String,content:@Composable ColumnScope.()->Unit){
    Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Panel),border=BorderStroke(1.dp,Edge),shape=MaterialTheme.shapes.small){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
            Text(title,color=Cyan,style=MaterialTheme.typography.labelMedium)
            content()
        }
    }
}

@Composable
private fun History(records:List<CalcRecord>,onClear:()->Unit){
    Column(Modifier.fillMaxSize()){
        Row(Modifier.fillMaxWidth().padding(horizontal=20.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
            Text("Histórico",color=Ink,style=MaterialTheme.typography.titleLarge)
            if(records.isNotEmpty())TextButton(onClick=onClear){Text("Limpar",color=Red)}
        }
        if(records.isEmpty())Text("Nenhum cálculo salvo ainda.",color=Muted,modifier=Modifier.padding(20.dp))
        else LazyColumn(contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            items(records){record->
                TechCard(record.toolTitle){
                    Text(SimpleDateFormat("dd/MM/yyyy HH:mm",Locale("pt","BR")).format(Date(record.timestamp)),color=Muted,style=MaterialTheme.typography.labelSmall)
                    Text(record.resultSummary,color=Cyan,fontFamily=FontFamily.Monospace)
                    Text(record.inputsSummary,color=Muted,style=MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
