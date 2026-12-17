package com.lutfi.nusantaraai

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanApiActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_api)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarApi)
        toolbar.setNavigationOnClickListener { finish() }

        container = findViewById<LinearLayout>(R.id.containerApiKeys)

        val keys = ApiKeyManager.ambilKeys(this)
        if (keys.isEmpty()) tambahField("") else keys.forEach { tambahField(it) }

        findViewById<Button>(R.id.btnTambahApi).setOnClickListener { tambahField("") }

        findViewById<Button>(R.id.btnSimpanApi).setOnClickListener {
            val list = mutableListOf<String>()
            for (i in 0 until container.childCount) {
                val row = container.getChildAt(i) as? LinearLayout ?: continue
                val et = row.getChildAt(0) as? EditText ?: continue
                val v = et.text.toString().trim()
                if (v.isNotEmpty()) list.add(v)
            }
            ApiKeyManager.simpanKeys(this, list)
            if (list.isEmpty()) {
                Toast.makeText(this, "Kunci manual dikosongkan, memakai token bawaan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Tersimpan: ${list.size} kunci manual, didahulukan dari token bawaan", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnResetStatus).setOnClickListener {
            ApiKeyManager.resetStatusGagal(this)
            Toast.makeText(this, "Status kunci gagal direset", Toast.LENGTH_SHORT).show()
        }

        val spinnerModel = findViewById<Spinner>(R.id.spinPilihModel)
        val adapterModel = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, ModelAiManager.daftarModel)
        spinnerModel.adapter = adapterModel

        val modelTersimpan = ModelAiManager.getModelTerpilih(this)
        val posisi = ModelAiManager.daftarModel.indexOf(modelTersimpan)
        if (posisi >= 0) {
            spinnerModel.setSelection(posisi)
        }

        spinnerModel.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val modelDipilih = ModelAiManager.daftarModel[position]
                ModelAiManager.simpanModelTerpilih(this@PengaturanApiActivity, modelDipilih)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun tambahField(initial: String) {
        val row = LayoutInflater.from(this).inflate(R.layout.item_api_key, container, false) as LinearLayout
        val et = row.getChildAt(0) as? EditText ?: return
        val btn = row.getChildAt(1) as? Button ?: return
        et.setText(initial)
        btn.setOnClickListener { container.removeView(row) }
        container.addView(row)
    }
}