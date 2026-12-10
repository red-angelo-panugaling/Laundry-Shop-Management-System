-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: laundry_shop
-- ------------------------------------------------------
-- Server version	8.0.42

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `laundry_shop`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `laundry_shop` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `laundry_shop`;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `contact` varchar(20) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (1,'Maria Santos','09171234567','Brgy. San Jose, Quezon City','2026-05-28 04:13:10'),(2,'Juan Dela Cruz','09189876543','123 Rizal St, Manila','2026-05-28 04:13:10'),(3,'Ana Reyes','09201112233','45 Mabini Ave, Makati','2026-05-28 04:13:10'),(4,'Pedro Garcia','09153334455','Blk 7 Lot 3, Taguig','2026-05-28 04:13:10'),(5,'Rosa Mendoza','09166667788','78 Bonifacio St, Pasig','2026-05-28 04:13:10'),(6,'Carlos Tan','09277778899','12 Katipunan Rd, QC','2026-05-28 04:13:10'),(7,'Liza Fernandez','09188889900','56 Aguinaldo St, Cavite','2026-05-28 04:13:10'),(8,'Mark Villanueva','09199990011','90 Luna St, Caloocan','2026-05-28 04:13:10'),(9,'Jenny Cruz','09211112244','Brgy. Poblacion, Mandaluyong','2026-05-28 04:13:10'),(10,'Roberto Lim','09162223355','34 Roxas Blvd, Paranaque','2026-05-28 04:13:10');
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` int NOT NULL AUTO_INCREMENT,
  `customer_id` int NOT NULL,
  `customer_name` varchar(100) NOT NULL,
  `weight` decimal(10,2) NOT NULL,
  `service` varchar(50) NOT NULL,
  `addons` varchar(255) DEFAULT NULL,
  `status` varchar(20) DEFAULT 'Pending',
  `weight_cost` decimal(10,2) DEFAULT '0.00',
  `addon_cost` decimal(10,2) DEFAULT '0.00',
  `total_amount` decimal(10,2) DEFAULT '0.00',
  `payment_status` varchar(20) DEFAULT 'Unpaid',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,1,'Maria Santos',5.00,'Wash & Dry','Fabcon','Claimed',250.00,20.00,270.00,'Paid','2026-05-23 04:13:10'),(2,2,'Juan Dela Cruz',3.00,'Regular Wash','','Claimed',90.00,0.00,90.00,'Paid','2026-05-24 04:13:10'),(3,3,'Ana Reyes',7.00,'Wash & Dry','Fabcon,Bleach','Claimed',350.00,50.00,400.00,'Paid','2026-05-25 04:13:10'),(4,4,'Pedro Garcia',2.50,'Delicate','Fabcon','Ready',150.00,20.00,170.00,'Unpaid','2026-05-26 04:13:10'),(5,5,'Rosa Mendoza',4.00,'Comforter / Blanket','','Drying',320.00,0.00,320.00,'Unpaid','2026-05-27 04:13:10'),(6,6,'Carlos Tan',6.00,'Wash & Dry','Fabcon,Extra Rinse','Washing',300.00,45.00,345.00,'Unpaid','2026-05-28 04:13:10'),(7,7,'Liza Fernandez',3.50,'Rush Service','Fabcon','Pending',245.00,20.00,265.00,'Unpaid','2026-05-28 04:13:10'),(8,8,'Mark Villanueva',8.00,'Wash & Dry','Bleach','Pending',400.00,30.00,430.00,'Unpaid','2026-05-28 04:13:10'),(9,9,'Jenny Cruz',2.00,'Dry Clean','','Claimed',180.00,0.00,180.00,'Paid','2026-05-28 04:13:10'),(10,1,'Maria Santos',4.00,'Regular Wash','Fabcon','Drying',120.00,20.00,140.00,'Unpaid','2026-05-28 04:13:10'),(11,2,'Juan Dela Cruz',5.50,'Wash & Dry','Extra Rinse','Drying',275.00,25.00,300.00,'Unpaid','2026-05-28 04:13:10'),(12,10,'Roberto Lim',3.00,'Delicate','Fabcon,Bleach','Ready',180.00,50.00,230.00,'Paid','2026-05-28 04:13:10');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `role` enum('ADMIN','STAFF') NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `password` varchar(255) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  CONSTRAINT `chk_users_is_active` CHECK ((`is_active` in (0,1)))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','ADMIN',1,'admin','2026-05-28 04:13:10'),(2,'staff1','STAFF',1,'1234','2026-05-28 04:13:10'),(3,'staff2','STAFF',1,'password1','2026-11-30 03:57:33'),(4,'staff3','STAFF',1,'password1','2026-11-30 04:18:02');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-30 13:28:41
