package br.com.ryan.todolistfirebaseauthentication.model

import com.google.firebase.firestore.PropertyName

data class Task(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    @get:PropertyName("isDone")
    val isDone: Boolean = false,
    val userId: String = ""
)