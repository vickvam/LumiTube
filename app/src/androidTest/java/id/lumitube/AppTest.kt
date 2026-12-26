package id.lumitube

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.*
import org.junit.Assert.*
import android.util.Log
import kotlin.system.measureNanoTime

class AppTest{
 @get:Rule val ui=createAndroidComposeRule<MainActivity>()
 @Test fun modes(){
  ui.runOnIdle{ui.activity.model.set(lightKey,false)}
  ui.waitUntil(10000){ui.activity.model.prefs.value[lightKey]==false}
  ui.onNodeWithContentDescription("Pengaturan").performClick()
  ui.onNodeWithText("Mode Ringan").assertIsDisplayed()
  ui.onAllNodes(isToggleable())[0].performClick()
  ui.waitUntil(10000){ui.activity.model.prefs.value[lightKey]==true}
  ui.activityRule.scenario.recreate()
  ui.waitUntil(10000){ui.activity.model.prefs.value[lightKey]==true}
  ui.onNodeWithContentDescription("Kembali").performClick()
  ui.onNodeWithText("Anda").performClick()
  ui.onNodeWithText("Histori").assertExists()
 }
 @Test fun index(){
  assertTrue(Index.loaded)
  val titles=List(3000){"Bulan $it"}
  val rows=titles.joinToString("\n")
  val query="bulan 20"
  fun kotlinSearch()=titles.indices.filter{titles[it].contains("bulan",true)&&titles[it].contains("20")}.toIntArray()
  assertArrayEquals(kotlinSearch(),Index.search(rows,query))
  repeat(3){Index.search(rows,query);kotlinSearch()}
  val rust=measureNanoTime{repeat(20){Index.search(rows,query)}}
  val kotlin=measureNanoTime{repeat(20){kotlinSearch()}}
  Log.i("LumiIndex","3000 rows x20 JNI=$rust Kotlin=$kotlin ns, prepared input")
 }
 @Test fun continuity(){
  val m=ui.activity.model
  ui.waitUntil(45000){m.feed.isNotEmpty()||m.failed}
  assertTrue("NASA search",m.feed.isNotEmpty())
  val v=m.feed.first{it.id=="NHQ_2019_0311_Go Forward to the Moon"}
  ui.runOnIdle{m.open(v)}
  ui.waitUntil(60000){m.playing||m.playbackError}
  assertTrue("Media3",m.playing)
  Thread.sleep(1800)
  val p=ui.runOnIdle{m.player!!}
  val at=ui.runOnIdle{p.currentPosition}
  assertTrue(at>0)
  ui.activityRule.scenario.onActivity{it.onBackPressedDispatcher.onBackPressed()}
  ui.waitUntil(5000){m.mini}
  ui.runOnIdle{ui.activity.model.set(lightKey,false)}
  ui.waitUntil(10000){ui.activity.model.prefs.value[lightKey]==false}
  ui.onNodeWithContentDescription("Pengaturan").performClick()
  ui.onAllNodes(isToggleable())[0].performClick()
  ui.waitUntil(10000){m.prefs.value[lightKey]==true}
  ui.onAllNodesWithText(v.title)[0].performClick()
  ui.runOnIdle{
   assertFalse(m.mini)
   assertSame(p,m.player)
   assertTrue(p.currentPosition>=at)
   m.close()
   m.set(lightKey,false)
  }
 }
}
