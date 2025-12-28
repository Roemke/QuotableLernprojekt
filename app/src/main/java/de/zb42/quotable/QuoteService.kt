package de.zb42.quotable

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray


object QuoteService {

    private val client = OkHttpClient()

    fun fetchQuote(onResult: (String) -> Unit) {
        Thread {
            try {
                val request = Request.Builder()
                    .url("https://zenquotes.io/api/random")
                    .build()

                val response = client.newCall(request).execute()
                val body = response.body?.string().orEmpty()

                val array = JSONArray(body)
                val quoteObject = array.getJSONObject(0)
                val quote = quoteObject.getString("q")
                val author = quoteObject.getString("a")
                onResult("$quote [$author]")
            } catch (e: Exception) {
                onResult("ERROR: ${e.message}")
            }
        }.start()
    }
}
