package com.example.codelearn.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

fun iconFor(key: String): ImageVector = when (key) {
    "html" -> Icons.Filled.Html
    "css" -> Icons.Filled.Css
    "js" -> Icons.Filled.Javascript
    "python" -> Icons.Filled.Terminal
    "java" -> Icons.Filled.Coffee
    "kotlin" -> Icons.Filled.Code
    "php" -> Icons.Filled.Php
    "laravel" -> Icons.Filled.Layers
    "react" -> Icons.Filled.Hub
    "cpp" -> Icons.Filled.Memory
    "sql" -> Icons.Filled.Storage
    "dbms" -> Icons.Filled.TableChart
    "android" -> Icons.Filled.Android
    "uiux" -> Icons.Filled.Brush
    "cs", "school" -> Icons.Filled.School
    "web" -> Icons.Filled.Language
    "code" -> Icons.Filled.Code
    "storage" -> Icons.Filled.Storage
    "brush" -> Icons.Filled.Brush
    else -> Icons.Filled.Code
}
