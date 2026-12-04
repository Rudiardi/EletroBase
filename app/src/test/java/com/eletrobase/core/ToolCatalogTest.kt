package com.eletrobase.core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
class ToolCatalogTest {
 private fun run(id:String,v:Map<String,String>)=ToolCatalog.all.first{it.id==id}.compute(Inputs(v))
 @Test fun voltageFieldsOfferBrazilianCommonNominals(){
  val field=ToolCatalog.all.first{it.id=="single"}.fields.first{it.key=="v"}
  assertTrue(field.options.any{it.value=="127" && it.label=="127 V"})
  assertTrue(field.options.any{it.value=="220" && it.label=="220 V"})
 }
 @Test fun systemFieldOffersSingleAndThreePhase(){
  val field=ToolCatalog.all.first{it.id=="drop"}.fields.first{it.key=="sys"}
  assertEquals(listOf("1","3"),field.options.map{it.value})
 }
 @Test fun ampacityProtectionUsesCommercialBreakerCurrents(){
  val field=ToolCatalog.all.first{it.id=="ampacity"}.fields.first{it.key=="inn"}
  assertTrue(field.options.any{it.value=="16"})
  assertTrue(field.options.any{it.value=="630"})
  assertTrue(field.options.any{it.value=="6300"})
 }
 @Test fun transformerRatingUsesCommercialCatalog(){
  val field=ToolCatalog.all.first{it.id=="transformer_current"}.fields.first{it.key=="rating"}
  assertTrue(field.options.any{it.value=="37,5"})
  assertTrue(field.options.any{it.value=="5000"})
 }
 @Test fun transformerImpedanceUsesReferenceValues(){
  val field=ToolCatalog.all.first{it.id=="transformer_fault"}.fields.first{it.key=="impedance"}
  assertTrue(field.options.any{it.value=="4,0"})
  assertTrue(field.options.any{it.value=="6,0"})
 }
 @Test fun ohm(){assertEquals("6,000 Ω",run("ohm",mapOf("v" to "12","i" to "2")).primaryValue)}
 @Test fun single(){assertEquals("2200,000 VA",run("single",mapOf("v" to "220","i" to "10","fp" to "0.8")).primaryValue)}
 @Test fun three(){assertEquals("6581,793 VA",run("three",mapOf("v" to "380","i" to "10","fp" to "1")).primaryValue)}
 @Test fun pf(){assertEquals("0,800",run("pf",mapOf("p" to "800","s" to "1000")).primaryValue)}
 @Test fun dropUsesCopperAndSectionAutomatically(){assertEquals("0,690 V",run("drop",mapOf("sys" to "1","v" to "220","i" to "10","l" to "20","material" to "1","section" to "10","fp" to "1")).primaryValue)}
 @Test fun dropExposesMaterialAndCommercialSections(){
  val fields=ToolCatalog.all.first{it.id=="drop"}.fields
  assertTrue(fields.first{it.key=="material"}.options.any{it.label=="Cobre"})
  assertTrue(fields.first{it.key=="material"}.options.any{it.label=="Alumínio"})
  assertTrue(fields.first{it.key=="section"}.options.any{it.value=="2,5"})
  assertTrue(fields.none{it.key=="r"||it.key=="x"})
 }
 @Test fun conduitCommercialSizesHaveReferencePassage(){
  assertEquals(15.3,ConduitOccupancyCalculator.minimumInternalDiameter(20),0.001)
  assertEquals(101.1,ConduitOccupancyCalculator.minimumInternalDiameter(110),0.001)
 }
 @Test fun fill(){assertEquals("12,000 %",run("fill",mapOf("n" to "3","dc" to "4","de" to "20","lim" to "40")).primaryValue)}
 @Test fun ampacity(){assertEquals(Verdict.NAO_CONFORME,run("ampacity",mapOf("ib" to "20","inn" to "32","iz" to "25")).verdict)}
 @Test fun transformerCurrents(){val r=run("transformer_current",mapOf("system" to "3","rating" to "100","primary" to "13800","secondary" to "380"));assertEquals("151,934 A",r.primaryValue);assertTrue(r.details.any{it.first=="Corrente primária"&&it.second=="4,184 A"})}
 @Test fun transformerShortCircuit(){val r=run("transformer_fault",mapOf("rating" to "100","secondary" to "380","impedance" to "4"));assertEquals("3798,357 A",r.primaryValue);assertEquals(Verdict.ATENCAO,r.verdict)}
 @Test fun rejectsPf(){assertThrows(CalcException::class.java){run("single",mapOf("v" to "220","i" to "10","fp" to "1.2"))}}
 @Test fun rejectsPAboveS(){assertThrows(CalcException::class.java){run("pf",mapOf("p" to "1100","s" to "1000"))}}
 @Test fun rejectsSystem(){assertThrows(CalcException::class.java){run("drop",mapOf("sys" to "2","v" to "220","i" to "10","l" to "20","material" to "1","section" to "10","fp" to "1"))}}
 @Test fun fuseLinkPreliminaryCalculatesPrimaryCurrentAndInrushPoints(){
  val r=run("fuse_link",mapOf("system" to "3","rating" to "150","primary" to "13800","secondary" to "380","impedance" to "4,5","family" to "K","link" to "10"))
  assertEquals("6,276 A",r.primaryValue)
  assertTrue(r.details.any{it.first=="Ponto de inrush de referência (100 ms)"})
  assertEquals(Verdict.ATENCAO,r.verdict)
 }
 @Test fun fuseLinkRejectsCurrentNotAvailableForFamily(){
  assertThrows(CalcException::class.java){
   run("fuse_link",mapOf("system" to "3","rating" to "150","primary" to "13800","secondary" to "380","impedance" to "4,5","family" to "H","link" to "10"))
  }
 }
 @Test fun fuseLinkWarnsWhenSelectedRatingIsBelowTransformerCurrent(){
  val r=run("fuse_link",mapOf("system" to "3","rating" to "150","primary" to "13800","secondary" to "380","impedance" to "4,5","family" to "K","link" to "5"))
  assertTrue(r.premises.any{it.startsWith("ALERTA: elo informado abaixo")})
 }

}