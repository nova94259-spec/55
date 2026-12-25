package com.nexus.agent

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import org.json.JSONObject
import org.json.JSONArray
import kotlin.concurrent.thread

class MainActivity: Activity(), TextToSpeech.OnInitListener {
 private lateinit var status: TextView
 private lateinit var input: EditText
 private lateinit var energy: EnergyView
 private var tts: TextToSpeech?=null
 private var torch=false
 private val prefs by lazy { getSharedPreferences("nexus", MODE_PRIVATE) }
 private val cyan=Color.rgb(68,237,255)
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun label(text:String,size:Float=13f,color:Int=cyan):TextView = TextView(this).apply { this.text=text; textSize=size; setTextColor(color); gravity=Gravity.CENTER; letterSpacing=.13f }
 private fun button(text:String,action:()->Unit):Button = Button(this).apply {
  this.text=text; textSize=12f; isAllCaps=false; setTextColor(cyan)
  background=GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,intArrayOf(0xFF0D2B44.toInt(),0xFF151B43.toInt())).apply { cornerRadius=dp(14).toFloat(); setStroke(dp(1),0xFF236A8D.toInt()) }
  setOnClickListener { action() }
 }
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState)
  window.statusBarColor=0xFF030917.toInt(); window.navigationBarColor=0xFF030917.toInt()
  tts=TextToSpeech(this,this)
  val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(0xFF030917.toInt()); setPadding(dp(16),dp(12),dp(16),dp(12)) }
  val title=label("N E X U S   / /   A I",24f).apply { typeface=Typeface.create("sans-serif-light",Typeface.BOLD) }
  root.addView(title,LinearLayout.LayoutParams(-1,dp(47)))
  root.addView(label("NEURAL ENERGY INTERFACE  •  SYSTEM ONLINE",9f,0xFF8EAAC5.toInt()))
  energy=EnergyView(this); root.addView(energy,LinearLayout.LayoutParams(-1,0,1f))
  status=label("●  READY  |  فرمانی وارد کنید",12f,0xFFB9D4E9.toInt())
  root.addView(status,LinearLayout.LayoutParams(-1,dp(54)))
  input=EditText(this).apply { hint="دستور بنویس... مثلاً چراغ قوه روشن"; setHintTextColor(0xFF728BA5.toInt()); setTextColor(Color.WHITE); textSize=14f; singleLine=true; setPadding(dp(15),0,dp(15),0); background=GradientDrawable().apply { setColor(0xFF0E1C32.toInt()); cornerRadius=dp(12).toFloat(); setStroke(dp(1),0xFF28506B.toInt()) } }
  root.addView(input,LinearLayout.LayoutParams(-1,dp(53)))
  val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
  fun add(text:String,action:()->Unit) { val b=button(text,action); row.addView(b,LinearLayout.LayoutParams(0,dp(51),1f).apply { setMargins(dp(3),dp(8),dp(3),0) }) }
  add("▶ اجرا") { runCommand(input.text.toString()) }
  add("◉ صحبت") { listen() }
  add("⚙ API") { showApiDialog() }
  root.addView(row)
  val quick=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
  for((name,command) in listOf("چراغ" to "چراغ قوه روشن", "تنظیمات" to "تنظیمات", "دوربین" to "دوربین")) {
   val b=button(name) { runCommand(command) }; quick.addView(b,LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(3),dp(8),dp(3),0) })
  }
  root.addView(quick)
  root.addView(label("LOCAL COMMAND ENGINE  /  OPTIONAL API CONFIG",9f,0xFF6E8DA7.toInt()),LinearLayout.LayoutParams(-1,dp(36)))
  setContentView(root)
 }
 override fun onInit(code:Int) { if(code==TextToSpeech.SUCCESS) tts?.language=Locale("fa","IR") }
 private fun say(s:String) { status.text="◆  $s"; tts?.speak(s,TextToSpeech.QUEUE_FLUSH,null,"nexus") }
 private fun launch(intent:Intent) { try { startActivity(intent) } catch(e:Exception) { say("این قابلیت روی دستگاه در دسترس نیست") } }
 private fun runCommand(raw:String) {
  val s=raw.trim().lowercase(Locale.ROOT); if(s.isEmpty()) { say("لطفاً دستور وارد کنید"); return }
  energy.active=true; energy.postDelayed({ energy.active=false },2200)
  when {
   "چراغ" in s || "flash" in s -> {
    if(checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED) { requestPermissions(arrayOf(Manifest.permission.CAMERA),20); say("مجوز دوربین لازم است؛ دوباره دستور را اجرا کنید"); return }
    try { val manager=getSystemService(CAMERA_SERVICE) as CameraManager; val id=manager.cameraIdList.firstOrNull { manager.getCameraCharacteristics(it).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE)==true }; if(id==null) { say("چراغ قوه موجود نیست"); return }
     torch=if("خاموش" in s || "off" in s) false else if("روشن" in s || "on" in s) true else !torch
     manager.setTorchMode(id,torch); say(if(torch) "چراغ قوه روشن شد" else "چراغ قوه خاموش شد") } catch(e:Exception) { say("کنترل چراغ قوه انجام نشد") }
   }
   "تنظیمات" in s || "settings" in s -> { launch(Intent(Settings.ACTION_SETTINGS)); say("تنظیمات باز شد") }
   "دوربین" in s || "camera" in s -> { launch(Intent("android.media.action.IMAGE_CAPTURE")); say("دوربین باز شد") }
   "شماره" in s || "تماس" in s || "dial" in s -> { val number=Regex("[+0-9][0-9 -]{2,}").find(s)?.value?.replace(" ","")?.replace("-","") ?: ""; launch(Intent(Intent.ACTION_DIAL,Uri.parse("tel:$number"))); say("شماره گیر باز شد") }
   "صدا" in s || "volume" in s -> { val am=getSystemService(AUDIO_SERVICE) as AudioManager; val dir=if("کم" in s || "down" in s) AudioManager.ADJUST_LOWER else AudioManager.ADJUST_RAISE; am.adjustStreamVolume(AudioManager.STREAM_MUSIC,dir,AudioManager.FLAG_SHOW_UI); say("صدا تنظیم شد") }
   "ساعت" in s || "alarm" in s -> { launch(Intent(AlarmClock.ACTION_SHOW_ALARMS)); say("بخش زنگ هشدار باز شد") }
   "نقشه" in s || "map" in s -> { launch(Intent(Intent.ACTION_VIEW,Uri.parse("geo:0,0?q="+Uri.encode(s.substringAfter("نقشه", ""))))); say("نقشه باز شد") }
   "مرورگر" in s || "browser" in s -> { launch(Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com"))); say("مرورگر باز شد") }
   "سلام" in s -> say("سلام. نکسوس آماده دریافت فرمان است")
   "کمک" in s || "help" in s -> say("فرمان‌ها: چراغ قوه، تنظیمات، دوربین، تماس با شماره، صدا کم یا زیاد، ساعت، نقشه و مرورگر")
   else -> askAi(raw)
  }
 }
 private fun askAi(prompt:String) {
  val endpoint=prefs.getString("endpoint", "")?.trim().orEmpty()
  val key=prefs.getString("key", "")?.trim().orEmpty()
  val model=prefs.getString("model", "gpt-4o-mini")?.trim().orEmpty()
  if(!endpoint.startsWith("https://") || key.isEmpty()) {
   say("این فرمان محلی نیست. برای گفتگوی هوشمند، آدرس HTTPS و کلید API را در تنظیمات وارد کنید")
   return
  }
  status.text="◌  CONNECTING TO AI..."
  thread {
   var conn:HttpsURLConnection?=null
   try {
    val url=URL(endpoint)
    require(url.protocol=="https" && url.userInfo==null) { "Invalid HTTPS endpoint" }
    conn=url.openConnection() as HttpsURLConnection
    conn.instanceFollowRedirects=false
    conn.requestMethod="POST"; conn.connectTimeout=12000; conn.readTimeout=25000
    conn.doOutput=true
    conn.setRequestProperty("Authorization","Bearer $key")
    conn.setRequestProperty("Content-Type","application/json; charset=utf-8")
    val payload=JSONObject().put("model",model).put("messages",JSONArray()
     .put(JSONObject().put("role","system").put("content","You are NEXUS, a concise helpful Persian-speaking assistant. You cannot execute device actions from this API chat. Do not claim to have done so."))
     .put(JSONObject().put("role","user").put("content",prompt)))
    conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
    val code=conn.responseCode
    if(code !in 200..299) throw IllegalStateException("HTTP $code")
    val body=conn.inputStream.bufferedReader().use { it.readText().take(200000) }
    val answer=JSONObject(body).getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content")
    runOnUiThread { say(answer.ifBlank { "پاسخ خالی دریافت شد" }.take(1400)) }
   } catch(e:Exception) { runOnUiThread { say("اتصال API ناموفق بود: ${e.message?.take(90) ?: "خطای شبکه"}") } }
   finally { conn?.disconnect() }
  }
 }
 private fun listen() { if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) { requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),21); return }
  val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fa-IR"); putExtra(RecognizerIntent.EXTRA_PROMPT,"فرمان خود را بگویید") }
  try { startActivityForResult(i,41) } catch(e:Exception) { say("سرویس تشخیص گفتار روی دستگاه موجود نیست") }
 }
 @Deprecated("Legacy result callback") override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) { super.onActivityResult(requestCode,resultCode,data); if(requestCode==41 && resultCode==RESULT_OK) { val text=data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return; input.setText(text); runCommand(text) } }
 private fun showApiDialog() {
  val wrap=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(12),dp(20),0) }
  val endpoint=EditText(this).apply { hint="HTTPS endpoint (OpenAI-compatible)"; setSingleLine(true); setText(prefs.getString("endpoint","")) }
  val key=EditText(this).apply { hint="API key"; inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD; setText(prefs.getString("key","")) }
  val model=EditText(this).apply { hint="Model ID (e.g. gpt-4o-mini)"; setSingleLine(true); setText(prefs.getString("model","gpt-4o-mini")) }
  wrap.addView(endpoint); wrap.addView(key); wrap.addView(model)
  AlertDialog.Builder(this).setTitle("API CONNECTION  /  تنظیمات").setMessage("آدرس کامل Chat Completions را وارد کنید. کلید به همان سرور HTTPS ارسال می‌شود. فقط از ارائه‌دهنده مورداعتماد استفاده کنید؛ ذخیره‌سازی محلی رمزگذاری‌شده نیست.").setView(wrap)
   .setPositiveButton("ذخیره") { _,_ -> prefs.edit().putString("endpoint",endpoint.text.toString()).putString("key",key.text.toString()).putString("model",model.text.toString()).apply(); say("تنظیمات API ذخیره شد") }
   .setNegativeButton("لغو",null).setNeutralButton("پاک کردن") { _,_ -> prefs.edit().remove("key").remove("endpoint").apply(); say("اطلاعات اتصال پاک شد") }.show()
 }
 override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
