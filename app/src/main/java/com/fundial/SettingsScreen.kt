package com.fundial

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
                    Icon(DialIcons.Back, contentDescription = "Terug", tint = style.content)
                }
                Text("Instellingen", fontSize = 22.sp, color = style.content, fontFamily = style.fontFamily)
            }
        }

        item { SectionTitle("Stijl", style) }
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
                    Text(choice.title, color = style.content, fontFamily = style.fontFamily)
                    Text(choice.description, color = style.subtle, fontSize = 13.sp, fontFamily = style.fontFamily)
                }
            }
        }

        item { SectionTitle("Toetsen", style) }
        item { SwitchRow("Letters onder de cijfers", settings.letters, style) { settings.letters = it } }
        item { SwitchRow("Toetstonen", settings.tones, style) { settings.tones = it } }
        item { SwitchRow("Trillen bij tikken", settings.haptics, style) { settings.haptics = it } }

        item {
            SectionTitle("Layout", style)
            Text(
                "De 18 varianten uit het Bell Labs-onderzoek naar drukknoptelefoons (1960). " +
                    "Wisselen kan ook met de pijltjes bovenaan het toetsenblok.",
                color = style.subtle, fontSize = 13.sp, fontFamily = style.fontFamily,
            )
            Spacer(Modifier.height(8.dp))
        }
        items((1..6).toList()) { group ->
            Column(Modifier.padding(vertical = 6.dp)) {
                Text(
                    "Groep ${DialLayouts.groupNames[group - 1]}",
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
                Text("${mark.symbol}  ${mark.label}", color = style.subtle, fontSize = 13.sp, fontFamily = style.fontFamily)
            }
        }

        item { SectionTitle("Als telefoon-icoon gebruiken", style) }
        item {
            Text(
                "1. Houd het Telefoon-icoon in je dock ingedrukt en kies Verwijderen (alleen uit het dock, de app blijft).\n" +
                    "2. Sleep Fun Dial vanuit de app-lijst naar die plek.\n" +
                    "3. Bellen gaat via het normale Samsung-gespreksscherm. Contacten en Recent openen de gewone apps.\n" +
                    "Lang drukken: 0 = +, 1 = voicemail, op het nummer = plakken, op wissen = alles weg.",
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
