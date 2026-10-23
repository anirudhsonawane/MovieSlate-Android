package com.anirudh.sdk_application

import android.os.Bundle
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import kotlin.math.min

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MovieSlateApp()
        }
    }
}

internal val SlateBackground = Color.Black
internal val SlateLine = Color(0xFFAEB5C4)
internal val SlateLabel = Color(0xFFD8DCE6)
internal val SlateValue = Color(0xFFF4F5F8)
internal val SlateAction = Color(0xFF171717)
internal val LedRed = Color(0xFFF21D31)

@Composable
fun MovieSlateApp() {
    val editorState = rememberMovieSlateEditorState()

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = SlateBackground
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                if (maxWidth > maxHeight) {
                    val scale = min(
                        maxWidth.value / 1024f,
                        maxHeight.value / 768f
                    )

                    Box(
                        modifier = Modifier
                            .size(1024.dp, 768.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .align(Alignment.Center)
                    ) {
                        MovieSlateLandscape(editorState)
                    }
                } else {
                    MovieSlatePhone(editorState)
                }

                MovieSlateEditDialog(editorState)
            }
        }
    }
}

@Composable
private fun MovieSlateLandscape(editorState: MovieSlateEditorState) {
    val context = LocalContext.current
    var musicEnabled by remember { mutableStateOf(true) }
    var menuOpen by remember { mutableStateOf(false) }
    val indiaTimecode = rememberIndiaTimecode()
    val indiaHeaderTime = rememberIndiaHeaderTime()

    Box(
        Modifier
            .size(1024.dp, 768.dp)
            .background(Color.Black)
            .border(
                width = 1.dp,
                color = SlateLine
            )
    ) {

        // HEADER

        Box(Modifier.size(1024.dp, 264.dp)) {
            HorizontalLine(0.dp, 0.dp, 1024.dp)
            VerticalLine(508.dp, 0.dp, 272.dp)
            HorizontalLine(508.dp, 108.dp, 516.dp)
            VerticalLine(766.dp, 108.dp, 177.dp)

            SlateLabelText(
                "Company",
                Modifier.offset(7.dp, 25.dp).width(180.dp),
                16
            )
            SlateValueText(
                editorState.company,
                Modifier
                    .offset(7.dp, 47.dp)
                    .width(490.dp)
                    .clickable { editorState.beginEdit(MovieSlateEditField.COMPANY) },
                40
            )

            SlateLabelText(
                "Cleanroom Name",
                Modifier.offset(7.dp, 103.dp).width(220.dp),
                16
            )
            SlateValueText(
                editorState.cleanroomName,
                Modifier
                    .offset(7.dp, 125.dp)
                    .width(460.dp)
                    .clickable { editorState.beginEdit(MovieSlateEditField.CLEANROOM_NAME) },
                40
            )

            SlateLabelText(
                "Intervention Name",
                Modifier.offset(7.dp, 177.dp).width(220.dp),
                16
            )
            SlateValueText(
                editorState.interventionName,
                Modifier
                    .offset(7.dp, 199.dp)
                    .width(480.dp)
                    .clickable { editorState.beginEdit(MovieSlateEditField.INTERVENTION_NAME) },
                40
            )

            SlateLabelText(
                "Date",
                Modifier.offset(521.dp, 8.dp).width(130.dp),
                20
            )
            SlateValueText(
                indiaHeaderTime,
                Modifier.offset(521.dp, 33.dp).width(382.dp),
                34
            )

            // MUSIC AND MENU BUTTONS

            Row(
                Modifier
                    .offset(914.dp, 8.dp)
                    .size(100.dp, 44.dp)
                    .background(SlateAction),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clickable {
                            musicEnabled = !musicEnabled
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (musicEnabled) "♫" else "♪",
                        color = SlateValue,
                        fontSize = 27.sp
                    )
                }

                Box(
                    Modifier
                        .size(44.dp)
                        .clickable {
                            menuOpen = !menuOpen
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "☰",
                        color = SlateValue,
                        fontSize = 24.sp
                    )
                }
            }

            if (menuOpen) {
                Popup(
                    alignment = Alignment.TopEnd,
                    onDismissRequest = {
                        menuOpen = false
                    }
                ) {
                    Column(
                        Modifier
                            .width(190.dp)
                            .background(
                                SlateAction,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            "Movie Slate",
                            color = SlateValue,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Export PDF",
                            color = SlateValue,
                            modifier = Modifier.fillMaxWidth().clickable {
                                menuOpen = false
                                MovieSlateExporter.exportPdf(context, editorState)
                            }.padding(vertical = 10.dp)
                        )
                        Text(
                            "Export PNG image",
                            color = SlateValue,
                            modifier = Modifier.fillMaxWidth().clickable {
                                menuOpen = false
                                MovieSlateExporter.exportPng(context, editorState)
                            }.padding(vertical = 10.dp)
                        )
                        Text("Data saves automatically", color = SlateLabel, fontSize = 12.sp)
                    }
                }
            }

            // GRADES

            SlateLabelText(
                "Isolator Grade",
                Modifier.offset(528.dp, 117.dp).width(220.dp),
                20
            )
            SlateValueText(
                editorState.isolatorGrade,
                Modifier
                    .offset(528.dp, 145.dp)
                    .width(180.dp)
                    .clickable { editorState.beginEdit(MovieSlateEditField.ISOLATOR_GRADE) },
                82
            )

            SlateLabelText(
                "Cleanroom Grade",
                Modifier.offset(774.dp, 117.dp).width(220.dp),
                20
            )
            SlateValueText(
                editorState.cleanroomGrade,
                Modifier
                    .offset(790.dp, 145.dp)
                    .width(180.dp)
                    .clickable { editorState.beginEdit(MovieSlateEditField.CLEANROOM_GRADE) },
                82
            )
        }

        // DIGITAL TIMECODE PANEL

        Box(
            Modifier
                .offset(0.dp, 267.dp)
                .size(1024.dp, 233.dp)
                .background(Color.Black)
        ) {
            HorizontalLine(0.dp, 0.dp, 1024.dp)

            // DECORATIVE PANELS

            Box(
                Modifier
                    .offset(76.dp, 4.dp)
                    .size(270.dp, 194.dp)
            )

            Box(
                Modifier
                    .offset(682.dp, 4.dp)
                    .size(267.dp, 194.dp)
            )

            // CLOCK ON THE LEFT SIDE OF THE RED TIME
            Box(
                Modifier
                    .offset(65.dp, 110.dp)
                    .size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                ClockGlyph()
            }

            // CLOCK ON THE RIGHT SIDE OF THE RED TIME
            Box(
                Modifier
                    .offset(880.dp, 110.dp)
                    .size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                ClockGlyph()
            }

            // RED LED DIGITS

            Row(
                Modifier.offset(94.dp, 64.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LedDigit(indiaTimecode[0].digitToInt())
                LedDigit(indiaTimecode[1].digitToInt())
                LedColon(125.dp)

                LedDigit(indiaTimecode[3].digitToInt())
                LedDigit(indiaTimecode[4].digitToInt())
                LedColon(125.dp)

                LedDigit(indiaTimecode[6].digitToInt())
                LedDigit(indiaTimecode[7].digitToInt())
                LedColon(125.dp)

                LedDigit(indiaTimecode[9].digitToInt())
                LedDigit(indiaTimecode[10].digitToInt())
            }
        }

        // METRICS PANEL

        Box(
            Modifier
                .offset(0.dp, 509.dp)
                .size(1024.dp, 259.dp)
        ) {
            HorizontalLine(0.dp, 0.dp, 1024.dp)

            val metrics = listOf(
                Triple("# of Operators", editorState.operatorCount, 12.dp),
                Triple("# of Test Personnel", editorState.testPersonnelCount, 298.dp),
                Triple("Condition", editorState.staticDynamic, 522.dp),
                Triple("Test #", editorState.testNumber, 758.dp)
            )

            val metricWidths = listOf(
                274.dp,
                212.dp,
                236.dp,
                266.dp
            )

            metrics.forEachIndexed { index, item ->
                SlateLabelText(
                    item.first,
                    Modifier
                        .offset(item.third, 8.dp)
                        .width(metricWidths[index]),
                    14
                )

                when (index) {
                    2 -> StaticDynamicToggle(
                        value = editorState.staticDynamic,
                        onValueChange = editorState::updateStaticDynamic,
                        modifier = Modifier
                            .offset(item.third, 31.dp)
                            .width(metricWidths[index])
                    )
                    0 -> SlateValueText(
                        item.second,
                        Modifier
                            .offset(item.third, 31.dp)
                            .width(metricWidths[index])
                            .clickable {
                                editorState.beginEdit(MovieSlateEditField.OPERATOR_COUNT)
                            },
                        68
                    )
                    1 -> SlateValueText(
                        item.second,
                        Modifier
                            .offset(item.third, 31.dp)
                            .width(metricWidths[index])
                            .clickable {
                                editorState.beginEdit(MovieSlateEditField.TEST_PERSONNEL_COUNT)
                            },
                        68
                    )
                    else -> SlateValueText(
                        editorState.testNumber,
                        Modifier
                            .offset(item.third, 31.dp)
                            .width(metricWidths[index])
                            .clickable {
                                editorState.beginEdit(MovieSlateEditField.TEST_NUMBER)
                            },
                        68
                    )
                }
            }

            listOf(
                286.dp,
                510.dp,
                746.dp
            ).forEach { x ->
                VerticalLine(x, 1.dp, 142.dp)
            }

            HorizontalLine(0.dp, 142.dp, 1024.dp)
            VerticalLine(508.dp, 143.dp, 125.dp)

            SlateLabelText(
                "Notes (Retest)",
                Modifier.offset(12.dp, 147.dp).width(250.dp),
                14
            )

            BottomNoteText(
                text = editorState.notes.replace("\\n", "\n"),
                modifier = Modifier
                    .offset(12.dp, 170.dp)
                    .width(470.dp)
                    .height(88.dp)
                    .clickable { editorState.beginEdit(MovieSlateEditField.NOTES) },
                baseFontSize = 18
            )

            val modeCells = listOf(
                Triple("INTERVENTION ID", "", false),
                Triple("PROTOCOL NO.", "", false),
                Triple("MOS", "", false),
                Triple("", editorState.interventionId, true),
                Triple("", editorState.protocolNumber, true),
                Triple("", "SYNC", false)
            )

            modeCells.forEachIndexed { index, cell ->
                val col = index % 3
                val row = index / 3

                Box(
                    Modifier
                        .offset(
                            510.dp + (171.33f * col).dp,
                            143.dp + (58.5f * row).dp
                        )
                        .size(171.33f.dp, 58.5f.dp)
                        .border(1.dp, SlateLine)
                        .then(
                            if (cell.third) {
                                Modifier.clickable {
                                    editorState.beginEdit(
                                        if (index == 3) {
                                            MovieSlateEditField.INTERVENTION_ID
                                        } else {
                                            MovieSlateEditField.PROTOCOL_NUMBER
                                        }
                                    )
                                }
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (cell.first.isNotEmpty()) cell.first else cell.second,
                        color = SlateValue,
                        fontSize = if (cell.first.isNotEmpty()) 14.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieSlatePhone(editorState: MovieSlateEditorState) {
    val context = LocalContext.current
    var musicEnabled by remember { mutableStateOf(true) }
    var menuOpen by remember { mutableStateOf(false) }
    val indiaTimecode = rememberIndiaTimecode()
    val indiaHeaderTime = rememberIndiaHeaderTime()

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "MOVIE SLATE",
                color = SlateValue,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallAction(
                    if (musicEnabled) "♫" else "♪"
                ) {
                    musicEnabled = !musicEnabled
                }

                SmallAction("☰") {
                    menuOpen = !menuOpen
                }
            }
        }

        if (menuOpen) {
            SlateCard {
                Text(
                    "Export PDF",
                    color = SlateValue,
                    modifier = Modifier.fillMaxWidth().clickable {
                        menuOpen = false
                        MovieSlateExporter.exportPdf(context, editorState)
                    }.padding(vertical = 8.dp)
                )
                Text(
                    "Export PNG image",
                    color = SlateValue,
                    modifier = Modifier.fillMaxWidth().clickable {
                        menuOpen = false
                        MovieSlateExporter.exportPng(context, editorState)
                    }.padding(vertical = 8.dp)
                )
                Text("Data saves automatically", color = SlateLabel, fontSize = 12.sp)
            }
        }

        SlateCard {
            PhoneEditableField(
                "Company",
                editorState.company,
                Modifier.clickable {
                    editorState.beginEdit(MovieSlateEditField.COMPANY)
                }
            )
            PhoneEditableField(
                "Cleanroom Name",
                editorState.cleanroomName,
                Modifier.clickable {
                    editorState.beginEdit(MovieSlateEditField.CLEANROOM_NAME)
                }
            )
            PhoneEditableField(
                "Intervention Name",
                editorState.interventionName,
                Modifier.clickable {
                    editorState.beginEdit(MovieSlateEditField.INTERVENTION_NAME)
                }
            )
            PhoneField("Date", indiaHeaderTime)

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GradeEdit(
                    label = "Isolator Grade",
                    value = editorState.isolatorGrade,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        editorState.beginEdit(MovieSlateEditField.ISOLATOR_GRADE)
                    }
                )

                GradeEdit(
                    label = "Cleanroom Grade",
                    value = editorState.cleanroomGrade,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        editorState.beginEdit(MovieSlateEditField.CLEANROOM_GRADE)
                    }
                )
            }
        }

        SlateCard {
            Text(
                "DIGITAL TIMECODE",
                color = SlateLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.3.sp
            )

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClockGlyph()
                Spacer(Modifier.width(8.dp))
                PhoneLedDigit(indiaTimecode[0].digitToInt())
                PhoneLedDigit(indiaTimecode[1].digitToInt())
                PhoneColon()

                PhoneLedDigit(indiaTimecode[3].digitToInt())
                PhoneLedDigit(indiaTimecode[4].digitToInt())
                PhoneColon()

                PhoneLedDigit(indiaTimecode[6].digitToInt())
                PhoneLedDigit(indiaTimecode[7].digitToInt())
                PhoneColon()

                PhoneLedDigit(indiaTimecode[9].digitToInt())
                PhoneLedDigit(indiaTimecode[10].digitToInt())

                Spacer(Modifier.width(8.dp))
                ClockGlyph()
            }
        }

        SlateCard {
            Text(
                "TEST METRICS",
                color = SlateLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.3.sp
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhoneMetric(
                    "# of Operators",
                    editorState.operatorCount,
                    Modifier
                        .weight(1f)
                        .clickable {
                            editorState.beginEdit(MovieSlateEditField.OPERATOR_COUNT)
                        }
                )
                PhoneMetric(
                    "# of Test Personnel",
                    editorState.testPersonnelCount,
                    Modifier
                        .weight(1f)
                        .clickable {
                            editorState.beginEdit(MovieSlateEditField.TEST_PERSONNEL_COUNT)
                        }
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Condition",
                        color = SlateLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    StaticDynamicToggle(
                        value = editorState.staticDynamic,
                        onValueChange = editorState::updateStaticDynamic,
                        modifier = Modifier.padding(top = 0.dp)
                    )
                }
                PhoneMetric(
                    "Test #",
                    editorState.testNumber,
                    Modifier
                        .weight(1f)
                        .clickable {
                            editorState.beginEdit(MovieSlateEditField.TEST_NUMBER)
                        }
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                "NOTES (RETEST)",
                color = SlateLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            BottomNoteText(
                text = editorState.notes.replace("\\n", "\n"),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        editorState.beginEdit(MovieSlateEditField.NOTES)
                    },
                baseFontSize = 16
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "ENVIRONMENT MODE",
                color = SlateLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            val phoneModeCells = listOf(
                Triple("INTERVENTION ID", "", false),
                Triple("PROTOCOL NO.", "", false),
                Triple("MOS", "", false),
                Triple("", editorState.interventionId, true),
                Triple("", editorState.protocolNumber, true),
                Triple("", "SYNC", false)
            )

            phoneModeCells.chunked(3).forEachIndexed { rowIndex, rowCells ->
                Row(Modifier.fillMaxWidth()) {
                    rowCells.forEachIndexed { columnIndex, cell ->
                        val absoluteIndex = rowIndex * 3 + columnIndex
                        Box(
                            Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(1.dp, SlateLine)
                                .then(
                                    if (cell.third) {
                                        Modifier.clickable {
                                            editorState.beginEdit(
                                                if (absoluteIndex == 3) {
                                                    MovieSlateEditField.INTERVENTION_ID
                                                } else {
                                                    MovieSlateEditField.PROTOCOL_NUMBER
                                                }
                                            )
                                        }
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (cell.first.isNotEmpty()) cell.first else cell.second,
                                color = SlateValue,
                                fontSize = if (cell.first.isNotEmpty()) 10.sp else 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Live India Standard Time with a 25 fps frame counter.
 *
 * Display format: HH:mm:ss:FF
 * FF runs from 00 to 24 for each second.
 *
 * The frame group is a locally calculated display counter, not an
 * externally synchronized camera/broadcast timecode.
 */
@Composable
private fun rememberIndiaTimecode(): String {
    val timecode = produceState(
        initialValue = IndiaGmpClock.currentTimecode(25)
    ) {
        while (true) {
            value = IndiaGmpClock.currentTimecode(25)
            delay(40L)
        }
    }
    return timecode.value
}

/**
 * Live India date/time for the white header.
 */
@Composable
private fun rememberIndiaHeaderTime(): String {
    val dateTime = produceState(
        initialValue = IndiaGmpClock.currentHeaderDateTime()
    ) {
        while (true) {
            value = IndiaGmpClock.currentHeaderDateTime()
            delay(1000L)
        }
    }
    return dateTime.value
}

// REUSABLE UI COMPONENTS

@Composable
private fun HorizontalLine(
    x: Dp,
    y: Dp,
    width: Dp
) {
    Box(
        Modifier
            .offset(x, y)
            .width(width)
            .height(2.dp)
            .background(SlateLine)
    )
}

@Composable
private fun VerticalLine(
    x: Dp,
    y: Dp,
    height: Dp
) {
    Box(
        Modifier
            .offset(x, y)
            .width(2.dp)
            .height(height)
            .background(SlateLine)
    )
}

@Composable
private fun SlateCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .border(
                1.dp,
                Color(0xFF424242),
                RoundedCornerShape(8.dp)
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
private fun PhoneEditableField(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            label,
            color = SlateLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            value,
            color = SlateValue,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFF424242))
        )
    }
}

@Composable
private fun PhoneField(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            color = SlateLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            value,
            color = SlateValue,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(3.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFF424242))
        )
    }
}

@Composable
private fun PhoneMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .background(Color.Black)
            .border(1.dp, SlateLine)
            .padding(10.dp)
    ) {
        Text(
            label,
            color = SlateLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            value,
            color = SlateValue,
            fontSize = if (value == "Static") 27.sp else 42.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SmallAction(
    symbol: String,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(SlateAction)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            symbol,
            color = SlateValue,
            fontSize = 22.sp
        )
    }
}

@Composable
private fun SlateLabelText(
    value: String,
    modifier: Modifier = Modifier,
    size: Int
) {
    Text(
        value,
        modifier = modifier,
        color = SlateLabel,
        fontSize = size.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Clip
    )
}

@Composable
private fun SlateValueText(
    value: String,
    modifier: Modifier = Modifier,
    size: Int
) {
    Text(
        value,
        modifier = modifier,
        color = SlateValue,
        fontSize = size.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip
    )
}

// SEVEN-SEGMENT LED DIGITS

private fun segmentsFor(number: Int): List<String> {
    return when (number) {
        0 -> listOf("a", "b", "c", "d", "e", "f")
        1 -> listOf("b", "c")
        2 -> listOf("a", "b", "g", "e", "d")
        3 -> listOf("a", "b", "g", "c", "d")
        4 -> listOf("f", "g", "b", "c")
        5 -> listOf("a", "f", "g", "c", "d")
        6 -> listOf("a", "f", "g", "e", "c", "d")
        7 -> listOf("a", "b", "c")
        8 -> listOf("a", "b", "c", "d", "e", "f", "g")
        else -> listOf("a", "b", "c", "d", "f", "g")
    }
}

@Composable
private fun LedDigit(number: Int) {
    Canvas(
        Modifier
            .size(77.dp, 125.dp)
            .background(Color.Black)
    ) {
        drawSevenSegment(
            segmentsFor(number),
            size.width,
            size.height,
            LedRed
        )
    }
}

@Composable
private fun PhoneLedDigit(number: Int) {
    Canvas(
        Modifier
            .width(16.dp)
            .height(31.dp)
            .background(Color.Black)
    ) {
        drawSevenSegment(
            segmentsFor(number),
            size.width,
            size.height,
            LedRed
        )
    }
}

private fun DrawScope.drawSevenSegment(
    segments: List<String>,
    width: Float,
    height: Float,
    color: Color
) {
    val thickness = min(width * 0.13f, height * 0.075f)
    val insetX = width * 0.13f
    val midY = height * 0.5f
    val topY = height * 0.06f
    val bottomY = height * 0.94f
    val sideTop = height * 0.10f
    val sideBottom = height * 0.90f

    fun horizontal(y: Float) {
        drawRoundRect(
            color = color,
            topLeft = Offset(insetX, y - thickness / 2),
            size = androidx.compose.ui.geometry.Size(
                width - insetX * 2,
                thickness
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                thickness / 3
            )
        )
    }

    fun vertical(
        x: Float,
        y1: Float,
        y2: Float
    ) {
        drawRoundRect(
            color = color,
            topLeft = Offset(x - thickness / 2, y1),
            size = androidx.compose.ui.geometry.Size(
                thickness,
                y2 - y1
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                thickness / 3
            )
        )
    }

    if ("a" in segments) horizontal(topY)
    if ("g" in segments) horizontal(midY)
    if ("d" in segments) horizontal(bottomY)

    if ("f" in segments) vertical(insetX, sideTop, midY - thickness)
    if ("e" in segments) vertical(insetX, midY + thickness, sideBottom)
    if ("b" in segments) vertical(width - insetX, sideTop, midY - thickness)
    if ("c" in segments) vertical(width - insetX, midY + thickness, sideBottom)
}

@Composable
private fun LedColon(height: Dp) {
    Canvas(
        Modifier
            .width(20.dp)
            .height(height)
    ) {
        val dot = 6.dp.toPx()
        val x = size.width / 2

        drawRoundRect(
            LedRed,
            Offset(x - dot / 2, size.height * 0.20f - dot / 2),
            androidx.compose.ui.geometry.Size(dot, dot),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
        )

        drawRoundRect(
            LedRed,
            Offset(x - dot / 2, size.height * 0.40f - dot / 2),
            androidx.compose.ui.geometry.Size(dot, dot),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
        )
    }
}

@Composable
private fun PhoneColon() {
    Canvas(
        Modifier
            .width(5.dp)
            .height(31.dp)
            .padding(horizontal = 1.dp)
    ) {
        val dot = 2.dp.toPx()

        drawCircle(
            LedRed,
            dot,
            Offset(size.width / 2, size.height * 0.35f)
        )

        drawCircle(
            LedRed,
            dot,
            Offset(size.width / 2, size.height * 0.68f)
        )
    }
}

// MUTED-GRAY CLOCK ICON

private val ClockColor = Color(0xFFAEB5C4)

@Composable
private fun ClockGlyph() {
    Canvas(Modifier.size(32.dp)) {
        val stroke = 3.dp.toPx()
        val center = Offset(
            size.width / 2,
            size.height / 2
        )

        drawCircle(
            color = ClockColor,
            radius = size.minDimension * 0.38f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke
            )
        )

        drawLine(
            color = ClockColor,
            start = center,
            end = Offset(
                center.x,
                size.height * 0.27f
            ),
            strokeWidth = stroke
        )

        drawLine(
            color = ClockColor,
            start = center,
            end = Offset(
                size.width * 0.68f,
                size.height * 0.58f
            ),
            strokeWidth = stroke
        )
    }
}
