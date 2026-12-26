package id.lumitube
import org.junit.Assert.*
import org.junit.Test

class PolicyTest{
 @Test fun semanticVersion(){assertTrue(Releases.newer("v0.10.0","0.9.9"))}
 @Test fun noDowngrade(){assertFalse(Releases.newer("v0.0.9","0.1.0"))}
 @Test fun noRepeat(){assertFalse(Releases.newer("v0.1.0","0.1.0"))}
 @Test fun badTag(){assertFalse(Releases.newer("v0.1.1-beta","0.1.0"))}
 @Test fun lowerCap(){assertTrue(profile(true).imageMb<profile(false).imageMb)}
 @Test fun noFade(){assertEquals(0,profile(true).fade)}
 @Test fun terms(){
  val v=Video("1","Terang Bulan","NASA")
  assertEquals(listOf(v),Index.filter(listOf(v,Video("2","Laut","NASA")),"bulan nasa"))
 }
}
