package com.shiguang.countdown

import android.app.DatePickerDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var events: MutableList<CountdownEvent>
    private lateinit var adapter: EventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvToday = findViewById<TextView>(R.id.tv_today)
        tvToday.text = SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINA).format(Date())

        events = CountdownStorage.loadEvents(this)

        val recycler = findViewById<RecyclerView>(R.id.recycler_events)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = EventAdapter(events) { ev ->
            showEventActions(ev)
        }
        recycler.adapter = adapter

        findViewById<ExtendedFloatingActionButton>(R.id.fab_add).setOnClickListener {
            showAddDialog()
        }

        findViewById<Button>(R.id.btn_pin_widget).setOnClickListener {
            requestPinDesktopWidget()
        }

        refreshHeroAndWidget()
    }

    private fun refreshHeroAndWidget() {
        val featured = CountdownStorage.getFeaturedEvent(this)
        findViewById<LinearLayout>(R.id.hero_card).setBackgroundResource(featured.backgroundRes())
        findViewById<TextView>(R.id.hero_status).text = "桌面焦点 · ${featured.statusLabel()}"
        findViewById<TextView>(R.id.hero_title).text = "${featured.emoji} ${featured.title}"
        findViewById<TextView>(R.id.hero_days).text = featured.absDays().toString()
        findViewById<TextView>(R.id.hero_date).text = featured.date

        CountdownWidgetProvider.updateAllWidgets(this)
    }

    private fun requestPinDesktopWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, CountdownWidgetProvider::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            manager.requestPinAppWidget(provider, null, null)
        } else {
            Toast.makeText(
                this,
                "请回到手机桌面长按空白处 → 选择「小组件 / 微件」→ 添加「拾光倒数卡片」",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showEventActions(ev: CountdownEvent) {
        val options = arrayOf("设为桌面卡片焦点", "删除这个倒数日")
        AlertDialog.Builder(this)
            .setTitle("${ev.emoji} ${ev.title}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        CountdownStorage.setFeaturedId(this, ev.id)
                        refreshHeroAndWidget()
                        Toast.makeText(this, "已同步更新桌面卡片", Toast.LENGTH_SHORT).show()
                    }
                    1 -> {
                        events.removeAll { it.id == ev.id }
                        CountdownStorage.saveEvents(this, events)
                        adapter.notifyDataSetChanged()
                        if (events.isNotEmpty()) {
                            refreshHeroAndWidget()
                        }
                    }
                }
            }
            .show()
    }

    private fun showAddDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_add_event, null)
        val inputTitle = view.findViewById<EditText>(R.id.input_title)
        val inputEmoji = view.findViewById<EditText>(R.id.input_emoji)
        val btnPickDate = view.findViewById<Button>(R.id.btn_pick_date)
        val spinnerTheme = view.findViewById<Spinner>(R.id.spinner_theme)

        val themeLabels = listOf("深海蓝", "落日橙", "森林绿", "曜石黑")
        val themeKeys = listOf("indigo", "sunset", "emerald", "obsidian")
        spinnerTheme.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, themeLabels)

        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7) }
        var selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
        btnPickDate.text = "目标日期：$selectedDate"

        btnPickDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, y, m, d ->
                    selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", y, m + 1, d)
                    btnPickDate.text = "目标日期：$selectedDate"
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        AlertDialog.Builder(this)
            .setTitle("新建倒数日")
            .setView(view)
            .setPositiveButton("保存") { _, _ ->
                val title = inputTitle.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "请输入事件名称", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val emoji = inputEmoji.text.toString().trim().ifEmpty { "🎉" }
                val theme = themeKeys[spinnerTheme.selectedItemPosition]
                val newEv = CountdownEvent(
                    id = "ev-${System.currentTimeMillis()}",
                    title = title,
                    date = selectedDate,
                    emoji = emoji,
                    theme = theme
                )
                events.add(0, newEv)
                CountdownStorage.saveEvents(this, events)
                CountdownStorage.setFeaturedId(this, newEv.id)
                adapter.notifyDataSetChanged()
                refreshHeroAndWidget()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    class EventAdapter(
        private val items: List<CountdownEvent>,
        private val onClick: (CountdownEvent) -> Unit
    ) : RecyclerView.Adapter<EventAdapter.VH>() {

        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val emoji: TextView = v.findViewById(R.id.item_emoji)
            val title: TextView = v.findViewById(R.id.item_title)
            val date: TextView = v.findViewById(R.id.item_date)
            val status: TextView = v.findViewById(R.id.item_status)
            val days: TextView = v.findViewById(R.id.item_days)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_countdown, parent, false)
            return VH(v)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val ev = items[position]
            holder.emoji.text = ev.emoji
            holder.title.text = ev.title
            holder.date.text = ev.date
            holder.status.text = ev.statusLabel()
            holder.days.text = "${ev.absDays()} 天"
            holder.itemView.setOnClickListener { onClick(ev) }
        }

        override fun getItemCount(): Int = items.size
    }
}
