package com.nocta.vault.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nocta.vault.data.PasswordTools
import kotlinx.coroutines.delay

@Composable
fun AuroraBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "aurora")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Reverse),
        label = "auroraT",
    )
    val c1 = MaterialTheme.colorScheme.primary
    val c2 = MaterialTheme.colorScheme.tertiary
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.radialGradient(
                listOf(c1.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(w * (0.15f + 0.5f * t), h * 0.10f),
                radius = w * 0.95f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                listOf(c2.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(w * (0.95f - 0.5f * t), h * (0.92f - 0.12f * t)),
                radius = w * 0.9f,
            ),
        )
    }
}

@Composable
fun AnimatedLogo(modifier: Modifier = Modifier, logoSize: Dp = 104.dp) {
    val infinite = rememberInfiniteTransition(label = "logo")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "pulse",
    )
    val bob by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enter.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
    }
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Box(modifier.size(logoSize * 1.8f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val outer = this.size.minDimension / 2f
            val inner = outer * 0.55f
            drawCircle(
                color = primary.copy(alpha = (1f - pulse) * 0.28f),
                radius = inner + (outer - inner) * pulse,
            )
        }
        Box(
            Modifier
                .size(logoSize)
                .graphicsLayer {
                    scaleX = enter.value
                    scaleY = enter.value
                    translationY = bob * density
                }
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(primary, tertiary))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = onPrimary, modifier = Modifier.size(logoSize * 0.5f))
        }
    }
}

@Composable
fun Staggered(index: Int, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(80L * index)
        progress.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }
    Box(
        modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 36.dp.toPx()
        },
    ) { content() }
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {},
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        shape = MaterialTheme.shapes.medium,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }, onNext = { }),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                AnimatedContent(
                    targetState = visible,
                    transitionSpec = { (scaleIn(tween(180)) + fadeIn(tween(180))) togetherWith (scaleOut(tween(120)) + fadeOut(tween(120))) },
                    label = "eye",
                ) { v ->
                    Icon(
                        if (v) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (v) "Ocultar contraseña" else "Mostrar contraseña",
                    )
                }
            }
        },
    )
}

@Composable
fun StrengthMeter(score: Int, modifier: Modifier = Modifier) {
    val progress by animateFloatAsState(score / 4f, tween(400, easing = FastOutSlowInEasing), label = "strength")
    val scheme = MaterialTheme.colorScheme
    val target = when (score) {
        0, 1 -> scheme.error
        2 -> Color(0xFFF59E0B)
        3 -> scheme.tertiary
        else -> Color(0xFF22A06B)
    }
    val color by animateColorAsState(target, tween(400), label = "strengthColor")
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(scheme.surfaceVariant),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .graphicsLayer {
                        scaleX = progress.coerceAtLeast(0.04f)
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                    }
                    .clip(CircleShape)
                    .background(color),
            )
        }
        Spacer(Modifier.height(6.dp))
        AnimatedContent(
            targetState = PasswordTools.label(score),
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
            label = "strengthLabel",
        ) { text ->
            Text(text, style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}

@Composable
fun RequirementRow(text: String, met: Boolean) {
    val tint by animateColorAsState(
        if (met) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
        tween(300),
        label = "reqTint",
    )
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        AnimatedContent(
            targetState = met,
            transitionSpec = {
                scaleIn(spring(dampingRatio = 0.5f)) + fadeIn() togetherWith scaleOut() + fadeOut()
            },
            label = "reqIcon",
        ) { ok ->
            Icon(
                if (ok) Icons.Rounded.Check else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = tint)
    }
}

@Composable
fun ThemeChoice(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
        tween(300),
        label = "choiceBg",
    )
    val border by animateColorAsState(
        if (selected) scheme.primary else Color.Transparent,
        tween(300),
        label = "choiceBorder",
    )
    val scale by animateFloatAsState(
        if (selected) 1.18f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "choiceScale",
    )
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = container,
        border = BorderStroke(2.dp, border),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp).graphicsLayer { scaleX = scale; scaleY = scale },
                tint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun AnimatedCheck(modifier: Modifier = Modifier) {
    val circle = remember { Animatable(0f) }
    val tick = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        circle.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
        tick.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
    }
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier.size(132.dp)) {
        val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val inset = stroke.width
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        drawArc(
            color = color.copy(alpha = 0.18f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * circle.value,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke,
        )
        val full = Path().apply {
            moveTo(size.width * 0.30f, size.height * 0.52f)
            lineTo(size.width * 0.45f, size.height * 0.66f)
            lineTo(size.width * 0.72f, size.height * 0.36f)
        }
        val measure = PathMeasure()
        measure.setPath(full, false)
        val part = Path()
        measure.getSegment(0f, measure.length * tick.value, part, true)
        drawPath(part, color, style = stroke)
    }
}
