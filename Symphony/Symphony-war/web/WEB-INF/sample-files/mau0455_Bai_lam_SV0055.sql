-- Bài 1 - Phạm Hoàng Giang
SELECT YEAR(OrderDate) AS OrderYear, MONTH(OrderDate) AS OrderMonth, SUM(Amount) AS Revenue
FROM Orders
GROUP BY YEAR(OrderDate), MONTH(OrderDate)
ORDER BY OrderYear, OrderMonth;

SELECT TOP 5 CustomerID, SUM(Amount) AS Total
FROM Orders
GROUP BY CustomerID
ORDER BY Total DESC;
