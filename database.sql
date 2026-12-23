CREATE DATABASE IF NOT EXISTS gestion_produits;
USE gestion_produits;

CREATE TABLE IF NOT EXISTS produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    qty INT NOT NULL,
    category VARCHAR(50) NOT NULL
);
