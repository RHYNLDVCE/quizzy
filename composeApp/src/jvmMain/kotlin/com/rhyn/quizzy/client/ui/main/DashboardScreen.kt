// file: src/jvmMain/kotlin/com/rhyn/quizzy/client/ui/main/DashboardScreen.kt

package com.rhyn.quizzy.client.ui.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rhyn.quizzy.client.dataset.msuTctoColleges //
import com.rhyn.quizzy.client.model.Activity
import com.rhyn.quizzy.client.model.ActivityResult
import com.rhyn.quizzy.client.ui.nav.Navigator
import com.rhyn.quizzy.client.viewmodel.ActivityViewModel
import com.rhyn.quizzy.client.viewmodel.StudentViewModel
import org.jetbrains.skia.Font
import org.jetbrains.skia.Paint
import org.jetbrains.skia.TextLine

@Composable
fun DashboardScreen(
    navigator: Navigator,
    activityViewModel: ActivityViewModel,
    studentViewModel: StudentViewModel
) {
    // --- State Collection ---
    val activityState by activityViewModel.activities.collectAsState()
    val students by studentViewModel.students.collectAsState()
    val remainingTimes by activityViewModel.remainingTimes.collectAsState()

    // --- Data Processing ---
    val ongoingActivities = remember(activityState) {
        if (activityState is ActivityResult.Success) {
            (activityState as ActivityResult.Success).data.filter {
                it.status.equals("ongoing", ignoreCase = true)
            }
        } else emptyList()
    }

    // FIXED: Map ALL colleges to counts, ensuring 0-count departments are included
    val departmentCounts = remember(students) {
        val countsMap = students.groupingBy { it.department }.eachCount()

        // Map over the static list of colleges to ensure fixed order and full coverage
        msuTctoColleges.associate { college ->
            // Use Acronym for cleaner graph labels
            college.acronym to (countsMap[college.name] ?: 0)
        }
    }

    // --- Fetch Data on Entry ---
    LaunchedEffect(Unit) {
        activityViewModel.fetchAllActivities()
        studentViewModel.fetchStudents()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        Column {
            Text("Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Overview of system status and statistics.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }

        // --- SECTION 1: STAT CARDS ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            StatCard(
                title = "Total Students",
                value = students.size.toString(),
                icon = Icons.Default.People,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Ongoing Activities",
                value = ongoingActivities.size.toString(),
                icon = Icons.Default.PlayCircleFilled,
                color = Color(0xFF2E7D32), // Green
                modifier = Modifier.weight(1f)
            )
        }

        // --- SECTION 2: GRAPH (Students per Department) ---
        Card(
            modifier = Modifier.fillMaxWidth().height(350.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Student Distribution by College", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(24.dp))

                // Always show graph, as we now have fixed categories (colleges)
                DepartmentBarChart(
                    data = departmentCounts,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // --- SECTION 3: ONGOING ACTIVITIES LIST ---
        Text("Active Sessions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        if (ongoingActivities.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No activities are currently running.", color = Color.Gray)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ongoingActivities.forEach { activity ->
                    OngoingActivityRow(activity, remainingTimes[activity.id] ?: 0)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// COMPOSABLES
// -------------------------------------------------------------------------

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.1f), MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
        }
    }
}

@Composable
fun OngoingActivityRow(activity: Activity, remainingSeconds: Int) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeString = String.format("%02d:%02d", minutes, seconds)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(activity.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Duration: ${activity.timeduration} mins", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Timer, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(timeString, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DepartmentBarChart(data: Map<String, Int>, modifier: Modifier = Modifier) {
    val maxCount = data.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val barColor = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier) {
        // Dimensions
        val canvasWidth = size.width
        val canvasHeight = size.height
        val bottomLabelHeight = 40.dp.toPx()
        val graphHeight = canvasHeight - bottomLabelHeight

        val totalBars = data.size

        // FIXED: Calculated strictly based on total number of colleges to prevent huge bars
        val paddingBetweenBars = 32.dp.toPx()
        val totalPadding = paddingBetweenBars * (totalBars + 1)
        val availableWidth = canvasWidth - totalPadding
        val barWidth = (availableWidth / totalBars).coerceAtLeast(10f) // Minimum width safety

        var xOffset = paddingBetweenBars

        data.forEach { (dept, count) ->
            // Calculate height proportional to max (use 80% height for visual breathing room)
            val barHeightRatio = (count.toFloat() / maxCount)
            val barHeight = barHeightRatio * (graphHeight * 0.9f)
            val barTop = graphHeight - barHeight

            // Draw Bar (only if height > 0, essentially)
            if (barHeight > 0) {
                drawRect(
                    color = barColor,
                    topLeft = Offset(xOffset, barTop),
                    size = Size(barWidth, barHeight)
                )
            } else {
                // OPTIONAL: Draw a thin line for "flat" bars if count is 0
                drawRect(
                    color = barColor.copy(alpha = 0.2f),
                    topLeft = Offset(xOffset, graphHeight - 2f),
                    size = Size(barWidth, 2f)
                )
            }

            // Draw Count Label (Above Bar)
            drawContext.canvas.nativeCanvas.apply {
                val font = Font(null, 12.sp.toPx())
                val paint = Paint().apply { color = org.jetbrains.skia.Color.BLACK }

                val countText = count.toString()
                val countLine = TextLine.make(countText, font)

                // Position count slightly above the bar (or at base if 0)
                val textY = if (count > 0) barTop - 10f else graphHeight - 10f

                drawTextLine(countLine, xOffset + (barWidth / 2) - (countLine.width / 2), textY, paint)

                // Draw Dept Acronym Label (Below Bar)
                val labelLine = TextLine.make(dept, font)
                drawTextLine(labelLine, xOffset + (barWidth / 2) - (labelLine.width / 2), graphHeight + 25f, paint)
            }

            xOffset += barWidth + paddingBetweenBars
        }

        // Draw X-Axis Line
        drawLine(
            color = Color.LightGray,
            start = Offset(0f, graphHeight),
            end = Offset(canvasWidth, graphHeight),
            strokeWidth = 2f
        )
    }
}