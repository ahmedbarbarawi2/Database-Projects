-- Receipt detail, one row per menu item on an order.
SELECT o.Order_ID, c.Customer_FullName, m.Item_Name, i.Quantity, i.Subtotal
FROM `Order` o
JOIN Customer c ON c.Customer_ID = o.CustomerID
JOIN OrderItem i ON i.Order_ID = o.Order_ID
JOIN MenuItem m ON m.Item_ID = i.Item_ID
ORDER BY o.Order_ID, m.Item_ID;

-- Money collected by branch, including branches with no payments.
SELECT b.Branch_Name, COALESCE(SUM(p.Payment_Amount), 0) AS collected
FROM Branch b
LEFT JOIN `Order` o ON o.BranchID = b.Branch_ID
LEFT JOIN Payment p ON p.OrderID = o.Order_ID
GROUP BY b.Branch_ID, b.Branch_Name
ORDER BY b.Branch_ID;
