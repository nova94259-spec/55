package com.nexus.agent

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.*
import kotlin.random.Random

class EnergyView(context: Context): View(context) {
 private val paint = Paint(3)
 private val cyan = Color.rgb(55,235,255)
 private val purple = Color.rgb(165,75,255)
 private val particles = List(210) { Triple(Random.nextFloat()*6.28f, Random.nextFloat()*3.14f, Random.nextFloat()) }
 private var tick = 0f
 var active = false
 override fun onDraw(c: Canvas) {
  super.onDraw(c)
  val w=width.toFloat(); val h=height.toFloat(); val cx=w/2; val cy=h/2; val r=min(w*.43f,h*.42f)
  c.drawColor(Color.rgb(3,9,23))
  paint.shader=RadialGradient(cx,cy,r*1.7f,intArrayOf(0xFF102B48.toInt(),0xFF070E21.toInt(),0xFF030917.toInt()),null,Shader.TileMode.CLAMP)
  c.drawCircle(cx,cy,r*1.7f,paint); paint.shader=null
  paint.style=Paint.Style.STROKE
  for(i in 0..6) {
   paint.color=if(i%2==0) cyan else purple; paint.alpha=if(i%2==0) 65 else 45; paint.strokeWidth=if(i%2==0) 1.7f else 1f
   c.drawCircle(cx,cy,r*(.57f+i*.105f),paint)
  }
  for(j in 0..2) {
   c.save(); c.rotate(tick*(if(j==1) -9 else 6)+j*54,cx,cy)
   paint.color=if(j==1) purple else cyan; paint.alpha=180; paint.strokeWidth=2.8f
   c.drawArc(cx-r*.94f,cy-r*.94f,cx+r*.94f,cy+r*.94f,j*35f,58f+j*9,false,paint)
   c.drawArc(cx-r*.94f,cy-r*.94f,cx+r*.94f,cy+r*.94f,190f+j*30,28f,false,paint)
   c.restore()
  }
  for(layer in 0..27) {
   val lat=(layer/27f-.5f)*PI.toFloat()
   val rr=cos(lat)*r*.68f
   val y=sin(lat)*r*.68f
   val path=Path()
   for(i in 0..180) {
    val a=i/180f*2*PI.toFloat()
    val wave=sin(a*9+tick*2.2+lat*5)*r*(if(active) .085f else .043f)
    val x=cx+(rr+wave)*cos(a+tick*.23f)
    val yy=cy+y*.77f+(rr*.30f)*sin(a+tick*.23f)
    if(i==0) path.moveTo(x,yy) else path.lineTo(x,yy)
   }
   paint.style=Paint.Style.STROKE; paint.strokeWidth=if(layer%4==0) 2.2f else .8f
   paint.color=if(layer%3==0) purple else cyan; paint.alpha=if(layer%4==0) 175 else 80
   c.drawPath(path,paint)
  }
  paint.style=Paint.Style.FILL
  for((index,p) in particles.withIndex()) {
   val a=p.first+tick*(.15f+p.third*.2f); val b=p.second+sin(tick*.4f+index)*.2f
   val depth=sin(a)*sin(b); val scale=.55f+depth*.35f
   val px=cx+cos(a)*sin(b)*r*(.6f+p.third*.46f)
   val py=cy+cos(b)*r*.7f+sin(a)*r*.13f
   paint.color=if(index%4==0) purple else cyan; paint.alpha=(80+120*scale).toInt().coerceIn(0,255)
   c.drawCircle(px,py,(1.1f+p.third*2.4f)*scale,paint)
  }
  paint.shader=RadialGradient(cx,cy,r*.32f,intArrayOf(0xCC5AFBFF.toInt(),0x55336BFF,0x00102B48),null,Shader.TileMode.CLAMP)
  c.drawCircle(cx,cy,r*.32f,paint); paint.shader=null
  paint.style=Paint.Style.STROKE; paint.strokeWidth=1.5f; paint.color=cyan; paint.alpha=120
  for(i in 0..80) {
   val x=cx+(i-40)*r/43
   val amp=(1-abs(i-40)/42f)*r*.09f
   val v=sin(i*.55f+tick*4)*amp*(if(active) 1.9f else .7f)
   c.drawLine(x,cy-v,x,cy+v,paint)
  }
  tick+=.017f; postInvalidateDelayed(16)
 }
}
