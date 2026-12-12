package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomQuestion
import com.example.data.model.ExamCategory
import com.example.data.model.QuestionBank
import com.example.data.model.TestSeriesDefinition

@Composable
fun TestsScreen(
    customQuestionsState: UiState<List<CustomQuestion>>,
    onStartTest: (TestSeriesDefinition) -> Unit,
    onOpenAddQuestion: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<ExamCategory?>(null) }
    val customQuestions = (customQuestionsState as? UiState.Success)?.data ?: emptyList()

    val filteredCategories = if (selectedCategory == null) {
        ExamCategory.entries
    } else {
        listOf(selectedCategory!!)
    }

    val filteredSpecialTests = if (selectedCategory == null) {
        QuestionBank.featuredTests
    } else {
        QuestionBank.featuredTests.filter { it.examCategory == selectedCategory!!.title }
            .ifEmpty { QuestionBank.featuredTests }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SectionHeader(
                    title = "सभी Test Series",
                    subtitle = "Filter by target exam or start a special test"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All Exams") }
                        )
                    }
                    items(ExamCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                            label = { Text(category.title) }
                        )
                    }
                }
            }

            items(filteredCategories) { category ->
                ExamCategoryCard(
                    category = category,
                    onClick = { onStartTest(QuestionBank.buildExamSeriesTest(category)) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "Special Tests",
                    subtitle = "Daily Mock, Weekly Mega & Previous Year Papers"
                )
            }

            items(filteredSpecialTests) { test ->
                TestSeriesCard(
                    test = test,
                    onStartClick = { onStartTest(test) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "My Custom Question Bank",
                    subtitle = "Build your own practice sets synced to the cloud"
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${customQuestions.size} Custom Questions Saved",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add Bihar GS, Current Affairs, or Educator questions and practice them anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenAddQuestion,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tests_add_question_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Question")
                            }
                            Button(
                                onClick = {
                                    onStartTest(
                                        TestSeriesDefinition(
                                            id = "custom_bank",
                                            title = "My Custom Practice Set",
                                            subtitle = "Your personal question bank",
                                            examCategory = selectedCategory?.title ?: ExamCategory.BPSC.title,
                                            subjectFilter = null,
                                            durationMinutes = (customQuestions.size * 2).coerceAtLeast(5),
                                            questionCount = customQuestions.size.coerceAtLeast(1),
                                            badge = "Custom Bank"
                                        )
                                    )
                                },
                                enabled = customQuestions.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tests_start_custom_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Practice")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}
