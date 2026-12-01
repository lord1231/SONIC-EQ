package com.soniceq.audiotest

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import com.soniceq.audio.*
import com.soniceq.dsp.DspEngine
import com.soniceq.preset.FactoryPresets
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min

class AudioTestActivity : Activity() {
    private lateinit var player: AndroidPlayer
    private lateinit var am: AudioManager
    private lateinit var infoView: TextView
    private lateinit var globalProbeView: TextView
    private lateinit var fileView: TextView
    private lateinit var deviceSpinner: Spinner
    private lateinit var seek: SeekBar
    private val handler = Handler(Looper.getMainLooper())
    private var uri: Uri? = null
    private var presetIdx = 0
    private var bypass = false
    private var bassDb = 0f
    private var devices: List<OutputDevice> = emptyList()
    private var deviceCallback: AudioDeviceCallback? = null
    private var userSeeking = false

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun settings(): DspEngine.Settings {
        val b = FactoryPresets.all[presetIdx].settings
        return b.copy(bassDb = (b.bassDb + bassDb).coerceIn(-12f, 12f), enabled = !bypass)
    }
    private fun button(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() } }
    private fun db(v: Float) = if (v <= 1e-6f) -120.0 else 20 * log10(v.toDouble())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        am = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        player = AndroidPlayer(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(24), dp(16), dp(16)) }
        root.addView(TextView(this).apply { text = "SONIC EQ - audio path test"; textSize = 20f })
        fileView = TextView(this).apply { text = "No file selected" }
        root.addView(fileView)
        root.addView(button("Choose audio file") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "audio/*" }, 1)
        })
        root.addView(TextView(this).apply { text = "Preset" })
        root.addView(Spinner(this).apply {
            adapter = ArrayAdapter(this@AudioTestActivity, android.R.layout.simple_spinner_dropdown_item, FactoryPresets.all.map { it.name })
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { presetIdx = pos; push() }
                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        })
        root.addView(CheckBox(this).apply { text = "Bypass DSP (A/B compare)"; setOnCheckedChangeListener { _, c -> bypass = c; push() } })
        val bassLabel = TextView(this).apply { text = "Extra bass: 0 dB (live)" }
        root.addView(bassLabel)
        root.addView(SeekBar(this).apply {
            max = 24; progress = 12
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) { bassDb = (p - 12).toFloat(); bassLabel.text = "Extra bass: ${p - 12} dB (live)"; push() }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })
        root.addView(TextView(this).apply { text = "Output device (applies on next Play)" })
        deviceSpinner = Spinner(this); root.addView(deviceSpinner)
        refreshDevices()
        deviceCallback = AudioDevices.register(am) { runOnUiThread { refreshDevices() } }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(button("Play") { play() }); row.addView(button("Pause") { player.pause() }); row.addView(button("Stop") { player.stop() })
        root.addView(row)
        seek = SeekBar(this).apply {
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {}
                override fun onStartTrackingTouch(s: SeekBar?) { userSeeking = true }
                override fun onStopTrackingTouch(s: SeekBar?) { userSeeking = false; player.seekTo(progress.toLong()) }
            })
        }
        root.addView(seek)
        root.addView(button("Check system-wide audio support") {
            globalProbeView.text = "Checking Android global audio-effect support..."
            Thread {
                val result = GlobalAudioEffectProbe.run()
                runOnUiThread { globalProbeView.text = result.summary() }
            }.start()
        })
        globalProbeView = TextView(this).apply {
            text = "System-wide audio support has not been checked."
            textSize = 12f
            typeface = android.graphics.Typeface.MONOSPACE
        }
        root.addView(globalProbeView)
        infoView = TextView(this).apply { typeface = android.graphics.Typeface.MONOSPACE; textSize = 12f }
        root.addView(infoView)
        root.addView(button("Copy report to clipboard") {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("SONIC report", report())); Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
        })
        setContentView(ScrollView(this).apply { addView(root) })
        handler.post(object : Runnable { override fun run() { refreshInfo(); handler.postDelayed(this, 250) } })
    }

    private fun push() = player.updateSettings(settings())

    private fun refreshDevices() {
        devices = AudioDevices.outputs(am)
        val names = listOf("Automatic (system default)") + devices.map { "${it.name} [${it.kind}]" }
        val keep = deviceSpinner.selectedItemPosition.coerceAtLeast(0)
        deviceSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
        deviceSpinner.setSelection(min(keep, names.size - 1))
    }

    private fun play() {
        val u = uri ?: run { Toast.makeText(this, "Choose a file first", Toast.LENGTH_SHORT).show(); return }
        if (player.state == AndroidPlayer.State.PAUSED) { player.resume(); return }
        val sel = deviceSpinner.selectedItemPosition
        player.updateSettings(settings())
        player.play(u, if (sel > 0) devices.getOrNull(sel - 1)?.info else null)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK && data?.data != null) { uri = data.data; fileView.text = uri?.lastPathSegment ?: uri.toString() }
    }

    private fun mmss(ms: Long): String { val s = ms / 1000; return "%d:%02d".format(s / 60, s % 60) }

    private fun report(): String {
        val p = player.pipeline
        val n = AudioDevices.nativeOutputParams(am)
        val sel = deviceSpinner.selectedItemPosition
        val sb = StringBuilder()
        sb.append("device: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
        sb.append("native output: ${n.sampleRate} Hz, burst ${n.framesPerBuffer} frames\n")
        sb.append("state: ${player.state}  preset: ${FactoryPresets.all[presetIdx].name}  bypass: $bypass  extra bass: ${bassDb.toInt()} dB\n")
        sb.append("route: ${if (sel > 0) devices.getOrNull(sel - 1)?.let { "${it.name} [${it.kind}]" } else "automatic"}")
        (p?.sink as? AndroidAudioSink)?.let { sb.append("  preferred-device accepted: ${it.routeAccepted}") }
        sb.append('\n')
        if (p != null) {
            sb.append("source: ${p.source.sampleRate} Hz, ${p.source.channels} ch\n")
            sb.append("peak %.1f dBFS  rms %.1f dBFS\n".format(db(p.peak), db(p.rms)))
            sb.append("DSP load avg %.1f%%  max %.1f%% of real time (block %d frames)\n".format(p.avgLoad * 100, p.maxLoad * 100, p.blockFrames))
            sb.append("underruns: ${p.sink.underruns()}  buffer latency (estimate): %.1f ms\n".format(p.sink.latencyMs()))
            sb.append("blocks: ${p.blocks}\n")
        }
        sb.append("position: ${mmss(player.positionMs)} / ${mmss(player.durationMs)}")
        return sb.toString()
    }

    private fun refreshInfo() {
        infoView.text = report()
        if (!userSeeking) { seek.max = max(1, player.durationMs.toInt()); seek.progress = player.positionMs.toInt() }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        deviceCallback?.let { am.unregisterAudioDeviceCallback(it) }
        player.stop()
        super.onDestroy()
    }
}
