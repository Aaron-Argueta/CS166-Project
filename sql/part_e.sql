DROP INDEX IF EXISTS supplied_by_item_idx;
DROP INDEX IF EXISTS required_by_item_idx;

-- Before adding the indexes
EXPLAIN ANALYZE
SELECT s.name
FROM supplied_by sb
JOIN supplier s ON s.supplierID = sb.supplierID
WHERE sb.itemID = 12500;

EXPLAIN ANALYZE
SELECT SUM(rb.quantity_required) AS total_demand
FROM required_by rb
JOIN project p ON p.projectID = rb.projectID
WHERE rb.itemID = 12500
  AND p.status = 'Active';

CREATE INDEX supplied_by_item_idx ON supplied_by USING BTREE (itemID);
CREATE INDEX required_by_item_idx ON required_by USING BTREE (itemID);

-- After adding the indexes
EXPLAIN ANALYZE
SELECT s.name
FROM supplied_by sb
JOIN supplier s ON s.supplierID = sb.supplierID
WHERE sb.itemID = 12500;

EXPLAIN ANALYZE
SELECT SUM(rb.quantity_required) AS total_demand
FROM required_by rb
JOIN project p ON p.projectID = rb.projectID
WHERE rb.itemID = 12500
  AND p.status = 'Active';
