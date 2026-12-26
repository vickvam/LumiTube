package id.lumitube

import android.content.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.PlayerView
import androidx.media3.common.Player as MediaPlayer
import kotlinx.coroutines.delay
import org.json.JSONArray

fun clock(ms:Long)="%d:%02d".format(ms/60000,ms/1000%60)
fun share(c:Context,v:Video){
 c.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,v.url),null))
}
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable fun Player(m:Studio,mod:Modifier,clip:Boolean=false){
 val p=m.player
 var control by remember{mutableStateOf<PlayerView?>(null)}
 val prefs by m.prefs.collectAsStateWithLifecycle()
 val step=(prefs[skipKey]?:10)*1000L
 var feedback by remember{mutableStateOf("")}
 var show by remember(m.video){mutableStateOf(true)}
 val h=LocalHapticFeedback.current
 LaunchedEffect(show,m.playing){if(show&&m.playing){delay(3000);show=false}}
 LaunchedEffect(feedback){delay(800);feedback=""}
 Box(mod.background(Color.Black),contentAlignment=Alignment.Center){
  if(m.playbackError){
   Column(horizontalAlignment=Alignment.CenterHorizontally){
    Text(tr("Video tidak bisa diputar","Playback failed"),color=Color.White)
    Button({m.video?.let{m.open(it,m.queue)}}){Text(tr("Coba lagi","Retry"))}
   }
  }else if(p==null||m.variant.isEmpty()){
   CircularProgressIndicator()
  }else{
   AndroidView(factory={c->PlayerView(c).apply{
    controllerShowTimeoutMs=3000
    setShowSubtitleButton(true)
    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
    setShowNextButton(false)
    setShowPreviousButton(false)
    keepScreenOn=m.playing
   }},modifier=Modifier.fillMaxSize(),update={view->
    control=view;view.player=p
    view.keepScreenOn=m.playing
    view.useController=!m.pip&&!clip
    if(!m.pip&&!clip)view.setFullscreenButtonClickListener{m.full=!m.full}
   },onRelease={it.player=null})
   if(!m.pip){
    val pad=if(clip)0.dp else 66.dp
    Box(Modifier.fillMaxSize().padding(bottom=pad)
     .pointerInput(p,step,clip){
      detectTapGestures(onDoubleTap={point->
       if(clip){m.video?.let{v->if(m.shelves["@like"].orEmpty().none{it.id==v.id})m.toggle("@like",v)};feedback="♥"}
       else if(p.isCurrentMediaItemSeekable){
        val dir=if(point.x<size.width*.35f)-1 else if(point.x>size.width*.65f)1 else 0
        if(dir!=0){
         p.seekTo((p.currentPosition+dir*step).coerceIn(0,p.duration.coerceAtLeast(0)))
         feedback=(if(dir>0)"+" else "−")+(step/1000)+" s"
        }
       }
      },onPress={
       val old=p.playbackParameters.speed
       val held=kotlinx.coroutines.withTimeoutOrNull(440L){tryAwaitRelease()}==null
       if(held){
        try{p.setPlaybackSpeed(2f);feedback="2×";h.performHapticFeedback(HapticFeedbackType.LongPress);tryAwaitRelease()}
        finally{if(m.player===p)p.setPlaybackSpeed(old);feedback=""}
       }
      },onTap={
       if(clip){if(p.isPlaying)p.pause() else p.play()}
       else if(show&&it.x in size.width*.35f..size.width*.65f){if(p.isPlaying)p.pause() else p.play()} else {show=!show;if(show)control?.showController() else control?.hideController()}
      })
     }.pointerInput(clip){
      if(!clip){
       var dy=0f
       detectVerticalDragGestures(onDragStart={dy=0f},onDragEnd={
        if(dy< -48.dp.toPx())m.full=true
        if(dy>48.dp.toPx()){if(m.full)m.full=false else m.mini=true}
       }){change,delta->change.consume();dy+=delta}
      }
     })
    if(!clip&&show){
     Row(Modifier.align(Alignment.TopStart).fillMaxWidth().background(Color.Black.copy(.38f)),verticalAlignment=Alignment.CenterVertically){
      IconButton({if(m.full)m.full=false else m.mini=true}){Icon(Icons.Default.KeyboardArrowDown,tr("Kecilkan","Minimize"),tint=Color.White)}
      Spacer(Modifier.weight(1f))
      IconButton({m.full=!m.full}){Icon(if(m.full)Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,tr("Layar penuh","Fullscreen"),tint=Color.White)}
      IconButton({m.close()}){Icon(Icons.Default.Close,tr("Tutup","Close"),tint=Color.White)}
     }
    }
    if(feedback.isNotEmpty())Text(feedback,Modifier.align(Alignment.TopCenter).background(Color.Black.copy(.65f),CircleShape).padding(10.dp),color=Color.White)
   }
  }
 }
}
@Composable fun Mini(m:Studio){
 val p=m.player
 Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).clickable{m.mini=false}.padding(6.dp),verticalAlignment=Alignment.CenterVertically){
  if(p!=null) AndroidView(factory={PlayerView(it).apply{useController=false}},modifier=Modifier.width(112.dp).aspectRatio(16f/9),update={it.player=p;it.keepScreenOn=m.playing},onRelease={it.player=null})
  Text(m.video?.title.orEmpty(),Modifier.weight(1f).padding(8.dp),maxLines=2,fontSize=13.sp)
  TextButton({if(m.playing)p?.pause() else p?.play()}){Text(if(m.playing)"Ⅱ" else "▶")}
  IconButton({m.close()}){Icon(Icons.Default.Close,tr("Tutup","Close"))}
 }
}
@Composable fun Detail(m:Studio,menu:(Video)->Unit,channel:(Video)->Unit){
 val v=m.video?:return
 val c=LocalContext.current
 var expanded by remember(v){mutableStateOf(false)}
 var loop by remember(v){mutableStateOf(m.player?.repeatMode==MediaPlayer.REPEAT_MODE_ONE)}
 LazyColumn(state=keyState(v.id)){
  item{
   Text(v.title,Modifier.clickable{expanded=!expanded}.padding(14.dp),fontSize=19.sp,fontWeight=FontWeight.Bold)
   Strip{
    if(!v.direct)TextButton({channel(v)}){Text(v.center)}
    TextButton({menu(v)}){Text(tr("Simpan","Save"))}
    TextButton({share(c,v)}){Text(tr("Bagikan","Share"))}
    TextButton({expanded=!expanded}){Text(tr("Deskripsi","Description"))}
   }
   if(expanded)Note(v.date+"\n"+v.description)
   if(m.sources.variants.size>1)Strip{
    m.sources.variants.keys.forEach{q->FilterChip(m.variant==q,{m.select(q)},label={Text(q)})}
   }
   Strip{
    FilterChip(loop,{loop=!loop;m.player?.repeatMode=if(loop)MediaPlayer.REPEAT_MODE_ONE else MediaPlayer.REPEAT_MODE_OFF},label={Text(tr("Ulang","Repeat"))})
    listOf(0,15,30,60).forEach{n->FilterChip(m.timerMinutes==n,{m.timer(n)},label={Text(if(n==0)tr("Timer mati","Timer off") else "$n min")})}
   }
   Text(tr("Berikutnya","Up next"),Modifier.padding(16.dp),fontWeight=FontWeight.Bold,fontSize=18.sp)
  }
  items(m.queue.ifEmpty{m.feed}.filterNot{it.id==v.id},key={it.id}){next->VideoCard(next,menu,channel){m.open(next,m.queue)}}
 }
}
@Composable private fun keyState(id:String)=remember(id){LazyListState()}
@Composable fun Clips(m:Studio,menu:(Video)->Unit){
 val c=LocalContext.current
 val clips=remember{val a=JSONArray(c.assets.open("clips.json").bufferedReader().use{it.readText()});List(a.length()){Video.read(a.getJSONArray(it))}}
 val pager=rememberPagerState{clips.size}
 LaunchedEffect(pager.settledPage,m.clipMode){
  if(m.clipMode){
   val next=clips[pager.settledPage]
   if(next.id!=m.video?.id){m.open(next);m.clipMode=true}
  }
 }
 VerticalPager(pager,Modifier.fillMaxSize()){i->
  val v=clips[i]
  Box(Modifier.fillMaxSize().background(Color.Black)){
   Thumb(v,Modifier.fillMaxSize())
   Box(Modifier.fillMaxSize().background(Color.Black.copy(.45f)))
   if(m.clipMode && v.id==m.video?.id)Player(m,Modifier.fillMaxSize(),true)
   Column(Modifier.align(Alignment.BottomStart).background(Color.Black.copy(.5f)).fillMaxWidth().padding(12.dp)){
    Text(v.title,color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold)
    Text(v.center,color=Color.White)
    Row{
     if(m.clipMode){
      TextButton({if(m.playing)m.player?.pause() else m.player?.play()}){Text(if(m.playing)"Ⅱ" else "▶",color=Color.White)}
      TextButton({m.close()}){Text(tr("Tutup","Close"),color=Color.White)}
     }else Button({m.open(v);m.clipMode=true}){Text(tr("Putar klip","Play clips"))}
     IconButton({menu(v)}){Icon(Icons.Default.MoreVert,tr("Opsi","Options"),tint=Color.White)}
    }
   }
  }
 }
}
