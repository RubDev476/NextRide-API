CREATE TABLE body_types (
  body_id INT NOT NULL AUTO_INCREMENT,
  type VARCHAR(255) NOT NULL,
  PRIMARY KEY (body_id)
) ENGINE=InnoDB;

CREATE TABLE brands (
  brand_id INT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  PRIMARY KEY (brand_id)
) ENGINE=InnoDB;

CREATE TABLE colors (
  color_id INT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  PRIMARY KEY (color_id)
) ENGINE=InnoDB;

CREATE TABLE color_finishes (
  finish_id INT NOT NULL AUTO_INCREMENT,
  description VARCHAR(255) NOT NULL,
  PRIMARY KEY (finish_id)
) ENGINE=InnoDB;

CREATE TABLE fuels (
  fuel_id INT NOT NULL AUTO_INCREMENT,
  type VARCHAR(255) NOT NULL,
  PRIMARY KEY (fuel_id)
) ENGINE=InnoDB;

CREATE TABLE transmissions (
  transmission_id INT NOT NULL AUTO_INCREMENT,
  type VARCHAR(255) NOT NULL,
  PRIMARY KEY (transmission_id)
) ENGINE=InnoDB;

CREATE TABLE cars (
  car_id INT NOT NULL AUTO_INCREMENT,
  year YEAR NULL,
  doors INT NULL,
  mileage INT NULL,
  price DECIMAL(10, 2) NULL,
  img_url VARCHAR(255) NULL,
  model VARCHAR(50) NULL,
  transmission_id INT NULL,
  finish_id INT NULL,
  body_id INT NULL,
  fuel_id INT NULL,
  color_id INT NULL,
  brand_id INT NULL,
  PRIMARY KEY (car_id),
  CONSTRAINT fk_cars_transmission FOREIGN KEY (transmission_id) REFERENCES transmissions (transmission_id),
  CONSTRAINT fk_cars_finish FOREIGN KEY (finish_id) REFERENCES color_finishes (finish_id),
  CONSTRAINT fk_cars_body FOREIGN KEY (body_id) REFERENCES body_types (body_id),
  CONSTRAINT fk_cars_fuel FOREIGN KEY (fuel_id) REFERENCES fuels (fuel_id),
  CONSTRAINT fk_cars_color FOREIGN KEY (color_id) REFERENCES colors (color_id),
  CONSTRAINT fk_cars_brand FOREIGN KEY (brand_id) REFERENCES brands (brand_id)
) ENGINE=InnoDB;
