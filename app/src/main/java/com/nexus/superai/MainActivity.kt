package com.nexus.superai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Bg = Color(0xFF080D0A)
private val Panel = Color(0xFF121B16)
private val Lime = Color(0xFFB8FF38)
private val TextMain = Color(0xFFF0F5EF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexusApp() }
    }
}

data class ChatLine(val role: String, val text: String)

@Composable
fun NexusApp() {
    var apiKey by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("PRONTO · CONECTE UMA CHAVE DE API") }
    val lines = remember { mutableStateListOf(
        ChatLine("NEXUS", "NEXUS SUPER AI 2.0\\nAssistente experimental para programação, análise técnica e criação de projetos. Informe sua chave de API para usar o modelo remoto.")
    ) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Lime, background = Bg, surface = Panel,
        onPrimary = Color.Black, onBackground = TextMain, onSurface = TextMain
    )) {
        Column(
            Modifier.fillMaxSize().background(Bg).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("NEXUS // SUPER AI", style = MaterialTheme.typography.headlineSmall, color = Lime)
            Text("ENGINE 2.0  •  ANDROID LAB  •  MODEL CONNECTOR", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
            Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CHAVE DA API", color = Lime, style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = apiKey, onValueChange = { apiKey = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Cole sua chave Gemini API") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                    Text("A chave fica apenas na memória desta tela; não a inclua em APKs compartilhados.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                }
            }
            Surface(Modifier.weight(1f), color = Panel, shape = RoundedCornerShape(14.dp)) {
                LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(lines) { line ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(line.role, color = if (line.role == "NEXUS") Lime else Color(0xFF77D7FF), style = MaterialTheme.typography.labelMedium)
                            Text(line.text, color = TextMain, style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider(color = Color(0xFF29372E))
                    }
                }
            }
            OutlinedTextField(
                value = prompt, onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Descreva o que você quer criar ou analisar...") },
                minLines = 2, maxLines = 5
            )
            Button(
                onClick = {
                    val question = prompt.trim()
                    val key = apiKey.trim()
                    if (question.isEmpty()) { status = "DIGITE UMA SOLICITAÇÃO"; return@Button }
                    if (key.isEmpty()) { status = "INFORME SUA CHAVE DE API"; return@Button }
                    lines.add(ChatLine("VOCÊ", question))
                    prompt = ""
                    busy = true
                    status = "PROCESSANDO SOLICITAÇÃO..."
                    scope.launch {
                        val answer = withContext(Dispatchers.IO) { callGemini(key, question) }
                        lines.add(ChatLine("NEXUS", answer))
                        status = if (answer.startsWith("Falha:")) "ERRO · VERIFIQUE A CHAVE E A CONEXÃO" else "RESPOSTA RECEBIDA"
                        busy = false
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Color.Black)
            ) { Text(if (busy) "PROCESSANDO..." else "EXECUTAR NO MODELO") }
            Text(status, color = if (busy) Lime else Color.LightGray, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun callGemini(apiKey: String, question: String): String {
    var connection: HttpURLConnection? = null
    return try {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + java.net.URLEncoder.encode(apiKey, "UTF-8"))
        connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 60000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
        }
        val system = "Você é o NEXUS SUPER AI, assistente técnico. Planeje tarefas complexas em etapas verificáveis. Para código, forneça implementações concretas, explique dependências e nunca afirme que executou testes que não realizou. Diferencie fatos, hipóteses e limitações."
        val parts = JSONArray()
            .put(JSONObject().put("text", system + "\\n\\nPedido do usuário:\\n" + question))
        val body = JSONObject().put("contents", JSONArray().put(
            JSONObject().put("role", "user").put("parts", parts)
        )).toString()
        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val raw = stream.bufferedReader().use { it.readText() }
        if (code !in 200..299) {
            val msg = try { JSONObject(raw).optJSONObject("error")?.optString("message") ?: raw } catch (_: Exception) { raw }
            "Falha: HTTP $code — $msg"
        } else {
            val root = JSONObject(raw)
            root.optJSONArray("candidates")?.optJSONObject(0)
                ?.optJSONObject("content")?.optJSONArray("parts")
                ?.let { arr -> (0 until arr.length()).mapNotNull { arr.optJSONObject(it)?.optString("text") }.joinToString("\\n") }
                ?.takeIf { it.isNotBlank() } ?: "Falha: o modelo não retornou texto."
        }
    } catch (e: Exception) {
        "Falha: ${e.javaClass.simpleName}: ${e.message ?: "erro de conexão"}"
    } finally {
        connection?.disconnect()
    }
}
