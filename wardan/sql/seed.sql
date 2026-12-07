-- Run once in an empty Wardan database. All rows are fictional.
START TRANSACTION;
INSERT INTO Branch VALUES (1,'Demo Central','Central Square','000-0101');
INSERT INTO Category VALUES (1,'Drinks');
INSERT INTO Customer VALUES (1,'Demo Guest','000-0102');
INSERT INTO Employee VALUES (1,'Demo Clerk','Cashier',2500,'000-0103',1);
INSERT INTO MenuItem VALUES (1,'Mint tea',3.50,'Hot tea','Available',1);
INSERT INTO `Order` VALUES (1,'2026-01-15','10:30:00',7.00,'Completed',1,1);
INSERT INTO OrderItem VALUES (1,1,2,3.50,7.00);
INSERT INTO Payment VALUES (1,'2026-01-15',7.00,'Cash',1,1);
COMMIT;
