package id.lumitube

import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.*
import java.io.File

@Composable fun Toggle(text:String,value:Boolean,change:(Boolean)->Unit){
 Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=6.dp),verticalAlignment=Alignment.CenterVertically){
  Text(text,Modifier.weight(1f))
  Switch(value,change)
 }
}
@Composable fun Heading(text:String){Text(text,Modifier.padding(16.dp),fontSize=18.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)}
@Composable fun Settings(m:Studio,back:()->Unit){
 val prefs by m.prefs.collectAsStateWithLifecycle()
 val c=LocalContext.current
 val scope=rememberCoroutineScope()
 var busy by remember{mutableStateOf(false)}
 var progress by remember{mutableIntStateOf(-1)}
 var result by remember{mutableIntStateOf(0)}
 var offer by remember{mutableStateOf<Releases.Offer?>(null)}
 var file by remember{mutableStateOf<File?>(null)}
 Column{
  Header(tr("Pengaturan","Settings"),back)
  Column(Modifier.verticalScroll(rememberScrollState())){
   Heading(tr("Performa","Performance"))
   Toggle(tr("Mode Ringan","Lightweight mode"),prefs[lightKey]?:false){m.set(lightKey,it)}
   Note(tr("Mengurangi batas cache gambar dari 24 ke 8 MB dan mematikan animasi thumbnail. Kualitas video tetap.","Reduces image cache from 24 to 8 MB and disables thumbnail fades. Video quality stays unchanged."))
   Heading(tr("Tampilan","Appearance"))
   Strip{
    listOf(tr("Sistem","System"),"Crystal","Ocean","AMOLED").forEachIndexed{i,n->FilterChip((prefs[themeKey]?:0)==i,{m.set(themeKey,i)},label={Text(n)})}
   }
   Strip{listOf("Indonesia","English").forEachIndexed{i,n->FilterChip((prefs[languageKey]?:0)==i,{m.set(languageKey,i)},label={Text(n)})}}
   Heading(tr("Pemutaran","Playback"))
   Toggle(tr("Putar otomatis dari beranda","Home autoplay"),prefs[autoKey]?:false){m.set(autoKey,it)}
   Toggle(tr("Jeda histori tontonan","Pause watch history"),prefs[pauseKey]?:false){m.set(pauseKey,it)}
   Note(tr("Durasi ketuk dua kali","Double tap seek"))
   Strip{listOf(5,10,15,20,30,60).forEach{n->FilterChip((prefs[skipKey]?:10)==n,{m.set(skipKey,n)},label={Text("$n s")})}}
   Heading("LumiTube · "+BuildConfig.VERSION_NAME)
   Note(tr("Cek update akan mengunduh APK baru jika tersedia, termasuk prarilis.","Checking downloads a newer APK if available, including prereleases."))
   Strip{
    Button({
     busy=true;result=0;progress=-1;file=null;offer=null
     scope.launch{
      try{
       val found=withContext(Dispatchers.IO){Releases.check()}
       offer=found
       if(found==null)result=1
       else file=withContext(Dispatchers.IO){Releases.download(c,found){progress=it}}
      }catch(e:CancellationException){throw e}
      catch(_:Exception){result=2}
      finally{busy=false}
     }
    },enabled=!busy){Text(tr("Cek update","Check updates"))}
    TextButton({runCatching{c.startActivity(Intent(Intent.ACTION_VIEW,Releases.web.toUri()))}.onFailure{result=2}}){Text("GitHub Releases")}
   }
   if(busy)if(progress<0)LinearProgressIndicator(Modifier.fillMaxWidth()) else LinearProgressIndicator(progress={progress/100f},modifier=Modifier.fillMaxWidth())
   if(result==1)Note(tr("Tidak ada APK lebih baru.","No newer APK available."))
   if(result==2)Note(tr("Pembaruan gagal. Periksa jaringan atau halaman rilis.","Update failed. Check your connection or releases."))
   offer?.let{Note(it.tag+" · "+it.size/1024+" KB\n"+it.notes)}
   file?.let{apk->Strip{
    Button({runCatching{Releases.install(c,apk)}.onFailure{result=2}}){Text(tr("Pasang","Install"))}
    TextButton({file=null}){Text(tr("Nanti","Later"))}
   }}
   Note(tr("Sumber media NASA Image and Video Library. Aplikasi independen, tanpa afiliasi NASA.","Media from NASA Image and Video Library. Independent app without NASA affiliation."))
  }
 }
}
