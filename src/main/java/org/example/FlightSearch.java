package org.example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * AirlineBookingValidator - Comprehensive validation system for flight reservations
 * Implements business logic validation for travel booking system
 */
public class FlightSearch {
   private String  departureDate;
   private String  departureAirportCode;
   private boolean emergencyRowSeating;
   private String  returnDate;
   private String  destinationAirportCode; 
   private String  seatingClass;
   private int     adultPassengerCount;
   private int     childPassengerCount;
   private int     infantPassengerCount;

   // Supported international airport identifiers
   private static final Set<String> APPROVED_AIRPORTS = new HashSet<>(Arrays.asList(
       "syd", "mel", "lax", "cdg", "del", "pvg", "doh"
   ));

   // Available travel class options
   private static final Set<String> AVAILABLE_CLASSES = new HashSet<>(Arrays.asList(
       "economy", "premium economy", "business", "first"
   ));

   /**
    * Primary booking validation method - processes travel reservation request
    * @param departureDate travel departure date (DD/MM/YYYY format)
    * @param departureAirportCode origin airport identifier
    * @param emergencyRowSeating emergency exit row preference
    * @param returnDate return travel date (DD/MM/YYYY format)
    * @param destinationAirportCode destination airport identifier
    * @param seatingClass preferred travel class
    * @param adultPassengerCount number of adult travelers
    * @param childPassengerCount number of child travelers
    * @param infantPassengerCount number of infant travelers
    * @return true if booking request is valid, false otherwise
    */
   public boolean runFlightSearch(String departureDate,    String departureAirportCode,   boolean emergencyRowSeating, 
                                  String returnDate,       String destinationAirportCode, String seatingClass, 
                                  int adultPassengerCount, int childPassengerCount,       int infantPassengerCount) {
      
      // Execute comprehensive validation checks
      if (!checkTotalTravelerCount(adultPassengerCount, childPassengerCount, infantPassengerCount)) {
         return false;
      }

      if (!enforceChildSeatingRestrictions(childPassengerCount, emergencyRowSeating, seatingClass)) {
         return false;
      }

      if (!enforceInfantSeatingRestrictions(infantPassengerCount, emergencyRowSeating, seatingClass)) {
         return false;
      }

      if (!verifyChildSupervisionRequirements(childPassengerCount, adultPassengerCount)) {
         return false;
      }

      if (!verifyInfantSupervisionRequirements(infantPassengerCount, adultPassengerCount)) {
         return false;
      }

      if (!checkDepartureDateValidity(departureDate)) {
         return false;
      }

      if (!verifyDateStringFormat(departureDate) || !verifyDateStringFormat(returnDate)) {
         return false;
      }

      if (!checkReturnDateSequence(departureDate, returnDate)) {
         return false;
      }

      if (!validateTravelClassSelection(seatingClass)) {
         return false;
      }

      if (!checkEmergencyRowAvailability(emergencyRowSeating, seatingClass)) {
         return false;
      }

      if (!validateAirportSelection(departureAirportCode, destinationAirportCode)) {
         return false;
      }

      // Successful validation - store booking details
      this.departureDate = departureDate;
      this.departureAirportCode = departureAirportCode;
      this.emergencyRowSeating = emergencyRowSeating;
      this.returnDate = returnDate;
      this.destinationAirportCode = destinationAirportCode;
      this.seatingClass = seatingClass;
      this.adultPassengerCount = adultPassengerCount;
      this.childPassengerCount = childPassengerCount;
      this.infantPassengerCount = infantPassengerCount;

      return true;
   }

   /**
    * Business Rule 1: Verify total traveler count falls within acceptable range
    */
   private boolean checkTotalTravelerCount(int adultCount, int childCount, int infantCount) {
      int totalTravelers = adultCount + childCount + infantCount;
      return totalTravelers >= 1 && totalTravelers <= 9;
   }

   /**
    * Business Rule 2: Enforce child passenger seating restrictions
    */
   private boolean enforceChildSeatingRestrictions(int childCount, boolean emergencyRow, String seatingClass) {
      if (childCount > 0 && (emergencyRow || "first".equals(seatingClass))) {
         return false;
      }
      return true;
   }

   /**
    * Business Rule 3: Enforce infant passenger seating restrictions
    */
   private boolean enforceInfantSeatingRestrictions(int infantCount, boolean emergencyRow, String seatingClass) {
      if (infantCount > 0 && (emergencyRow || "business".equals(seatingClass))) {
         return false;
      }
      return true;
   }

   /**
    * Business Rule 4: Verify child supervision requirements are met
    */
   private boolean verifyChildSupervisionRequirements(int childCount, int adultCount) {
      if (adultCount == 0 && childCount > 0) {
         return false; // Children require adult supervision
      }
      return childCount <= (adultCount * 2);
   }

   /**
    * Business Rule 5: Verify infant supervision requirements are met
    */
   private boolean verifyInfantSupervisionRequirements(int infantCount, int adultCount) {
      return infantCount <= adultCount;
   }

   /**
    * Business Rule 6: Check departure date is not in the past
    */
   private boolean checkDepartureDateValidity(String departureDate) {
      try {
         LocalDate departure = convertStringToDate(departureDate);
         LocalDate today = LocalDate.now();
         return !departure.isBefore(today);
      } catch (DateTimeParseException e) {
         return false;
      }
   }

   /**
    * Business Rule 7: Verify date string format and validity
    */
   private boolean verifyDateStringFormat(String date) {
      try {
         convertStringToDate(date);
         return true;
      } catch (DateTimeParseException e) {
         return false;
      }
   }

   /**
    * Business Rule 8: Ensure return date follows departure date
    */
   private boolean checkReturnDateSequence(String departureDate, String returnDate) {
      try {
         LocalDate departure = convertStringToDate(departureDate);
         LocalDate returnDateParsed = convertStringToDate(returnDate);
         return !returnDateParsed.isBefore(departure);
      } catch (DateTimeParseException e) {
         return false;
      }
   }

   /**
    * Business Rule 9: Validate selected travel class
    */
   private boolean validateTravelClassSelection(String seatingClass) {
      return AVAILABLE_CLASSES.contains(seatingClass.toLowerCase());
   }

   /**
    * Business Rule 10: Check emergency row availability based on travel class
    */
   private boolean checkEmergencyRowAvailability(boolean emergencyRow, String seatingClass) {
      if (emergencyRow && !"economy".equalsIgnoreCase(seatingClass)) {
         return false;
      }
      return true;
   }

   /**
    * Business Rule 11: Validate airport selection and ensure different origins/destinations
    */
   private boolean validateAirportSelection(String departureAirport, String destinationAirport) {
      boolean validAirports = APPROVED_AIRPORTS.contains(departureAirport.toLowerCase()) && 
                             APPROVED_AIRPORTS.contains(destinationAirport.toLowerCase());
      boolean differentAirports = !departureAirport.toLowerCase().equals(destinationAirport.toLowerCase());
      return validAirports && differentAirports;
   }

   /**
    * Utility method to convert date string to LocalDate object
    */
   private LocalDate convertStringToDate(String date) throws DateTimeParseException {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
      return LocalDate.parse(date, formatter);
   }

   // Accessor methods for test verification
   public String getDepartureDate() { return departureDate; }
   public String getDepartureAirportCode() { return departureAirportCode; }
   public boolean isEmergencyRowSeating() { return emergencyRowSeating; }
   public String getReturnDate() { return returnDate; }
   public String getDestinationAirportCode() { return destinationAirportCode; }
   public String getSeatingClass() { return seatingClass; }
   public int getAdultPassengerCount() { return adultPassengerCount; }
   public int getChildPassengerCount() { return childPassengerCount; }
   public int getInfantPassengerCount() { return infantPassengerCount; }
}