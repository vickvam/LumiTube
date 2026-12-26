package id.lumitube

import android.app.Application
import android.content.Context
import androidx.compose.runtime.*
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.*
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.json.JSONArray
import androidx.core.net.toUri

val Context.prefs by preferencesDataStore("lumi")
val lightKey=booleanPreferencesKey("light")
val themeKey=intPreferencesKey("theme")
val skipKey=intPreferencesKey("skip")
val pauseKey=booleanPreferencesKey("pause")
val autoKey=booleanPreferencesKey("auto")

data class Profile(val imageMb:Int,val width:Int,val fade:Int)
fun profile(lite:Boolean)=if(lite) Profile(8,400,0) else Profile(24,800,180)

class Studio(private val app:Application):AndroidViewModel(app) {
 private val provider:Provider=Catalog
 private val storage=app.getSharedPreferences("library",0)
 val prefs=app.prefs.data.catch{emit(emptyPreferences())}.stateIn(viewModelScope,SharingStarted.Eagerly,emptyPreferences())
 fun <T> set(k:Preferences.Key<T>,v:T){viewModelScope.launch{app.prefs.edit{it[k]=v}}}
 var tab by mutableIntStateOf(0)
 var query by mutableStateOf("moon")
 var feed by mutableStateOf(listOf<Video>())
 var loading by mutableStateOf(false)
 var failed by mutableStateOf(false)
 var more by mutableStateOf(true)
 private var page=0
 private var request:Job?=null
 private var opening:Job?=null
 var video by mutableStateOf<Video?>(null)
 var sources by mutableStateOf(Sources(emptyMap()))
 var variant by mutableStateOf("")
 var clipMode by mutableStateOf(false)
 var mini by mutableStateOf(false)
 var full by mutableStateOf(false)
 var pip by mutableStateOf(false)
 var privateMode by mutableStateOf(false)
 var playbackError by mutableStateOf(false)
 var playing by mutableStateOf(false)
 var player by mutableStateOf<ExoPlayer?>(null)
 var queue by mutableStateOf(listOf<Video>())
 var sleep:Job? by mutableStateOf(null)
 var timerMinutes by mutableIntStateOf(0)
 private fun list(key:String)=runCatching{
  val a=JSONArray(storage.getString(key,"[]"))
  List(a.length()){Video.read(a.getJSONArray(it))}
 }.getOrDefault(emptyList())
 private fun save(key:String,rows:List<Video>){
  val a=JSONArray()
  rows.forEach{a.put(it.json())}
  storage.edit().putString(key,a.toString()).apply()
 }
 var history by mutableStateOf(list("history"))
 var follows by mutableStateOf(storage.getStringSet("channels",emptySet())!!.toSet())
 var names by mutableStateOf(storage.getStringSet("lists",emptySet())!!.toSet())
 var shelves by mutableStateOf((names+setOf("@later","@like")).associateWith{list("s:$it")})
 fun follow(name:String){
  follows=if(name in follows) follows-name else follows+name
  storage.edit().putStringSet("channels",follows).apply()
 }
 fun update(name:String,rows:List<Video>){
  shelves=shelves+(name to rows)
  save("s:$name",rows)
  if(!name.startsWith("@")){
   names=names+name
   storage.edit().putStringSet("lists",names).apply()
  }
 }
 fun removeList(name:String){
  if(name.startsWith("@"))return
  names=names-name
  shelves=shelves-name
  storage.edit().remove("s:$name").putStringSet("lists",names).apply()
 }
 fun toggle(name:String,v:Video){
  val old=shelves[name].orEmpty()
  update(name,if(old.any{it.id==v.id})old.filterNot{it.id==v.id} else listOf(v)+old)
 }
 fun clear(){
  val e=storage.edit()
  history.forEach{e.remove("p:"+it.id)}
  e.remove("history").apply()
  history=emptyList()
 }
 fun position(v:Video)=if(privateMode)0L else storage.getLong("p:"+v.id,0L)
 private fun rememberPosition(){
  val v=video?:return
  val p=player?:return
  if(privateMode||prefs.value[pauseKey]==true||p.currentPosition<500||v.direct)return
  val time=if(p.duration>0 && p.duration-p.currentPosition<2500)0 else p.currentPosition
  storage.edit().putLong("p:"+v.id,time).apply()
  if(history.firstOrNull()?.id!=v.id){
   history=(listOf(v)+history.filterNot{it.id==v.id}).take(200)
   save("history",history)
  }
 }
 init {
  feed=list("home")
  load("moon")
  viewModelScope.launch{while(isActive){delay(10000);rememberPosition()}}
 }
 fun load(term:String=query,next:Boolean=false){
  if(next&&(loading||!more))return
  request?.cancel()
  if(term!=query){feed=emptyList();query=term}
  if(!next)page=0
  loading=true
  failed=false
  val n=page+1
  request=viewModelScope.launch{
   try{
    val data=withContext(Dispatchers.IO){provider.search(term,n)}
    feed=((if(next)feed else emptyList())+data).distinctBy{it.id}.take(480)
    more=data.size>=24 && feed.size<480
    page=n
    if(term=="moon" && n==1 && !privateMode)save("home",data)
   }catch(e:CancellationException){throw e}
   catch(e:Exception){failed=true}
   finally{if(isActive)loading=false}
  }
 }
 fun open(v:Video,order:List<Video> = emptyList()){
  rememberPosition()
  opening?.cancel()
  player?.stop()
  player?.clearMediaItems()
  clipMode=false
  queue=order
  mini=false
  video=v
  playbackError=false
  sources=Sources(emptyMap())
  variant=""
  opening=viewModelScope.launch{
   try{
    sources=withContext(Dispatchers.IO){provider.resolve(v)}
    select(sources.variants.keys.first(),position(v),true)
   }catch(e:CancellationException){throw e}
   catch(e:Exception){playbackError=true}
  }
 }
 private fun create():ExoPlayer=ExoPlayer.Builder(getApplication<Application>()).build().apply{
  setAudioAttributes(AudioAttributes.DEFAULT,true)
  setHandleAudioBecomingNoisy(true)
  addListener(object:Player.Listener{
   override fun onPlayerError(error:PlaybackException){playbackError=true}
   override fun onIsPlayingChanged(isPlaying:Boolean){playing=isPlaying}
   override fun onPlaybackStateChanged(state:Int){
    if(state==Player.STATE_ENDED){
     rememberPosition()
     val i=queue.indexOfFirst{it.id==video?.id}
     if(i>=0&&i<queue.lastIndex)open(queue[i+1],queue)
     else if(prefs.value[autoKey]==true && queue.isEmpty()){
      val j=feed.indexOfFirst{it.id==video?.id}
      if(j>=0)feed.getOrNull(j+1)?.let{open(it)}
     }
    }
   }
  })
 }
 var visible=true
 fun select(key:String,at:Long=player?.currentPosition?:0,play:Boolean=player?.playWhenReady?:true){
  val url=sources.variants[key]?:return
  val p=player?:create().also{player=it}
  val item=MediaItem.Builder().setUri(url)
  sources.captions?.let{
   item.setSubtitleConfigurations(listOf(MediaItem.SubtitleConfiguration.Builder(it.toUri()).setMimeType(MimeTypes.APPLICATION_SUBRIP).setLabel("SRT").build()))
  }
  variant=key
  playbackError=false
  p.repeatMode=if(clipMode)Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
  p.setMediaItem(item.build(),at)
  p.prepare()
  p.playWhenReady=play&&visible
 }
 fun timer(n:Int){
  sleep?.cancel()
  timerMinutes=n
  if(n>0)sleep=viewModelScope.launch{delay(n*60000L);player?.pause();timerMinutes=0}
 }
 fun stopVisible(){visible=false;player?.pause();rememberPosition()}
 fun close(){
  opening?.cancel()
  rememberPosition()
  player?.release()
  player=null
  playing=false
  video=null
  clipMode=false
  mini=false
  full=false
  timer(0)
 }
 override fun onCleared(){close()}
}
val languageKey=intPreferencesKey("language")
