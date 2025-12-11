package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.databinding.ActivityDetailBinding // NOTE: Requires activity_detail.xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.net.HttpURLConnection
import java.net.URL

class PostDetail : AppCompatActivity() {

    // Assumes you have created the layout 'activity_detail.xml'
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Use View Binding for activity_detail.xml
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbar // Assuming ID is 'toolbar'
        setSupportActionBar(toolbar)
        // --------------------------------------------------

        // Now these lines will work on the Toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Post Details"
        // Get the ID that was passed from MainActivity
        val postId = intent.getIntExtra("POST_ID", -1)

        if (postId != -1) {
            // Launch coroutine to fetch data for the specific post ID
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
        // This command tells Android to destroy the current screen (PostDetail).
        // When the current screen is gone, the previous screen (MainActivity) appears.
        finish()

        // Return true to indicate the event was handled.
        return true
    }
    // Network function to fetch a single JSON object using the ID
    private suspend fun fetchPostDetails(id: Int): Post = withContext(Dispatchers.IO) {
        // Construct URL for the specific ID (e.g., .../comments/123)
        val url = URL("https://jsonplaceholder.typicode.com/comments/$id")
        val connection = url.openConnection() as HttpURLConnection

        try {
            val inputStream = connection.inputStream
            val response = inputStream.bufferedReader().use(BufferedReader::readText)

            val obj = JSONObject(response)

            // Map the single JSON object back to a Post data class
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

    // Update UI with the post data
    private fun displayPostDetails(post: Post) {
        // NOTE: These IDs (tvDetailName, etc.) must exist in your activity_detail.xml
        binding.apply {
            tvName.text = post.name
            tvEmail.text = post.email
            tvBody.text = post.body

            // Display the IDs for verification
            tvid.text = "Comment ID: ${post.id}"
            tvPostId.text = "Post ID: ${post.postId}"
        }
    }
}