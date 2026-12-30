package com.wavey.ui.social


import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.wavey.core.discovery.Person
import com.wavey.core.social.FriendInviteToken
import com.wavey.core.social.Friendship
import com.wavey.core.social.FriendshipStatus
import com.wavey.core.social.InviteLinkParser
import com.wavey.core.social.ReportReason
import com.wavey.core.social.ReportTargetType
import com.wavey.core.social.SocialGraphRepository
import com.wavey.core.social.SocialRelationState
import com.wavey.core.social.resolveSocialRelation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch