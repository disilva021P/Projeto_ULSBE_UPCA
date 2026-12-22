// Estado editável de uma versão no telemóvel e o JSON que o backoffice espera.
package pt.ipca.cuidas.ui.backoffice.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import pt.ipca.cuidas.models.backoffice.Versao

// Número fixo de linhas do formulário; as que ficarem vazias são ignoradas ao guardar.
const val MAX_OPCOES = 4
const val MAX_PASSOS = 6
const val MAX_LIGACOES = 3

class PassoEditavel(pergunta: String = "", acaoSim: String = "SEGUINTE", instrucaoSim: String = "",
                    acaoNao: String = "SEGUINTE", instrucaoNao: String = "") {
    var pergunta by mutableStateOf(pergunta)
    var acaoSim by mutableStateOf(acaoSim)
    var instrucaoSim by mutableStateOf(instrucaoSim)
    var acaoNao by mutableStateOf(acaoNao)
    var instrucaoNao by mutableStateOf(instrucaoNao)
}

class LigacaoEditavel(titulo: String = "", url: String = "") {
    var titulo by mutableStateOf(titulo)
    var url by mutableStateOf(url)
}

class FormularioVersao(val tipo: String) {
    var modulo by mutableStateOf("GERAL")
    var titulo by mutableStateOf("")
    var texto by mutableStateOf("")
    var explicacao by mutableStateOf("")
    var destino by mutableStateOf("LIGAR_SNS24")
    var fonte by mutableStateOf("")
    var dataRevisao by mutableStateOf("")
    var indiceCorreta by mutableStateOf<Int?>(null)
    var artigoId by mutableStateOf<Long?>(null)
    val opcoes = mutableStateListOf<String>()
    val passos = mutableStateListOf<PassoEditavel>()
    val ligacoes = mutableStateListOf<LigacaoEditavel>()

    // Copia uma versão do backoffice para o formulário.
    fun preencher(v: Versao) {
        modulo = v.modulo
        titulo = v.titulo.orEmpty()
        texto = v.texto.orEmpty()
        explicacao = v.explicacao.orEmpty()
        destino = v.destino ?: destino
        fonte = v.fonte.orEmpty()
        dataRevisao = v.dataRevisao.orEmpty()
        artigoId = v.artigoId
        opcoes.clear()
        opcoes.addAll(v.opcoes.map { it.texto })
        indiceCorreta = v.opcoes.indexOfFirst { it.correta }.takeIf { it >= 0 }
        passos.clear()
        passos.addAll(v.passos.map { PassoEditavel(it.pergunta, it.acaoSim, it.instrucaoSim.orEmpty(), it.acaoNao, it.instrucaoNao.orEmpty()) })
        ligacoes.clear()
        ligacoes.addAll(v.ligacoes.map { LigacaoEditavel(it.titulo, it.url) })
        completar()
    }

    // Linhas fixas do formulário; as que ficarem vazias são ignoradas ao guardar.
    fun completar() {
        while (opcoes.size < MAX_OPCOES) opcoes.add("")
        while (passos.size < MAX_PASSOS) passos.add(PassoEditavel())
        while (ligacoes.size < MAX_LIGACOES) ligacoes.add(LigacaoEditavel())
    }

    // JSON da versão no formato que o backoffice espera.
    fun json(): String = JSONObject().apply {
        put("tipo", tipo)
        put("modulo", modulo)
        put("titulo", titulo)
        put("texto", texto)
        put("explicacao", explicacao)
        if (tipo == "SINAL") put("destino", destino)
        put("fonte", fonte)
        if (dataRevisao.isNotBlank()) put("dataRevisao", dataRevisao)
        indiceCorreta?.let { put("indiceCorreta", it) }
        artigoId?.let { put("artigoId", it) }
        put("opcoes", JSONArray(opcoes.map { JSONObject().put("texto", it) }))
        put("passos", JSONArray(passos.map {
            JSONObject().put("pergunta", it.pergunta).put("acaoSim", it.acaoSim).put("instrucaoSim", it.instrucaoSim)
                .put("acaoNao", it.acaoNao).put("instrucaoNao", it.instrucaoNao)
        }))
        put("ligacoes", JSONArray(ligacoes.map { JSONObject().put("titulo", it.titulo).put("url", it.url) }))
    }.toString()
}
