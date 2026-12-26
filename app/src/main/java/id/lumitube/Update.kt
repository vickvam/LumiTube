package id.lumitube

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.File
import java.security.MessageDigest
import okhttp3.Request

object Releases {
 const val web="https://github.com/vickvam/LumiTube/releases"
 private const val api="https://api.github.com/repos/vickvam/LumiTube/releases"
 data class Offer(val tag:String,val notes:String,val size:Long,val link:String,val hash:String)
 fun newer(tag:String,current:String):Boolean{
  fun parts(v:String)=v.removePrefix("v").split(".").map{it.toIntOrNull()?:-1}
  val a=parts(tag)
  val b=parts(current)
  if(a.size!=3||b.size!=3||a.any{it<0})return false
  val i=a.indices.firstOrNull{a[it]!=b[it]}?:return false
  return a[i]>b[i]
 }
 fun check():Offer?{
  val rows=JSONArray(Catalog.read(api))
  var best:Offer?=null
  for(i in 0 until rows.length()){
   val r=rows.getJSONObject(i)
   val tag=r.getString("tag_name")
   if(r.optBoolean("draft")||!Regex("v[0-9]+\\.[0-9]+\\.[0-9]+").matches(tag)||!newer(tag,best?.tag?:BuildConfig.VERSION_NAME))continue
   val assets=r.getJSONArray("assets")
   for(j in 0 until assets.length()){
    val a=assets.getJSONObject(j)
    val url=a.getString("browser_download_url")
    if(url!="$web/download/$tag/LumiTube-$tag-universal.apk")continue
    val hash=a.optString("digest").removePrefix("sha256:")
    require(hash.matches(Regex("[a-f0-9]{64}")))
    best=Offer(tag,r.optString("body").take(800),a.getLong("size"),url,hash)
   }
  }
  return best
 }
 @Suppress("DEPRECATION")
 fun download(c:Context,o:Offer,progress:(Int)->Unit):File{
  require(o.size in 1..150000000L)
  val dir=File(c.cacheDir,"updates").apply{mkdirs()}
  val tmp=File(dir,"staging")
  val md=MessageDigest.getInstance("SHA-256")
  try{
   Catalog.client.newBuilder().callTimeout(5,java.util.concurrent.TimeUnit.MINUTES).build()
    .newCall(Request.Builder().url(o.link).build()).execute().use{res->
     require(res.isSuccessful&&res.request.url.isHttps)
     res.body!!.byteStream().use{input->tmp.outputStream().use{out->
      val buf=ByteArray(65536)
      var total=0L
      while(true){
       val n=input.read(buf)
       if(n<0)break
       total+=n
       require(total<=o.size)
       md.update(buf,0,n)
       out.write(buf,0,n)
       progress((100*total/o.size).toInt())
      }
      require(total==o.size)
     }}
    }
   require(md.digest().joinToString(""){"%02x".format(it)}==o.hash)
   val pm=c.packageManager
   val file=File(dir,"LumiTube.apk")
   require(tmp.renameTo(file))
   val info=pm.getPackageArchiveInfo(file.path,PackageManager.GET_SIGNATURES)?:error("APK")
   val self=pm.getPackageInfo(c.packageName,PackageManager.GET_SIGNATURES)
   require(info.packageName==c.packageName && info.versionCode>self.versionCode && info.versionName==o.tag.drop(1))
   require(!self.signatures.isNullOrEmpty()&&self.signatures.contentEquals(info.signatures))
   return file
  }finally{tmp.delete()}
 }
 fun install(c:Context,file:File){
  val uri=FileProvider.getUriForFile(c,"id.lumitube.update",file)
  c.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
 }
}
