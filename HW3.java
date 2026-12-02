package edu.monmouth.hw3;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Properties;

import edu.monmouth.owner.Owner;
import edu.monmouth.owner.OwnerException;
import edu.monmouth.vehicle.Boat;
import edu.monmouth.vehicle.BoatException;
import edu.monmouth.vehicle.Car;
import edu.monmouth.vehicle.CarException;
import edu.monmouth.vehicle.PowerTypes;
import edu.monmouth.vehicle.Scooter;
import edu.monmouth.vehicle.Vehicle;


public class HW3 {

	// Delimiters read from the properties file
	private static String keyValueDelimiter;
	private static String fieldDelimiter;

	public static void main(String[] args) {
		if (args.length != HW3Constants.EXPECTED_ARGS) {
			System.err.println("Usage: java edu.monmouth.hw3.HW3 <propertiesFile> <dataFile>");
			System.exit(HW3Constants.EXIT_BAD_USAGE);
		}

		initialize(args[HW3Constants.PROPERTIES_ARG]);

		System.out.println("===== equals() / hashCode() consistency =====");
		verifyEqualsAndHashCode();

		// HashMap built with the default constructor: Owner -> Vehicle
		HashMap<Owner, Vehicle> ownerVehicles = new HashMap<>();

		System.out.println();
		System.out.println("===== Reading data file " + args[HW3Constants.DATA_ARG] + " =====");
		try {
			loadData(args[HW3Constants.DATA_ARG], ownerVehicles);
		} catch (IOException e) {
			System.err.println("Cannot read data file " + args[HW3Constants.DATA_ARG] + ": " + e.getMessage());
			System.exit(HW3Constants.EXIT_DATA_FILE_FAILED);
		}

		// 1. Number of key-value mappings
		System.out.println();
		System.out.println("===== 1. size() =====");
		System.out.println("Number of key-value mappings: " + ownerVehicles.size());

		// 2. Every key and value
		System.out.println();
		System.out.println("===== 2. HashMap contents =====");
		printMap(ownerVehicles);

		// 3. Owner known to be in the map
		System.out.println();
		System.out.println("===== 3. Owner IN the HashMap =====");
		try {
			Owner present = new Owner("Ada Lovelace", 1815);
			System.out.println("containsKey(" + present + ") -> " + ownerVehicles.containsKey(present));
			System.out.println("remove(" + present + ") -> " + ownerVehicles.remove(present));
			System.out.println("Number of key-value mappings after remove: " + ownerVehicles.size());
			printMap(ownerVehicles);
		} catch (OwnerException e) {
			System.err.println("Could not create Owner: " + e.getMessage());
		}

		// 4. Owner known NOT to be in the map
		System.out.println();
		System.out.println("4. Owner NOT IN the HashMap");
		try {
			Owner absent = new Owner("Linus Torvalds", 1969);
			System.out.println("containsKey(" + absent + ") -> " + ownerVehicles.containsKey(absent));
			System.out.println("remove(" + absent + ") -> " + ownerVehicles.remove(absent));
		} catch (OwnerException e) {
			System.err.println("Could not create Owner: " + e.getMessage());
		}

		System.out.println();
		System.out.println("Assignment 3 - Part 2");

		// ArrayDeque built with the default constructor, used as a stack.
		// Program to the interface: declared as a Deque.
		Deque<Owner> ownerStack = new ArrayDeque<>();

		// Push each owner (key) from the HashMap onto the stack
		System.out.println();
		System.out.println("===== Pushing owners onto the stack =====");
		for (Map.Entry<Owner, Vehicle> entry : ownerVehicles.entrySet()) {
			ownerStack.push(entry.getKey());
			System.out.println("  pushed: " + entry.getKey());
		}

		// Pop and print each owner until the stack is empty.
		// pop() throws NoSuchElementException once the stack is empty.
		System.out.println();
		System.out.println("===== Popping owners from the stack =====");
		try {
			while (true) {
				Owner owner = ownerStack.pop();
				System.out.println("  popped: " + owner);
			}
		} catch (NoSuchElementException e) {
			System.out.println("Stack is empty");
		}
	}

	/**
	 * Initialization: load and list the properties, redirect stdout/stderr to
	 * the log file, and read the delimiters. Exits on unrecoverable errors.
	 */
	private static void initialize(String propertiesFile) {
		Properties props = new Properties();
		try (FileReader reader = new FileReader(propertiesFile)) {
			props.load(reader);
		} catch (IOException e) {
			System.err.println("Cannot read properties file " + propertiesFile + ": " + e.getMessage());
			System.exit(HW3Constants.EXIT_PROPERTIES_FAILED);
		}

		// Print the property list to STDOUT (console, before redirection)
		props.list(System.out);

		// Redirect stdout and stderr to the log file named in the properties
		String logFile = props.getProperty(HW3Constants.LOG_FILE_PROPERTY);
		if (logFile == null || logFile.isEmpty()) {
			System.err.println("Property " + HW3Constants.LOG_FILE_PROPERTY + " is missing from " + propertiesFile);
			System.exit(HW3Constants.EXIT_PROPERTIES_FAILED);
		}
		try {
			PrintStream ps = new PrintStream(new FileOutputStream(logFile), true);
			System.setOut(ps);
			System.setErr(ps);
		} catch (FileNotFoundException | SecurityException e) {
			System.err.println("Cannot redirect output to " + logFile + ": " + e.getMessage());
			System.exit(HW3Constants.EXIT_REDIRECT_FAILED);
		}

		// List again so the log file also shows the properties were read
		System.out.println("===== Properties read from " + propertiesFile + " =====");
		props.list(System.out);
		System.out.println();

		// Delimiters: never assume the property exists; fall back to default
		keyValueDelimiter = getPropertyOrDefault(props, HW3Constants.KEY_VALUE_DELIMITER_PROPERTY,
				HW3Constants.DEFAULT_KEY_VALUE_DELIMITER);
		fieldDelimiter = getPropertyOrDefault(props, HW3Constants.FIELD_DELIMITER_PROPERTY,
				HW3Constants.DEFAULT_FIELD_DELIMITER);
		System.out.println("Key/value delimiter: \"" + keyValueDelimiter + "\"");
		System.out.println("Field delimiter:     \"" + fieldDelimiter + "\"");
		System.out.println();
	}

	// Returns the property's value, or the default if it is null
	private static String getPropertyOrDefault(Properties props, String name, String defaultValue) {
		String value = props.getProperty(name);
		if (value == null || value.isEmpty()) {
			System.err.println("Property " + name + " not found; using default \"" + defaultValue + "\"");
			return defaultValue;
		}
		return value;
	}

	// Shows equals() and hashCode() agree for Owner, Car, Boat, and Scooter
	private static void verifyEqualsAndHashCode() {
		try {
			checkPair("Car (equivalent)", new Car(PowerTypes.GASOLINE, 4), new Car(PowerTypes.GASOLINE, 4));
			checkPair("Car (inequivalent)", new Car(PowerTypes.GASOLINE, 4), new Car(PowerTypes.FUELOIL, 6));
			checkPair("Boat (equivalent)", new Boat(PowerTypes.ELECTRICITY, 42), new Boat(PowerTypes.ELECTRICITY, 42));
			checkPair("Boat (inequivalent)", new Boat(PowerTypes.ELECTRICITY, 42), new Boat(PowerTypes.GASOLINE, 100));
			checkPair("Scooter (equivalent)", new Scooter(10, PowerTypes.ELECTRICITY), new Scooter(10, PowerTypes.ELECTRICITY));
			checkPair("Scooter (inequivalent)", new Scooter(10, PowerTypes.ELECTRICITY), new Scooter(15, PowerTypes.GASOLINE));
			checkPair("Owner (equivalent)", new Owner("Alan Turing", 1912), new Owner("Alan Turing", 1912));
			checkPair("Owner (inequivalent)", new Owner("Alan Turing", 1912), new Owner("Grace Hopper", 1906));
		} catch (CarException | BoatException | OwnerException e) {
			System.err.println("Could not create object for equals/hashCode test: " + e.getMessage());
		}
	}

	// Prints equals() and both hashCode() values for 2 objects
	private static void checkPair(String label, Object a, Object b) {
		System.out.println(label + ":");
		System.out.println("  a = " + a + ", hashCode = " + a.hashCode());
		System.out.println("  b = " + b + ", hashCode = " + b.hashCode());
		System.out.println("  a.equals(b) -> " + a.equals(b)
				+ ", same hashCode -> " + (a.hashCode() == b.hashCode()));
	}

	// Reads each line; valid lines become an Owner -> Vehicle mapping
	private static void loadData(String fileName, Map<Owner, Vehicle> map) throws IOException {
		try (BufferedReader in = new BufferedReader(new FileReader(fileName))) {
			String line;
			int lineNumber = 0;
			while ((line = in.readLine()) != null) {
				lineNumber++;
				try {
					// Split into Owner part (key) and Vehicle part (value)
					String[] keyValue = line.split(keyValueDelimiter, -1);
					if (keyValue.length != HW3Constants.KEY_VALUE_PARTS) {
						throw new IllegalArgumentException("expected exactly one \"" + keyValueDelimiter
								+ "\" separating owner from vehicle");
					}
					Owner owner = parseOwner(keyValue[HW3Constants.KEY_INDEX]);
					Vehicle vehicle = parseVehicle(keyValue[HW3Constants.VALUE_INDEX]);
					map.put(owner, vehicle);
					System.out.println("Line " + lineNumber + " added: " + owner + " -> " + vehicle);
				} catch (OwnerException | CarException | BoatException | IllegalArgumentException e) {
					System.err.println("Line " + lineNumber + " [" + line + "] discarded: " + e.getMessage());
				}
			}
		}
	}

	// Builds an Owner from "name,yearOfBirth". Validation is left to Owner's mutators.
	private static Owner parseOwner(String text) throws OwnerException {
		String[] f = text.split(fieldDelimiter, -1);
		if (f.length != HW3Constants.OWNER_FIELDS) {
			throw new IllegalArgumentException(
					"owner needs " + HW3Constants.OWNER_FIELDS + " fields but found " + f.length);
		}
		int year;
		try {
			year = Integer.parseInt(f[HW3Constants.OWNER_YEAR_INDEX]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("year of birth '" + f[HW3Constants.OWNER_YEAR_INDEX] + "' is not an integer");
		}
		return new Owner(f[HW3Constants.OWNER_NAME_INDEX], year);
	}

	// Builds a Car/Boat/Scooter from "type,power,size" (same format as HW2)
	private static Vehicle parseVehicle(String text) throws CarException, BoatException {
		String[] f = text.split(fieldDelimiter, -1);
		if (f.length != HW3Constants.VEHICLE_FIELDS) {
			throw new IllegalArgumentException(
					"vehicle needs " + HW3Constants.VEHICLE_FIELDS + " fields but found " + f.length);
		}
		PowerTypes power;
		try {
			power = PowerTypes.valueOf(f[HW3Constants.VEHICLE_POWER_INDEX]);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("unknown power type '" + f[HW3Constants.VEHICLE_POWER_INDEX] + "'");
		}
		int size;
		try {
			size = Integer.parseInt(f[HW3Constants.VEHICLE_SIZE_INDEX]);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("size '" + f[HW3Constants.VEHICLE_SIZE_INDEX] + "' is not an integer");
		}
		switch (f[HW3Constants.VEHICLE_TYPE_INDEX]) {
		case HW3Constants.CAR_CODE:
			return new Car(power, size);
		case HW3Constants.BOAT_CODE:
			return new Boat(power, size);
		case HW3Constants.SCOOTER_CODE:
			return new Scooter(size, power);
		default:
			throw new IllegalArgumentException("unknown vehicle type '" + f[HW3Constants.VEHICLE_TYPE_INDEX] + "'");
		}
	}

	// Prints each key and its value
	private static void printMap(Map<Owner, Vehicle> map) {
		for (Map.Entry<Owner, Vehicle> entry : map.entrySet()) {
			System.out.println("  " + entry.getKey() + " -> " + entry.getValue());
		}
	}
}
