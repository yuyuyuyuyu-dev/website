package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily

@Composable
fun SectionHeading(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    titleStyle: TextStyle = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionEyebrow(text = eyebrow)
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = titleStyle,
        )
        if (description != null) {
            Text(
                text = description,
                modifier = Modifier.widthIn(max = 640.dp),
                fontSize = 15.sp,
                lineHeight = 25.sp,
                color = GruvboxLight.textSecondary,
            )
        }
    }
}

@Composable
fun SectionEyebrow(text: String) {
    Text(
        text = text,
        fontFamily = LocalCodeFontFamily.current,
        fontSize = 14.sp,
        color = GruvboxLight.textMuted,
    )
}
