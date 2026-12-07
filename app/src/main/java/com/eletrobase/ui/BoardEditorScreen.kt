package com.eletrobase.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.data.BoardComponent
import com.eletrobase.data.BoardProject
import com.eletrobase.data.BoardProjectStore
import java.util.UUID

private data class BoardPart(
    val id: Long, val type: String, val name: String,
    val rating: String = "", val circuit: String = "", val poles: String = "1P",
    val curve: String = "C", val cable: String = "2,5 mm²",
    val x: Float = 0.08f, val y: Float = 0.22f
)
private val Violet = Color(0xFF7656E8)
private val Indigo = Color(0xFF536DDF)
private val PaleViolet = Color(0xFFF1EDFF)
private val BoardInk = Color(0xFF25233A)
private val BoardMuted = Color(0xFF77758B)

@Composable
fun BoardEditorScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("board_editor", 0) }
    val projectStore = remember { BoardProjectStore(context) }
    var projects by remember { mutableStateOf(projectStore.loadAll()) }
    var currentProjectId by remember { mutableStateOf(projects.firstOrNull()?.id ?: "local-default") }
    var showProjects by remember { mutableStateOf(false) }
    var boardName by remember { mutableStateOf(projects.firstOrNull()?.name ?: "Quadro de distribuição") }
    var nextId by remember { mutableStateOf(1L) }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    val parts = remember {
        mutableStateListOf<BoardPart>().apply {
            projects.firstOrNull()?.components?.forEach { component ->
                add(BoardPart(
                    id = component.id, type = component.type, name = component.name,
                    rating = component.ratedCurrentA?.toString() ?: "",
                    circuit = component.circuitId, poles = "${component.poles}P",
                    curve = component.tripCurve,
                    cable = component.cableSectionMm2?.toString()?.replace('.', ',')?.plus(" mm²") ?: "2,5 mm²",
                    x = component.x, y = component.y
                ))
            }
        }
    }
    nextId = maxOf(nextId, (parts.maxOfOrNull { it.id } ?: 0L) + 1L)
    val selected = parts.firstOrNull { it.id == selectedId }

    fun save() {
        val components = parts.map { p ->
            BoardComponent(
                id = p.id, type = p.type, name = p.name, x = p.x, y = p.y,
                ratedCurrentA = p.rating.replace(',', '.').toDoubleOrNull(),
                circuitId = p.circuit,
                poles = p.poles.filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 4) ?: 1,
                tripCurve = p.curve,
                cableSectionMm2 = p.cable.substringBefore(" ").replace(',', '.').toDoubleOrNull()
            )
        }
        val project = BoardProject(
            id = currentProjectId, name = boardName.ifBlank { "Quadro sem nome" },
            updatedAt = System.currentTimeMillis(), components = components
        )
        projectStore.save(project)
        projects = projectStore.loadAll()
    }

    fun openProject(project: BoardProject) {
        currentProjectId = project.id
        boardName = project.name
        parts.clear()
        parts.addAll(project.components.map { component ->
            BoardPart(
                id = component.id, type = component.type, name = component.name,
                rating = component.ratedCurrentA?.toString() ?: "",
                circuit = component.circuitId, poles = "${component.poles}P",
                curve = component.tripCurve,
                cable = component.cableSectionMm2?.toString()?.replace('.', ',')?.plus(" mm²") ?: "2,5 mm²",
                x = component.x, y = component.y
            )
        })
        nextId = maxOf(nextId, (parts.maxOfOrNull { it.id } ?: 0L) + 1L)
        selectedId = null
    }

    fun updatePart(id: Long, transform: (BoardPart)->BoardPart) {
        val index=parts.indexOfFirst { it.id==id }
        if(index>=0) parts[index]=transform(parts[index])
    }

    fun addPart(type: String) {
        val count = parts.count { it.type == type } + 1
        val p = BoardPart(
            id=nextId, type=type,
            name=when(type) { "DR" -> "Interruptor diferencial"; "DPS" -> "Proteção contra surtos"; "Barramento" -> "Barramento"; "Contator" -> "Contator"; "Relé" -> "Relé térmico"; else -> "Disjuntor " + count },
            rating=when(type) { "DR" -> "63"; "DPS" -> "20"; "Contator" -> "25"; else -> "16" },
            circuit=if(type=="Disjuntor") "C" + count else "",
            x=(0.06f + (parts.size % 4) * 0.19f).coerceAtMost(0.76f),
            y=if(parts.size % 8 < 4) 0.20f else 0.55f
        )
        parts.add(p)
        selectedId = p.id
        nextId += 1L
        save()
    }

    LazyColumn(
        modifier=Modifier.fillMaxSize().background(Color(0xFFF8F8FC)),
        contentPadding=PaddingValues(start=16.dp,end=16.dp,top=12.dp,bottom=20.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Violet)
            ) {
                Row(
                    Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF32256F), Color(0xFF7656E8), Color(0xFF4E67D8)))).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ELETROBASE  /  PROJETOS",color=Color.White.copy(alpha=0.78f),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
                        Text("Montador de quadros",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
                        Text(boardName,color=Color.White.copy(alpha=0.88f),fontSize=12.sp,maxLines=1)
                    }
                    Column(horizontalAlignment=Alignment.End, verticalArrangement=Arrangement.spacedBy(2.dp)) {
                        Button(onClick={save()},shape=RoundedCornerShape(13.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.White,contentColor=Violet)) { Text("Salvar") }
                        TextButton(onClick={showProjects=true},contentPadding=PaddingValues(horizontal=8.dp,vertical=2.dp)) { Text("Projetos · ${projects.size}",color=Color.White,fontSize=11.sp) }
                    }
                }
            }
        }
        item {
            if (showProjects) {
                AlertDialog(
                    onDismissRequest = { showProjects = false },
                    title = { Text("Projetos de quadros") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (projects.isEmpty()) Text("Nenhum projeto salvo.")
                            projects.sortedByDescending { it.updatedAt }.forEach { project ->
                                TextButton(
                                    onClick = { openProject(project); showProjects = false },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.fillMaxWidth()) {
                                        Text(project.name, color = BoardInk, fontWeight = FontWeight.SemiBold)
                                        Text("${project.components.size} componentes • ${project.enclosure.rows} trilhos", color = BoardMuted, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val id = UUID.randomUUID().toString()
                            currentProjectId = id
                            boardName = "Novo quadro"
                            parts.clear()
                            selectedId = null
                            nextId = 1L
                            save()
                            showProjects = false
                        }) { Text("Novo quadro") }
                    },
                    dismissButton = { TextButton(onClick = { showProjects = false }) { Text("Fechar") } }
                )
            }
        }
        item {
            Card(shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value=boardName,onValueChange={boardName=it},modifier=Modifier.fillMaxWidth(),
                        label={Text("Nome do projeto")},singleLine=true,shape=RoundedCornerShape(12.dp))
                    Text(parts.size.toString()+" componentes no quadro",color=BoardInk,fontWeight=FontWeight.SemiBold,fontSize=13.sp)
                    Text("BIBLIOTECA RÁPIDA",color=BoardMuted,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                        listOf("Disjuntor","DR","DPS","Barramento","Contator","Relé").forEach { type ->
                            Surface(onClick={addPart(type)},shape=RoundedCornerShape(13.dp),color=Color(0xFF34343C),shadowElevation=2.dp) {
                                Column(Modifier.width(82.dp).padding(horizontal=8.dp,vertical=11.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
                                    Box(Modifier.width(if(type=="Disjuntor")15.dp else 23.dp).height(34.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFE9ECEB)).border(1.dp,Color(0xFF9EA5A8),RoundedCornerShape(3.dp))) {
                                        Box(Modifier.fillMaxWidth().height(4.dp).align(Alignment.TopCenter).background(Color(0xFFD94848)))
                                        Box(Modifier.fillMaxWidth().height(4.dp).align(Alignment.BottomCenter).background(Color(0xFF9EA5A8)))
                                    }
                                    Text(type,color=Color.White,fontSize=11.sp,fontWeight=FontWeight.SemiBold,maxLines=1)
                                    Text("+ Adicionar",color=Color(0xFFD2C7FF),fontSize=9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("ÁREA DE MONTAGEM",color=Violet,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                    Text("Arraste os componentes para posicioná-los",color=BoardInk,fontSize=16.sp,fontWeight=FontWeight.Bold)
                    BoxWithConstraints(
                        modifier=Modifier.fillMaxWidth().height(440.dp).clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFF3F0E8)).border(1.dp,Color(0xFFD8D2C6),RoundedCornerShape(18.dp))
                    ) {
                        val density=LocalDensity.current
                        val boardWidth=maxWidth-28.dp
                        val boardHeight=maxHeight-28.dp
                        Box(Modifier.fillMaxSize().padding(10.dp).clip(RoundedCornerShape(13.dp))
                            .background(Color(0xFFFAF8F2)).border(1.dp,Color(0xFFD8D4CA),RoundedCornerShape(13.dp))) {
                            Canvas(Modifier.fillMaxSize()) {
                                val step = 12.dp.toPx()
                                val minor = Color(0xFFEAE5D9)
                                var x = 0f
                                while (x < size.width) { drawLine(minor, androidx.compose.ui.geometry.Offset(x,0f), androidx.compose.ui.geometry.Offset(x,size.height), 0.55.dp.toPx()); x += step }
                                var y = 0f
                                while (y < size.height) { drawLine(minor, androidx.compose.ui.geometry.Offset(0f,y), androidx.compose.ui.geometry.Offset(size.width,y), 0.55.dp.toPx()); y += step }
                                val railColor = Color(0xFF9CA3A8)
                                listOf(0.30f,0.70f).forEach { ratio ->
                                    val cy=size.height*ratio
                                    drawLine(Color(0xFF737B80), androidx.compose.ui.geometry.Offset(18.dp.toPx(),cy+4.dp.toPx()), androidx.compose.ui.geometry.Offset(size.width-18.dp.toPx(),cy+4.dp.toPx()), 12.dp.toPx(), cap=androidx.compose.ui.graphics.StrokeCap.Round)
                                    drawLine(railColor, androidx.compose.ui.geometry.Offset(18.dp.toPx(),cy), androidx.compose.ui.geometry.Offset(size.width-18.dp.toPx(),cy), 10.dp.toPx(), cap=androidx.compose.ui.graphics.StrokeCap.Round)
                                    var hole=30.dp.toPx()
                                    while(hole<size.width-28.dp.toPx()){
                                        drawLine(Color(0xFFE4E7E6),androidx.compose.ui.geometry.Offset(hole,cy),androidx.compose.ui.geometry.Offset(hole+8.dp.toPx(),cy),2.dp.toPx(),cap=androidx.compose.ui.graphics.StrokeCap.Round)
                                        hole+=22.dp.toPx()
                                    }
                                }
                            }
                            parts.forEach { part ->
                                val isSelected=part.id==selectedId
                                val deviceWidth=when(part.type) {
                                    "DR","DPS","Contator","Relé" -> 76.dp
                                    "Barramento" -> 88.dp
                                    else -> (48 + ((part.poles.filter{ch->ch.isDigit()}.toIntOrNull() ?: 1)-1)*13).dp
                                }
                                Box(
                                    modifier=Modifier.offset { with(density) { IntOffset((part.x*boardWidth.toPx()).toInt(),(part.y*boardHeight.toPx()).toInt()) } }
                                        .size(width=deviceWidth,height=104.dp)
                                        .shadow(if(isSelected)8.dp else 3.dp,RoundedCornerShape(5.dp))
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(if(isSelected)Color(0xFFFDFBFF) else Color(0xFFF4F5F4))
                                        .border(if(isSelected)2.dp else 1.dp,if(isSelected)Violet else Color(0xFF9EA5A8),RoundedCornerShape(5.dp))
                                        .clickable { selectedId=part.id }
                                        .pointerInput(part.id,boardWidth,boardHeight) {
                                            detectDragGestures(onDragStart={selectedId=part.id},onDrag={change,dragAmount->
                                                change.consume()
                                                val dx=with(density){dragAmount.x.toDp().value}/boardWidth.value
                                                val dy=with(density){dragAmount.y.toDp().value}/boardHeight.value
                                                updatePart(part.id){it.copy(x=(it.x+dx).coerceIn(0f,0.82f),y=(it.y+dy).coerceIn(0f,0.76f))}
                                            },onDragEnd={save()})
                                        }.padding(horizontal=4.dp,vertical=3.dp)
                                ) {
                                    Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.SpaceBetween) {
                                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
                                            repeat(if(deviceWidth>60.dp)2 else 1){ Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF7E8588)).border(1.dp,Color(0xFF4E5558),CircleShape)) }
                                        }
                                        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFD94848)))
                                        Text(part.type.uppercase().take(9),fontSize=8.sp,color=Color(0xFF39444A),fontWeight=FontWeight.ExtraBold,maxLines=1)
                                        Text(part.rating.ifBlank{"—"}+" A",fontSize=11.sp,color=BoardInk,fontWeight=FontWeight.Bold)
                                        Text(part.circuit.ifBlank{part.name.take(8)},fontSize=7.sp,color=BoardMuted,maxLines=1)
                                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly) {
                                            repeat(if(deviceWidth>60.dp)2 else 1){ Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF7E8588)).border(1.dp,Color(0xFF4E5558),CircleShape)) }
                                        }
                                    }
                                }
                            }
                            if(parts.isEmpty()) {
                                Column(Modifier.align(Alignment.Center),horizontalAlignment=Alignment.CenterHorizontally) {
                                    Text("Seu quadro começa aqui",color=BoardInk,fontWeight=FontWeight.SemiBold)
                                    Text("Adicione dispositivos na biblioteca abaixo",color=BoardMuted,fontSize=11.sp)
                                }
                            }
                        }
                    }
                    Text("Toque para selecionar. Segure e arraste para mudar a posição.",color=BoardMuted,fontSize=11.sp)
                }
            }
        }
        item {
            Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(1.dp)) {
                Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("PROPRIEDADES",color=Violet,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                            Text(selected?.name ?: "Selecione um componente",color=BoardInk,fontSize=16.sp,fontWeight=FontWeight.Bold)
                        }
                        if(selected!=null) TextButton(onClick={parts.removeAll{it.id==selected.id};selectedId=null;save()}) { Text("Excluir",color=Color(0xFFCE4966)) }
                    }
                    if(selected==null) {
                        Text("Selecione um elemento no quadro para editar identificação, corrente e circuito.",color=BoardMuted,fontSize=12.sp)
                    } else {
                        OutlinedTextField(value=selected.name,onValueChange={v->updatePart(selected.id){it.copy(name=v)}},modifier=Modifier.fillMaxWidth(),label={Text("Identificação")},singleLine=true,shape=RoundedCornerShape(12.dp))
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value=selected.rating,onValueChange={v->updatePart(selected.id){it.copy(rating=v)}},modifier=Modifier.weight(1f),label={Text("Corrente (A)")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),shape=RoundedCornerShape(12.dp))
                            OutlinedTextField(value=selected.circuit,onValueChange={v->updatePart(selected.id){it.copy(circuit=v)}},modifier=Modifier.weight(1f),label={Text("Circuito")},singleLine=true,shape=RoundedCornerShape(12.dp))
                        }
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value=selected.poles,onValueChange={v->updatePart(selected.id){it.copy(poles=v)}},modifier=Modifier.weight(1f),label={Text("Polos")},singleLine=true,shape=RoundedCornerShape(12.dp))
                            OutlinedTextField(value=selected.curve,onValueChange={v->updatePart(selected.id){it.copy(curve=v)}},modifier=Modifier.weight(1f),label={Text("Curva")},singleLine=true,shape=RoundedCornerShape(12.dp))
                        }
                        OutlinedTextField(value=selected.cable,onValueChange={v->updatePart(selected.id){it.copy(cable=v)}},modifier=Modifier.fillMaxWidth(),label={Text("Seção do cabo")},singleLine=true,shape=RoundedCornerShape(12.dp))
                        Button(onClick={save()},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp),colors=ButtonDefaults.buttonColors(containerColor=Violet)) { Text("Aplicar alterações") }
                    }
                }
            }
        }
        item { Text("Esta versão oferece montagem visual por arraste e edição dos componentes. Ligações desenhadas, verificações técnicas e exportação serão etapas posteriores.",color=BoardMuted,fontSize=10.sp) }
    }
}
