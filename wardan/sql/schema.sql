CREATE DATABASE IF NOT EXISTS wardan CHARACTER SET utf8mb4;
USE wardan;

CREATE TABLE IF NOT EXISTS `Branch` (
    Branch_ID INT PRIMARY KEY,
    Branch_Name VARCHAR(255) NOT NULL,
    Branch_Location VARCHAR(255) NOT NULL,
    Branch_Phone VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS `Category` (
    Category_ID INT PRIMARY KEY,
    Category_Name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS `Customer` (
    Customer_ID INT PRIMARY KEY,
    Customer_FullName VARCHAR(255) NOT NULL,
    Customer_Phone VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS `Employee` (
    Employee_ID INT PRIMARY KEY,
    Employee_FullName VARCHAR(255) NOT NULL,
    Employee_Position VARCHAR(255) NOT NULL,
    Employee_Salary DECIMAL(12,2) NOT NULL,
    Employee_Phone VARCHAR(255) NOT NULL,
    BranchID INT NOT NULL,
    FOREIGN KEY (BranchID) REFERENCES `Branch` (Branch_ID)
);

CREATE TABLE IF NOT EXISTS `MenuItem` (
    Item_ID INT PRIMARY KEY,
    Item_Name VARCHAR(255) NOT NULL,
    Item_Price DECIMAL(12,2) NOT NULL,
    Item_Description VARCHAR(255),
    Availability_Status VARCHAR(255) NOT NULL,
    CategoryID INT NOT NULL,
    FOREIGN KEY (CategoryID) REFERENCES `Category` (Category_ID)
);

CREATE TABLE IF NOT EXISTS `Order` (
    Order_ID INT PRIMARY KEY,
    Order_Date DATE NOT NULL,
    Order_Time TIME NOT NULL,
    Total_Amount DECIMAL(12,2) NOT NULL,
    Order_Status VARCHAR(255) NOT NULL,
    CustomerID INT NOT NULL,
    BranchID INT NOT NULL,
    FOREIGN KEY (CustomerID) REFERENCES `Customer` (Customer_ID),
    FOREIGN KEY (BranchID) REFERENCES `Branch` (Branch_ID)
);

CREATE TABLE IF NOT EXISTS `OrderItem` (
    Order_ID INT NOT NULL,
    Item_ID INT NOT NULL,
    Quantity INT NOT NULL,
    Unit_Price DECIMAL(12,2) NOT NULL,
    Subtotal DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (Order_ID, Item_ID),
    FOREIGN KEY (Order_ID) REFERENCES `Order` (Order_ID) ON DELETE CASCADE,
    FOREIGN KEY (Item_ID) REFERENCES `MenuItem` (Item_ID)
);

CREATE TABLE IF NOT EXISTS `Payment` (
    Payment_ID INT PRIMARY KEY,
    Payment_Date DATE NOT NULL,
    Payment_Amount DECIMAL(12,2) NOT NULL,
    Payment_Method VARCHAR(255) NOT NULL,
    OrderID INT NOT NULL,
    EmployeeID INT NOT NULL,
    FOREIGN KEY (OrderID) REFERENCES `Order` (Order_ID),
    FOREIGN KEY (EmployeeID) REFERENCES `Employee` (Employee_ID)
);
