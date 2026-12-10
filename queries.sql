-- 1. Shows the employees, department and machinery assigned to a selected project.
SELECT P.projectID, 
       P.name AS project_name, 
       D.name department_name, 
       E.name employee_name, 
       M.name machine_name
FROM project P
INNER JOIN department D ON P.departmentID = D.departmentID
INNER JOIN worked_on_by W ON P.projectID = W.projectID
INNER JOIN employee E ON W.employeeID = E.employeeID
INNER JOIN used_by U ON P.projectID = U.projectID
INNER JOIN machinery M ON U.machineID = M.machineID
WHERE P.projectID = $1; -- user enters project id

-- 2. Production Sprint: Show current raw materials, current feasible production, utilization of rooms for meetings, and machinery status



-- 3. Find employees who are not assigned to any active project.
SELECT E.employeeID, E.name, E.email, E.job_title
FROM employee E
WHERE E.employeeID NOT IN (
    SELECT W.employeeID
    FROM worked_on_by W
    INNER JOIN project P ON W.projectID = P.projectID
    WHERE W.employeeID = E.employeeID AND P.status = 'Active'
);

-- 4. List machines by their next maintenance date, with the earliest date first.
SELECT M.machineID, M.name, M.status, M.next_maintenance_date
FROM machinery M
ORDER BY M.next_maintenance_date ASC;

-- 5. Find projects that have enough inventory for their required materials.
-- enough inventory for all required matierals of a project?
SELECT P.projectID, P.name, P.status
FROM project P
WHERE P.projectID NOT IN (
    SELECT R.projectID
    FROM required_by R
    INNER JOIN inventory_item I ON R.itemID = I.itemID
    WHERE R.quantity_required > I.quantity_in_stock
); 

-- 6. List inventory items whose available quantity is less than the total quantity needed by active projects.
-- find items that don't have enough inventory for all the projects
SELECT I.itemID, I.name, I.quantity_in_stock, SUM(R.quantity_required) AS total_required
FROM inventory_item I
INNER JOIN required_by R ON I.itemID = R.itemID
INNER JOIN project P ON R.projectID = P.projectID
WHERE P.status = 'Active'
GROUP BY I.itemID
HAVING I.quantity_in_stock < SUM(R.quantity_required);

-- 7. List the suppliers that provide a selected inventory item.
SELECT S.supplierID, S.name, S.contact_info
FROM supplier S
INNER JOIN supplied_by SB ON S.supplierID = SB.supplierID
WHERE SB.itemID = $1; -- user input

-- 8. List the meetings selected for a selected project.
SELECT M.meetingID, M.topic, M.start_time, M.end_time, R.name AS room_name
FROM meeting M
INNER JOIN room R ON M.roomID = R.roomID
WHERE M.projectID = $1
ORDER BY M.start_time ASC;