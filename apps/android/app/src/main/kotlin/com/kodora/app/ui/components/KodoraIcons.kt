package com.kodora.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Escopo auxiliar para desenhar ícones vetoriais em uma grade normalizada de 24x24,
 * preservando traço óptico uniforme de 2.dp em qualquer escala.
 */
private class IconDrawScope(
    private val drawScope: DrawScope,
    private val unit: Float,
    private val offsetX: Float,
    private val offsetY: Float,
    private val stroke: Stroke,
) {
    fun x(value: Float): Float = offsetX + value * unit
    fun y(value: Float): Float = offsetY + value * unit

    fun strokePath(color: Color, build: NormalizedPath.() -> Unit) {
        val path = Path()
        NormalizedPath(path, ::x, ::y).build()
        drawScope.drawPath(path = path, color = color, style = stroke)
    }

    fun fillPath(color: Color, build: NormalizedPath.() -> Unit) {
        val path = Path()
        NormalizedPath(path, ::x, ::y).build()
        drawScope.drawPath(path = path, color = color)
    }

    fun strokeCircle(color: Color, cx: Float, cy: Float, radius: Float) {
        drawScope.drawCircle(
            color = color,
            radius = radius * unit,
            center = Offset(x(cx), y(cy)),
            style = stroke,
        )
    }

    fun fillCircle(color: Color, cx: Float, cy: Float, radius: Float) {
        drawScope.drawCircle(
            color = color,
            radius = radius * unit,
            center = Offset(x(cx), y(cy)),
        )
    }

    fun strokeRoundRect(
        color: Color,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        radius: Float,
    ) {
        drawScope.drawRoundRect(
            color = color,
            topLeft = Offset(x(left), y(top)),
            size = Size(width * unit, height * unit),
            cornerRadius = CornerRadius(radius * unit),
            style = stroke,
        )
    }

    fun strokeArc(
        color: Color,
        left: Float,
        top: Float,
        diameter: Float,
        startAngle: Float,
        sweepAngle: Float,
    ) {
        drawScope.drawArc(
            color = color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(x(left), y(top)),
            size = Size(diameter * unit, diameter * unit),
            style = stroke,
        )
    }
}

private class NormalizedPath(
    private val path: Path,
    private val mapX: (Float) -> Float,
    private val mapY: (Float) -> Float,
) {
    fun moveTo(vx: Float, vy: Float) = path.moveTo(mapX(vx), mapY(vy))

    fun lineTo(vx: Float, vy: Float) = path.lineTo(mapX(vx), mapY(vy))

    fun cubicTo(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        x3: Float,
        y3: Float,
    ) = path.cubicTo(mapX(x1), mapY(y1), mapX(x2), mapY(y2), mapX(x3), mapY(y3))

    fun close() = path.close()
}

@Composable
private fun KodoraIconCanvas(
    modifier: Modifier,
    onDraw: IconDrawScope.() -> Unit,
) {
    Canvas(modifier = modifier) {
        val unit = minOf(size.width, size.height) / 24f
        val offsetX = (size.width - 24f * unit) / 2f
        val offsetY = (size.height - 24f * unit) / 2f
        val stroke = Stroke(
            width = 2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        IconDrawScope(this, unit, offsetX, offsetY, stroke).onDraw()
    }
}

@Composable
fun FlameIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(12.5f, 3f)
            cubicTo(17f, 6.8f, 19f, 10.4f, 19f, 14.2f)
            cubicTo(19f, 18f, 15.9f, 21f, 12f, 21f)
            cubicTo(8.1f, 21f, 5f, 18f, 5f, 14.2f)
            cubicTo(5f, 11.4f, 6.4f, 9f, 7.8f, 7.6f)
            cubicTo(7.8f, 9.6f, 9f, 10.8f, 10.2f, 11.2f)
            cubicTo(9.8f, 8.2f, 10.8f, 5.4f, 12.5f, 3f)
            close()
        }
    }
}

@Composable
fun BoltIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(13.5f, 3f)
            lineTo(5f, 14f)
            lineTo(11.5f, 14f)
            lineTo(10.5f, 21f)
            lineTo(19f, 10f)
            lineTo(12.5f, 10f)
            close()
        }
    }
}

@Composable
fun RoadmapIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    KodoraIconCanvas(modifier) {
        strokeCircle(tint, cx = 6.5f, cy = 6.5f, radius = 2.5f)
        strokeCircle(tint, cx = 17.5f, cy = 17.5f, radius = 2.5f)
        strokePath(tint) {
            moveTo(9f, 6.5f)
            lineTo(15.5f, 6.5f)
            cubicTo(19f, 6.5f, 19f, 12f, 15.5f, 12f)
            lineTo(8.5f, 12f)
            cubicTo(5f, 12f, 5f, 17.5f, 8.5f, 17.5f)
            lineTo(15f, 17.5f)
        }
    }
}

@Composable
fun ProfileIcon(tint: Color, modifier: Modifier = Modifier.size(20.dp)) {
    KodoraIconCanvas(modifier) {
        strokeCircle(tint, cx = 12f, cy = 7f, radius = 3.2f)
        strokePath(tint) {
            moveTo(5f, 20f)
            cubicTo(5f, 15.8f, 8.1f, 14f, 12f, 14f)
            cubicTo(15.9f, 14f, 19f, 15.8f, 19f, 20f)
        }
    }
}

@Composable
fun CheckIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(4.5f, 12.5f)
            lineTo(9.5f, 17.5f)
            lineTo(19.5f, 6.5f)
        }
    }
}

@Composable
fun PlayIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(7.5f, 5f)
            lineTo(18.5f, 12f)
            lineTo(7.5f, 19f)
            close()
        }
    }
}

@Composable
fun LockIcon(tint: Color, modifier: Modifier = Modifier.size(15.dp)) {
    KodoraIconCanvas(modifier) {
        strokeRoundRect(
            color = tint,
            left = 5f,
            top = 10.5f,
            width = 14f,
            height = 10f,
            radius = 2.5f,
        )
        strokePath(tint) {
            moveTo(8f, 10.5f)
            lineTo(8f, 7.5f)
            cubicTo(8f, 4.3f, 16f, 4.3f, 16f, 7.5f)
            lineTo(16f, 10.5f)
        }
    }
}

@Composable
fun CodeBracketsIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(8.5f, 7f)
            lineTo(3.5f, 12f)
            lineTo(8.5f, 17f)
            moveTo(13.5f, 5f)
            lineTo(10.5f, 19f)
            moveTo(15.5f, 7f)
            lineTo(20.5f, 12f)
            lineTo(15.5f, 17f)
        }
    }
}

@Composable
fun RefreshIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokeArc(
            color = tint,
            left = 5f,
            top = 5f,
            diameter = 14f,
            startAngle = 35f,
            sweepAngle = 280f,
        )
        strokePath(tint) {
            moveTo(16.95f, 3.6f)
            lineTo(16.95f, 7.05f)
            lineTo(13.5f, 7.05f)
        }
    }
}

@Composable
fun TrophyIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(7.5f, 4.5f)
            lineTo(16.5f, 4.5f)
            lineTo(16.5f, 9.5f)
            cubicTo(16.5f, 12.6f, 14.5f, 14.5f, 12f, 14.5f)
            cubicTo(9.5f, 14.5f, 7.5f, 12.6f, 7.5f, 9.5f)
            close()

            moveTo(7.5f, 6f)
            lineTo(5f, 6f)
            cubicTo(3.8f, 6f, 3.8f, 10.5f, 5.5f, 10.5f)
            lineTo(7.5f, 10.5f)

            moveTo(16.5f, 6f)
            lineTo(19f, 6f)
            cubicTo(20.2f, 6f, 20.2f, 10.5f, 18.5f, 10.5f)
            lineTo(16.5f, 10.5f)

            moveTo(12f, 14.5f)
            lineTo(12f, 19.5f)
            moveTo(8f, 19.5f)
            lineTo(16f, 19.5f)
        }
    }
}

@Composable
fun ChevronDownIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(6f, 9.5f)
            lineTo(12f, 15.5f)
            lineTo(18f, 9.5f)
        }
    }
}

@Composable
fun ChevronRightIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(9.5f, 6f)
            lineTo(15.5f, 12f)
            lineTo(9.5f, 18f)
        }
    }
}

@Composable
fun ClockIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokeCircle(tint, cx = 12f, cy = 12f, radius = 8.5f)
        strokePath(tint) {
            moveTo(12f, 7.5f)
            lineTo(12f, 12f)
            lineTo(15.2f, 14f)
        }
    }
}

@Composable
fun TargetIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokeCircle(tint, cx = 12f, cy = 12f, radius = 8.5f)
        strokeCircle(tint, cx = 12f, cy = 12f, radius = 4.5f)
        fillCircle(tint, cx = 12f, cy = 12f, radius = 1.1f)
    }
}

@Composable
fun CompassIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokeCircle(tint, cx = 12f, cy = 12f, radius = 8.5f)
        strokePath(tint) {
            moveTo(15.4f, 8.6f)
            lineTo(13.4f, 13.4f)
            lineTo(8.6f, 15.4f)
            lineTo(10.6f, 10.6f)
            close()
        }
    }
}

@Composable
fun LogoutIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(10f, 4.5f)
            lineTo(6.5f, 4.5f)
            cubicTo(5.2f, 4.5f, 4.5f, 5.2f, 4.5f, 6.5f)
            lineTo(4.5f, 17.5f)
            cubicTo(4.5f, 18.8f, 5.2f, 19.5f, 6.5f, 19.5f)
            lineTo(10f, 19.5f)

            moveTo(10f, 12f)
            lineTo(19.5f, 12f)
            moveTo(15.5f, 8f)
            lineTo(19.5f, 12f)
            lineTo(15.5f, 16f)
        }
    }
}

@Composable
fun SparkleIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(12f, 3.5f)
            cubicTo(12.3f, 9.2f, 14.8f, 11.7f, 20.5f, 12f)
            cubicTo(14.8f, 12.3f, 12.3f, 14.8f, 12f, 20.5f)
            cubicTo(11.7f, 14.8f, 9.2f, 12.3f, 3.5f, 12f)
            cubicTo(9.2f, 11.7f, 11.7f, 9.2f, 12f, 3.5f)
            close()
        }
    }
}

@Composable
fun CloseIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }
}

@Composable
fun HeartIcon(
    tint: Color,
    filled: Boolean = true,
    modifier: Modifier = Modifier.size(18.dp),
) {
    val heartShape: NormalizedPath.() -> Unit = {
        moveTo(12f, 6.8f)
        cubicTo(10.2f, 4.1f, 5.2f, 4.3f, 4.2f, 8.2f)
        cubicTo(3.4f, 11.6f, 6.5f, 15.2f, 12f, 19.8f)
        cubicTo(17.5f, 15.2f, 20.6f, 11.6f, 19.8f, 8.2f)
        cubicTo(18.8f, 4.3f, 13.8f, 4.1f, 12f, 6.8f)
        close()
    }
    KodoraIconCanvas(modifier) {
        if (filled) {
            fillPath(tint, heartShape)
        }
        strokePath(tint, heartShape)
    }
}

@Composable
fun UndoIcon(tint: Color, modifier: Modifier = Modifier.size(16.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(8.5f, 5f)
            lineTo(4.5f, 9f)
            lineTo(8.5f, 13f)

            moveTo(4.5f, 9f)
            lineTo(14.5f, 9f)
            cubicTo(18.5f, 9f, 20f, 11.5f, 20f, 14.5f)
            cubicTo(20f, 17.5f, 18.2f, 19.5f, 14.5f, 19.5f)
            lineTo(9.5f, 19.5f)
        }
    }
}

@Composable
fun BookOpenIcon(tint: Color, modifier: Modifier = Modifier.size(18.dp)) {
    KodoraIconCanvas(modifier) {
        strokePath(tint) {
            moveTo(12f, 7f)
            cubicTo(9.8f, 5.2f, 6.2f, 4.8f, 3.5f, 5.5f)
            lineTo(3.5f, 17.5f)
            cubicTo(6.2f, 16.8f, 9.8f, 17.2f, 12f, 19f)

            moveTo(12f, 7f)
            cubicTo(14.2f, 5.2f, 17.8f, 4.8f, 20.5f, 5.5f)
            lineTo(20.5f, 17.5f)
            cubicTo(17.8f, 16.8f, 14.2f, 17.2f, 12f, 19f)

            moveTo(12f, 7f)
            lineTo(12f, 19f)
        }
    }
}

@Composable
fun AwardIcon(tint: Color, modifier: Modifier = Modifier.size(24.dp)) {
    KodoraIconCanvas(modifier) {
        strokeCircle(tint, cx = 12f, cy = 9.5f, radius = 5.5f)
        fillCircle(tint, cx = 12f, cy = 9.5f, radius = 1.4f)
        strokePath(tint) {
            moveTo(9f, 14.1f)
            lineTo(7.5f, 21f)
            lineTo(12f, 18.8f)
            lineTo(16.5f, 21f)
            lineTo(15f, 14.1f)
        }
    }
}
