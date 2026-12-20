
-- Create individual users
CREATE USER order_user WITH PASSWORD 'Order@123';
CREATE USER inventory_user WITH PASSWORD 'Inventory@123';
CREATE USER payment_user WITH PASSWORD 'Payment@123';

-- Create separate databases
CREATE DATABASE orders_db OWNER order_user;
CREATE DATABASE inventory_db OWNER inventory_user;
CREATE DATABASE payments_db OWNER payment_user;

-- Grant database privileges
GRANT ALL PRIVILEGES ON DATABASE orders_db TO order_user;
GRANT ALL PRIVILEGES ON DATABASE inventory_db TO inventory_user;
GRANT ALL PRIVILEGES ON DATABASE payments_db TO payment_user;
