package com.fm27.manager.data

import android.content.Context
import com.google.gson.Gson
import java.io.File

class SaveRepository(context: Context) {
    private val gson = Gson()
    private val saveFile = File(context.filesDir, "fm27_career_save.json")

    fun hasSave(): Boolean = saveFile.exists() && saveFile.length() > 10

    fun saveCareer(save: CareerSave) {
        try {
            saveFile.writeText(gson.toJson(save))
        } catch (_: Exception) {
            // Ignore write failure in edge storage conditions
        }
    }

    fun loadCareer(): CareerSave? {
        return try {
            if (!hasSave()) return null
            val json = saveFile.readText()
            gson.fromJson(json, CareerSave::class.java)
        } catch (_: Exception) {
            null
        }
    }

    fun deleteSave() {
        if (saveFile.exists()) saveFile.delete()
    }
}
