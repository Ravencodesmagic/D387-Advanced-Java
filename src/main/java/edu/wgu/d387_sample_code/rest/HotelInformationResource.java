package edu.wgu.d387_sample_code.rest;

import edu.wgu.d387_sample_code.service.TimeZoneService;
import edu.wgu.d387_sample_code.service.WelcomeMessageService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides REST endpoints for the Landon Hotel application.
 *
 * This controller receives requests from the Angular user interface and
 * returns the localized welcome messages and presentation time information.
 * All endpoints in this controller begin with the api path.
 *
 * Student: Raven Stover
 * Student ID: 012525249
 */
@RestController
@RequestMapping("/api")
@CrossOrigin
public class HotelInformationResource {

    /**
     * Service used to retrieve the English and French welcome messages.
     */
    private final WelcomeMessageService welcomeMessageService;

    /**
     * Service used to convert and format the presentation time.
     */
    private final TimeZoneService timeZoneService;

    /**
     * Creates the hotel information controller with the required services.
     *
     * Spring automatically provides the service objects through constructor
     * injection when the application starts.
     *
     * @param welcomeMessageService service that provides localized messages
     * @param timeZoneService service that provides presentation time information
     */
    public HotelInformationResource(
            WelcomeMessageService welcomeMessageService,
            TimeZoneService timeZoneService) {

        this.welcomeMessageService = welcomeMessageService;
        this.timeZoneService = timeZoneService;
    }

    /**
     * Returns the localized hotel welcome messages.
     *
     * The response contains an English Canadian message and a French
     * Canadian message. The messages are loaded concurrently by the
     * WelcomeMessageService.
     *
     * Request path: /api/welcome
     *
     * @return a list containing the English and French welcome messages
     */
    @GetMapping(
            path = "/welcome",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public List<String> getWelcomeMessages() {

        // Request the localized messages from the welcome message service.
        return welcomeMessageService.getWelcomeMessages();
    }

    /**
     * Returns the scheduled presentation time as a JSON response.
     *
     * The presentation message includes the event time in Eastern Time,
     * Mountain Time, and Coordinated Universal Time.
     *
     * Request path: /api/presentation
     *
     * @return a map containing the formatted presentation message
     */
    @GetMapping(
            path = "/presentation",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public Map<String, String> getPresentationTime() {

        // Preserve the order of the response fields.
        Map<String, String> response = new LinkedHashMap<>();

        // Add the formatted presentation time message to the JSON response.
        response.put(
                "message",
                timeZoneService.getPresentationTimeMessage()
        );

        // Return the completed response to the Angular user interface.
        return response;
    }
}