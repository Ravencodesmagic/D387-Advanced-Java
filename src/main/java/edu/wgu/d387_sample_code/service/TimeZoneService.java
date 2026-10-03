package edu.wgu.d387_sample_code.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Provides time zone conversion services for the Landon Hotel application.
 *
 * This service converts the scheduled presentation time from Eastern Time
 * to Mountain Time and Coordinated Universal Time. It also creates a
 * formatted message that displays the presentation time in all three zones.
 *
 * Student: Raven Stover
 * Student ID: 012525249
 */
@Service
public class TimeZoneService {

    /**
     * Represents the Eastern Time zone used for the original presentation time.
     */
    private static final ZoneId EASTERN_TIME =
            ZoneId.of("America/Toronto");

    /**
     * Represents the Mountain Time zone.
     */
    private static final ZoneId MOUNTAIN_TIME =
            ZoneId.of("America/Denver");

    /**
     * Represents Coordinated Universal Time.
     */
    private static final ZoneId UTC =
            ZoneId.of("UTC");

    /**
     * Formats each time using a twelve hour clock with an AM or PM indicator.
     */
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a");

    /**
     * Converts a local date and time from one time zone to another.
     *
     * The source time is first assigned to its original time zone. It is
     * then converted to the matching instant in the destination time zone.
     *
     * @param sourceTime the local date and time that will be converted
     * @param sourceZone the time zone associated with the source time
     * @param destinationZone the time zone used for the converted result
     * @return the converted date and time in the destination time zone
     */
    public ZonedDateTime convertTime(
            LocalDateTime sourceTime,
            ZoneId sourceZone,
            ZoneId destinationZone) {

        // Assign the original time zone and convert the same instant
        // to the requested destination time zone.
        return sourceTime
                .atZone(sourceZone)
                .withZoneSameInstant(destinationZone);
    }

    /**
     * Creates a message showing the scheduled presentation time in
     * Eastern Time, Mountain Time, and Coordinated Universal Time.
     *
     * @return a formatted message containing all three presentation times
     */
    public String getPresentationTimeMessage() {

        // Set the presentation for May 15, 2027, at 2:00 PM Eastern Time.
        LocalDateTime presentationTime =
                LocalDateTime.of(2027, 5, 15, 14, 0);

        // Keep the original presentation time in the Eastern Time zone.
        ZonedDateTime easternTime = convertTime(
                presentationTime,
                EASTERN_TIME,
                EASTERN_TIME
        );

        // Convert the Eastern presentation time to Mountain Time.
        ZonedDateTime mountainTime = convertTime(
                presentationTime,
                EASTERN_TIME,
                MOUNTAIN_TIME
        );

        // Convert the Eastern presentation time to Coordinated Universal Time.
        ZonedDateTime utcTime = convertTime(
                presentationTime,
                EASTERN_TIME,
                UTC
        );

        // Format the three times and place them in the presentation message.
        return String.format(
                "The online live presentation will begin at %s ET, %s MT, and %s UTC.",
                easternTime.format(TIME_FORMAT),
                mountainTime.format(TIME_FORMAT),
                utcTime.format(TIME_FORMAT)
        );
    }
}