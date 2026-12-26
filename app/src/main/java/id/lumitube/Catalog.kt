package id.lumitube

import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.*
import java.util.concurrent.TimeUnit

data class Video(val id:String,val title:String,val center:String,val image:String="",val date:String="",val description:String="") {
 val url get()=if(direct) id else "https://images.nasa.gov/details/"+android.net.Uri.encode(id)
 val direct get()=id.startsWith("https://")
 fun json()=JSONArray(listOf(id,title,center,image,date,description))
 companion object {
  fun read(a:JSONArray)=Video(a.getString(0),a.getString(1),a.getString(2),a.optString(3),a.optString(4),a.optString(5))
 }
}
data class Sources(val variants:Map<String,String>,val captions:String?=null)
interface Provider {
 fun search(q:String,page:Int):List<Video>
 fun resolve(video:Video):Sources
}
object Catalog:Provider {
 val client=OkHttpClient.Builder().callTimeout(35,TimeUnit.SECONDS).followSslRedirects(false).build()
 fun read(url:String):String=client.newCall(Request.Builder().url(url).header("User-Agent","LumiTube/0.1").build()).execute().use {
  check(it.isSuccessful) {it.code.toString()}
  it.body!!.string()
 }
 private fun asset(value:String):String? {
  val url=value.toHttpUrlOrNull() ?:return null
  if(url.host!="images-assets.nasa.gov" || url.username.isNotEmpty() ||url.password.isNotEmpty())return null
  return url.newBuilder().scheme("https").port(443).build().toString()
 }
 override fun search(q:String,page:Int):List<Video>{
  val url="https://images-api.nasa.gov/search".toHttpUrl().newBuilder()
   .addQueryParameter("q",q).addQueryParameter("media_type","video")
   .addQueryParameter("page",page.toString()).addQueryParameter("page_size","24").build()
  val items=JSONObject(read(url.toString())).getJSONObject("collection").getJSONArray("items")
  return (0 until items.length()).mapNotNull {
   val item=items.getJSONObject(it)
   val data=item.getJSONArray("data").optJSONObject(0)?:return@mapNotNull null
   val links=item.optJSONArray("links")?:JSONArray()
   val images=(0 until links.length()).mapNotNull{ n-> asset(links.getJSONObject(n).optString("href")) }.filter{it.endsWith(".jpg",true)}
   val id=data.optString("nasa_id")
   if(id.isBlank()||id.contains("/")||id==".."||id==".")return@mapNotNull null
   Video(id,data.optString("title",id),"NASA · "+data.optString("center","NASA"),
    images.firstOrNull{it.endsWith("~medium.jpg")}?:images.firstOrNull().orEmpty(),
    data.optString("date_created").take(10),data.optString("description").take(3000))
  }.distinctBy{it.id}
 }
 override fun resolve(video:Video):Sources{
  if(video.direct)return Sources(mapOf("URL" to video.id))
  val url="https://images-assets.nasa.gov/video/".toHttpUrl().newBuilder().addPathSegment(video.id).addPathSegment("collection.json").build()
  val data=JSONArray(read(url.toString()))
  val urls=(0 until data.length()).mapNotNull{asset(data.optString(it))}
  val choices=listOf("medium","small","large","mobile","orig").mapNotNull{ size->
   urls.firstOrNull{it.endsWith("~$size.mp4",true)}?.let{size to it}
  }.toMap()
  check(choices.isNotEmpty())
  return Sources(choices,urls.firstOrNull{it.endsWith(".srt",true)})
 }
}
object Index {
 val loaded=runCatching{System.loadLibrary("lumi")}.isSuccess
 external fun search(rows:String,query:String):IntArray?
 fun filter(rows:List<Video>,q:String):List<Video>{
  if(q.isBlank()||rows.isEmpty())return rows
  val terms=q.lowercase().split(Regex("\\s+"))
  val titles=rows.map{(it.title+" "+it.center).replace('\n',' ')}
  if(loaded && titles.size>=500){
   val hits=runCatching{search(titles.joinToString("\n"),q)}.getOrNull()
   if(hits!=null)return hits.map{rows[it]}
  }
  return rows.filterIndexed{i,_->terms.all{titles[i].contains(it,true)}}
 }
}
