package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.common.DomainBadRequestException
import ru.ifmo.se.livecoding.domain.common.DomainConflictException
import ru.ifmo.se.livecoding.domain.common.DomainNotFoundException
import java.time.Instant

class InterviewNotFoundException(
    message: String = "Interview not found.",
) : DomainNotFoundException(message)

class InterviewBadRequestException(
    message: String = "Bad request.",
) : DomainBadRequestException(message)

class InterviewNotScheduledException(
    message: String = "The interview is not scheduled.",
) : DomainConflictException(message)

class InterviewRoomNotOpenException(
    opensAt: Instant,
) : DomainConflictException("Interview room opens at $opensAt")

class InterviewRoomClosedException(
    message: String = "The interview room is closed.",
) : DomainConflictException(message)

class InterviewExtensionException(
    message: String = "The further extension of this interview can't be performed.",
) : DomainConflictException(message)

class InterviewRecordingNotFoundException(
    message: String = "Interview recording not available.",
) : DomainNotFoundException(message)

class InterviewRecordingInProgressException(
    message: String = "The recording is still in progress or is being processed.",
) : DomainConflictException(message)

class InterviewCodeNotFoundException(
    message: String = "The code of the interview is not saved yet or has expired.",
) : DomainNotFoundException(message)

class InterviewParticipantNotFoundException(
    message: String = "The person is not a participant of the interview.",
) : DomainNotFoundException(message)

class InterviewParticipantConflictException(
    message: String,
) : DomainConflictException(message)
