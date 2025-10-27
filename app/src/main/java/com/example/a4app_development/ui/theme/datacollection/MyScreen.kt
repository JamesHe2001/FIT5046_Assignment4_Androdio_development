package com.example.a4app_development.ui.theme.datacollection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MyScreen(
    currentStep: Int,
    totalSteps: Int,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    topContent: @Composable ColumnScope.() -> Unit,
    mainContent: @Composable ColumnScope.() -> Unit,
    nextButtonText: String = "Next",
    onSkipClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End)
        {
            onSkipClick?.let {
                Text(text = "Skip",
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clickable {
                        it()
                    },
                    color = Color.Gray
                )
            }
        }
        topContent()

        StepsProgressBar(currentStep = currentStep, totalSteps = totalSteps)

        Spacer(Modifier.height(16.dp))

        Spacer(modifier = Modifier.height(16.dp))


        mainContent()


        Spacer(modifier = Modifier.weight(1f))


        BottomButtonRow(
            onBackClick = onBackClick,
            onNextClick = onNextClick,
            nextButtonText = nextButtonText
        )
    }
}
