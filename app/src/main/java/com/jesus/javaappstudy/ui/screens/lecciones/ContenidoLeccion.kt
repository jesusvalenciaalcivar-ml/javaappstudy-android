package com.jesus.javaappstudy.ui.screens.lecciones

import android.view.RoundedCorner
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp

@Composable
fun ContenidoLeccion(texto: String, modifier: Modifier= Modifier){
    val partes = texto.split("```")

    Column(modifier = modifier) {
        partes.forEachIndexed { indice, parte ->
            val contenido = parte.trim('\n')
            if(contenido.isBlank()) return@forEachIndexed

            val esCodigo = indice % 2==1

            if (esCodigo){
                BloqueCodigo(codigo = contenido)
            }else{
                Text(
                    text = contenido,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

// Paleta estilo Material Theme "Deep Ocean" (IntelliJ)
private val FondoCodigo = Color(0xFF0F111A)
private val TextoCodigo = Color(0xFFB6BAC5)
private val ColorPalabraClave = Color(0xFFC792EA)
private val ColorString = Color(0xFFC3E88D)
private val ColorComentario = Color(0xFF697098)
private val ColorAnotacion = Color(0xFFFFCB6B)
private val ColorNumero = Color(0xFFF78C6C)
private val ColorMetodo = Color(0xFF82AAFF)
private val ColorTipo = Color(0xFFFFCB6B)

private val PALABRAS_CLAVE_JAVA = listOf(
    "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
    "class", "const", "continue", "default", "do", "double", "else", "enum",
    "extends", "final", "finally", "float", "for", "goto", "if", "implements",
    "import", "instanceof", "int", "interface", "long", "native", "new",
    "package", "private", "protected", "public", "record", "return", "sealed",
    "short", "static", "strictfp", "super", "switch", "synchronized", "this",
    "throw", "throws", "transient", "try", "var", "void", "volatile", "while",
    "yield", "true", "false", "null"
)

private val PATRON_TOKENS_JAVA = Regex(
    "(?<COMENTARIO>//[^\n]*|/\\*[\\s\\S]*?\\*/)" +
        "|(?<STRING>\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')" +
        "|(?<ANOTACION>@[A-Za-z_][A-Za-z0-9_]*)" +
        "|(?<PALABRACLAVE>\\b(?:${PALABRAS_CLAVE_JAVA.joinToString("|")})\\b)" +
        "|(?<NUMERO>\\b\\d+\\.?\\d*[fFdDlL]?\\b)" +
        "|(?<METODO>\\b[A-Za-z_][A-Za-z0-9_]*(?=\\())" +
        "|(?<TIPO>\\b[A-Z][A-Za-z0-9_]*\\b)"
)

private fun resaltarCodigoJava(codigo: String) = buildAnnotatedString {
    append(codigo)

    for (match in PATRON_TOKENS_JAVA.findAll(codigo)) {
        val grupos = match.groups as MatchNamedGroupCollection
        val color = when {
            grupos["COMENTARIO"] != null -> ColorComentario
            grupos["STRING"] != null -> ColorString
            grupos["ANOTACION"] != null -> ColorAnotacion
            grupos["PALABRACLAVE"] != null -> ColorPalabraClave
            grupos["NUMERO"] != null -> ColorNumero
            grupos["METODO"] != null -> ColorMetodo
            grupos["TIPO"] != null -> ColorTipo
            else -> null
        } ?: continue

        val cursiva = grupos["COMENTARIO"] != null
        addStyle(
            SpanStyle(color = color, fontStyle = if (cursiva) FontStyle.Italic else FontStyle.Normal),
            match.range.first,
            match.range.last + 1
        )
    }
}

@Composable
private fun BloqueCodigo(codigo: String){
    val codigoResaltado = remember(codigo) { resaltarCodigoJava(codigo) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(FondoCodigo)
            .horizontalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            text = codigoResaltado,
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoCodigo
        )
    }
}