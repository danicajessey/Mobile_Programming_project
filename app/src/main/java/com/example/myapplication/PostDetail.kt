package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.databinding.ActivityDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

class PostDetail : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Post Details"
        val postId = intent.getIntExtra("POST_ID", -1)

        if (postId != -1) {
            lifecycleScope.launch {
                try {
                    val post = fetchPostDetails(postId)
                    displayPostDetails(post)
                } catch (e: Exception) {
                    Toast.makeText(this@PostDetail, "Error loading post details.", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            }
        } else {
            Toast.makeText(this, "No valid Post ID found.", Toast.LENGTH_SHORT).show()
        }

    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    private suspend fun fetchPostDetails(id: Int): Post = withContext(Dispatchers.IO) {
        val url = URL("https://jsonplaceholder.typicode.com/comments/$id")
        val connection = url.openConnection() as HttpURLConnection

        try {
            val inputStream = connection.inputStream
            val response = inputStream.bufferedReader().use(BufferedReader::readText)

            val obj = JSONObject(response)

            return@withContext Post(
                postId = obj.getInt("postId"),
                id = obj.getInt("id"),
                name = obj.getString("name"),
                email = obj.getString("email"),
                body = obj.getString("body")
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun displayPostDetails(post: Post) {
        binding.apply {
            tvName.text = post.name
            tvEmail.text = post.email
            tvBody.text = post.body

            tvid.text = "Comment ID: ${post.id}"
            tvPostId.text = "Post ID: ${post.postId}"
        }
    }
}