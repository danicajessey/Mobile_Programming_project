package com.example.myapplication
import android.os.Parcelable
import kotlinx.parcelize.Parcelize
@Parcelize
data class Post(
    val postId: Int,
    val id: Int,
    val name: String,
    val email: String,
    val body: String
): Parcelable

