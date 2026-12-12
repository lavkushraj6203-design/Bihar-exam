package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ExamCategory
import com.example.data.model.LeaderboardEntry
import com.example.data.model.QuestionBank
import com.example.data.model.SUBJECT_TOPICS
import com.example.data.model.TestSeriesDefinition
import com.example.data.model.UserProfile
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.SaffronGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    currentUserId: String,
    profileState: UiState<UserProfile?>,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    onStartTest: (TestSeriesDefinition) -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val leaderboard = (leaderboardState as? UiState.Success)?.data ?: emptyList()
    val rankIndex = leaderboard.indexOfFirst { it.userId == currentUserId }
    val rankDisplay = if (rankIndex >= 0 && (profile?.testsCompleted ?: 0L) > 0L) "#${rankIndex + 1}" else "--"

    val testsCountDisplay = (profile?.testsCompleted ?: 0L).toString().padStart(2, '0')
    val avgScoreDisplay = if ((profile?.testsCompleted ?: 0L) > 0L) "${profile?.averageScorePercent ?: 0}%" else "0%"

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
                HeroBannerCard(
                    targetExam = profile?.targetExam ?: ExamCategory.BPSC.title,
                    onStartDailyTest = { onStartTest(QuestionBank.featuredTests.first()) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "आपकी तैयारी",
                    subtitle = "Live synced summary across your tests"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        title = "Tests",
                        value = testsCountDisplay,
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        tint = CobaltBlue,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "Avg Score",
                        value = avgScoreDisplay,
                        icon = Icons.Filled.Stars,
                        tint = EmeraldSuccess,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "AIR Rank",
                        value = rankDisplay,
                        icon = Icons.Filled.EmojiEvents,
                        tint = SaffronGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "परीक्षा चुनें",
                    subtitle = "Tap an exam to start a timed mock set"
                )
            }

            items(ExamCategory.entries) { category ->
                ExamCategoryCard(
                    category = category,
                    onClick = { onStartTest(QuestionBank.buildExamSeriesTest(category)) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeader(
                    title = "विषयवार अभ्यास",
                    subtitle = "Topic-focused practice drills"
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SUBJECT_TOPICS.forEach { subject ->
                        AssistChip(
                            onClick = { onStartTest(QuestionBank.buildSubjectTest(subject)) },
                            label = {
                                Text(
                                    text = subject,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.testTag("subject_chip_$subject")
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    title = "आज का मॉक टेस्ट",
                    subtitle = "Recommended daily practice session"
                )
                TestSeriesCard(
                    test = QuestionBank.featuredTests.first(),
                    onStartClick = { onStartTest(QuestionBank.featuredTests.first()) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
