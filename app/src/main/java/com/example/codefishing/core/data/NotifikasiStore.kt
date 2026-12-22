package com.example.codefishing.core.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Preferensi pengingat pakan. Disimpan di SharedPreferences karena juga dibaca oleh
 * BroadcastReceiver alarm di proses terpisah.
 */
class NotifikasiStore(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("codefishing_notifikasi", Context.MODE_PRIVATE)

    private val _pengingat = MutableStateFlow(sp.getBoolean(KEY_PENGINGAT, false))
    val pengingat: StateFlow<Boolean> = _pengingat.asStateFlow()

    val pengingatAktif: Boolean get() = _pengingat.value

    fun setPengingat(aktif: Boolean) {
        _pengingat.value = aktif
        sp.edit { putBoolean(KEY_PENGINGAT, aktif) }
    }

    private companion object {
        const val KEY_PENGINGAT = "pengingat_pakan"
    }
}
