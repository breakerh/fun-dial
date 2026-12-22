package com.fundial

import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(settings: AppSettings, style: DialStyle, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val cs = MaterialTheme.colorScheme

    LazyColumn(
        Modifier.fillMaxSize().background(style.background).systemBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(56.dp)) {
                IconButton(onClick = onBack) {
                    Icon(DialIcons.Back, contentDescription = stringResource(R.string.back), tint = style.content)
                }
                Text(stringResource(R.string.settings), fontSize = 22.sp, color = style.content, fontFamily = style.fontFamily)
            }
        }

        item { SectionTitle(stringResource(R.string.section_style), style) }
        items(ThemeChoice.entries) { choice ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { settings.theme = choice }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = settings.theme == choice, onClick = { settings.theme = choice })
                Column {
                    Text(stringResource(choice.title), color = style.content, fontFamily = style.fontFamily)
                    Text(stringResource(choice.description), color = style.subtle, fontSize = 13.sp, fontFamily = style.fontFamily)
                }
            }
        }

        item { SectionTitle(stringResource(R.string.section_keys), style) }
        item { SwitchRow(stringResource(R.string.letters), settings.letters, style) { settings.letters = it } }
        item { SwitchRow(stringResource(R.string.tones), settings.tones, style) { settings.tones = it } }
        item { SwitchRow(stringResource(R.string.haptics), settings.haptics, style) { settings.haptics = it } }

        item {
            SectionTitle(stringResource(R.string.section_layout), style)
            Text(
                stringResource(R.string.layout_intro),
                color = style.subtle, fontSize = 13.sp, fontFamily = style.fontFamily,
            )
            Spacer(Modifier.height(8.dp))
        }
        items((1..6).toList()) { group ->
            Column(Modifier.padding(vertical = 6.dp)) {
                Text(
                    stringResource(R.string.group, DialLayouts.groupNames[group - 1]),
                    color = style.content, fontWeight = FontWeight.Medium, fontFamily = style.fontFamily,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (layout in DialLayouts.inGroup(group)) {
                        val selected = layout.id == settings.layoutId
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) cs.primary else cs.outlineVariant,
                                    RoundedCornerShape(16.dp),
                                )
                                .clickable { settings.layoutId = layout.id }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            DialPad(layout, style, Modifier.fillMaxWidth().aspectRatio(1f), preview = true)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                layout.title,
                                color = if (selected) cs.primary else style.content,
                                fontSize = 13.sp, fontFamily = style.fontFamily,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            for (mark in Mark.entries) {
                Text("${mark.symbol}  ${stringResource(mark.label)}", color = style.subtle, fontSize = 13.sp, fontFamily = style.fontFamily)
            }
        }

        item { SectionTitle(stringResource(R.string.section_dock), style) }
        item {
            Text(
                stringResource(R.string.dock_help) + "\n\n" + stringResource(R.string.long_press_help),
                color = style.content, fontSize = 14.sp, lineHeight = 21.sp, fontFamily = style.fontFamily,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String, style: DialStyle) {
    Text(
        text,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        fontFamily = style.fontFamily,
        modifier = Modifier.padding(top = 20.dp, bottom = 6.dp),
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, style: DialStyle, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onChange(!checked) }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = style.content, fontFamily = style.fontFamily, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
