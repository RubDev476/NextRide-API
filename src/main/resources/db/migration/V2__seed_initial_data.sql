INSERT INTO body_types (body_id, type) VALUES
  (1, 'Sedan'),
  (2, 'Hatchback'),
  (3, 'SUV'),
  (4, 'Coupe'),
  (5, 'Convertible'),
  (6, 'Pickup'),
  (7, 'Minivan'),
  (8, 'Wagon'),
  (9, 'Crossover'),
  (10, 'Sports Car');

INSERT INTO brands (brand_id, name) VALUES
  (1, 'BMW'),
  (2, 'Audi'),
  (3, 'Ford'),
  (4, 'Mercedes Benz'),
  (5, 'Chevrolet'),
  (6, 'Dodge'),
  (7, 'Nissan'),
  (8, 'Lincoln'),
  (9, 'Jeep'),
  (10, 'Mazda');

INSERT INTO colors (color_id, name) VALUES
  (1, 'White'),
  (2, 'Black'),
  (3, 'Red'),
  (4, 'Blue'),
  (5, 'Orange'),
  (6, 'Gray'),
  (7, 'Beige');

INSERT INTO color_finishes (finish_id, description) VALUES
  (1, 'Gloss'),
  (2, 'Matte'),
  (3, 'Metallic'),
  (4, 'Pearl'),
  (5, 'Satin'),
  (6, 'Chrome'),
  (7, 'Two-Tone'),
  (8, 'Custom Wrap'),
  (9, 'Candy'),
  (10, 'Flat');

INSERT INTO fuels (fuel_id, type) VALUES
  (1, 'Gasoline'),
  (2, 'Diesel'),
  (3, 'Electric'),
  (4, 'Hybrid'),
  (5, 'Plug-in Hybrid'),
  (6, 'Hydrogen'),
  (7, 'Ethanol (Flex Fuel)'),
  (8, 'Compressed Natural Gas (CNG)'),
  (9, 'Liquefied Petroleum Gas (LPG)'),
  (10, 'Biodiesel');

INSERT INTO transmissions (transmission_id, type) VALUES
  (1, 'Manual'),
  (2, 'Automatic');

INSERT INTO cars (car_id, year, doors, transmission_id, finish_id, body_id, fuel_id, mileage, price, img_url, color_id, brand_id, model) VALUES
  (1, 2020, 4, 2, 3, 1, 1, 0, 30000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696393527/Venta%20de%20autos%20-%20Proyecto/BMW-Serie-2020-4_k06muj.jpg', 1, 1, 'Serie 3'),
  (2, 2020, 4, 2, 3, 1, 1, 0, 40000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696393915/Venta%20de%20autos%20-%20Proyecto/3-5dc5-3263_res2cp.jpg', 2, 2, 'A4'),
  (3, 2015, 2, 2, 3, 10, 1, 0, 20000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696394158/Venta%20de%20autos%20-%20Proyecto/1533731056728_ze2dxs.jpg', 1, 3, 'Mustang'),
  (4, 2020, 4, 2, 3, 1, 1, 0, 35000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696394352/Venta%20de%20autos%20-%20Proyecto/z28242415Q_Audi-A6-50-TFSI-e-quattro-S-tronic_pvcx8e.jpg', 2, 2, 'A6'),
  (5, 2016, 4, 2, 3, 1, 1, 0, 70000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696394949/Venta%20de%20autos%20-%20Proyecto/t7gjl-f9ymg_wd9qdr.webp', 3, 1, 'Serie 5'),
  (6, 2015, 4, 2, 3, 1, 1, 0, 25000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696395084/Venta%20de%20autos%20-%20Proyecto/GAZ_8aa6ce5c52c743049c2cb496b8f728f4_zeyoi9.jpg', 1, 4, 'Clase C'),
  (7, 2018, 2, 1, 3, 10, 1, 0, 60000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696395343/Venta%20de%20autos%20-%20Proyecto/EXTERIOR-frontSidePilotNear-1677795220108_xlmryg.jpg', 3, 5, 'Camaro'),
  (8, 2019, 2, 1, 3, 10, 1, 0, 80000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696395437/Venta%20de%20autos%20-%20Proyecto/450_1000_x9c11b.jpg', 3, 3, 'Mustang'),
  (9, 2020, 4, 2, 3, 1, 1, 0, 40000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696395518/Venta%20de%20autos%20-%20Proyecto/D_NQ_NP_882118-MLM71558535320_092023-O_uurxha.webp', 1, 6, 'Challenger'),
  (10, 2017, 2, 1, 3, 10, 1, 0, 55000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696395626/Venta%20de%20autos%20-%20Proyecto/D_NQ_NP_892037-MLM71080004851_082023-O_rz1q8h.webp', 2, 2, 'A3'),
  (11, 2020, 2, 1, 3, 10, 1, 0, 25000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696396387/Venta%20de%20autos%20-%20Proyecto/dg020_090clbk1nih9fdssm02bjaiogeg52cr-760x507_h2cy5d.jpg', 3, 6, 'Challenger'),
  (12, 2018, 4, 2, 3, 1, 1, 0, 45000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696396454/Venta%20de%20autos%20-%20Proyecto/Mercedes-Clase-C-2018-1-830x460_lvzkxq.jpg', 4, 4, 'Clase C'),
  (13, 2019, 4, 2, 3, 1, 1, 0, 90000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1717428518/Venta%20de%20autos%20-%20Proyecto/bmw-serie-5-479c_f2nuuc_ubycxf.jpg', 1, 1, 'Serie 5'),
  (14, 2017, 2, 1, 3, 10, 1, 0, 60000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696396674/Venta%20de%20autos%20-%20Proyecto/HD-wallpaper-ford-mustang-sports-cars-black-mustang-tuning-forgeline-gs1r-ford_ksmcxe.jpg', 2, 3, 'Mustang'),
  (15, 2015, 2, 2, 3, 10, 1, 0, 35000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696396744/Venta%20de%20autos%20-%20Proyecto/desktop-wallpaper-dodge-challenger-_-for-ultra-tv_megtve.jpg', 4, 6, 'Challenger'),
  (16, 2018, 4, 2, 3, 1, 1, 0, 50000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696396800/Venta%20de%20autos%20-%20Proyecto/serie-3-bmw-318i-sport-line-2018-exterior-frontsidepilotnear-16268048837496_hsa7qm.jpg', 1, 1, 'Serie 3'),
  (17, 2017, 4, 2, 3, 1, 1, 0, 80000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696396883/Venta%20de%20autos%20-%20Proyecto/bmw-serie-5-dark-shadow-edition-1609432185_gxotn7.jpg', 2, 1, 'Serie 5'),
  (18, 2018, 4, 2, 3, 1, 1, 0, 400000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696396952/Venta%20de%20autos%20-%20Proyecto/EXTERIOR-frontSidePilotNear-1662576244725_bglkjq.jpg', 1, 4, 'Clase C'),
  (19, 2016, 4, 2, 3, 1, 1, 0, 30000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1696397043/Venta%20de%20autos%20-%20Proyecto/HD-wallpaper-2016-audi-a4-2-tfsi-quattro-ara-blue-crystal-effect-front-car_txikm7.jpg', 4, 2, 'A4'),
  (20, 2021, 4, 2, 3, 1, 1, 0, 38000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725547908/Venta%20de%20autos%20-%20Proyecto/xyksfauhcrhc0jxctwsn.webp', 5, 7, 'Versa'),
  (21, 2021, 4, 1, 3, 1, 1, 0, 43000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725548330/Venta%20de%20autos%20-%20Proyecto/cbyhk6oyx1t328p1abzy.jpg', 2, 3, 'Ranger'),
  (22, 2021, 2, 1, 3, 10, 1, 0, 94000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725548715/Venta%20de%20autos%20-%20Proyecto/g46gnasxunitmg5mrhw4.jpg', 4, 3, 'Mustang'),
  (23, 2021, 4, 2, 3, 1, 1, 0, 99000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725548908/Venta%20de%20autos%20-%20Proyecto/grjtjhe1wshvbe1luajv.webp', 1, 8, 'Corsair'),
  (24, 2022, 4, 2, 3, 1, 1, 0, 79000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725549232/Venta%20de%20autos%20-%20Proyecto/qiv3nxh03xequcjygabu.jpg', 7, 7, 'X-Trail'),
  (25, 2022, 4, 2, 3, 1, 1, 0, 85000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725549393/Venta%20de%20autos%20-%20Proyecto/tyx2f8dl2zoeplftchmj.jpg', 3, 5, 'Groove'),
  (26, 2022, 4, 1, 3, 1, 1, 0, 48000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725549618/Venta%20de%20autos%20-%20Proyecto/h4gxqvhhge9kw3fkyozg.webp', 6, 5, 'Aveo'),
  (27, 2022, 2, 1, 3, 10, 1, 0, 61000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725549770/Venta%20de%20autos%20-%20Proyecto/uuuncwbbfufou23c8qjf.jpg', 1, 10, 'Mx-5'),
  (28, 2023, 4, 2, 3, 1, 1, 0, 67000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725550079/Venta%20de%20autos%20-%20Proyecto/x2jyxnus9zzv3cqroqew.webp', 3, 6, 'Attitude'),
  (29, 2023, 4, 2, 3, 1, 1, 0, 96000.00, 'https://res.cloudinary.com/dkav9fvlo/image/upload/v1725550384/Venta%20de%20autos%20-%20Proyecto/wntwdb8takltr48cxyzk.jpg', 6, 9, 'Compass');
