INSERT INTO manager (managerID, name, email, manager_type) VALUES
    (1, 'Maya Chen', 'maya@example.com', 'Department'),
    (2, 'Luis Vega', 'luis@example.com', 'Supply Chain');

INSERT INTO department (departmentID, name, location, managerID) VALUES
    (10, 'Hardware', 'Building A', 1),
    (20, 'Supply Chain', 'Building B', 2);

INSERT INTO employee (employeeID, name, email, job_title, departmentID, managerID) VALUES
    (101, 'Nina Park', 'nina@example.com', 'Hardware Technician', 10, 1),
    (102, 'Eli Reed', 'eli@example.com', 'Materials Coordinator', 20, 2),
    (103, 'Sam Rivera', 'sam@example.com', 'Inventory Clerk', 20, 2);

INSERT INTO project (projectID, name, start_date, end_date, status, departmentID, managerID) VALUES
    (201, 'Sensor Board Pilot', '2026-11-20', '2026-12-08', 'Active', 10, 1),
    (202, 'Controller Assembly', '2026-11-21', '2026-12-12', 'Active', 10, 1);

INSERT INTO machinery (machineID, name, status, next_maintenance_date, departmentID) VALUES
    (301, 'Surface Mount Station', 'Operational', '2026-12-01', 10),
    (302, 'Parts Counter', 'Operational', '2026-12-10', 20);

INSERT INTO inventory_item (itemID, name, unit, price, quantity_in_stock) VALUES
    (401, 'Blank Circuit Board', 'each', 5, 80),
    (402, 'Controller Chip', 'each', 12, 10);

INSERT INTO supplier (supplierID, name, contact_info) VALUES
    (501, 'Cedar Components', 'sales@cedar.example'),
    (502, 'Mesa Electronics', 'orders@mesa.example');

INSERT INTO room (roomID, name, capacity) VALUES
    (601, 'Build Review Room', 8),
    (602, 'Materials Planning Room', 12);

-- Room 602 has no meetings. Meeting 702 crosses midnight.
INSERT INTO meeting (meetingID, start_time, end_time, topic, projectID, roomID) VALUES
    (701, '2026-11-23 10:00:00', '2026-11-23 10:30:00', 'Pilot kickoff', 201, 601),
    (702, '2026-11-24 23:30:00', '2026-11-25 00:15:00', 'Overnight build handoff', 202, 601);

-- Project 201 has employees from two departments. Employee 103 is unassigned.
INSERT INTO worked_on_by (projectID, employeeID) VALUES
    (201, 101), (201, 102), (202, 101);

INSERT INTO used_by (projectID, machineID) VALUES
    (201, 301), (202, 301), (202, 302);

INSERT INTO maintained_by (employeeID, machineID) VALUES
    (101, 301), (102, 302);

INSERT INTO attended_by_employee (employeeID, meetingID) VALUES
    (101, 701), (102, 701), (101, 702);

INSERT INTO attended_by_manager (managerID, meetingID) VALUES
    (1, 701), (2, 701), (1, 702);

INSERT INTO supplied_by (supplierID, itemID) VALUES
    (501, 401), (502, 401), (502, 402);

-- Project 201 has enough inventory. Project 202 is short on controller chips.
INSERT INTO required_by (projectID, itemID, quantity_required) VALUES
    (201, 401, 20), (202, 401, 30), (202, 402, 25);
