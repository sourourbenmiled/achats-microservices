-- Une base INDÉPENDANTE par microservice (aucune jointure ni clé étrangère entre bases)
CREATE DATABASE IF NOT EXISTS stock_db    CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS product_db  CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS supplier_db CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS invoice_db  CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS payment_db  CHARACTER SET utf8mb4;
