package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * TravelReservationValidationTestSuite - Complete testing framework for airline booking system
 * Implements comprehensive validation testing with boundary analysis and comprehensive coverage
 * Each test scenario includes multiple data points for thorough system verification
 */
public class FlightSearchTest {

    private FlightSearch reservationValidator;
    private String testDepartureDate;
    private String testReturnDate;

    @BeforeEach
    void initializeTestEnvironment() {
        reservationValidator = new FlightSearch();
        
        // Configure test dates for validation scenarios
        LocalDate departureDate = LocalDate.now().plusDays(30);
        LocalDate returnDate = LocalDate.now().plusDays(45);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        testDepartureDate = departureDate.format(dateFormatter);
        testReturnDate = returnDate.format(dateFormatter);
    }

    /**
     * Validation Scenario 1: Traveler Count Verification (Business Rule 1)
     * Test Data 1.1: Boundary value - minimum travelers (1 adult)
     * Test Data 1.2: Boundary value - maximum travelers (9 adults)
     */
    @Test
    void verifyTravelerCountValidation() {
        // Test Data 1.1: Minimum traveler count (1 adult)
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            1, 0, 0), "Should approve minimum traveler count");

        // Test Data 1.2: Maximum traveler count (9 adults)
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            9, 0, 0), "Should approve maximum traveler count");

        // Boundary test: Zero travelers (invalid)
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            0, 0, 0), "Should reject zero traveler count");

        // Boundary test: Exceeded maximum (invalid)
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            10, 0, 0), "Should reject exceeded maximum traveler count");
    }

    /**
     * Validation Scenario 2: Child Passenger Seating Restrictions (Business Rule 2)
     * Test Data 2.1: Child with emergency exit seating (invalid)
     * Test Data 2.2: Child with premium class seating (invalid)
     */
    @Test
    void verifyChildSeatingRestrictions() {
        // Test Data 2.1: Child with emergency exit seating
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", true, testReturnDate, "mel", "economy",
            2, 1, 0), "Should reject child with emergency exit seating");

        // Test Data 2.2: Child with premium class seating
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "first",
            2, 1, 0), "Should reject child with premium class seating");

        // Valid scenario: Child in standard economy without emergency exit
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            2, 1, 0), "Should approve child in standard economy seating");
    }

    /**
     * Validation Scenario 3: Infant Passenger Seating Restrictions (Business Rule 3)
     * Test Data 3.1: Infant with emergency exit seating (invalid)
     * Test Data 3.2: Infant with business class seating (invalid)
     */
    @Test
    void verifyInfantSeatingRestrictions() {
        // Test Data 3.1: Infant with emergency exit seating
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", true, testReturnDate, "mel", "economy",
            2, 0, 1), "Should reject infant with emergency exit seating");

        // Test Data 3.2: Infant with business class seating
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "business",
            2, 0, 1), "Should reject infant with business class seating");

        // Valid scenario: Infant in economy without emergency exit
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            2, 0, 1), "Should approve infant in economy seating");
    }

    /**
     * Validation Scenario 4: Child Supervision Requirements (Business Rule 4)
     * Test Data 4.1: Valid supervision ratio - 2 adults, 4 children (2:1 ratio)
     * Test Data 4.2: Invalid supervision ratio - 1 adult, 3 children (exceeds 2:1 ratio)
     */
    @Test
    void verifyChildSupervisionRequirements() {
        // Test Data 4.1: Valid supervision ratio - 2 adults, 4 children (maximum allowed)
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            2, 4, 0), "Should approve valid child supervision ratio");

        // Test Data 4.2: Invalid supervision ratio - 1 adult, 3 children (exceeds limit)
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            1, 3, 0), "Should reject excessive child supervision ratio");

        // Boundary test: Children without adult supervision
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            0, 2, 0), "Should reject children without adult supervision");
    }

    /**
     * Validation Scenario 5: Infant Supervision Requirements (Business Rule 5)
     * Test Data 5.1: Valid supervision ratio - 2 adults, 2 infants (1:1 ratio)
     * Test Data 5.2: Invalid supervision ratio - 1 adult, 2 infants (exceeds 1:1 ratio)
     */
    @Test
    void verifyInfantSupervisionRequirements() {
        // Test Data 5.1: Valid supervision ratio - 2 adults, 2 infants
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            2, 0, 2), "Should approve valid infant supervision ratio");

        // Test Data 5.2: Invalid supervision ratio - 1 adult, 2 infants
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            1, 0, 2), "Should reject excessive infant supervision ratio");

        // Boundary test: Infants without adult supervision
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            0, 0, 1), "Should reject infants without adult supervision");
    }

    /**
     * Validation Scenario 6: Departure Date Validation (Business Rule 6)
     * Test Data 6.1: Historical departure date (invalid)
     * Test Data 6.2: Current date departure (valid)
     */
    @Test
    void verifyDepartureDateValidation() {
        // Test Data 6.1: Historical departure date
        assertFalse(reservationValidator.runFlightSearch(
            "01/01/2020", "syd", false, testReturnDate, "mel", "economy",
            1, 0, 0), "Should reject historical departure date");

        // Test Data 6.2: Current date departure
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        assertTrue(reservationValidator.runFlightSearch(
            currentDate, "syd", false, testReturnDate, "mel", "economy",
            1, 0, 0), "Should approve current date departure");
    }

    /**
     * Validation Scenario 7: Date Format Verification (Business Rule 7)
     * Test Data 7.1: Invalid date format
     * Test Data 7.2: Invalid calendar date (29/02/2025 - not leap year)
     */
    @Test
    void verifyDateFormatValidation() {
        // Test Data 7.1: Invalid date format
        assertFalse(reservationValidator.runFlightSearch(
            "2025/12/25", "syd", false, testReturnDate, "mel", "economy",
            1, 0, 0), "Should reject invalid date format");

        // Test Data 7.2: Invalid calendar date - 29/02/2025 (not leap year)
        assertFalse(reservationValidator.runFlightSearch(
            "29/02/2025", "syd", false, "29/03/2025", "mel", "economy",
            1, 0, 0), "Should reject invalid calendar date (29/02/2025)");

        // Valid leap year date
        assertTrue(reservationValidator.runFlightSearch(
            "29/02/2028", "syd", false, "01/03/2028", "mel", "economy",
            1, 0, 0), "Should approve valid leap year date");
    }

    /**
     * Validation Scenario 8: Return Date Sequence (Business Rule 8)
     * Test Data 8.1: Return date before departure (invalid)
     * Test Data 8.2: Return date same as departure (valid)
     */
    @Test
    void verifyReturnDateSequence() {
        String departure = "15/12/2025";
        String returnDate = "10/12/2025";

        // Test Data 8.1: Return date before departure
        assertFalse(reservationValidator.runFlightSearch(
            departure, "syd", false, returnDate, "mel", "economy",
            1, 0, 0), "Should reject return date before departure");

        // Test Data 8.2: Return date same as departure
        assertTrue(reservationValidator.runFlightSearch(
            departure, "syd", false, departure, "mel", "economy",
            1, 0, 0), "Should approve return date same as departure");
    }

    /**
     * Validation Scenario 9: Travel Class Selection (Business Rule 9)
     * Test Data 9.1: Invalid travel class
     * Test Data 9.2: Valid travel class - "premium economy"
     */
    @Test
    void verifyTravelClassValidation() {
        // Test Data 9.1: Invalid travel class
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "luxury",
            1, 0, 0), "Should reject invalid travel class");

        // Test Data 9.2: Valid travel class
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "premium economy",
            1, 0, 0), "Should approve valid travel class");
    }

    /**
     * Validation Scenario 10: Emergency Exit Row Availability (Business Rule 10)
     * Test Data 10.1: Emergency exit in business class (invalid)
     * Test Data 10.2: Emergency exit in economy class (valid)
     */
    @Test
    void verifyEmergencyExitRowAvailability() {
        // Test Data 10.1: Emergency exit in business class
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", true, testReturnDate, "mel", "business",
            1, 0, 0), "Should reject emergency exit in business class");

        // Test Data 10.2: Emergency exit in economy class
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", true, testReturnDate, "mel", "economy",
            1, 0, 0), "Should approve emergency exit in economy class");
    }

    /**
     * Validation Scenario 10b: Emergency Exit Row All Travel Classes (Business Rule 10 Extended)
     * Test Data 10b.1: Emergency exit in first class (invalid)
     * Test Data 10b.2: Emergency exit in premium economy (invalid)
     */
    @Test
    void verifyEmergencyExitRowAllTravelClasses() {
        // Test Data 10b.1: Emergency exit in first class
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", true, testReturnDate, "mel", "first",
            1, 0, 0), "Should reject emergency exit in first class");

        // Test Data 10b.2: Emergency exit in premium economy
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", true, testReturnDate, "mel", "premium economy",
            1, 0, 0), "Should reject emergency exit in premium economy");

        // Valid scenario: Non-emergency exit in first class
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "first",
            1, 0, 0), "Should approve non-emergency exit in first class");

        // Valid scenario: Non-emergency exit in business class
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "business",
            1, 0, 0), "Should approve non-emergency exit in business class");
    }

    /**
     * Validation Scenario 11: Airport Selection Validation (Business Rule 11)
     * Test Data 11.1: Invalid airport code
     * Test Data 11.2: Same origin and destination airports (invalid)
     */
    @Test
    void verifyAirportSelectionValidation() {
        // Test Data 11.1: Invalid airport code
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "xyz", false, testReturnDate, "mel", "economy",
            1, 0, 0), "Should reject invalid airport code");

        // Test Data 11.2: Same origin and destination airports
        assertFalse(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "syd", "economy",
            1, 0, 0), "Should reject same origin and destination airports");

        // Valid scenario: Different valid airports
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", "economy",
            1, 0, 0), "Should approve different valid airports");
    }

    /**
     * Validation Scenario 12: Valid Booking Combinations (Comprehensive Testing)
     * Test Data 12.1: Solo traveler, economy class
     * Test Data 12.2: Family with children, premium economy
     * Test Data 12.3: Couple with infant, economy class
     * Test Data 12.4: Mixed group, premium economy
     */
    @Test
    void verifyValidBookingCombinations() {
        // Test Data 12.1: Solo traveler, economy class
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "lax", "economy",
            1, 0, 0), "Should approve solo traveler in economy");

        // Verify booking details are stored correctly
        assertEquals("syd", reservationValidator.getDepartureAirportCode());
        assertEquals("lax", reservationValidator.getDestinationAirportCode());
        assertEquals(1, reservationValidator.getAdultPassengerCount());

        // Test Data 12.2: Family with children, premium economy
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "mel", false, testReturnDate, "cdg", "premium economy",
            2, 2, 0), "Should approve family with children in premium economy");

        // Test Data 12.3: Couple with infant, economy class
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "lax", false, testReturnDate, "del", "economy",
            2, 0, 1), "Should approve couple with infant in economy");

        // Test Data 12.4: Mixed group, premium economy
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "del", false, testReturnDate, "pvg", "premium economy",
            3, 2, 1), "Should approve mixed group in premium economy");
    }

    /**
     * Parameterized validation for international airport network
     * Tests each supported airport code to ensure proper validation
     */
    @ParameterizedTest
    @ValueSource(strings = {"syd", "mel", "lax", "cdg", "del", "pvg", "doh"})
    void verifyInternationalAirportNetwork(String airportCode) {
        // Use different destination airport to avoid same airport restriction
        String destinationAirport = airportCode.equals("syd") ? "mel" : "syd";
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, airportCode, false, testReturnDate, destinationAirport, "economy",
            1, 0, 0), "Should approve valid airport code: " + airportCode);
    }

    /**
     * Parameterized validation for travel class options
     * Tests each valid travel class to ensure proper validation
     */
    @ParameterizedTest
    @ValueSource(strings = {"economy", "premium economy", "business", "first"})
    void verifyTravelClassOptions(String travelClass) {
        assertTrue(reservationValidator.runFlightSearch(
            testDepartureDate, "syd", false, testReturnDate, "mel", travelClass,
            1, 0, 0), "Should approve valid travel class: " + travelClass);
    }

    /**
     * Validation Scenario 15: Data Persistence Verification
     * Verifies that booking details are properly stored when validation succeeds
     */
    @Test
    void verifyDataPersistenceOnSuccess() {
        String departureDate = testDepartureDate;
        String returnDate = testReturnDate;
        String departureAirport = "syd";
        String destinationAirport = "mel";
        String travelClass = "economy";
        boolean emergencyExit = false;
        int adults = 2;
        int children = 1;
        int infants = 1;

        boolean validationResult = reservationValidator.runFlightSearch(
            departureDate, departureAirport, emergencyExit, returnDate, 
            destinationAirport, travelClass, adults, children, infants);

        assertTrue(validationResult, "Travel booking validation should succeed with valid parameters");
        
        // Verify all booking details are stored correctly
        assertEquals(departureDate, reservationValidator.getDepartureDate());
        assertEquals(departureAirport, reservationValidator.getDepartureAirportCode());
        assertEquals(emergencyExit, reservationValidator.isEmergencyRowSeating());
        assertEquals(returnDate, reservationValidator.getReturnDate());
        assertEquals(destinationAirport, reservationValidator.getDestinationAirportCode());
        assertEquals(travelClass, reservationValidator.getSeatingClass());
        assertEquals(adults, reservationValidator.getAdultPassengerCount());
        assertEquals(children, reservationValidator.getChildPassengerCount());
        assertEquals(infants, reservationValidator.getInfantPassengerCount());
    }

    /**
     * Validation Scenario 16: Data Rejection Verification
     * Verifies that booking details are NOT stored when validation fails
     */
    @Test
    void verifyDataRejectionOnFailure() {
        // Attempt invalid booking that should fail
        boolean validationResult = reservationValidator.runFlightSearch(
            "01/01/2020", "syd", false, testReturnDate, "mel", "economy",
            1, 0, 0);

        assertFalse(validationResult, "Travel booking validation should fail with historical date");
        
        // Verify booking details are not stored (should be null or default values)
        assertNull(reservationValidator.getDepartureDate());
        assertNull(reservationValidator.getDepartureAirportCode());
        assertNull(reservationValidator.getReturnDate());
        assertNull(reservationValidator.getDestinationAirportCode());
        assertNull(reservationValidator.getSeatingClass());
        assertEquals(0, reservationValidator.getAdultPassengerCount());
        assertEquals(0, reservationValidator.getChildPassengerCount());
        assertEquals(0, reservationValidator.getInfantPassengerCount());
    }
}
