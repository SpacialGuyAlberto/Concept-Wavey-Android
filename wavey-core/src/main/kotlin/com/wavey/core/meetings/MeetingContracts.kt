package com.wavey.core.meetings

interface MeetingRepository {
    suspend fun fetchAcceptedMeetings(): List<AcceptedMeeting>
    suspend fun createMeeting(meeting: AcceptedMeeting): AcceptedMeeting
    suspend fun markMeetingVideoVerified(meetingId: String): AcceptedMeeting?
}
