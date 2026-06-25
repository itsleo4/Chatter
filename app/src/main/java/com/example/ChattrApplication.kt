package com.example

import android.app.Application
import com.example.data.AppDatabase
import com.example.data.ChattrRepository

class ChattrApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { ChattrRepository(database) }
}
