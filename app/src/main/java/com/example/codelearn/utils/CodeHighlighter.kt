package com.example.codelearn.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** Lightweight regex based syntax highlighting for the code editor. */
class CodeHighlighter(private val language: String, private val dark: Boolean) : VisualTransformation {

    private val keywordColor = if (dark) Color(0xFFC4B5FD) else Color(0xFF7C3AED)
    private val stringColor = if (dark) Color(0xFF86EFAC) else Color(0xFF15803D)
    private val numberColor = if (dark) Color(0xFFFDBA74) else Color(0xFFC2410C)
    private val commentColor = if (dark) Color(0xFF94A3B8) else Color(0xFF64748B)

    private val keywords: Set<String> = when (language) {
        "python" -> setOf("def", "return", "if", "elif", "else", "for", "while", "in", "import", "from", "class", "print", "input", "int", "str", "len", "range", "True", "False", "None", "and", "or", "not")
        "javascript" -> setOf("const", "let", "var", "function", "return", "if", "else", "for", "while", "require", "console", "new", "true", "false", "null", "class", "of", "in")
        "java" -> setOf("public", "private", "static", "void", "class", "int", "long", "double", "String", "new", "return", "if", "else", "for", "while", "import", "boolean", "true", "false")
        "kotlin" -> setOf("fun", "val", "var", "if", "else", "for", "while", "return", "class", "readLine", "println", "print", "true", "false", "null", "in", "when")
        "cpp" -> setOf("int", "long", "double", "char", "void", "return", "if", "else", "for", "while", "include", "using", "namespace", "std", "cin", "cout", "string", "true", "false", "new", "delete")
        "php" -> setOf("echo", "function", "return", "if", "else", "foreach", "for", "while", "trim", "fgets", "STDIN", "strlen", "true", "false", "null", "php")
        "sql" -> setOf("SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "CREATE", "TABLE", "UPDATE", "DELETE", "ORDER", "BY", "GROUP", "LIMIT", "COUNT", "SUM", "AVG", "MAX", "MIN", "AND", "OR", "AS", "DESC", "ASC", "INTEGER", "TEXT", "PRIMARY", "KEY")
        else -> emptySet()
    }

    private val numberRegex = Regex("\\b\\d+(\\.\\d+)?\\b")
    private val wordRegex = Regex("[A-Za-z_][A-Za-z_0-9]*")
    private val stringRegex = Regex("\"([^\"\\\\\\n]|\\\\.)*\"|'([^'\\\\\\n]|\\\\.)*'")
    private val commentRegex: Regex = when (language) {
        "python" -> Regex("#.*")
        "sql" -> Regex("--.*")
        "php" -> Regex("(//|#).*")
        else -> Regex("//.*")
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val s = text.text
        val b = AnnotatedString.Builder(s)
        fun paint(range: IntRange, color: Color) = b.addStyle(SpanStyle(color = color), range.first, range.last + 1)
        numberRegex.findAll(s).forEach { paint(it.range, numberColor) }
        wordRegex.findAll(s).forEach {
            val w = if (language == "sql") it.value.uppercase() else it.value
            if (w in keywords) paint(it.range, keywordColor)
        }
        stringRegex.findAll(s).forEach { paint(it.range, stringColor) }
        commentRegex.findAll(s).forEach { paint(it.range, commentColor) }
        return TransformedText(b.toAnnotatedString(), OffsetMapping.Identity)
    }
}
