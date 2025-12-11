package com.example.myapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.lifecycleScope
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        val postClickListener: (Post) -> Unit = { postItem ->
            Log.d("ClickDebug", "Clicked item ID: ${postItem.id}")
            val intent = Intent(this, PostDetail::class.java).apply {
                putExtra("POST_ID", postItem.id)
            }
            startActivity(intent)
        }

        lifecycleScope.launch {
            val posts = fetchPosts()
            binding.recyclerView.adapter = PostAdapter(posts, clickListener = postClickListener)
        }
    }

    private suspend fun fetchPosts(): List<Post> = withContext(Dispatchers.IO) {
        val url = URL("https://jsonplaceholder.typicode.com/comments")
        val connection = url.openConnection() as HttpURLConnection
        val posts = mutableListOf<Post>()

        try {
            val inputStream = connection.inputStream
            val response = inputStream.bufferedReader().use { it.readText() }

            val jsonArray = JSONArray(response)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                posts.add(
                    Post(
                        postId = obj.getInt("postId"),
                        id = obj.getInt("id"),
                        name = obj.getString("name"),
                        email = obj.getString("email"),
                        body = obj.getString("body")
                    )
                )
            }
        } finally {
            connection.disconnect()
        }

        return@withContext posts
    }
}