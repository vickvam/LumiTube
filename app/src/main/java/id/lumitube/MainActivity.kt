package id.lumitube

import android.app.PictureInPictureParams
import android.content.*
import android.content.res.Configuration
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.*
import androidx.activity.compose.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.view.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.memory.MemoryCache
import coil.request.ImageRequest
import kotlinx.coroutines.*

class MainActivity: ComponentActivity(){
 val model:Studio by viewModels()
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  enableEdgeToEdge()
  setContent{Lumi(model)}
 }
 override fun onStart(){super.onStart();model.visible=true}
 override fun onStop(){model.stopVisible();super.onStop()}
 override fun onUserLeaveHint(){
  super.onUserLeaveHint()
  if(model.playing && packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)){
   runCatching{enterPictureInPictureMode(PictureInPictureParams.Builder().setAspectRatio(android.util.Rational(16,9)).build())}
  }
 }
 override fun onPictureInPictureModeChanged(active:Boolean,config:Configuration){
  super.onPictureInPictureModeChanged(active,config)
  model.pip=active
 }
}
val LocalProfile=staticCompositionLocalOf{profile(false)}
val Images=staticCompositionLocalOf<ImageLoader>{error("Coil")}
val LocalStudio=staticCompositionLocalOf<Studio>{error("Model")}
val LocalEnglish=compositionLocalOf{false}
@Composable fun tr(id:String,en:String)=if(LocalEnglish.current)en else id
val wave @Composable get()=Brush.horizontalGradient(if(MaterialTheme.colorScheme.background.luminance()>.4f) listOf(Color(0xFFEAFBFF),Color(0xFFC9E7FF)) else listOf(Color(0xFF112B48),Color(0xFF0D2038)))
@Composable fun Lumi(m:Studio){
 val prefs by m.prefs.collectAsStateWithLifecycle()
 val perf=profile(prefs[lightKey]?:false)
 val theme=prefs[themeKey]?:0
 val dark=theme>=2||theme==0&&isSystemInDarkTheme()
 val c=LocalContext.current as MainActivity
 val loader=remember(perf){ImageLoader.Builder(c.applicationContext).memoryCache{MemoryCache.Builder(c.applicationContext).maxSizeBytes(perf.imageMb*1024*1024).build()}.build()}
 DisposableEffect(loader){onDispose{loader.shutdown()}}
 val immersive=m.full||m.pip
 LaunchedEffect(immersive,dark){
  val ctl=WindowCompat.getInsetsController(c.window,c.window.decorView)
  ctl.isAppearanceLightStatusBars=!dark
  ctl.isAppearanceLightNavigationBars=!dark
  ctl.systemBarsBehavior=WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
  if(immersive)ctl.hide(WindowInsetsCompat.Type.systemBars()) else ctl.show(WindowInsetsCompat.Type.systemBars())
 }
 val colors=if(dark) darkColorScheme(primary=Color(0xFF65E4FF),onPrimary=Color(0xFF062947),background=if(theme==3)Color.Black else Color(0xFF070F1C),surface=if(theme==3)Color(0xFF080F18) else Color(0xFF102138),surfaceVariant=Color(0xFF162D47),onSurfaceVariant=Color(0xFFB0C6DA),secondaryContainer=Color(0xFF164B80),onSecondaryContainer=Color.White)
 else lightColorScheme(primary=Color(0xFF1254C8),background=Color(0xFFF8FCFF),surface=Color.White,onSurface=Color(0xFF10233E),onBackground=Color(0xFF10233E),surfaceVariant=Color(0xFFE5F4FF),onSurfaceVariant=Color(0xFF536B83),secondaryContainer=Color(0xFFCDEEFF),onSecondaryContainer=Color(0xFF103F82))
 val english=(prefs[languageKey]?:0)==1
 CompositionLocalProvider(LocalProfile provides perf,Images provides loader,LocalStudio provides m,LocalEnglish provides english){
  MaterialTheme(colorScheme=colors){
   Surface(Modifier.fillMaxSize(),color=colors.background){
    Box(if(immersive)Modifier else Modifier.safeDrawingPadding().imePadding()){Shell(m)}
   }
  }
 }
}
@Composable fun Shell(m:Studio){
 var settings by rememberSaveable{mutableStateOf(false)}
 var search by rememberSaveable{mutableStateOf(false)}
 var shelf by rememberSaveable{mutableStateOf<String?>(null)}
 var center by rememberSaveable{mutableStateOf<String?>(null)}
 var menu by remember{mutableStateOf<Video?>(null)}
 val lists=List(4){rememberLazyListState()}
 val scope=rememberCoroutineScope()
 val watch=m.video!=null&&!m.mini&&!m.clipMode
 val names=listOf(tr("Beranda","Home"),"Shorts",tr("Diikuti","Following"),tr("Anda","You"))
 val icons=listOf(Icons.Default.Home,Icons.Default.PlayArrow,Icons.Default.Favorite,Icons.Default.Person)
 fun back(){
  if(m.clipMode){m.close();return}
  when{
   m.full->m.full=false
   watch->m.mini=true
   settings->settings=false
   search->search=false
   center!=null->center=null
   shelf!=null->shelf=null
   else->m.tab=0
  }
 }
 BackHandler(m.clipMode||watch||settings||search||shelf!=null||center!=null||m.tab!=0){back()}
 fun channel(v:Video){m.clipMode=false;center=v.center;settings=false;search=false;m.mini=m.video!=null;m.full=false}
 Column(Modifier.fillMaxSize()){
  if(watch||m.pip){
   Player(m,if(m.full||m.pip)Modifier.fillMaxSize() else Modifier.fillMaxWidth().heightIn(max=LocalConfiguration.current.screenHeightDp.dp*.49f).aspectRatio(16f/9))
   if(!m.full&&!m.pip)Detail(m,{menu=it},::channel)
  }else{
   Box(Modifier.weight(1f)){
    when{
     settings->Settings(m,::back)
     search->Search(m,::back){q->search=false;center=null;shelf=null;m.tab=0;m.load(q);scope.launch{lists[0].scrollToItem(0)}}
     center!=null->Channel(m,center!!,::back){menu=it}
     shelf!=null->Shelf(m,shelf!!,::back){menu=it}
     else->Column{
      Row(Modifier.fillMaxWidth().background(wave).heightIn(min=56.dp).padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically){
       Image(painterResource(R.drawable.mark),null,Modifier.size(42.dp))
       Text("Lumi",fontWeight=FontWeight.Bold,fontSize=23.sp)
       Text("Tube",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=23.sp)
       Spacer(Modifier.weight(1f))
       IconButton({if(m.clipMode)m.close();search=true}){Icon(Icons.Default.Search,tr("Cari","Search"))}
       IconButton({if(m.clipMode)m.close();settings=true}){Icon(Icons.Default.Settings,tr("Pengaturan","Settings"))}
      }
      if(m.privateMode)Text(tr("Samaran · histori dijeda","Private · history paused"),Modifier.padding(8.dp))
      when(m.tab){
       0->Feed(m,lists[0],{menu=it},::channel)
       1->Clips(m,{menu=it})
       2->Following(m,lists[2],{center=it},{menu=it})
       else->Library(m,lists[3],{settings=true},{shelf=it})
      }
     }
    }
   }
   if(m.mini&&m.video!=null)Mini(m)
   NavigationBar(containerColor=MaterialTheme.colorScheme.surface,windowInsets=WindowInsets(0)){
    names.forEachIndexed{i,n->
     NavigationBarItem(selected=i==m.tab,onClick={
      if(i==m.tab&&!settings&&!search&&center==null&&shelf==null){
       if(i==0&&lists[0].firstVisibleItemIndex==0)m.load()
       else scope.launch{lists[i].scrollToItem(0)}
      }
      if(m.clipMode&&i!=1)m.close()
      m.tab=i;settings=false;search=false;shelf=null;center=null
     },icon={Icon(icons[i],null)},label={Text(n,maxLines=1,overflow=TextOverflow.Ellipsis)})
    }
   }
  }
 }
 menu?.let{v->Actions(m,v,{menu=null}){menu=null;channel(v)}}
}
@Composable fun Header(title:String,back:()->Unit){
 Row(Modifier.fillMaxWidth().background(wave).heightIn(min=56.dp),verticalAlignment=Alignment.CenterVertically){
  IconButton(back){Icon(Icons.Default.ArrowBack,tr("Kembali","Back"))}
  Text(title,fontSize=20.sp,fontWeight=FontWeight.Bold,maxLines=1,overflow=TextOverflow.Ellipsis)
 }
}
@Composable fun Thumb(v:Video,mod:Modifier){
 val c=LocalContext.current
 val p=LocalProfile.current
 val req=remember(v.image,p){ImageRequest.Builder(c).data(v.image).size(p.width).crossfade(p.fade).build()}
 AsyncImage(req,null,imageLoader=Images.current,modifier=mod.clip(RoundedCornerShape(14.dp)).background(wave),contentScale=ContentScale.Crop,placeholder=painterResource(R.drawable.square),error=painterResource(R.drawable.mark))
}
@Composable fun VideoCard(v:Video,menu:(Video)->Unit,channel:(Video)->Unit,open:()->Unit){
 val m=LocalStudio.current
 Column(Modifier.padding(horizontal=12.dp,vertical=8.dp).clickable{open()}){
  Thumb(v,Modifier.fillMaxWidth().aspectRatio(16f/9))
  Row(Modifier.padding(top=8.dp)){
   Box(Modifier.size(44.dp).clip(CircleShape).background(wave).clickable{channel(v)},contentAlignment=Alignment.Center){
    Text(v.center.substringAfter("· ").take(3),fontSize=12.sp,fontWeight=FontWeight.Bold)
   }
   Column(Modifier.weight(1f).padding(horizontal=10.dp)){
    Text(v.title,fontSize=16.sp,fontWeight=FontWeight.SemiBold,maxLines=3,overflow=TextOverflow.Ellipsis)
    Text(v.center+"  •  "+v.date,Modifier.clickable{channel(v)}.padding(vertical=6.dp),fontSize=13.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    if(m.position(v)>0)Text("▶ "+clock(m.position(v)),color=MaterialTheme.colorScheme.primary,fontSize=12.sp)
   }
   IconButton({menu(v)}){Icon(Icons.Default.MoreVert,tr("Opsi","Options"))}
  }
 }
}
@Composable fun Strip(content:@Composable RowScope.()->Unit){
 Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically,content=content)
}
@Composable fun Note(message:String){Text(message,Modifier.padding(20.dp),color=MaterialTheme.colorScheme.onSurfaceVariant)}
@Composable fun Feed(m:Studio,state:LazyListState,menu:(Video)->Unit,channel:(Video)->Unit){
 val topics=listOf("moon","earth","mars","sun","ocean","astronaut","nebula","jupiter","saturn")
 val labels=if(LocalEnglish.current)topics.map{it.replaceFirstChar(Char::uppercase)} else listOf("Bulan","Bumi","Mars","Matahari","Laut","Astronaut","Nebula","Jupiter","Saturnus")
 val scope=rememberCoroutineScope()
 Strip{
  if(m.query !in topics)Text(m.query,maxLines=1,modifier=Modifier.widthIn(max=155.dp),overflow=TextOverflow.Ellipsis)
  topics.forEachIndexed{i,q->FilterChip(q==m.query,{m.load(q);scope.launch{state.scrollToItem(0)}},label={Text(labels[i])})}
 }
 LazyColumn(state=state){
  items(m.feed,key={it.id}){v->VideoCard(v,menu,channel){m.open(v)}}
  item{
   when{
    m.loading->LinearProgressIndicator(Modifier.fillMaxWidth())
    m.failed->{Note(tr("Katalog belum bisa dimuat. Periksa koneksi.","Catalog unavailable. Check your connection."));TextButton({m.load(next=m.feed.isNotEmpty())}){Text(tr("Coba lagi","Retry"))}}
    m.feed.isEmpty()->Note(tr("Tidak ada hasil. Coba kata kunci bahasa Inggris.","No results. Try another keyword."))
    m.more->LaunchedEffect(m.feed.size){m.load(next=true)}
   }
  }
 }
}
