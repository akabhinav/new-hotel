-- Sample data for Hotel Reservation System (H2 compatible)
-- This file is automatically executed when using the dev profile

-- Note: Uncomment the lines below to load sample data
-- Make sure to set spring.jpa.hibernate.ddl-auto=create-drop in application-dev.properties

-- Sample Hotels
-- INSERT INTO hotel (name, address, location, description, phone_number, email, star_rating, created_at, updated_at)
-- VALUES
-- ('Grand Plaza Hotel', '123 Main St', 'New York', 'Luxury hotel in downtown New York', '+1-212-555-0100', 'info@grandplaza.com', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- ('Sunset Beach Resort', '456 Ocean Drive', 'Miami', 'Beautiful beachfront resort', '+1-305-555-0200', 'info@sunsetbeach.com', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- ('Mountain View Lodge', '789 Peak Road', 'Denver', 'Cozy mountain retreat', '+1-303-555-0300', 'info@mountainview.com', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Sample Room Types
-- Note: You'll need to get the hotel_id from the above inserts
-- INSERT INTO room_type (hotel_id, name, description, max_occupancy, base_price, bed_type, room_size, has_wifi, has_breakfast, is_smoking_allowed)
-- VALUES
-- (1, 'Standard Room', 'Comfortable standard room', 2, 150.00, 'Queen', 300, true, true, false),
-- (1, 'Deluxe Suite', 'Spacious suite with city view', 4, 300.00, 'King', 500, true, true, false),
-- (2, 'Ocean View Room', 'Room with ocean view', 2, 200.00, 'King', 350, true, true, false),
-- (2, 'Beach Bungalow', 'Private bungalow on the beach', 4, 400.00, 'King', 600, true, true, false);

-- Sample Guests
-- INSERT INTO guest (first_name, last_name, email, phone_number, address, country, created_at, updated_at)
-- VALUES
-- ('John', 'Doe', 'john.doe@email.com', '+1-555-0001', '100 Park Ave, New York', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- ('Jane', 'Smith', 'jane.smith@email.com', '+1-555-0002', '200 Beach Blvd, Miami', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- ('Bob', 'Johnson', 'bob.johnson@email.com', '+1-555-0003', '300 Mountain Rd, Denver', 'USA', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
