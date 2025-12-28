package de.zb42.quotable

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import de.zb42.quotable.ui.theme.QuotableTheme
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button

const val ACTION_FETCH_QUOTE = "de.zb42.quotable.FETCH_QUOTE" // meldung abzufangen

class MainActivity : ComponentActivity() {
    //private lateinit var triggerFetchQuote: () -> Unit //wird erst in setContent vorhanden sein
    //alternativ flag setzen
    private val fetchRequested = mutableStateOf(false)

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            Log.d("QUOTE", "Broadcast received")
            if (intent?.action == ACTION_FETCH_QUOTE) {
                fetchRequested.value = true
            }
        }
    }
 

    override fun onDestroy() {
        unregisterReceiver(receiver)
        super.onDestroy()
    }
    override fun onCreate(savedInstanceState: Bundle?) { //methode überschreiben
        super.onCreate(savedInstanceState)
        //receiver anmelden
        registerReceiver(
            receiver,
            IntentFilter(ACTION_FETCH_QUOTE),
            Context.RECEIVER_EXPORTED
        )
        Log.d("QUOTE","register broadcast")

        //GUI Kram
        enableEdgeToEdge() //normaler Funktionsaufruf
        setContent {   //das : {...}  ist eine unbenannte Lambda funktion
            //setcontent selbst ist eine Methode von ComponentActivity
            // das ist also kurz für setContent ( () -> {...} )
            var quote by remember { mutableStateOf<String?>(null) }
            /* Kurzform für
                val quoteState = remember { mutableStateOf<String?>(null) }
                //remember über das rerendering heraus
                val quote = quoteState.value
             */


            //neu, jetzt hier, von außen wird nur ein flag gesetzt
            fun fetchQuote() {
                QuoteService.fetchQuote { result ->
                    quote = result
                }
            }
            LaunchedEffect(fetchRequested.value) {
                Log.d("QUOTE","fetchRequested geändert")
                if (fetchRequested.value) {
                    fetchRequested.value = false
                    fetchQuote()
                }
            }

            //egal woher, der event kommt
            /* alt, lateinit, neu fetchQuote hier
            triggerFetchQuote = { //neu Klasseneigenschaft initialisieren
                QuoteService.fetchQuote { result ->
                    quote = result
                }
            }*/
            /* alt, nur mit button
            fun triggerFetchQuote() {
                QuoteService.fetchQuote { result ->
                    quote = result
                }
            }*/
            QuotableTheme { //wieder {...} Lambda
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        Greeting(
                            name = "Android Guten Tag",
                            modifier = Modifier.padding(innerPadding)
                        )
                        QuoteBlock(
                            quote = quote,
                            onLoadQuote =  {fetchQuote()} //:: referenz, oder lambda {triggerFetchQuote()}
                        )
                    }
                }
                /* folgendes wäre die Langform für scaffold
                Scaffold( modifier = Modifier.fillMaxSize(),
                        content = () -> { //content wird anhand parameter position entschieden
                          (innerPadding) ->  //kurzform für Lambda gewählt
                            {
                              Greeting( name = "Android Guten Tag", modifier = Modifier.padding(innerPadding))
                            }
                         } //content aus klammern heraus
                  )
                 */
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    QuotableTheme {
        Greeting("Android")
    }
}

@Composable
fun QuoteBlock(
    quote: String?,
    onLoadQuote: () -> Unit
) {
    Column {
        Button(onClick = onLoadQuote) {
            Text("Load quote")
        }

        if (quote != null) {
            Text(quote)
        }
    }
}
