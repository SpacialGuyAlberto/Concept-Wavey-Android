package com.wavey.core.discovery

import com.wavey.core.meetings.MeetingKind
import com.wavey.core.shared.FlatStampKind

data class MatchTag(
    val label: String,
    val stamp: FlatStampKind,
)

data class HighPrecisionMatch(
    val id: String,
    val kind: MeetingKind,
    val area: String,
    val freqCode: String,
    val precisionLabel: String,
    val title: String,
    val description: String,
    val tags: List<MatchTag>,
    val memberIds: List<String>,
    val linkedEventId: String,
)
