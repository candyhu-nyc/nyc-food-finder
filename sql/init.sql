-- NYC Food Finder 2.0
-- Database initialization script
-- MySQL 8.4

CREATE DATABASE IF NOT EXISTS community_food_finder
    DEFAULT CHARACTER SET utf8mb4;

USE community_food_finder;

-- Create food resources table
CREATE TABLE IF NOT EXISTS food_resources (
                                              id INT NOT NULL AUTO_INCREMENT,
                                              name VARCHAR(100) NOT NULL,
    borough VARCHAR(50) NOT NULL,
    address VARCHAR(255) DEFAULT NULL,
    zip_code VARCHAR(10) DEFAULT NULL,
    latitude DECIMAL(9,6) DEFAULT NULL,
    longitude DECIMAL(9,6) DEFAULT NULL,
    PRIMARY KEY (id)
    );

-- Insert initial food resource data
INSERT INTO food_resources
(name, borough, address, zip_code, latitude, longitude)
VALUES
    ('Food Bank For NYC Community Kitchen',
     'Manhattan',
     '252 West 116th Street, New York, NY',
     '10026', 40.804144, -73.954969),

    ('New York Common Pantry',
     'Manhattan',
     '8 East 109th Street, New York, NY',
     '10029', 40.795924, -73.949228),

    ('Holy Apostles Soup Kitchen',
     'Manhattan',
     '296 9th Avenue, New York, NY',
     '10001', 40.749479, -73.998764),

    ('St. John''s Bread & Life',
     'Brooklyn',
     '795 Lexington Avenue, Brooklyn, NY',
     '11221', 40.690558, -73.928965),

    ('CHiPS',
     'Brooklyn',
     '200 4th Avenue, Brooklyn, NY',
     '11217', 40.678508, -73.982838),

    ('Part of the Solution',
     'Bronx',
     '2759 Webster Avenue, Bronx, NY',
     '10458', 40.866032, -73.886669),

    ('Davidson Community Center',
     'Bronx',
     '2038 Davidson Avenue, Bronx, NY',
     '10453', 40.853996, -73.908494),

    ('The River Fund New York',
     'Queens',
     '89-11 Lefferts Boulevard, Richmond Hill, NY',
     '11418', 40.697117, -73.829073),

    ('First United Methodist Church of Jamaica',
     'Queens',
     '162-10 Highland Avenue, Jamaica, NY',
     '11432', 40.710051, -73.800020),

    ('Project Hospitality',
     'Staten Island',
     '205 Canal Street, Staten Island, NY',
     '10304', 40.625499, -74.079852);