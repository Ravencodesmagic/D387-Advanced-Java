package edu.wgu.d387_sample_code.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Provides localized welcome messages for the Landon Hotel application.
 *
 * This service uses separate threads to retrieve the English and French
 * welcome messages from the appropriate resource bundles. Both messages
 * are loaded at the same time through a fixed thread pool.
 *
 * Student: Raven Stover
 * Student ID: 012525249
 */
@Service
public class WelcomeMessageService {

    /**
     * Retrieves the English and French Canadian welcome messages.
     *
     * A thread pool containing two threads is created so that each language
     * message can be loaded concurrently. The method waits for both tasks
     * to finish before returning the messages as a list.
     *
     * @return a list containing the English message followed by the French message
     * @throws IllegalStateException if a thread is interrupted or a message cannot be loaded
     */
    public List<String> getWelcomeMessages() {

        // Create two worker threads, one for each language.
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {

            // Load the English Canadian message on the first thread.
            Future<String> englishMessage = executor.submit(
                    () -> loadWelcomeMessage(Locale.CANADA));

            // Load the French Canadian message on the second thread.
            Future<String> frenchMessage = executor.submit(
                    () -> loadWelcomeMessage(Locale.CANADA_FRENCH));

            // Wait for both threads to finish and return their results.
            return List.of(
                    englishMessage.get(),
                    frenchMessage.get()
            );

        } catch (InterruptedException exception) {

            // Restore the interrupted status of the current thread.
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Welcome message threads were interrupted.",
                    exception
            );

        } catch (ExecutionException exception) {

            // Convert a thread execution failure into an application exception.
            throw new IllegalStateException(
                    "A welcome message could not be loaded.",
                    exception
            );

        } finally {

            // Stop the executor after both tasks have completed or failed.
            executor.shutdown();
        }
    }

    /**
     * Loads a welcome message from the resource bundle associated with
     * the supplied locale.
     *
     * @param locale the locale used to select the correct language file
     * @return the localized welcome message
     */
    private String loadWelcomeMessage(Locale locale) {

        // Locate the messages resource bundle for the selected locale.
        ResourceBundle resourceBundle =
                ResourceBundle.getBundle("messages", locale);

        // Retrieve the value assigned to the welcome message key.
        return resourceBundle.getString("welcome.message");
    }
}