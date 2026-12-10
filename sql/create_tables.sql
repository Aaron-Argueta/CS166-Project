DROP TABLE IF EXISTS required_by CASCADE;
DROP TABLE IF EXISTS supplied_by CASCADE;
DROP TABLE IF EXISTS attended_by_manager CASCADE;
DROP TABLE IF EXISTS attended_by_employee CASCADE;
DROP TABLE IF EXISTS maintained_by CASCADE;
DROP TABLE IF EXISTS used_by CASCADE;
DROP TABLE IF EXISTS worked_on_by CASCADE;
DROP TABLE IF EXISTS meeting CASCADE;
DROP TABLE IF EXISTS machinery CASCADE;
DROP TABLE IF EXISTS project CASCADE;
DROP TABLE IF EXISTS employee CASCADE;
DROP TABLE IF EXISTS department CASCADE;
DROP TABLE IF EXISTS inventory_item CASCADE;
DROP TABLE IF EXISTS supplier CASCADE;
DROP TABLE IF EXISTS room CASCADE;
DROP TABLE IF EXISTS manager CASCADE;

CREATE TABLE manager (
  managerID INTEGER NOT NULL,
  name TEXT NOT NULL,
  email TEXT UNIQUE NOT NULL,
  manager_type TEXT NOT NULL,
  PRIMARY KEY (managerID)
);

CREATE TABLE department (
  departmentID INTEGER NOT NULL,
  name TEXT NOT NULL,
  location TEXT NOT NULL,
  managerID INTEGER NOT NULL,
  PRIMARY KEY (departmentID),
  UNIQUE (managerID),
  FOREIGN KEY (managerID) REFERENCES manager
);

CREATE TABLE employee (
  employeeID INTEGER NOT NULL,
  name TEXT NOT NULL,
  email TEXT UNIQUE NOT NULL,
  job_title TEXT NOT NULL,
  departmentID INTEGER NOT NULL,
  managerID INTEGER NOT NULL,
  PRIMARY KEY (employeeID),
  FOREIGN KEY (departmentID) REFERENCES department,
  FOREIGN KEY (managerID) REFERENCES manager
);

CREATE TABLE project (
  projectID INTEGER NOT NULL,
  name TEXT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  status TEXT NOT NULL,
  departmentID INTEGER NOT NULL,
  managerID INTEGER NOT NULL,
  PRIMARY KEY (projectID),
  FOREIGN KEY (departmentID) REFERENCES department,
  FOREIGN KEY (managerID) REFERENCES manager,
  CONSTRAINT project_time CHECK (end_date > start_date)
);

CREATE TABLE machinery (
  machineID INTEGER NOT NULL,
  name TEXT NOT NULL,
  status TEXT NOT NULL,
  next_maintenance_date DATE NOT NULL,
  departmentID INTEGER NOT NULL,
  PRIMARY KEY (machineID),
  FOREIGN KEY (departmentID) REFERENCES department
);

CREATE TABLE inventory_item (
  itemID INTEGER NOT NULL,
  name TEXT NOT NULL,
  unit TEXT NOT NULL,
  price INTEGER NOT NULL CHECK (price >= 0),
  quantity_in_stock INTEGER NOT NULL CHECK (quantity_in_stock >= 0),
  PRIMARY KEY (itemID)
);

CREATE TABLE supplier (
  supplierID INTEGER NOT NULL,
  name TEXT NOT NULL,
  contact_info TEXT NOT NULL,
  PRIMARY KEY (supplierID)
);

CREATE TABLE room (
  roomID INTEGER NOT NULL,
  name TEXT NOT NULL,
  capacity INTEGER NOT NULL CHECK (capacity > 0),
  PRIMARY KEY (roomID)
);

CREATE TABLE meeting (
  meetingID INTEGER NOT NULL,
  start_time TIMESTAMP NOT NULL,
  end_time TIMESTAMP NOT NULL,
  topic TEXT NOT NULL,
  projectID INTEGER NOT NULL,
  roomID INTEGER NOT NULL,
  PRIMARY KEY (meetingID),
  UNIQUE (roomID, start_time), 
  FOREIGN KEY (projectID) REFERENCES project,
  FOREIGN KEY (roomID) REFERENCES room,
  CONSTRAINT meeting_duration CHECK (end_time > start_time)
);

CREATE TABLE worked_on_by (
  projectID INTEGER NOT NULL,
  employeeID INTEGER NOT NULL,
  PRIMARY KEY (projectID, employeeID),
  FOREIGN KEY (projectID) REFERENCES project,
  FOREIGN KEY (employeeID) REFERENCES employee
);

CREATE TABLE used_by (
  projectID INTEGER NOT NULL,
  machineID INTEGER NOT NULL,
  PRIMARY KEY (projectID, machineID),
  FOREIGN KEY (projectID) REFERENCES project,
  FOREIGN KEY (machineID) REFERENCES machinery
);

CREATE TABLE maintained_by (
  employeeID INTEGER NOT NULL,
  machineID INTEGER NOT NULL,
  PRIMARY KEY (employeeID, machineID),
  FOREIGN KEY (employeeID) REFERENCES employee,
  FOREIGN KEY (machineID) REFERENCES machinery
);

CREATE TABLE attended_by_employee (
  employeeID INTEGER NOT NULL,
  meetingID INTEGER NOT NULL,
  PRIMARY KEY (employeeID, meetingID),
  FOREIGN KEY (employeeID) REFERENCES employee,
  FOREIGN KEY (meetingID) REFERENCES meeting
);

CREATE TABLE attended_by_manager (
  managerID INTEGER NOT NULL,
  meetingID INTEGER NOT NULL,
  PRIMARY KEY (managerID, meetingID),
  FOREIGN KEY (managerID) REFERENCES manager,
  FOREIGN KEY (meetingID) REFERENCES meeting
);

CREATE TABLE supplied_by (
  supplierID INTEGER NOT NULL,
  itemID INTEGER NOT NULL,
  PRIMARY KEY (supplierID, itemID),
  FOREIGN KEY (supplierID) REFERENCES supplier,
  FOREIGN KEY (itemID) REFERENCES inventory_item
);

CREATE TABLE required_by (
  projectID INTEGER NOT NULL,
  itemID INTEGER NOT NULL,
  quantity_required INTEGER NOT NULL CHECK (quantity_required > 0),
  PRIMARY KEY (projectID, itemID),
  FOREIGN KEY (projectID) REFERENCES project,
  FOREIGN KEY (itemID) REFERENCES inventory_item
);