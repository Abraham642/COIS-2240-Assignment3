import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class VehicleRentalTest {

    private RentalSystem rentalSystem;
    private Vehicle car;
    private Customer customer;

    @BeforeEach
    void setUp() {
        // Get the singleton instance of RentalSystem
        rentalSystem = RentalSystem.getInstance();

        // Create sample Vehicle and Customer
        car = new Car("Toyota", "Camry", 2020, 4);
        customer = new Customer(1, "Alice");

        // Ensure vehicle is available
        car.setStatus(Vehicle.VehicleStatus.Available);

        // Add customer to the system if not already added
        if (rentalSystem.findCustomerById(customer.getCustomerId()) == null) {
            rentalSystem.addCustomer(customer);
        }
    }

    @Test
    void testLicensePlate() {
        // --- Valid Plates ---
        assertDoesNotThrow(() -> car.setLicensePlate("AAA100"));
        assertDoesNotThrow(() -> car.setLicensePlate("ABC567"));
        assertDoesNotThrow(() -> car.setLicensePlate("ZZZ999"));

        // --- Invalid Plates ---
        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate(""));
        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate(null));
        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate("AAA1000"));
        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate("ZZZ99"));
    }

    @Test
    void testRentAndReturnVehicle() {
        car.setLicensePlate("CAR123");

        // Vehicle should initially be available
        assertEquals(Vehicle.VehicleStatus.Available, car.getStatus());

        // Rent vehicle
        boolean rentSuccess = rentalSystem.rentVehicle(car, customer, LocalDate.now(), 100.0);
        assertTrue(rentSuccess);
        assertEquals(Vehicle.VehicleStatus.Rented, car.getStatus());

        // Attempt to rent the same vehicle again
        boolean rentFail = rentalSystem.rentVehicle(car, customer, LocalDate.now(), 50.0);
        assertFalse(rentFail);

        // Return vehicle
        boolean returnSuccess = rentalSystem.returnVehicle(car, customer, LocalDate.now(), 10.0);
        assertTrue(returnSuccess);
        assertEquals(Vehicle.VehicleStatus.Available, car.getStatus());

        // Attempt to return the same vehicle again
        boolean returnFail = rentalSystem.returnVehicle(car, customer, LocalDate.now(), 0.0);
        assertFalse(returnFail);
    }

    @Test
    void testSingletonRentalSystem() throws Exception {
        // Validate that the constructor is private
        Constructor<RentalSystem> constructor = RentalSystem.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()));

        // Validate that getInstance returns a non-null instance
        RentalSystem instance = RentalSystem.getInstance();
        assertNotNull(instance);

        // Validate that multiple calls return the same instance
        RentalSystem instance2 = RentalSystem.getInstance();
        assertSame(instance, instance2);
    }
}
