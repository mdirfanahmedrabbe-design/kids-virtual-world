package com.irfan.kidsvirtualworld.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irfan.kidsvirtualworld.ui.theme.CardWhite
import com.irfan.kidsvirtualworld.ui.theme.Ink
import com.irfan.kidsvirtualworld.ui.theme.InkSoft
import com.irfan.kidsvirtualworld.ui.theme.LineSoft
import com.irfan.kidsvirtualworld.ui.theme.Orange
import com.irfan.kidsvirtualworld.ui.theme.YellowSoft

/** White rounded card with a soft border, used on every screen. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    color: Color = CardWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        border = BorderStroke(1.5.dp, LineSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

/** Big, easy-to-tap button for a low-end phone. */
@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Orange,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    height: Dp = 56.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = height),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = contentColor,
            disabledContainerColor = LineSoft,
            disabledContentColor = InkSoft
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(text = text, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Small coloured label such as "স্বয়ংক্রিয়ভাবে শেষ হয়েছে". */
@Composable
fun StatusPill(text: String, background: Color, foreground: Color = Ink, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = background, shape = RoundedCornerShape(50)) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = foreground,
            lineHeight = 17.sp
        )
    }
}

/** Small yellow box that shows the learning point of a step. */
@Composable
fun LearningBox(learningEn: String, learningBn: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), color = YellowSoft, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("আজকের শিক্ষা", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = InkSoft)
            Text(learningEn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, lineHeight = 21.sp)
            Text(learningBn, fontSize = 14.sp, color = InkSoft, lineHeight = 20.sp)
        }
    }
}
