package com.nutrisnap.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.nutrisnap.R
import com.nutrisnap.domain.ActivityLevel
import com.nutrisnap.domain.Sex

@Composable
fun sexLabel(sex: Sex): String =
    stringResource(if (sex == Sex.MALE) R.string.male else R.string.female)

@Composable
fun activityLabel(level: ActivityLevel): String = stringResource(
    when (level) {
        ActivityLevel.SEDENTARY -> R.string.activity_sedentary
        ActivityLevel.LIGHT -> R.string.activity_light
        ActivityLevel.MODERATE -> R.string.activity_moderate
        ActivityLevel.ACTIVE -> R.string.activity_active
        ActivityLevel.VERY_ACTIVE -> R.string.activity_very_active
    }
)
