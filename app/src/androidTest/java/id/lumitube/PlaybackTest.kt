package id.lumitube

import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.Assert.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class PlaybackTest {
 @Test fun realVideo() {
  val inst=InstrumentationRegistry.getInstrumentation()
  val ready=CountDownLatch(1)
  lateinit var p:ExoPlayer
  var failure:PlaybackException?=null
  inst.runOnMainSync {
   p=ExoPlayer.Builder(inst.targetContext).build()
   p.addListener(object:Player.Listener{
    override fun onIsPlayingChanged(isPlaying:Boolean){ if(isPlaying) ready.countDown() }
    override fun onPlayerError(error:PlaybackException){ failure=error; ready.countDown() }
   })
   p.setMediaItem(MediaItem.fromUri("https://images-assets.nasa.gov/video/NHQ_2019_0311_Go%20Forward%20to%20the%20Moon/NHQ_2019_0311_Go%20Forward%20to%20the%20Moon~small.mp4"))
   p.prepare()
   p.play()
  }
  try {
   assertTrue(ready.await(60,TimeUnit.SECONDS))
   failure?.let{throw it}
   Thread.sleep(2200)
   var at=0L
   inst.runOnMainSync {p.pause(); at=p.currentPosition}
   assertTrue(at>300)
   Thread.sleep(900)
   inst.runOnMainSync {assertTrue(kotlin.math.abs(p.currentPosition-at)<120);p.play()}
   Thread.sleep(2000)
   inst.runOnMainSync {assertTrue(p.currentPosition>at+300);assertNotNull(p.videoFormat)}
  } finally {inst.runOnMainSync {p.release()}}
 }
}
