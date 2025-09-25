package com.example.telausuario

import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.telausuario.data.local.AppDatabase
import com.example.telausuario.data.local.Usuario
import com.example.telausuario.data.remote.RetrofitInstance
import com.example.telausuario.data.remote.UsuarioApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClientePlusApp() }
    }
}

@Composable
fun ClientePlusApp() {
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) { TelaCadastroComRoomERetrofit() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaCadastroComRoomERetrofit() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).usuarioDao() }
    val scope = rememberCoroutineScope()

    var nome by remember { mutableStateOf(TextFieldValue("")) }
    var email by remember { mutableStateOf(TextFieldValue("")) }
    var usuariosLocal by remember { mutableStateOf<List<Usuario>>(emptyList()) }
    var usuariosApi by remember { mutableStateOf<List<UsuarioApi>>(emptyList()) }
    var erroApi by remember { mutableStateOf<String?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }

    // Carrega Room e API
    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) { usuariosLocal = dao.buscarTodos() }
        scope.launch(Dispatchers.IO) {
            try { usuariosApi = RetrofitInstance.api.getUsuarios() }
            catch (_: Exception) { erroApi = "Falha ao carregar API." }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("ClientePlus (Room + Retrofit)", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(value = nome, onValueChange = { nome = it }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-mail") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val nomeOk = nome.text.isNotBlank()
                val emailOk = email.text.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.text).matches()
                if (!nomeOk) { msg = "Informe um nome."; return@Button }
                if (!emailOk) { msg = "E-mail inválido."; return@Button }
                scope.launch(Dispatchers.IO) {
                    dao.inserir(Usuario(nome = nome.text.trim(), email = email.text.trim()))
                    usuariosLocal = dao.buscarTodos()
                }
                nome = TextFieldValue(""); email = TextFieldValue("")
                msg = "Cliente cadastrado!"
            }) { Text("Cadastrar") }

            OutlinedButton(onClick = {
                scope.launch(Dispatchers.IO) {
                    val base = listOf("Ana","Bruno","Carla","Diego","Eduarda","Fernando","Gabriela",
                        "Hugo","Isabela","João","Karina","Leonardo","Mariana","Nicolas",
                        "Olivia","Paulo","Queila","Rafael","Sofia","Thiago")
                    base.forEachIndexed { i, n ->
                        dao.inserir(Usuario(nome = "$n ${i+1}", email = "user${i+1}@email.com"))
                    }
                    usuariosLocal = dao.buscarTodos()
                }
                msg = "20 clientes adicionados."
            }) { Text("Popular 20") }

            OutlinedButton(onClick = {
                scope.launch(Dispatchers.IO) {
                    dao.deletarTodos()
                    usuariosLocal = dao.buscarTodos()
                }
                msg = "Lista limpa."
            }) { Text("Limpar") }
        }

        if (msg != null) { Spacer(Modifier.height(6.dp)); Text(msg!!, color = MaterialTheme.colorScheme.primary) }

        Spacer(Modifier.height(12.dp))
        Text("📌 Clientes (Room):", style = MaterialTheme.typography.titleMedium)
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            items(usuariosLocal) { u ->
                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text("• ${u.nome}")
                    Text(u.email, style = MaterialTheme.typography.bodySmall)
                }
                Divider()
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("🌐 Usuários da API:", style = MaterialTheme.typography.titleMedium)
        if (erroApi != null) Text(erroApi!!, color = MaterialTheme.colorScheme.error)
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            items(usuariosApi) { u ->
                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text("• ${u.name}")
                    Text(u.email, style = MaterialTheme.typography.bodySmall)
                }
                Divider()
            }
        }
    }
}
