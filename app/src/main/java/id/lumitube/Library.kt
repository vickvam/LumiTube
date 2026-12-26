package id.lumitube

import android.content.*
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

@Composable fun Search(m:Studio,back:()->Unit,submit:(String)->Unit){
 var q by rememberSaveable{mutableStateOf("")}
 var error by remember{mutableStateOf(false)}
 val focus=remember{FocusRequester()}
 val voice=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){r->
  val text=r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
  if(text!=null)q=text else error=true
 }
 fun go(){
  val word=q.trim()
  if(word.isEmpty())return
  if(word.contains("://")){
   val url=word.toHttpUrlOrNull()
   if(url==null||!url.isHttps||url.username.isNotEmpty()||url.password.isNotEmpty()||
    url.encodedPath.substringAfterLast('.').lowercase() !in setOf("mp4","m3u8","mpd")||
    listOf("youtube.com","googlevideo.com","youtu.be").any{url.host==it||url.host.endsWith(".$it")}){error=true;return}
   back()
   m.open(Video(url.toString(),url.pathSegments.last(),url.host))
  }else submit(word.take(140))
 }
 Column{
  Header(tr("Pencarian","Search"),back)
  OutlinedTextField(q,{q=it;error=false},Modifier.fillMaxWidth().padding(12.dp).focusRequester(focus),singleLine=true,
   placeholder={Text(tr("Cari di NASA atau tempel URL","Search NASA or paste URL"))},trailingIcon={IconButton({q=""}){Icon(Icons.Default.Close,tr("Kosongkan","Clear"))}},
   keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),keyboardActions=KeyboardActions(onSearch={go()}))
  Strip{
   Button({go()}){Text(tr("Cari","Search"))}
   OutlinedButton({runCatching{voice.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM))}.onFailure{error=true}}){Text(tr("Suara","Voice"))}
  }
  Note(tr("Coba “Mars” atau “ocean”. Tautan langsung harus HTTPS dan berizin (.mp4, .m3u8, .mpd).","Try “Mars” or “ocean”. Use authorized direct HTTPS links (.mp4, .m3u8, .mpd)."))
  if(error)Note(tr("Periksa tautan atau ketik pencarian secara manual.","Check the URL or type a search."))
 }
 LaunchedEffect(Unit){focus.requestFocus()}
}
@Composable fun label(key:String)=when(key){
 "@later"->tr("Tonton nanti","Watch later")
 "@like"->tr("Disukai","Liked")
 "@history"->tr("Histori","History")
 else->key
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun Actions(m:Studio,v:Video,close:()->Unit,channel:()->Unit){
 val c=LocalContext.current
 var name by remember{mutableStateOf("")}
 ModalBottomSheet(onDismissRequest=close){
  Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=16.dp)){
   Text(v.title,fontWeight=FontWeight.Bold,maxLines=3)
   if(!v.direct){
    TextButton(channel){Text(v.center)}
    (listOf("@later","@like")+m.names.sorted()).forEach{key->
     TextButton({m.toggle(key,v)}){Text((if(m.shelves[key].orEmpty().any{it.id==v.id})"✓  " else "＋  ")+label(key))}
    }
    OutlinedTextField(name,{name=it.take(60)},label={Text(tr("Playlist baru","New playlist"))},singleLine=true)
    Button({m.update(name.trim(),listOf(v));name=""},enabled=name.trim().isNotEmpty()&&!name.trim().startsWith("@")&&name.trim() !in m.names){Text(tr("Buat dan simpan","Create and save"))}
   }
   TextButton({share(c,v)}){Text(tr("Bagikan","Share"))}
   TextButton({(c.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(ClipData.newPlainText("LumiTube",v.url));close()}){Text(tr("Salin tautan","Copy link"))}
   Note(tr("Koleksi dan tanda suka hanya di perangkat ini.","Collections and likes stay on this device."))
  }
 }
}
@Composable fun Library(m:Studio,state:LazyListState,settings:()->Unit,shelf:(String)->Unit){
 LazyColumn(state=state){
  item{
   Column(Modifier.fillMaxWidth().background(wave).padding(18.dp)){
    Text(tr("Koleksi saya","My library"),fontSize=24.sp,fontWeight=FontWeight.Bold)
    Text(tr("Tamu · tersimpan di perangkat","Guest · saved on device"))
    TextButton(settings){Text(tr("Pengaturan","Settings"))}
   }
  }
  item{
   Toggle(tr("Mode samaran","Private mode"),m.privateMode){m.close();m.privateMode=it}
   if(m.privateMode)Note(tr("Histori baru dijeda. Penyedia tetap menerima permintaan jaringan.","History paused. Providers still see network requests."))
  }
  items(listOf("@history","@later","@like")+m.names.sorted()){key->
   val rows=if(key=="@history")m.history else m.shelves[key].orEmpty()
   ListItem(headlineContent={Text(label(key))},trailingContent={Text(rows.size.toString()+"   ›")},modifier=Modifier.clickable{shelf(key)})
  }
 }
}
@Composable fun Shelf(m:Studio,key:String,back:()->Unit,menu:(Video)->Unit){
 val rows=if(key=="@history")m.history else m.shelves[key].orEmpty()
 var q by rememberSaveable{mutableStateOf("")}
 var confirm by remember{mutableStateOf(false)}
 val filtered by produceState(rows,rows,q){
  delay(270)
  value=withContext(Dispatchers.Default){Index.filter(rows,q)}
 }
 Column{
  Header(label(key),back)
  OutlinedTextField(q,{q=it},Modifier.padding(12.dp).fillMaxWidth(),singleLine=true,label={Text(tr("Cari koleksi","Search collection"))})
  Strip{
   if(filtered.isNotEmpty()){
    Button({m.open(filtered.first(),filtered)}){Text(tr("Putar semua","Play all"))}
    TextButton({val a=filtered.shuffled();m.open(a.first(),a)}){Text(tr("Acak","Shuffle"))}
   }
   if(key=="@history"||!key.startsWith("@"))TextButton({confirm=true}){Text(tr("Hapus","Delete"))}
  }
  if(filtered.isEmpty())Note(tr("Belum ada video yang cocok.","No matching videos."))
  LazyColumn{
   itemsIndexed(filtered,key={_,v->v.id}){i,v->
    VideoCard(v,menu,{menu(it)}){m.open(v,filtered)}
    if(key!="@history"&&q.isBlank()&&filtered==rows)Strip{
     fun move(to:Int){val a=rows.toMutableList();a.add(to,a.removeAt(i));m.update(key,a)}
     IconButton({move(i-1)},enabled=i>0){Icon(Icons.Default.KeyboardArrowUp,tr("Naik","Move up"))}
     IconButton({move(i+1)},enabled=i<rows.lastIndex){Icon(Icons.Default.KeyboardArrowDown,tr("Turun","Move down"))}
     TextButton({m.toggle(key,v)}){Text(tr("Keluarkan","Remove"))}
    }
   }
  }
 }
 if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text(tr("Hapus ","Delete ")+label(key)+"?")},confirmButton={TextButton({if(key=="@history")m.clear() else m.removeList(key);confirm=false;back()}){Text(tr("Hapus","Delete"))}},dismissButton={TextButton({confirm=false}){Text(tr("Batal","Cancel"))}})
}
@Composable fun Following(m:Studio,state:LazyListState,channel:(String)->Unit,menu:(Video)->Unit){
 LazyColumn(state=state){
  item{Note(tr("Pusat NASA yang diikuti · lokal","Followed NASA centers · local"))}
  items(m.follows.sorted()){name->ListItem(headlineContent={Text(name)},modifier=Modifier.clickable{channel(name)},trailingContent={Text("›")})}
  if(m.follows.isEmpty())item{Note(tr("Ketuk nama pusat NASA pada video untuk mulai mengikuti.","Tap a NASA center on a video to follow it."))}
  else{
   item{Note(tr("Dari hasil yang dimuat","From loaded results"))}
   items(m.feed.filter{it.center in m.follows}){v->VideoCard(v,menu,{channel(it.center)}){m.open(v)}}
  }
 }
}
@Composable fun Channel(m:Studio,name:String,back:()->Unit,menu:(Video)->Unit){
 var latest by remember{mutableStateOf(true)}
 Column{
  Header(name,back)
  Strip{
   Button({m.follow(name)}){Text(if(name in m.follows)tr("Berhenti mengikuti","Unfollow") else tr("Ikuti lokal","Follow locally"))}
   TextButton({latest=!latest}){Text(if(latest)tr("Terbaru","Newest") else tr("Terlama","Oldest"))}
  }
  val rows=(m.feed+m.history+m.shelves.values.flatten()).distinctBy{it.id}.filter{it.center==name}.sortedBy{it.date}
  Note(tr("Video yang dimuat di perangkat","Videos loaded on this device"))
  LazyColumn{items(if(latest)rows.reversed() else rows){v->VideoCard(v,menu,{menu(it)}){m.open(v)}}}
 }
}
