package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SampleQuestion
import com.example.data.model.SubjectTopic
import com.example.ui.MainViewModel
import com.example.ui.components.SubjectBadgeIcon

@Composable
fun SubjectDetailScreen(
    viewModel: MainViewModel
) {
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val selectedTopic by viewModel.selectedTopic.collectAsState()
    val aiQueryText by viewModel.aiQueryText.collectAsState()
    val aiResponse by viewModel.aiResponse.collectAsState()
    val isAILoading by viewModel.isAILoading.collectAsState()

    val subjects = listOf("Matematik", "Türkçe", "Fen Bilimleri", "Sosyal Bilgiler", "İngilizce", "Din Kültürü")
    val topics = viewModel.getTopicsForCurrentSubject()

    var activeDetailTab by remember { mutableIntStateOf(0) } // 0: Özet, 1: Test, 2: AI Asistan

    Column(modifier = Modifier.fillMaxSize()) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Dersler ve Konular 📚",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            ),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Subject Tabs
        ScrollableTabRow(
            selectedTabIndex = subjects.indexOf(selectedSubject).coerceAtLeast(0),
            edgePadding = 16.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            subjects.forEach { subject ->
                val isSelected = subject == selectedSubject
                Tab(
                    selected = isSelected,
                    onClick = { viewModel.selectSubject(subject) },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SubjectBadgeIcon(subjectName = subject, sizeDp = 24)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = subject,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$selectedSubject Müfredat Konuları",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Topics Horizontal / Vertical List
            items(topics) { topic ->
                val isSelected = topic.id == selectedTopic?.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { viewModel.selectTopic(topic) }
                        .testTag("topic_card_${topic.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (topic.isCompleted) Icons.Default.CheckCircle else Icons.Default.Book,
                                    contentDescription = null,
                                    tint = if (topic.isCompleted) Color(0xFF43A047) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = topic.topicName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { topic.progressPercentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    }
                }
            }

            // Topic Details Section
            selectedTopic?.let { currentTopic ->
                item {
                    Spacer(modifier = Modifier.height(20.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "📖 ${currentTopic.topicName}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Sub Tabs inside Topic View
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SubTabButton(
                                    title = "Konu Özeti",
                                    icon = Icons.Default.Book,
                                    isSelected = activeDetailTab == 0,
                                    onClick = { activeDetailTab = 0 },
                                    modifier = Modifier.weight(1f)
                                )
                                SubTabButton(
                                    title = "Soru Testi",
                                    icon = Icons.Default.Quiz,
                                    isSelected = activeDetailTab == 1,
                                    onClick = { activeDetailTab = 1 },
                                    modifier = Modifier.weight(1f)
                                )
                                SubTabButton(
                                    title = "AI Asistan",
                                    icon = Icons.Default.AutoAwesome,
                                    isSelected = activeDetailTab == 2,
                                    onClick = { activeDetailTab = 2 },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            when (activeDetailTab) {
                                0 -> {
                                    // Konu Özeti
                                    Text(
                                        text = currentTopic.summaryNotes,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                1 -> {
                                    // İnteraktif Test
                                    if (currentTopic.sampleQuestions.isNotEmpty()) {
                                        TopicPracticeQuiz(questions = currentTopic.sampleQuestions)
                                    } else {
                                        Text(
                                            text = "Bu konu için henüz yüklenmiş test sorusu bulunmamaktadır.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                2 -> {
                                    // AI Konu Asistanı (Gemini Powered)
                                    Column {
                                        Text(
                                            text = "Buğlem AI Özel Öğretmen'e Sor 🤖",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Konu hakkında kafana takılan her şeyi yapay zekaya sorabilirsin.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Prompt Chips
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(listOf("LGS çıkmış soru tipi ver", "Konuyu basitleştirerek anlat", "En önemli 3 kural nedir?")) { chipText ->
                                                Surface(
                                                    onClick = {
                                                        viewModel.setAIQueryText(chipText)
                                                        viewModel.askAITutor()
                                                    },
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = MaterialTheme.colorScheme.secondaryContainer
                                                ) {
                                                    Text(
                                                        text = chipText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = aiQueryText,
                                                onValueChange = { viewModel.setAIQueryText(it) },
                                                placeholder = { Text("Sorunu buraya yaz...") },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("ai_query_input"),
                                                shape = RoundedCornerShape(12.dp),
                                                singleLine = true
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            IconButton(
                                                onClick = { viewModel.askAITutor() },
                                                modifier = Modifier.testTag("ai_send_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Send,
                                                    contentDescription = "Gönder",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        if (isAILoading) {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Buğlem AI Öğretmen yanıtı hazırlıyor...", style = MaterialTheme.typography.bodySmall)
                                            }
                                        } else if (aiResponse != null) {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = aiResponse ?: "",
                                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun SubTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun TopicPracticeQuiz(
    questions: List<SampleQuestion>
) {
    var selectedQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isSubmitted by remember { mutableStateOf(false) }

    val question = questions[selectedQuestionIndex]

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Soru ${selectedQuestionIndex + 1} / ${questions.size}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = question.questionText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        question.options.forEachIndexed { optIdx, optionText ->
            val isCorrect = optIdx == question.correctAnswerIndex
            val isSelected = optIdx == selectedOptionIndex

            val cardColor = when {
                isSubmitted && isCorrect -> Color(0xFF43A047).copy(alpha = 0.2f)
                isSubmitted && isSelected && !isCorrect -> Color(0xFFE53935).copy(alpha = 0.2f)
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            Surface(
                onClick = {
                    if (!isSubmitted) {
                        selectedOptionIndex = optIdx
                    }
                },
                shape = RoundedCornerShape(12.dp),
                color = cardColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${('A' + optIdx)})",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!isSubmitted) {
            Button(
                onClick = { isSubmitted = true },
                enabled = selectedOptionIndex != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cevabı Kontrol Et")
            }
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (selectedOptionIndex == question.correctAnswerIndex) "Tebrikler! Doğru Cevap 🎉" else "Yanlış Cevap!",
                        fontWeight = FontWeight.Bold,
                        color = if (selectedOptionIndex == question.correctAnswerIndex) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = question.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (selectedQuestionIndex < questions.size - 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        selectedQuestionIndex += 1
                        selectedOptionIndex = null
                        isSubmitted = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Sonraki Soruya Geç")
                }
            }
        }
    }
}
