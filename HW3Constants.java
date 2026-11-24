package edu.monmouth.hw3;

/** Constants used by HW3. Not meant to be instantiated. */
public final class HW3Constants {

	// Private default constructor prevents instantiation
	private HW3Constants() {
	}

	// Command line arguments
	public static final int EXPECTED_ARGS = 2;
	public static final int PROPERTIES_ARG = 0;
	public static final int DATA_ARG = 1;

	// Exit codes passed to System.exit()
	public static final int EXIT_BAD_USAGE = 1;
	public static final int EXIT_PROPERTIES_FAILED = 2;
	public static final int EXIT_REDIRECT_FAILED = 3;
	public static final int EXIT_DATA_FILE_FAILED = 4;

	// Property names in the properties file
	public static final String LOG_FILE_PROPERTY = "LogFileName";
	public static final String KEY_VALUE_DELIMITER_PROPERTY = "KeyValueDelimiter";
	public static final String FIELD_DELIMITER_PROPERTY = "DelimiterBetweenOverAndVehicle";

	// Defaults used if a delimiter property is missing
	public static final String DEFAULT_KEY_VALUE_DELIMITER = ":";
	public static final String DEFAULT_FIELD_DELIMITER = ",";

	// Expected number of pieces when splitting a line
	public static final int KEY_VALUE_PARTS = 2;
	public static final int OWNER_FIELDS = 2;
	public static final int VEHICLE_FIELDS = 3;

	// Field positions
	public static final int KEY_INDEX = 0;
	public static final int VALUE_INDEX = 1;
	public static final int OWNER_NAME_INDEX = 0;
	public static final int OWNER_YEAR_INDEX = 1;
	public static final int VEHICLE_TYPE_INDEX = 0;
	public static final int VEHICLE_POWER_INDEX = 1;
	public static final int VEHICLE_SIZE_INDEX = 2;

	// Vehicle type codes in the data file
	public static final String CAR_CODE = "c";
	public static final String BOAT_CODE = "b";
	public static final String SCOOTER_CODE = "d";
}
