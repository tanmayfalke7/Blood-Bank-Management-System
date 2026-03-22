-- MySQL dump 10.13  Distrib 8.0.42, for Win64 (x86_64)
--
-- Host: localhost    Database: bbms
-- ------------------------------------------------------
-- Server version	8.0.42

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `blood_components`
--

DROP TABLE IF EXISTS `blood_components`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `blood_components` (
  `component_id` bigint NOT NULL AUTO_INCREMENT,
  `blood_unit_id` bigint NOT NULL COMMENT 'Parent blood unit from which component was separated',
  `component_type_id` bigint NOT NULL,
  `component_code` varchar(50) NOT NULL COMMENT 'Unique identifier for the component',
  `blood_group` enum('A_POSITIVE','A_NEGATIVE','B_POSITIVE','B_NEGATIVE','AB_POSITIVE','AB_NEGATIVE','O_POSITIVE','O_NEGATIVE') NOT NULL,
  `rh_factor` enum('POSITIVE','NEGATIVE') NOT NULL,
  `volume_ml` int NOT NULL COMMENT 'Volume in milliliters',
  `separation_date` date NOT NULL COMMENT 'Date when component was separated',
  `separation_time` time NOT NULL COMMENT 'Time when component was separated',
  `expiry_date` date NOT NULL COMMENT 'Calculated expiry date based on component type',
  `status` enum('AVAILABLE','RESERVED','ISSUED','EXPIRED','DISCARDED') NOT NULL DEFAULT 'AVAILABLE',
  `notes` varchar(500) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `created_by` bigint NOT NULL COMMENT 'User who created/separated the component',
  `storage_location_id` bigint DEFAULT NULL,
  PRIMARY KEY (`component_id`),
  UNIQUE KEY `UK_component_code` (`component_code`),
  KEY `IDX_blood_unit` (`blood_unit_id`),
  KEY `IDX_component_type` (`component_type_id`),
  KEY `IDX_blood_group` (`blood_group`),
  KEY `IDX_status` (`status`),
  KEY `IDX_expiry_date` (`expiry_date`),
  KEY `IDX_created_by` (`created_by`),
  KEY `IDX_component_blood_group_status` (`blood_group`,`status`),
  KEY `IDX_component_expiry_status` (`expiry_date`,`status`),
  KEY `idx_storage_location` (`storage_location_id`),
  KEY `idx_blood_components_code` (`component_code`),
  KEY `idx_blood_components_blood_group` (`blood_group`),
  KEY `idx_blood_components_status` (`status`),
  KEY `idx_blood_components_expiry_date` (`expiry_date`),
  KEY `idx_blood_components_type_id` (`component_type_id`),
  KEY `idx_blood_components_unit_id` (`blood_unit_id`),
  KEY `idx_blood_components_status_type` (`status`,`component_type_id`),
  KEY `idx_blood_components_status_expiry` (`status`,`expiry_date`),
  KEY `idx_blood_components_storage_location` (`storage_location_id`),
  CONSTRAINT `fk_blood_components_storage` FOREIGN KEY (`storage_location_id`) REFERENCES `storage_locations` (`storage_location_id`) ON DELETE SET NULL,
  CONSTRAINT `FK_component_blood_unit` FOREIGN KEY (`blood_unit_id`) REFERENCES `blood_units` (`blood_unit_id`) ON DELETE RESTRICT,
  CONSTRAINT `FK_component_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT,
  CONSTRAINT `FK_component_type` FOREIGN KEY (`component_type_id`) REFERENCES `component_types` (`component_type_id`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_components`
--

LOCK TABLES `blood_components` WRITE;
/*!40000 ALTER TABLE `blood_components` DISABLE KEYS */;
INSERT INTO `blood_components` VALUES (1,24,1,'PRBC-2026-001','A_NEGATIVE','NEGATIVE',250,'2026-03-18','15:00:00','2026-04-29','DISCARDED','Issued to Hospital XYZ for patient treatment','2026-03-18 15:00:00.000000','2026-03-21 20:20:22.425997',24,1),(2,24,2,'FFP-2026-001','A_NEGATIVE','NEGATIVE',200,'2026-03-18','15:00:00','2027-03-18','DISCARDED','FFP from A- donor','2026-03-18 15:00:00.000000','2026-03-21 20:20:22.427290',24,4),(3,25,1,'PRBC-2026-002','O_POSITIVE','POSITIVE',250,'2026-03-18','15:30:00','2026-04-29','AVAILABLE','PRBC from O+ donor','2026-03-18 15:30:00.000000','2026-03-21 20:20:22.431688',24,1),(4,25,2,'FFP-2026-002','O_POSITIVE','POSITIVE',150,'2026-03-18','15:30:00','2027-03-18','DISCARDED','FFP from O+ donor','2026-03-18 15:30:00.000000','2026-03-21 20:20:22.432564',24,4),(5,25,3,'PLT-2026-001','O_POSITIVE','POSITIVE',50,'2026-03-18','15:30:00','2026-03-23','DISCARDED','Platelet concentrate from O+ donor','2026-03-18 15:30:00.000000','2026-03-21 20:20:22.433817',24,7),(6,26,1,'PRBC-2026-003','B_NEGATIVE','NEGATIVE',250,'2026-03-18','16:00:00','2026-04-29','RESERVED','PRBC from B- donor, reserved for City Hospital','2026-03-18 16:00:00.000000','2026-03-21 20:20:22.435155',24,1),(7,26,2,'FFP-2026-003','B_NEGATIVE','NEGATIVE',200,'2026-03-18','16:00:00','2027-03-18','DISCARDED','FFP from B- donor, issued to City Hospital','2026-03-18 16:00:00.000000','2026-03-21 20:20:22.436507',24,4),(8,27,1,'PRBC-2026-004','A_POSITIVE','POSITIVE',250,'2026-03-17','16:00:00','2026-04-28','AVAILABLE','PRBC from A+ donor','2026-03-17 16:00:00.000000','2026-03-21 20:20:22.438151',24,1),(9,27,2,'FFP-2026-004','A_POSITIVE','POSITIVE',200,'2026-03-17','16:00:00','2027-03-17','DISCARDED','FFP from A+ donor','2026-03-17 16:00:00.000000','2026-03-21 20:20:22.439013',24,NULL),(10,28,1,'PRBC-2026-005','B_POSITIVE','POSITIVE',250,'2026-03-17','16:30:00','2026-04-28','AVAILABLE','PRBC from B+ donor','2026-03-17 16:30:00.000000','2026-03-21 20:20:22.439728',24,NULL),(11,28,4,'CRYO-2026-001','B_POSITIVE','POSITIVE',50,'2026-03-17','16:30:00','2027-03-17','DISCARDED','Cryoprecipitate from B+ donor','2026-03-17 16:30:00.000000','2026-03-21 20:20:22.440625',24,5),(12,28,3,'PLT-2026-002','B_POSITIVE','POSITIVE',50,'2026-03-17','16:30:00','2026-03-22','DISCARDED','Platelet concentrate from B+ donor','2026-03-17 16:30:00.000000','2026-03-21 20:20:22.441557',24,7),(14,24,1,'PRBC-2026-A001','A_NEGATIVE','NEGATIVE',250,'2026-03-18','15:00:00','2026-04-29','AVAILABLE','PRBC from A- donor','2026-03-18 15:00:00.000000','2026-03-21 20:20:22.442791',24,NULL),(15,24,2,'FFP-2026-A001','A_NEGATIVE','NEGATIVE',200,'2026-03-18','15:00:00','2027-03-18','AVAILABLE','FFP from A- donor','2026-03-18 15:00:00.000000','2026-03-21 20:20:22.444094',24,NULL),(16,25,1,'PRBC-2026-O002','O_POSITIVE','POSITIVE',250,'2026-03-18','15:30:00','2026-04-29','AVAILABLE','PRBC from O+ donor','2026-03-18 15:30:00.000000','2026-03-21 20:20:22.445430',24,NULL),(17,25,2,'FFP-2026-O002','O_POSITIVE','POSITIVE',150,'2026-03-18','15:30:00','2027-03-18','AVAILABLE','FFP from O+ donor','2026-03-18 15:30:00.000000','2026-03-21 20:20:22.446845',24,NULL),(18,25,3,'PLT-2026-O001','O_POSITIVE','POSITIVE',50,'2026-03-18','15:30:00','2026-03-23','AVAILABLE','Platelet concentrate from O+ donor','2026-03-18 15:30:00.000000','2026-03-21 20:20:22.448481',24,NULL),(19,26,1,'PRBC-2026-B003','B_NEGATIVE','NEGATIVE',250,'2026-03-18','16:00:00','2026-04-29','RESERVED','PRBC from B- donor, reserved for City Hospital','2026-03-18 16:00:00.000000','2026-03-21 20:20:22.450191',24,NULL),(20,26,2,'FFP-2026-B003','B_NEGATIVE','NEGATIVE',200,'2026-03-18','16:00:00','2027-03-18','ISSUED','FFP from B- donor, issued to City Hospital','2026-03-18 16:00:00.000000','2026-03-21 20:20:22.451740',24,NULL),(21,27,1,'PRBC-2026-A004','A_POSITIVE','POSITIVE',250,'2026-03-17','16:00:00','2026-04-28','AVAILABLE','PRBC from A+ donor','2026-03-17 16:00:00.000000','2026-03-21 20:20:22.453114',24,NULL),(22,27,2,'FFP-2026-A004','A_POSITIVE','POSITIVE',200,'2026-03-17','16:00:00','2027-03-17','AVAILABLE','FFP from A+ donor','2026-03-17 16:00:00.000000','2026-03-21 20:20:22.454903',24,NULL),(23,28,1,'PRBC-2026-B005','B_POSITIVE','POSITIVE',250,'2026-03-17','16:30:00','2026-04-28','AVAILABLE','PRBC from B+ donor','2026-03-17 16:30:00.000000','2026-03-21 20:20:22.456984',24,NULL),(24,28,4,'CRYO-2026-C001','B_POSITIVE','POSITIVE',50,'2026-03-17','16:30:00','2027-03-17','AVAILABLE','Cryoprecipitate from B+ donor','2026-03-17 16:30:00.000000','2026-03-21 20:20:22.458874',24,NULL),(25,28,3,'PLT-2026-B002','B_POSITIVE','POSITIVE',50,'2026-03-17','16:30:00','2026-03-22','AVAILABLE','Platelet concentrate from B+ donor','2026-03-17 16:30:00.000000','2026-03-21 20:20:22.460647',24,NULL);
/*!40000 ALTER TABLE `blood_components` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_inventory`
--

DROP TABLE IF EXISTS `blood_inventory`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `blood_inventory` (
  `inventory_id` bigint NOT NULL AUTO_INCREMENT,
  `blood_group` varchar(255) DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `last_updated` datetime(6) DEFAULT NULL,
  `quantity_units` int NOT NULL,
  PRIMARY KEY (`inventory_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_inventory`
--

LOCK TABLES `blood_inventory` WRITE;
/*!40000 ALTER TABLE `blood_inventory` DISABLE KEYS */;
INSERT INTO `blood_inventory` VALUES (2,'O-','2026-05-01','2026-03-20 16:00:00.000000',8),(3,'A+','2026-05-02','2026-03-20 16:00:00.000000',18),(4,'A-','2026-05-02','2026-03-20 16:00:00.000000',6),(5,'B+','2026-05-03','2026-03-20 16:00:00.000000',15),(6,'B-','2026-05-03','2026-03-20 16:00:00.000000',5),(7,'AB+','2026-05-04','2026-03-20 16:00:00.000000',10),(8,'AB-','2026-05-04','2026-03-20 16:00:00.000000',3),(9,'O+','2026-12-31','2026-03-21 13:32:01.081369',50),(10,'O+','2026-12-31','2026-03-21 13:34:10.407740',50),(11,'O+','2026-12-31','2026-03-21 13:35:18.280433',50);
/*!40000 ALTER TABLE `blood_inventory` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_requests`
--

DROP TABLE IF EXISTS `blood_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `blood_requests` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `blood_group` varchar(255) DEFAULT NULL,
  `request_date` datetime(6) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `units_requested` int NOT NULL,
  `hospital_id` bigint DEFAULT NULL,
  PRIMARY KEY (`request_id`),
  KEY `FKswydepcbbl3h93np3gmyac1sf` (`hospital_id`),
  KEY `idx_blood_request_status` (`status`),
  KEY `idx_blood_request_hospital` (`hospital_id`),
  KEY `idx_blood_request_date` (`request_date`),
  CONSTRAINT `FKswydepcbbl3h93np3gmyac1sf` FOREIGN KEY (`hospital_id`) REFERENCES `hospitals` (`hospital_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_requests`
--

LOCK TABLES `blood_requests` WRITE;
/*!40000 ALTER TABLE `blood_requests` DISABLE KEYS */;
INSERT INTO `blood_requests` VALUES (1,'O+','2026-03-20 10:00:00.000000','APPROVED',5,1),(2,'A+','2026-03-20 11:00:00.000000','PENDING',3,2),(3,'B-','2026-03-19 09:00:00.000000','APPROVED',2,3),(4,'O-','2026-03-19 10:00:00.000000','APPROVED',4,1),(5,'AB+','2026-03-18 14:00:00.000000','COMPLETED',2,4),(6,'A-','2026-03-18 15:00:00.000000','REJECTED',1,5),(7,'A+','2026-03-15 10:00:00.000000','COMPLETED',3,6),(8,'O+','2026-03-16 14:00:00.000000','COMPLETED',2,7),(9,'B+','2026-03-17 09:30:00.000000','COMPLETED',5,6),(10,'AB+','2026-03-18 11:00:00.000000','READY_FOR_PAYMENT',4,8),(11,'A-','2026-03-19 16:00:00.000000','READY_FOR_PAYMENT',1,7),(12,'O-','2026-03-20 13:00:00.000000','COMPLETED',6,8),(13,'B-','2026-03-21 08:00:00.000000','COMPLETED',2,6),(14,'AB-','2026-03-22 09:30:00.000000','COMPLETED',3,7);
/*!40000 ALTER TABLE `blood_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_transfers`
--

DROP TABLE IF EXISTS `blood_transfers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `blood_transfers` (
  `transfer_id` bigint NOT NULL AUTO_INCREMENT,
  `transfer_type` enum('INCOMING','OUTGOING') COLLATE utf8mb4_unicode_ci NOT NULL,
  `source_blood_bank` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `destination_blood_bank` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `transfer_date` date NOT NULL,
  `transfer_time` time NOT NULL,
  `status` enum('IN_TRANSIT','PENDING','RECEIVED','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `received_date` date DEFAULT NULL,
  `received_by` bigint DEFAULT NULL,
  `transport_conditions` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `notes` text COLLATE utf8mb4_unicode_ci,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `created_by` bigint DEFAULT NULL,
  PRIMARY KEY (`transfer_id`),
  KEY `fk_transfer_created_by` (`created_by`),
  KEY `idx_transfer_type` (`transfer_type`),
  KEY `idx_transfer_status` (`status`),
  KEY `idx_transfer_date` (`transfer_date`),
  KEY `idx_source_blood_bank` (`source_blood_bank`),
  KEY `idx_destination_blood_bank` (`destination_blood_bank`),
  KEY `idx_blood_transfers_type` (`transfer_type`),
  KEY `idx_blood_transfers_status` (`status`),
  KEY `idx_blood_transfers_date` (`transfer_date`),
  KEY `idx_blood_transfers_type_status` (`transfer_type`,`status`),
  KEY `idx_blood_transfers_date_type` (`transfer_date`,`transfer_type`),
  KEY `idx_blood_transfers_received_by` (`received_by`),
  CONSTRAINT `fk_transfer_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_transfer_received_by` FOREIGN KEY (`received_by`) REFERENCES `users` (`user_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_transfers`
--

LOCK TABLES `blood_transfers` WRITE;
/*!40000 ALTER TABLE `blood_transfers` DISABLE KEYS */;
INSERT INTO `blood_transfers` VALUES (1,'OUTGOING','Mumbai Central Blood Bank','Pune City Blood Bank','2026-03-22','10:00:00','REJECTED',NULL,NULL,'Temperature controlled vehicle, 2-6°C maintained','Urgent transfer for emergency requirement\nTransfer dispatched, vehicle departed at 10:15 AM\nTemperature deviation detected during transport','2026-03-21 09:07:42','2026-03-21 14:52:02',24),(2,'OUTGOING','Mumbai Central Blood Bank','Nashik Blood Bank','2026-03-21','08:30:00','IN_TRANSIT',NULL,NULL,'Refrigerated transport, GPS tracked','Regular scheduled transfer','2026-03-21 09:07:42','2026-03-21 14:52:02',24),(3,'INCOMING','Delhi Blood Bank','Mumbai Central Blood Bank','2026-03-20','14:00:00','RECEIVED','2026-03-21',6,'Air cargo, temperature monitored','Received in good condition','2026-03-21 09:07:42','2026-03-21 14:52:02',24),(4,'OUTGOING','Mumbai Central Blood Bank','Thane Blood Bank','2026-03-19','11:00:00','REJECTED',NULL,NULL,'Standard transport','Rejected due to temperature deviation during transport','2026-03-21 09:07:42','2026-03-21 14:52:02',24),(5,'INCOMING','Bangalore Blood Bank','Mumbai Central Blood Bank','2026-03-22','06:00:00','IN_TRANSIT',NULL,NULL,'Express delivery, temperature controlled','Emergency platelets transfer','2026-03-21 09:07:42','2026-03-21 14:52:02',24),(7,'OUTGOING','Mumbai Central Blood Bank','Nashik Blood Bank','2026-03-23','14:00:00','PENDING',NULL,NULL,'Refrigerated transport, GPS tracked','Regular scheduled transfer','2026-03-21 08:02:16','2026-03-21 08:02:16',17),(11,'OUTGOING','Mumbai Central Blood Bank','Nashik Blood Bank','2026-03-23','14:00:00','PENDING',NULL,NULL,'Refrigerated transport, GPS tracked','Regular scheduled transfer','2026-03-21 08:04:23','2026-03-21 08:04:23',17),(15,'OUTGOING','Mumbai Central Blood Bank','Nashik Blood Bank','2026-03-23','14:00:00','PENDING',NULL,NULL,'Refrigerated transport, GPS tracked','Regular scheduled transfer','2026-03-21 08:05:30','2026-03-21 08:05:30',17);
/*!40000 ALTER TABLE `blood_transfers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_unit_history`
--

DROP TABLE IF EXISTS `blood_unit_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `blood_unit_history` (
  `history_id` bigint NOT NULL AUTO_INCREMENT,
  `blood_unit_id` bigint NOT NULL,
  `status_from` enum('COLLECTED','TESTING','TESTED_POSITIVE','TESTED_NEGATIVE','PROCESSING','AVAILABLE','RESERVED','ISSUED','EXPIRED','DISCARDED') DEFAULT NULL,
  `status_to` enum('COLLECTED','TESTING','TESTED_POSITIVE','TESTED_NEGATIVE','PROCESSING','AVAILABLE','RESERVED','ISSUED','EXPIRED','DISCARDED') NOT NULL,
  `changed_at` datetime(6) NOT NULL,
  `changed_by` bigint NOT NULL,
  `notes` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`history_id`),
  KEY `idx_blood_unit_history_blood_unit_id` (`blood_unit_id`),
  KEY `idx_blood_unit_history_changed_at` (`changed_at`),
  KEY `FK_blood_unit_history_blood_unit` (`blood_unit_id`),
  KEY `FK_blood_unit_history_changed_by` (`changed_by`),
  KEY `idx_blood_unit_history_unit_id` (`blood_unit_id`),
  KEY `idx_blood_unit_history_status_to` (`status_to`),
  KEY `idx_blood_unit_history_unit_time` (`blood_unit_id`,`changed_at`),
  KEY `idx_blood_unit_history_changed_by` (`changed_by`),
  CONSTRAINT `FK_blood_unit_history_blood_unit` FOREIGN KEY (`blood_unit_id`) REFERENCES `blood_units` (`blood_unit_id`),
  CONSTRAINT `FK_blood_unit_history_changed_by` FOREIGN KEY (`changed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_unit_history`
--

LOCK TABLES `blood_unit_history` WRITE;
/*!40000 ALTER TABLE `blood_unit_history` DISABLE KEYS */;
INSERT INTO `blood_unit_history` VALUES (1,19,NULL,'COLLECTED','2026-03-20 09:30:00.000000',24,'Blood unit registered'),(2,20,NULL,'COLLECTED','2026-03-20 10:00:00.000000',24,'Blood unit registered'),(3,21,NULL,'COLLECTED','2026-03-20 10:30:00.000000',24,'Blood unit registered'),(4,22,NULL,'COLLECTED','2026-03-19 11:00:00.000000',24,'Blood unit registered'),(5,22,'COLLECTED','TESTING','2026-03-19 12:00:00.000000',24,'Sent for screening tests'),(6,23,NULL,'COLLECTED','2026-03-19 11:30:00.000000',24,'Blood unit registered'),(7,23,'COLLECTED','TESTING','2026-03-19 12:30:00.000000',24,'Universal donor blood, priority testing'),(8,24,NULL,'COLLECTED','2026-03-18 09:00:00.000000',24,'Blood unit registered'),(9,24,'COLLECTED','TESTING','2026-03-18 10:00:00.000000',24,'Sent for testing'),(10,24,'TESTING','TESTED_NEGATIVE','2026-03-18 13:00:00.000000',24,'All tests passed'),(11,24,'TESTED_NEGATIVE','AVAILABLE','2026-03-18 14:00:00.000000',24,'Ready for distribution'),(12,25,NULL,'COLLECTED','2026-03-18 09:30:00.000000',24,'Blood unit registered'),(13,25,'COLLECTED','TESTING','2026-03-18 10:30:00.000000',24,'Sent for testing'),(14,25,'TESTING','TESTED_NEGATIVE','2026-03-18 13:30:00.000000',24,'Tested negative for all infections'),(15,25,'TESTED_NEGATIVE','AVAILABLE','2026-03-18 14:30:00.000000',24,'Ready for use'),(16,24,'AVAILABLE','PROCESSING','2026-03-18 15:00:00.000000',24,'Blood unit separated into components'),(17,25,'AVAILABLE','PROCESSING','2026-03-18 15:30:00.000000',24,'Blood unit separated into components'),(18,26,'AVAILABLE','PROCESSING','2026-03-18 16:00:00.000000',24,'Blood unit separated into components'),(19,27,'AVAILABLE','PROCESSING','2026-03-17 16:00:00.000000',24,'Blood unit separated into components'),(20,28,'AVAILABLE','PROCESSING','2026-03-17 16:30:00.000000',24,'Blood unit separated into components'),(21,24,'AVAILABLE','PROCESSING','2026-03-18 15:00:00.000000',24,'Blood unit separated into components'),(22,25,'AVAILABLE','PROCESSING','2026-03-18 15:30:00.000000',24,'Blood unit separated into components'),(23,26,'AVAILABLE','PROCESSING','2026-03-18 16:00:00.000000',24,'Blood unit separated into components'),(24,27,'AVAILABLE','PROCESSING','2026-03-17 16:00:00.000000',24,'Blood unit separated into components'),(25,28,'AVAILABLE','PROCESSING','2026-03-17 16:30:00.000000',24,'Blood unit separated into components');
/*!40000 ALTER TABLE `blood_unit_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blood_units`
--

DROP TABLE IF EXISTS `blood_units`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `blood_units` (
  `blood_unit_id` bigint NOT NULL AUTO_INCREMENT,
  `barcode` varchar(50) NOT NULL,
  `donor_id` bigint NOT NULL,
  `blood_group` enum('AB_NEGATIVE','AB_POSITIVE','A_NEGATIVE','A_POSITIVE','B_NEGATIVE','B_POSITIVE','O_NEGATIVE','O_POSITIVE') NOT NULL,
  `rh_factor` enum('POSITIVE','NEGATIVE') NOT NULL,
  `volume_ml` int NOT NULL,
  `collection_date` date NOT NULL,
  `collection_time` time NOT NULL,
  `expiry_date` date NOT NULL,
  `status` enum('COLLECTED','TESTING','TESTED_POSITIVE','TESTED_NEGATIVE','PROCESSING','AVAILABLE','RESERVED','ISSUED','EXPIRED','DISCARDED') NOT NULL DEFAULT 'COLLECTED',
  `notes` varchar(500) DEFAULT NULL,
  `is_whole_blood` bit(1) NOT NULL DEFAULT b'1',
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `created_by` bigint NOT NULL,
  `storage_location_id` bigint DEFAULT NULL,
  PRIMARY KEY (`blood_unit_id`),
  UNIQUE KEY `UK_blood_unit_barcode` (`barcode`),
  KEY `idx_blood_unit_barcode` (`barcode`),
  KEY `idx_blood_unit_blood_group` (`blood_group`),
  KEY `idx_blood_unit_status` (`status`),
  KEY `idx_blood_unit_expiry_date` (`expiry_date`),
  KEY `idx_blood_unit_collection_date` (`collection_date`),
  KEY `FK_blood_unit_donor` (`donor_id`),
  KEY `FK_blood_unit_created_by` (`created_by`),
  KEY `idx_storage_location` (`storage_location_id`),
  KEY `idx_blood_units_barcode` (`barcode`),
  KEY `idx_blood_units_blood_group` (`blood_group`),
  KEY `idx_blood_units_status` (`status`),
  KEY `idx_blood_units_collection_date` (`collection_date`),
  KEY `idx_blood_units_expiry_date` (`expiry_date`),
  KEY `idx_blood_units_status_blood_group` (`status`,`blood_group`),
  KEY `idx_blood_units_status_expiry` (`status`,`expiry_date`),
  KEY `idx_blood_units_donor_id` (`donor_id`),
  KEY `idx_blood_units_storage_location` (`storage_location_id`),
  CONSTRAINT `FK_blood_unit_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FK_blood_unit_donor` FOREIGN KEY (`donor_id`) REFERENCES `donors` (`donor_id`),
  CONSTRAINT `fk_blood_units_storage` FOREIGN KEY (`storage_location_id`) REFERENCES `storage_locations` (`storage_location_id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blood_units`
--

LOCK TABLES `blood_units` WRITE;
/*!40000 ALTER TABLE `blood_units` DISABLE KEYS */;
INSERT INTO `blood_units` VALUES (19,'BU-2026-001',4,'O_POSITIVE','POSITIVE',450,'2026-03-20','09:30:00','2026-05-04','DISCARDED','Regular donation, donor in good health',_binary '','2026-03-20 09:30:00.000000','2026-03-20 09:30:00.000000',24,1),(20,'BU-2026-002',5,'A_POSITIVE','POSITIVE',450,'2026-03-20','10:00:00','2026-05-04','COLLECTED','First time donor, all vitals normal',_binary '','2026-03-20 10:00:00.000000','2026-03-20 10:00:00.000000',24,NULL),(21,'BU-2026-003',6,'B_POSITIVE','POSITIVE',450,'2026-03-20','10:30:00','2026-05-04','DISCARDED','Regular donor, no complications',_binary '','2026-03-20 10:30:00.000000','2026-03-20 10:30:00.000000',24,NULL),(22,'BU-2026-004',7,'AB_POSITIVE','POSITIVE',450,'2026-03-19','11:00:00','2026-05-03','TESTING','Sent for screening tests',_binary '','2026-03-19 11:00:00.000000','2026-03-19 11:00:00.000000',24,NULL),(23,'BU-2026-005',8,'O_NEGATIVE','NEGATIVE',450,'2026-03-19','11:30:00','2026-05-03','TESTING','Universal donor blood, priority testing',_binary '','2026-03-19 11:30:00.000000','2026-03-19 11:30:00.000000',24,NULL),(24,'BU-2026-006',9,'A_NEGATIVE','NEGATIVE',450,'2026-03-18','09:00:00','2026-05-02','PROCESSING','All tests passed, ready for use',_binary '\0','2026-03-18 09:00:00.000000','2026-03-21 10:40:25.000000',24,NULL),(25,'BU-2026-007',4,'O_POSITIVE','POSITIVE',450,'2026-03-18','09:30:00','2026-05-02','PROCESSING','Tested negative for all infections',_binary '\0','2026-03-18 09:30:00.000000','2026-03-21 10:40:25.000000',24,NULL),(26,'BU-2026-008',10,'B_NEGATIVE','NEGATIVE',450,'2026-03-18','10:00:00','2026-05-02','PROCESSING','Rare blood type, high priority',_binary '\0','2026-03-18 10:00:00.000000','2026-03-21 10:40:25.000000',24,NULL),(27,'BU-2026-009',5,'A_POSITIVE','POSITIVE',450,'2026-03-17','10:30:00','2026-05-01','PROCESSING','Good quality blood',_binary '\0','2026-03-17 10:30:00.000000','2026-03-21 10:32:12.000000',24,NULL),(28,'BU-2026-010',6,'B_POSITIVE','POSITIVE',450,'2026-03-17','11:00:00','2026-05-01','PROCESSING','Ready for distribution',_binary '\0','2026-03-17 11:00:00.000000','2026-03-21 10:32:13.000000',24,NULL);
/*!40000 ALTER TABLE `blood_units` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `component_types`
--

DROP TABLE IF EXISTS `component_types`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `component_types` (
  `component_type_id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `storage_temp_min` decimal(5,2) NOT NULL COMMENT 'Minimum storage temperature in Celsius',
  `storage_temp_max` decimal(5,2) NOT NULL COMMENT 'Maximum storage temperature in Celsius',
  `default_expiry_days` int NOT NULL COMMENT 'Default expiry period in days',
  `storage_requirements` varchar(500) DEFAULT NULL COMMENT 'Additional storage requirements',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`component_type_id`),
  UNIQUE KEY `UK_component_type_name` (`name`),
  KEY `idx_component_types_name` (`name`),
  KEY `idx_component_types_active` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `component_types`
--

LOCK TABLES `component_types` WRITE;
/*!40000 ALTER TABLE `component_types` DISABLE KEYS */;
INSERT INTO `component_types` VALUES (1,'Packed Red Blood Cells (PRBC)','Updated description for PRBC',2.00,6.00,42,'Store in blood bank refrigerator at 2-6°C with temperature monitoring',0,'2026-03-21 03:09:19.237742','2026-03-21 13:35:20.428486'),(2,'Fresh Frozen Plasma (FFP)','Plasma separated and frozen within 8 hours of collection, contains clotting factors',-25.00,-18.00,365,'Store in freezer at -18°C or below, thaw before use',1,'2026-03-21 03:09:19.237742','2026-03-21 03:09:19.237742'),(3,'Platelet Concentrate','Platelets separated from whole blood, used for treating thrombocytopenia',20.00,24.00,5,'Store at room temperature (20-24°C) with continuous agitation',1,'2026-03-21 03:09:19.237742','2026-03-21 03:09:19.237742'),(4,'Cryoprecipitate','Precipitate formed when FFP is thawed, rich in fibrinogen and Factor VIII',-25.00,-18.00,365,'Store frozen at -18°C or below',1,'2026-03-21 03:09:19.237742','2026-03-21 03:09:19.237742'),(5,'White Blood Cells (WBC)','Leukocytes separated from whole blood, rarely used',20.00,24.00,1,'Store at room temperature, use within 24 hours',1,'2026-03-21 03:09:19.237742','2026-03-21 03:09:19.237742');
/*!40000 ALTER TABLE `component_types` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donations`
--

DROP TABLE IF EXISTS `donations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `donations` (
  `donation_id` bigint NOT NULL AUTO_INCREMENT,
  `blood_group` varchar(255) DEFAULT NULL,
  `donation_date` date DEFAULT NULL,
  `units_donated` int NOT NULL,
  `donor_id` bigint DEFAULT NULL,
  PRIMARY KEY (`donation_id`),
  KEY `FK1xqpcjicjb1juat5f8itmxj2t` (`donor_id`),
  CONSTRAINT `FK1xqpcjicjb1juat5f8itmxj2t` FOREIGN KEY (`donor_id`) REFERENCES `donors` (`donor_id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donations`
--

LOCK TABLES `donations` WRITE;
/*!40000 ALTER TABLE `donations` DISABLE KEYS */;
INSERT INTO `donations` VALUES (1,'O+','2026-03-20',1,4),(2,'A+','2026-03-20',1,5),(3,'B+','2026-03-20',1,6),(4,'AB+','2026-03-19',1,7),(5,'O-','2026-03-19',1,8),(6,'A-','2026-03-18',1,9),(7,'O+','2026-03-18',1,4),(8,'B-','2026-03-18',1,10),(9,'A+','2026-03-17',1,5),(10,'B+','2026-03-17',1,6),(11,'O+','2025-12-15',1,4),(12,'A+','2025-11-20',1,5),(13,'B+','2025-10-10',1,6),(14,'AB+','2025-09-05',1,7),(15,'O-','2025-08-25',1,8),(16,'O+','2026-03-20',1,4),(17,'A+','2026-03-20',1,5),(18,'B+','2026-03-20',1,6),(19,'AB+','2026-03-19',1,7),(20,'O-','2026-03-19',1,8),(21,'A-','2026-03-18',1,9),(22,'O+','2026-03-18',1,4),(23,'B-','2026-03-18',1,10),(24,'A+','2026-03-17',1,5),(25,'B+','2026-03-17',1,6),(26,'O+','2025-12-15',1,4),(27,'A+','2025-11-20',1,5),(28,'B+','2025-10-10',1,6),(29,'AB+','2025-09-05',1,7),(30,'O-','2025-08-25',1,8);
/*!40000 ALTER TABLE `donations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `donors`
--

DROP TABLE IF EXISTS `donors`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `donors` (
  `donor_id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `age` int DEFAULT NULL,
  `blood_group` enum('AB_NEGATIVE','AB_POSITIVE','A_NEGATIVE','A_POSITIVE','B_NEGATIVE','B_POSITIVE','O_NEGATIVE','O_POSITIVE') DEFAULT NULL,
  `created_at` date DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `eligible` bit(1) NOT NULL,
  `gender` enum('FEMALE','MALE','OTHER') DEFAULT NULL,
  `last_donation_date` date DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`donor_id`),
  UNIQUE KEY `UK4qgpfd2ct0r5uxwu197g6ruq3` (`user_id`),
  CONSTRAINT `FK7yvkt9vykj2821nmokaph275j` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donors`
--

LOCK TABLES `donors` WRITE;
/*!40000 ALTER TABLE `donors` DISABLE KEYS */;
INSERT INTO `donors` VALUES (4,'Flat 101, Shivaji Nagar, Pune, Maharashtra - 411005',33,'O_POSITIVE','2024-01-10','1990-05-15',_binary '','MALE','2025-12-15','Amit Verma',5),(5,'House 45, Koregaon Park, Pune, Maharashtra - 411001',31,'A_POSITIVE','2024-02-15','1992-08-22',_binary '','FEMALE','2026-01-20','Kavita Singh',6),(6,'Bungalow 12, Aundh, Pune, Maharashtra - 411007',36,'B_POSITIVE','2024-03-20','1988-03-10',_binary '','MALE','2025-11-10','Rahul Desai',7),(7,'Apartment 203, Kothrud, Pune, Maharashtra - 411038',28,'AB_POSITIVE','2024-04-05','1995-11-30',_binary '','FEMALE','2026-02-05','Anita Joshi',8),(8,'Villa 8, Baner, Pune, Maharashtra - 411045',36,'O_NEGATIVE','2024-05-12','1987-07-18',_binary '','MALE','2025-10-25','Vikram Mehta',9),(9,'Flat 502, Viman Nagar, Pune, Maharashtra - 411014',30,'A_NEGATIVE','2024-06-18','1993-12-05',_binary '','FEMALE','2026-01-15','Pooja Nair',10),(10,'Row House 7, Wakad, Pune, Maharashtra - 411057',32,'B_NEGATIVE','2024-07-22','1991-09-25',_binary '','MALE','2025-12-20','Suresh Reddy',11),(11,'Apartment 301, Hinjewadi, Pune, Maharashtra - 411057',29,'AB_NEGATIVE','2024-08-30','1994-04-14',_binary '','FEMALE','2026-02-10','Deepa Iyer',12),(12,'Row House 7, Wakad, Pune, Maharashtra - 411057',32,'B_NEGATIVE','2024-07-22','1991-09-25',_binary '','MALE','2025-12-20','Suresh Reddy',13),(13,'Apartment 301, Hinjewadi, Pune, Maharashtra - 411057',29,'AB_NEGATIVE','2024-08-30','1994-04-14',_binary '','FEMALE','2026-02-10','Deepa Iyer',14),(15,'Test Address, Pune',36,'O_POSITIVE','2026-03-21','1990-01-01',_binary '','MALE',NULL,'Test Donor',17);
/*!40000 ALTER TABLE `donors` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hospitals`
--

DROP TABLE IF EXISTS `hospitals`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `hospitals` (
  `hospital_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `contact_person` varchar(255) DEFAULT NULL,
  `hospital_name` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`hospital_id`),
  UNIQUE KEY `user_id` (`user_id`),
  KEY `idx_hospital_name` (`hospital_name`),
  CONSTRAINT `fk_hospital_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hospitals`
--

LOCK TABLES `hospitals` WRITE;
/*!40000 ALTER TABLE `hospitals` DISABLE KEYS */;
INSERT INTO `hospitals` VALUES (1,24,'Shivaji Nagar, Pune, Maharashtra - 411005','Dr. Ramesh Kulkarni','City Hospital Pune','020-25123456','2026-03-22 10:29:01','2026-03-22 10:34:17'),(2,17,'Baner Road, Pune, Maharashtra - 411045','Dr. Sunita Deshmukh','Apollo Hospital Pune','020-26234567','2026-03-22 10:29:01','2026-03-22 10:35:38'),(3,NULL,'Grant Road, Pune, Maharashtra - 411001','Dr. Prakash Joshi','Ruby Hall Clinic','020-26345678','2026-03-22 10:29:01','2026-03-22 10:29:01'),(4,NULL,'Deccan Gymkhana, Pune, Maharashtra - 411004','Dr. Meera Patil','Sahyadri Hospital','020-27456789','2026-03-22 10:29:01','2026-03-22 10:29:01'),(5,NULL,'Erandwane, Pune, Maharashtra - 411004','Dr. Anil Sharma','Deenanath Mangeshkar Hospital','020-28567890','2026-03-22 10:29:01','2026-03-22 10:29:01'),(6,27,'123 MG Road, Bangalore, Karnataka - 560001','Dr. Rajesh Kumar','City General Hospital','9876543210','2026-03-22 10:50:02','2026-03-22 10:50:02'),(7,28,'456 Park Street, Mumbai, Maharashtra - 400001','Dr. Priya Sharma','Metro Medical Center','9876543211','2026-03-22 10:50:02','2026-03-22 10:50:02'),(8,NULL,'789 Ring Road, Delhi - 110001','Dr. Amit Patel','General Hospital & Research Center','9876543212','2026-03-22 10:50:02','2026-03-22 10:50:02');
/*!40000 ALTER TABLE `hospitals` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `payment_id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `amount` double NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CREATED',
  `razorpay_order_id` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `razorpay_payment_id` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `payment_date` datetime DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_id`),
  KEY `fk_payment_request` (`request_id`),
  KEY `idx_payment_status` (`status`),
  KEY `idx_payment_date` (`payment_date`),
  KEY `idx_razorpay_order` (`razorpay_order_id`),
  KEY `idx_razorpay_payment` (`razorpay_payment_id`),
  CONSTRAINT `fk_payment_request` FOREIGN KEY (`request_id`) REFERENCES `blood_requests` (`request_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (1,1,2400,'PAID','order_MxYz1234567890','pay_MxYz1234567890ABC','2026-03-15 10:30:00','2026-03-15 10:25:00','2026-03-15 10:30:00'),(2,2,1600,'PAID','order_NxYz2345678901','pay_NxYz2345678901DEF','2026-03-16 14:20:00','2026-03-16 14:15:00','2026-03-16 14:20:00'),(3,3,4000,'PAID','order_OxYz3456789012','pay_OxYz3456789012GHI','2026-03-17 09:45:00','2026-03-17 09:40:00','2026-03-17 09:45:00'),(4,4,3200,'CREATED','order_PxYz4567890123',NULL,NULL,'2026-03-18 11:00:00','2026-03-18 11:00:00'),(5,5,800,'FAILED','order_QxYz5678901234',NULL,NULL,'2026-03-19 16:30:00','2026-03-19 16:35:00'),(6,6,4800,'PAID','order_RxYz6789012345','pay_RxYz6789012345JKL','2026-03-20 13:15:00','2026-03-20 13:10:00','2026-03-20 13:15:00'),(8,7,2400,'PAID','order_MxYz1234567890','pay_MxYz1234567890ABC','2026-03-15 10:30:00','2026-03-15 10:25:00','2026-03-15 10:30:00'),(9,8,1600,'PAID','order_NxYz2345678901','pay_NxYz2345678901DEF','2026-03-16 14:20:00','2026-03-16 14:15:00','2026-03-16 14:20:00'),(10,9,4000,'PAID','order_OxYz3456789012','pay_OxYz3456789012GHI','2026-03-17 09:45:00','2026-03-17 09:40:00','2026-03-17 09:45:00'),(11,10,3200,'CREATED','order_PxYz4567890123',NULL,NULL,'2026-03-18 11:00:00','2026-03-18 11:00:00'),(12,11,800,'FAILED','order_QxYz5678901234',NULL,NULL,'2026-03-19 16:30:00','2026-03-19 16:35:00'),(13,12,4800,'PAID','order_RxYz6789012345','pay_RxYz6789012345JKL','2026-03-20 13:15:00','2026-03-20 13:10:00','2026-03-20 13:15:00'),(14,13,1600,'PAID','order_SxYz7890123456','pay_SxYz7890123456MNO','2026-03-21 08:30:00','2026-03-21 08:25:00','2026-03-21 08:30:00'),(15,14,2400,'PAID','order_TxYz8901234567','pay_TxYz8901234567PQR','2026-03-22 10:00:00','2026-03-22 09:55:00','2026-03-22 10:00:00');
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `refresh_tokens`
--

DROP TABLE IF EXISTS `refresh_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `refresh_tokens` (
  `token_id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `device_info` varchar(255) DEFAULT NULL,
  `expiry_date` datetime(6) NOT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `revoked` bit(1) NOT NULL,
  `revoked_at` datetime(6) DEFAULT NULL,
  `token` varchar(500) NOT NULL,
  `user_agent` varchar(500) DEFAULT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`token_id`),
  UNIQUE KEY `UKghpmfn23vmxfu3spu3lfg4r2d` (`token`),
  KEY `FK1lih5y2npsf8u5o3vhdb9y0os` (`user_id`),
  CONSTRAINT `FK1lih5y2npsf8u5o3vhdb9y0os` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `refresh_tokens`
--

LOCK TABLES `refresh_tokens` WRITE;
/*!40000 ALTER TABLE `refresh_tokens` DISABLE KEYS */;
INSERT INTO `refresh_tokens` VALUES (1,'2026-03-21 14:36:01.081869',NULL,'2026-03-28 14:36:01.077062','0:0:0:0:0:0:0:1',_binary '','2026-03-22 05:43:11.900703','7bf4f608-0584-4998-a1e2-0878d2be8fc5-31484101-9f73-4ced-8391-1f913b67ea9b','PostmanRuntime/7.39.1',17),(2,'2026-03-21 14:57:07.417835',NULL,'2026-03-28 14:57:07.417835','0:0:0:0:0:0:0:1',_binary '\0',NULL,'6ccdd414-7d77-447f-954d-b9fccf8d3b12-d512f884-cd8f-4821-ba7c-6f8bdb978f47','PostmanRuntime/7.39.1',17),(3,'2026-03-21 14:57:07.710782',NULL,'2026-03-28 14:57:07.704729','0:0:0:0:0:0:0:1',_binary '\0',NULL,'473b6a2e-96a0-4c24-85be-4f6c078c6b8b-c150ec97-297b-499a-b53c-fef36612b0d8','PostmanRuntime/7.39.1',24),(4,'2026-03-21 15:00:27.198782',NULL,'2026-03-28 15:00:27.194991','0:0:0:0:0:0:0:1',_binary '\0',NULL,'2b47e5d6-164e-4fa4-9b13-517038261904-a4f28f4e-6d4a-4b8f-ad19-593be7394807','PostmanRuntime/7.39.1',17),(5,'2026-03-21 15:00:27.503785',NULL,'2026-03-28 15:00:27.503785','0:0:0:0:0:0:0:1',_binary '\0',NULL,'6e625a07-bf69-438d-b8e2-c7d545d45dce-0578cdeb-0a5f-43ad-8f0c-cf9eea13bd87','PostmanRuntime/7.39.1',24),(6,'2026-03-22 05:35:43.774482',NULL,'2026-03-29 05:35:43.766113','0:0:0:0:0:0:0:1',_binary '\0',NULL,'7233b1f6-3654-4842-9865-18192d15a953-1e9aab28-d590-4b97-b37c-43eff1b09d29','PostmanRuntime/7.39.1',17),(7,'2026-03-22 05:35:44.048513',NULL,'2026-03-29 05:35:44.048513','0:0:0:0:0:0:0:1',_binary '\0',NULL,'23f60544-7215-46cb-94f5-bb9022ba592e-46d5c7cf-b55d-448c-96ec-065f82e5a2aa','PostmanRuntime/7.39.1',24),(8,'2026-03-22 05:38:00.057840',NULL,'2026-03-29 05:38:00.050951','0:0:0:0:0:0:0:1',_binary '\0',NULL,'39000601-4d83-4771-be01-006718f3aad8-859be950-8eef-4625-a7e8-1aa5aea7c11c','PostmanRuntime/7.39.1',17),(9,'2026-03-22 05:38:00.340665',NULL,'2026-03-29 05:38:00.340665','0:0:0:0:0:0:0:1',_binary '\0',NULL,'6080ecb7-2c93-42ec-b963-4e64fce9894c-63ccee0a-e766-45b1-b608-60d083931860','PostmanRuntime/7.39.1',24),(10,'2026-03-22 05:43:11.935015',NULL,'2026-03-29 05:43:11.932504','0:0:0:0:0:0:0:1',_binary '\0',NULL,'20f21809-244e-45e9-8561-17599a3d6946-7e208475-58d2-4a25-a6b3-753a52fb0107','PostmanRuntime/7.39.1',17),(11,'2026-03-22 05:43:12.214781',NULL,'2026-03-29 05:43:12.214781','0:0:0:0:0:0:0:1',_binary '\0',NULL,'d177d5b0-0578-4591-b542-4c79f6689f6a-c3ca24b5-aac1-4e12-8386-a7c9f2433a5d','PostmanRuntime/7.39.1',24);
/*!40000 ALTER TABLE `refresh_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_alerts`
--

DROP TABLE IF EXISTS `stock_alerts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_alerts` (
  `alert_id` bigint NOT NULL AUTO_INCREMENT,
  `alert_type` enum('LOW_STOCK','CRITICAL_STOCK','EXPIRY_WARNING','EXPIRY_CRITICAL','TEMP_DEVIATION','CAPACITY_WARNING') NOT NULL,
  `blood_group` enum('A_POSITIVE','A_NEGATIVE','B_POSITIVE','B_NEGATIVE','AB_POSITIVE','AB_NEGATIVE','O_POSITIVE','O_NEGATIVE') DEFAULT NULL,
  `component_type_id` bigint DEFAULT NULL,
  `alert_message` varchar(500) NOT NULL,
  `severity` enum('INFO','WARNING','CRITICAL') NOT NULL,
  `is_acknowledged` tinyint(1) NOT NULL DEFAULT '0',
  `acknowledged_by` bigint DEFAULT NULL,
  `acknowledged_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`alert_id`),
  KEY `IDX_alert_type` (`alert_type`),
  KEY `IDX_severity` (`severity`),
  KEY `IDX_is_acknowledged` (`is_acknowledged`),
  KEY `IDX_created_at` (`created_at`),
  KEY `IDX_blood_group` (`blood_group`),
  KEY `FK_alert_component_type` (`component_type_id`),
  KEY `FK_alert_acknowledged_by` (`acknowledged_by`),
  KEY `IDX_alert_type_severity` (`alert_type`,`severity`,`is_acknowledged`),
  KEY `idx_stock_alerts_type` (`alert_type`),
  KEY `idx_stock_alerts_severity` (`severity`),
  KEY `idx_stock_alerts_acknowledged` (`is_acknowledged`),
  KEY `idx_stock_alerts_blood_group` (`blood_group`),
  KEY `idx_stock_alerts_created_at` (`created_at`),
  KEY `idx_stock_alerts_active` (`is_acknowledged`,`severity`,`created_at`),
  CONSTRAINT `FK_alert_acknowledged_by` FOREIGN KEY (`acknowledged_by`) REFERENCES `users` (`user_id`) ON DELETE SET NULL,
  CONSTRAINT `FK_alert_component_type` FOREIGN KEY (`component_type_id`) REFERENCES `component_types` (`component_type_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_alerts`
--

LOCK TABLES `stock_alerts` WRITE;
/*!40000 ALTER TABLE `stock_alerts` DISABLE KEYS */;
INSERT INTO `stock_alerts` VALUES (2,'LOW_STOCK','A_NEGATIVE',1,'LOW: Packed Red Blood Cells (PRBC) A_NEGATIVE stock is at 1 units (Minimum level: 15)','WARNING',0,NULL,NULL,'2026-03-21 08:15:00.000000'),(3,'LOW_STOCK','B_NEGATIVE',NULL,'LOW: Whole Blood B_NEGATIVE stock is at 1 units (Minimum level: 10)','WARNING',0,NULL,NULL,'2026-03-21 08:30:00.000000'),(4,'EXPIRY_WARNING','O_POSITIVE',3,'WARNING: Platelet Concentrate O_POSITIVE expiring in 2 days','WARNING',0,NULL,NULL,'2026-03-21 09:00:00.000000'),(5,'EXPIRY_CRITICAL','B_POSITIVE',3,'CRITICAL: Platelet Concentrate B_POSITIVE expiring tomorrow','CRITICAL',0,NULL,NULL,'2026-03-21 09:15:00.000000'),(6,'LOW_STOCK','AB_NEGATIVE',2,'LOW: Fresh Frozen Plasma (FFP) AB_NEGATIVE stock is at 0 units (Minimum level: 8)','WARNING',0,NULL,NULL,'2026-03-21 10:00:00.000000'),(7,'CRITICAL_STOCK','AB_NEGATIVE',NULL,'CRITICAL: Whole Blood AB_NEGATIVE stock is at 0 units (Critical level: 4)','CRITICAL',1,17,'2026-03-20 14:30:00.000000','2026-03-20 14:00:00.000000'),(8,'TEMP_DEVIATION',NULL,NULL,'CRITICAL: Refrigerator R-01 temperature deviation detected (8.5°C)','CRITICAL',1,NULL,'2026-03-19 16:45:00.000000','2026-03-19 16:30:00.000000'),(9,'CAPACITY_WARNING',NULL,NULL,'INFO: Freezer F-01 capacity at 85% - consider redistribution','INFO',0,NULL,NULL,'2026-03-21 07:00:00.000000'),(10,'LOW_STOCK','O_POSITIVE',1,'LOW: Packed Red Blood Cells (PRBC) O_POSITIVE stock is at 1 units (Minimum level: 25)','WARNING',0,NULL,NULL,'2026-03-21 10:30:00.000000'),(11,'EXPIRY_CRITICAL','O_POSITIVE',3,'CRITICAL: Platelet Concentrate O_POSITIVE expiring on 2026-03-23','CRITICAL',0,NULL,NULL,'2026-03-21 06:53:22.195607'),(12,'TEMP_DEVIATION',NULL,NULL,'Temperature deviation detected at Refrigerator 2 - Backup Storage: 8.50°C (Range: 2.00°C to 6.00°C) - ABOVE_MAX','CRITICAL',0,NULL,NULL,'2026-03-21 12:30:02.000000'),(13,'TEMP_DEVIATION',NULL,NULL,'Temperature deviation detected at Freezer 2 - Backup Plasma Storage: -27.00°C (Range: -25.00°C to -18.00°C) - BELOW_MIN','CRITICAL',0,NULL,NULL,'2026-03-21 12:40:02.000000'),(14,'TEMP_DEVIATION',NULL,NULL,'Temperature deviation detected at Platelet Incubator 2: 26.00°C (Range: 20.00°C to 24.00°C) - ABOVE_MAX','CRITICAL',0,NULL,NULL,'2026-03-21 12:45:02.000000'),(15,'CRITICAL_STOCK','O_NEGATIVE',NULL,'CRITICAL: Whole Blood O_NEGATIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.344402'),(16,'CRITICAL_STOCK','A_POSITIVE',NULL,'CRITICAL: Whole Blood A_POSITIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.351156'),(17,'CRITICAL_STOCK','A_NEGATIVE',NULL,'CRITICAL: Whole Blood A_NEGATIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.354754'),(18,'CRITICAL_STOCK','B_POSITIVE',NULL,'CRITICAL: Whole Blood B_POSITIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.361355'),(19,'CRITICAL_STOCK','B_NEGATIVE',NULL,'CRITICAL: Whole Blood B_NEGATIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.373539'),(20,'CRITICAL_STOCK','AB_POSITIVE',NULL,'CRITICAL: Whole Blood AB_POSITIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.377145'),(21,'CRITICAL_STOCK','AB_NEGATIVE',NULL,'CRITICAL: Whole Blood AB_NEGATIVE stock is at 0 units (Critical level: 4)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.385527'),(22,'CRITICAL_STOCK','O_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) O_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.410161'),(23,'CRITICAL_STOCK','O_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) O_NEGATIVE stock is at 3 units (Critical level: 6)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.418314'),(24,'CRITICAL_STOCK','A_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) A_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.418314'),(25,'CRITICAL_STOCK','A_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) A_NEGATIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.429222'),(26,'CRITICAL_STOCK','B_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) B_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.436161'),(27,'CRITICAL_STOCK','B_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) B_NEGATIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.443442'),(28,'CRITICAL_STOCK','AB_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) AB_POSITIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.451736'),(29,'CRITICAL_STOCK','AB_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) AB_NEGATIVE stock is at 3 units (Critical level: 4)','CRITICAL',0,NULL,NULL,'2026-03-21 13:32:08.451736'),(30,'CRITICAL_STOCK','O_NEGATIVE',NULL,'CRITICAL: Whole Blood O_NEGATIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.438380'),(31,'CRITICAL_STOCK','A_POSITIVE',NULL,'CRITICAL: Whole Blood A_POSITIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.446886'),(32,'CRITICAL_STOCK','A_NEGATIVE',NULL,'CRITICAL: Whole Blood A_NEGATIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.452738'),(33,'CRITICAL_STOCK','B_POSITIVE',NULL,'CRITICAL: Whole Blood B_POSITIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.460857'),(34,'CRITICAL_STOCK','B_NEGATIVE',NULL,'CRITICAL: Whole Blood B_NEGATIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.468724'),(35,'CRITICAL_STOCK','AB_POSITIVE',NULL,'CRITICAL: Whole Blood AB_POSITIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.474463'),(36,'CRITICAL_STOCK','AB_NEGATIVE',NULL,'CRITICAL: Whole Blood AB_NEGATIVE stock is at 0 units (Critical level: 4)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.481861'),(37,'CRITICAL_STOCK','O_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) O_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.509208'),(38,'CRITICAL_STOCK','O_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) O_NEGATIVE stock is at 3 units (Critical level: 6)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.512344'),(39,'CRITICAL_STOCK','A_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) A_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.523834'),(40,'CRITICAL_STOCK','A_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) A_NEGATIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.527098'),(41,'CRITICAL_STOCK','B_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) B_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.539398'),(42,'CRITICAL_STOCK','B_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) B_NEGATIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.546663'),(43,'CRITICAL_STOCK','AB_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) AB_POSITIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.551461'),(44,'CRITICAL_STOCK','AB_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) AB_NEGATIVE stock is at 3 units (Critical level: 4)','CRITICAL',0,NULL,NULL,'2026-03-21 13:34:16.561239'),(45,'CRITICAL_STOCK','O_NEGATIVE',NULL,'CRITICAL: Whole Blood O_NEGATIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.431268'),(46,'CRITICAL_STOCK','A_POSITIVE',NULL,'CRITICAL: Whole Blood A_POSITIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.438419'),(47,'CRITICAL_STOCK','A_NEGATIVE',NULL,'CRITICAL: Whole Blood A_NEGATIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.451457'),(48,'CRITICAL_STOCK','B_POSITIVE',NULL,'CRITICAL: Whole Blood B_POSITIVE stock is at 0 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.458934'),(49,'CRITICAL_STOCK','B_NEGATIVE',NULL,'CRITICAL: Whole Blood B_NEGATIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.464329'),(50,'CRITICAL_STOCK','AB_POSITIVE',NULL,'CRITICAL: Whole Blood AB_POSITIVE stock is at 0 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.471656'),(51,'CRITICAL_STOCK','AB_NEGATIVE',NULL,'CRITICAL: Whole Blood AB_NEGATIVE stock is at 0 units (Critical level: 4)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.474824'),(52,'CRITICAL_STOCK','O_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) O_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.491341'),(53,'CRITICAL_STOCK','O_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) O_NEGATIVE stock is at 3 units (Critical level: 6)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.501175'),(54,'CRITICAL_STOCK','A_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) A_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.504032'),(55,'CRITICAL_STOCK','A_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) A_NEGATIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.504032'),(56,'CRITICAL_STOCK','B_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) B_POSITIVE stock is at 3 units (Critical level: 8)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.514130'),(57,'CRITICAL_STOCK','B_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) B_NEGATIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.519542'),(58,'CRITICAL_STOCK','AB_POSITIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) AB_POSITIVE stock is at 3 units (Critical level: 5)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.521750'),(59,'CRITICAL_STOCK','AB_NEGATIVE',2,'CRITICAL: Fresh Frozen Plasma (FFP) AB_NEGATIVE stock is at 3 units (Critical level: 4)','CRITICAL',0,NULL,NULL,'2026-03-21 13:35:24.521750');
/*!40000 ALTER TABLE `stock_alerts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_movements`
--

DROP TABLE IF EXISTS `stock_movements`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_movements` (
  `movement_id` bigint NOT NULL AUTO_INCREMENT,
  `movement_type` enum('IN','OUT','ADJUSTMENT','TRANSFER_IN','TRANSFER_OUT') NOT NULL,
  `blood_unit_id` bigint DEFAULT NULL COMMENT 'Reference to blood unit if applicable',
  `component_id` bigint DEFAULT NULL COMMENT 'Reference to component if applicable',
  `quantity` int NOT NULL COMMENT 'Quantity moved (positive for IN, negative for OUT)',
  `movement_date` date NOT NULL,
  `movement_time` time NOT NULL,
  `reason` varchar(500) NOT NULL COMMENT 'Reason for movement',
  `reference_id` varchar(100) DEFAULT NULL COMMENT 'External reference (e.g., request_id, transfer_id)',
  `performed_by` bigint NOT NULL COMMENT 'User who performed the movement',
  `notes` varchar(500) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`movement_id`),
  KEY `IDX_movement_type` (`movement_type`),
  KEY `IDX_movement_date` (`movement_date`),
  KEY `IDX_blood_unit` (`blood_unit_id`),
  KEY `IDX_component` (`component_id`),
  KEY `IDX_performed_by` (`performed_by`),
  KEY `IDX_movement_date_type` (`movement_date`,`movement_type`),
  KEY `idx_stock_movements_date` (`movement_date`),
  KEY `idx_stock_movements_type` (`movement_type`),
  KEY `idx_stock_movements_unit_id` (`blood_unit_id`),
  KEY `idx_stock_movements_component_id` (`component_id`),
  KEY `idx_stock_movements_date_type` (`movement_date`,`movement_type`),
  KEY `idx_stock_movements_performed_by` (`performed_by`),
  CONSTRAINT `FK_movement_blood_unit` FOREIGN KEY (`blood_unit_id`) REFERENCES `blood_units` (`blood_unit_id`) ON DELETE SET NULL,
  CONSTRAINT `FK_movement_component` FOREIGN KEY (`component_id`) REFERENCES `blood_components` (`component_id`) ON DELETE SET NULL,
  CONSTRAINT `FK_movement_performed_by` FOREIGN KEY (`performed_by`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_movements`
--

LOCK TABLES `stock_movements` WRITE;
/*!40000 ALTER TABLE `stock_movements` DISABLE KEYS */;
INSERT INTO `stock_movements` VALUES (1,'IN',19,NULL,1,'2026-03-20','09:30:00','New blood collection from donor','COL-2026-001',24,'O+ whole blood collected','2026-03-20 09:30:00.000000'),(2,'IN',20,NULL,1,'2026-03-20','10:00:00','New blood collection from donor','COL-2026-002',24,'A+ whole blood collected','2026-03-20 10:00:00.000000'),(3,'IN',24,14,1,'2026-03-18','15:00:00','Component separated from whole blood','SEP-2026-001',24,'PRBC component created','2026-03-18 15:00:00.000000'),(4,'IN',24,15,1,'2026-03-18','15:00:00','Component separated from whole blood','SEP-2026-001',24,'FFP component created','2026-03-18 15:00:00.000000'),(5,'IN',25,16,1,'2026-03-18','15:30:00','Component separated from whole blood','SEP-2026-002',24,'PRBC component created','2026-03-18 15:30:00.000000'),(6,'OUT',26,20,1,'2026-03-19','10:00:00','Component issued to hospital','REQ-2026-001',24,'FFP issued to City Hospital','2026-03-19 10:00:00.000000'),(7,'ADJUSTMENT',NULL,NULL,0,'2026-03-19','16:00:00','Inventory reconciliation','ADJ-2026-001',17,'Monthly stock audit completed','2026-03-19 16:00:00.000000'),(8,'IN',NULL,NULL,3,'2026-03-21','09:00:00','Multiple blood collections','COL-2026-BATCH-001',24,'Morning collection drive - 3 units','2026-03-21 09:00:00.000000'),(9,'TRANSFER_IN',NULL,NULL,2,'2026-03-20','14:00:00','Transfer from Regional Blood Bank','TRF-IN-2026-001',24,'Emergency transfer - O- blood','2026-03-20 14:00:00.000000'),(10,'TRANSFER_OUT',NULL,NULL,1,'2026-03-19','11:00:00','Transfer to District Hospital Blood Bank','TRF-OUT-2026-001',24,'Surplus AB+ blood transferred','2026-03-19 11:00:00.000000'),(11,'OUT',NULL,1,1,'2026-03-21','14:00:00','Component issued to hospital','REQ-2026-TEST-001',17,'Issued to City Hospital for emergency','2026-03-21 13:32:06.627301'),(12,'OUT',NULL,1,1,'2026-03-21','14:00:00','Component issued to hospital','REQ-2026-TEST-001',17,'Issued to City Hospital for emergency','2026-03-21 13:34:14.975056'),(13,'OUT',NULL,1,1,'2026-03-21','14:00:00','Component issued to hospital','REQ-2026-TEST-001',17,'Issued to City Hospital for emergency','2026-03-21 13:35:22.979437');
/*!40000 ALTER TABLE `stock_movements` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_thresholds`
--

DROP TABLE IF EXISTS `stock_thresholds`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_thresholds` (
  `threshold_id` bigint NOT NULL AUTO_INCREMENT,
  `blood_group` enum('A_POSITIVE','A_NEGATIVE','B_POSITIVE','B_NEGATIVE','AB_POSITIVE','AB_NEGATIVE','O_POSITIVE','O_NEGATIVE') NOT NULL,
  `component_type_id` bigint DEFAULT NULL COMMENT 'NULL means whole blood units',
  `minimum_units` int NOT NULL COMMENT 'Minimum stock level - triggers warning',
  `critical_units` int NOT NULL COMMENT 'Critical stock level - triggers urgent alert',
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`threshold_id`),
  UNIQUE KEY `UK_threshold_blood_group_component` (`blood_group`,`component_type_id`),
  KEY `IDX_blood_group` (`blood_group`),
  KEY `IDX_component_type` (`component_type_id`),
  KEY `idx_stock_thresholds_blood_group` (`blood_group`),
  KEY `idx_stock_thresholds_component_type` (`component_type_id`),
  CONSTRAINT `FK_threshold_component_type` FOREIGN KEY (`component_type_id`) REFERENCES `component_types` (`component_type_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_thresholds`
--

LOCK TABLES `stock_thresholds` WRITE;
/*!40000 ALTER TABLE `stock_thresholds` DISABLE KEYS */;
INSERT INTO `stock_thresholds` VALUES (2,'O_NEGATIVE',NULL,15,8,'2026-03-21 10:51:04.841329','2026-03-21 10:51:04.841329'),(3,'A_POSITIVE',NULL,15,8,'2026-03-21 10:51:04.841329','2026-03-21 10:51:04.841329'),(4,'A_NEGATIVE',NULL,10,5,'2026-03-21 10:51:04.841329','2026-03-21 10:51:04.841329'),(5,'B_POSITIVE',NULL,15,8,'2026-03-21 10:51:04.841329','2026-03-21 10:51:04.841329'),(6,'B_NEGATIVE',NULL,10,5,'2026-03-21 10:51:04.841329','2026-03-21 10:51:04.841329'),(7,'AB_POSITIVE',NULL,10,5,'2026-03-21 10:51:04.841329','2026-03-21 10:51:04.841329'),(8,'AB_NEGATIVE',NULL,8,4,'2026-03-21 10:51:04.841329','2026-03-21 10:51:04.841329'),(9,'O_POSITIVE',1,25,12,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(10,'O_NEGATIVE',1,20,10,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(11,'A_POSITIVE',1,20,10,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(12,'A_NEGATIVE',1,15,8,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(13,'B_POSITIVE',1,20,10,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(14,'B_NEGATIVE',1,15,8,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(15,'AB_POSITIVE',1,12,6,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(16,'AB_NEGATIVE',1,10,5,'2026-03-21 10:51:04.855515','2026-03-21 10:51:04.855515'),(17,'O_POSITIVE',2,15,8,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772'),(18,'O_NEGATIVE',2,12,6,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772'),(19,'A_POSITIVE',2,15,8,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772'),(20,'A_NEGATIVE',2,10,5,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772'),(21,'B_POSITIVE',2,15,8,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772'),(22,'B_NEGATIVE',2,10,5,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772'),(23,'AB_POSITIVE',2,10,5,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772'),(24,'AB_NEGATIVE',2,8,4,'2026-03-21 10:51:04.865772','2026-03-21 10:51:04.865772');
/*!40000 ALTER TABLE `stock_thresholds` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `storage_locations`
--

DROP TABLE IF EXISTS `storage_locations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `storage_locations` (
  `storage_location_id` bigint NOT NULL AUTO_INCREMENT,
  `location_code` varchar(50) NOT NULL,
  `location_name` varchar(100) NOT NULL,
  `location_type` enum('REFRIGERATOR','FREEZER','ROOM_TEMP','PLATELET_INCUBATOR') NOT NULL,
  `temperature_min` decimal(5,2) NOT NULL COMMENT 'Minimum temperature in Celsius',
  `temperature_max` decimal(5,2) NOT NULL COMMENT 'Maximum temperature in Celsius',
  `capacity_units` int NOT NULL COMMENT 'Maximum number of units that can be stored',
  `current_occupancy` int DEFAULT '0' COMMENT 'Current number of units stored',
  `equipment_status` enum('OPERATIONAL','MAINTENANCE','FAULTY') DEFAULT 'OPERATIONAL',
  `notes` text,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`storage_location_id`),
  UNIQUE KEY `location_code` (`location_code`),
  KEY `idx_location_type` (`location_type`),
  KEY `idx_equipment_status` (`equipment_status`),
  KEY `idx_location_code` (`location_code`),
  KEY `idx_storage_locations_code` (`location_code`),
  KEY `idx_storage_locations_type` (`location_type`),
  KEY `idx_storage_locations_status` (`equipment_status`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Storage locations for blood units and components';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `storage_locations`
--

LOCK TABLES `storage_locations` WRITE;
/*!40000 ALTER TABLE `storage_locations` DISABLE KEYS */;
INSERT INTO `storage_locations` VALUES (1,'REF-01','Refrigerator 1 - Main Storage','REFRIGERATOR',2.00,6.00,100,9,'OPERATIONAL','Primary refrigerator for whole blood and PRBC','2026-03-21 12:59:28','2026-03-21 13:00:02'),(2,'REF-02','Refrigerator 2 - Backup Storage','REFRIGERATOR',2.00,6.00,100,5,'OPERATIONAL','Backup refrigerator for whole blood and PRBC','2026-03-21 12:59:28','2026-03-21 13:00:02'),(3,'REF-03','Refrigerator 3 - Under Maintenance','REFRIGERATOR',2.00,6.00,100,0,'MAINTENANCE','Currently under maintenance','2026-03-21 12:59:28','2026-03-21 12:59:28'),(4,'FRZ-01','Freezer 1 - Main Plasma Storage','FREEZER',-25.00,-18.00,150,3,'OPERATIONAL','Primary freezer for FFP and Cryoprecipitate','2026-03-21 12:59:28','2026-03-21 13:00:02'),(5,'FRZ-02','Freezer 2 - Backup Plasma Storage','FREEZER',-25.00,-18.00,150,1,'OPERATIONAL','Backup freezer for FFP and Cryoprecipitate','2026-03-21 12:59:28','2026-03-21 13:00:02'),(6,'FRZ-03','Freezer 3 - Faulty','FREEZER',-25.00,-18.00,150,0,'FAULTY','Equipment failure - awaiting repair','2026-03-21 12:59:28','2026-03-21 12:59:28'),(7,'PLT-01','Platelet Incubator 1','PLATELET_INCUBATOR',20.00,24.00,50,2,'OPERATIONAL','Platelet storage with agitation','2026-03-21 12:59:28','2026-03-21 13:00:02'),(8,'PLT-02','Platelet Incubator 2','PLATELET_INCUBATOR',20.00,24.00,50,0,'OPERATIONAL','Backup platelet storage with agitation','2026-03-21 12:59:28','2026-03-21 12:59:28'),(10,'FRZ-TEST-215','Test Freezer','FREEZER',-25.00,-18.00,150,0,'OPERATIONAL','Test freezer for FFP and Cryoprecipitate','2026-03-21 13:32:10','2026-03-21 13:32:10'),(11,'PLT-TEST-911','Test Platelet Incubator','PLATELET_INCUBATOR',20.00,24.00,50,0,'OPERATIONAL','Test platelet incubator with agitation','2026-03-21 13:32:10','2026-03-21 13:32:10'),(13,'FRZ-TEST-348','Test Freezer','FREEZER',-25.00,-18.00,150,0,'OPERATIONAL','Test freezer for FFP and Cryoprecipitate','2026-03-21 13:34:18','2026-03-21 13:34:18'),(14,'PLT-TEST-732','Test Platelet Incubator','PLATELET_INCUBATOR',20.00,24.00,50,0,'OPERATIONAL','Test platelet incubator with agitation','2026-03-21 13:34:18','2026-03-21 13:34:18'),(16,'FRZ-TEST-552','Test Freezer','FREEZER',-25.00,-18.00,150,0,'OPERATIONAL','Test freezer for FFP and Cryoprecipitate','2026-03-21 13:35:26','2026-03-21 13:35:26'),(17,'PLT-TEST-451','Test Platelet Incubator','PLATELET_INCUBATOR',20.00,24.00,50,0,'OPERATIONAL','Test platelet incubator with agitation','2026-03-21 13:35:26','2026-03-21 13:35:26');
/*!40000 ALTER TABLE `storage_locations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `temperature_logs`
--

DROP TABLE IF EXISTS `temperature_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `temperature_logs` (
  `temp_log_id` bigint NOT NULL AUTO_INCREMENT,
  `storage_location_id` bigint NOT NULL,
  `recorded_temperature` decimal(5,2) NOT NULL COMMENT 'Temperature in Celsius',
  `recorded_at` datetime NOT NULL,
  `recorded_by` bigint NOT NULL,
  `is_deviation` tinyint(1) DEFAULT '0',
  `deviation_type` enum('ABOVE_MAX','BELOW_MIN','NORMAL') DEFAULT 'NORMAL',
  `notes` text,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`temp_log_id`),
  KEY `idx_storage_location` (`storage_location_id`),
  KEY `idx_recorded_at` (`recorded_at`),
  KEY `idx_is_deviation` (`is_deviation`),
  KEY `idx_deviation_type` (`deviation_type`),
  KEY `idx_temperature_logs_location_id` (`storage_location_id`),
  KEY `idx_temperature_logs_recorded_at` (`recorded_at`),
  KEY `idx_temperature_logs_deviation` (`is_deviation`),
  KEY `idx_temperature_logs_location_time` (`storage_location_id`,`recorded_at`),
  KEY `idx_temperature_logs_recorded_by` (`recorded_by`),
  CONSTRAINT `temperature_logs_ibfk_1` FOREIGN KEY (`storage_location_id`) REFERENCES `storage_locations` (`storage_location_id`) ON DELETE CASCADE,
  CONSTRAINT `temperature_logs_ibfk_2` FOREIGN KEY (`recorded_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Temperature monitoring logs for storage locations';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `temperature_logs`
--

LOCK TABLES `temperature_logs` WRITE;
/*!40000 ALTER TABLE `temperature_logs` DISABLE KEYS */;
INSERT INTO `temperature_logs` VALUES (1,1,4.00,'2026-03-21 12:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(2,1,3.50,'2026-03-21 11:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(3,1,4.50,'2026-03-21 10:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(4,1,3.80,'2026-03-21 09:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(5,4,-20.00,'2026-03-21 12:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(6,4,-22.00,'2026-03-21 11:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(7,4,-21.50,'2026-03-21 10:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(8,7,22.00,'2026-03-21 12:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(9,7,21.50,'2026-03-21 11:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(10,7,22.50,'2026-03-21 10:00:01',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:01'),(11,2,8.50,'2026-03-21 12:30:02',17,1,'ABOVE_MAX','ALERT: Temperature above maximum threshold!','2026-03-21 13:00:02'),(12,2,7.20,'2026-03-21 12:15:02',17,1,'ABOVE_MAX','ALERT: Temperature above maximum threshold!','2026-03-21 13:00:02'),(13,5,-27.00,'2026-03-21 12:40:02',17,1,'BELOW_MIN','ALERT: Temperature below minimum threshold!','2026-03-21 13:00:02'),(14,8,26.00,'2026-03-21 12:45:02',17,1,'ABOVE_MAX','ALERT: Temperature above maximum threshold!','2026-03-21 13:00:02'),(15,1,4.20,'2026-03-21 07:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(16,1,3.90,'2026-03-21 01:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(17,1,4.10,'2026-03-20 19:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(18,1,3.70,'2026-03-20 13:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(19,4,-21.00,'2026-03-21 07:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(20,4,-20.50,'2026-03-21 01:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(21,4,-22.50,'2026-03-20 19:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(22,7,21.80,'2026-03-21 07:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(23,7,22.20,'2026-03-21 01:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02'),(24,7,21.90,'2026-03-20 19:00:02',17,0,'NORMAL','Regular temperature check','2026-03-21 13:00:02');
/*!40000 ALTER TABLE `temperature_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transfer_items`
--

DROP TABLE IF EXISTS `transfer_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transfer_items` (
  `transfer_item_id` bigint NOT NULL AUTO_INCREMENT,
  `transfer_id` bigint NOT NULL,
  `blood_unit_id` bigint DEFAULT NULL,
  `component_id` bigint DEFAULT NULL,
  `quantity` int NOT NULL,
  `condition_on_receipt` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `notes` text COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`transfer_item_id`),
  KEY `idx_transfer_item_transfer` (`transfer_id`),
  KEY `idx_transfer_item_blood_unit` (`blood_unit_id`),
  KEY `idx_transfer_item_component` (`component_id`),
  KEY `idx_transfer_items_transfer_id` (`transfer_id`),
  KEY `idx_transfer_items_unit_id` (`blood_unit_id`),
  KEY `idx_transfer_items_component_id` (`component_id`),
  CONSTRAINT `fk_transfer_item_blood_unit` FOREIGN KEY (`blood_unit_id`) REFERENCES `blood_units` (`blood_unit_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_transfer_item_component` FOREIGN KEY (`component_id`) REFERENCES `blood_components` (`component_id`) ON DELETE SET NULL,
  CONSTRAINT `fk_transfer_item_transfer` FOREIGN KEY (`transfer_id`) REFERENCES `blood_transfers` (`transfer_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transfer_items`
--

LOCK TABLES `transfer_items` WRITE;
/*!40000 ALTER TABLE `transfer_items` DISABLE KEYS */;
INSERT INTO `transfer_items` VALUES (2,1,NULL,8,1,NULL,'A+ PRBC component'),(6,3,NULL,1,1,'Excellent condition','A- Platelets component'),(7,7,NULL,1,1,NULL,'PRBC component'),(8,11,NULL,1,1,NULL,'PRBC component'),(9,15,NULL,1,1,NULL,'PRBC component');
/*!40000 ALTER TABLE `transfer_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `phone` varchar(255) NOT NULL,
  `roles` enum('ADMIN','BLOOD_BANK','DONOR','HOSPITAL','RECEPTIONIST') DEFAULT NULL,
  `username` varchar(255) NOT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKdu5v5sr43g5bfnji4vb8hg5s3` (`phone`),
  UNIQUE KEY `UKr43af9ap4edm43mmtq01oddj6` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (5,_binary '','rajesh.kumar@bbms.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543212','BLOOD_BANK','rajesh.kumar'),(6,_binary '','sneha.patel@bbms.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543213','RECEPTIONIST','sneha.patel'),(7,_binary '','amit.verma@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543214','DONOR','amit.verma'),(8,_binary '','kavita.singh@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543215','DONOR','kavita.singh'),(9,_binary '','rahul.desai@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543216','DONOR','rahul.desai'),(10,_binary '','anita.joshi@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543217','DONOR','anita.joshi'),(11,_binary '','vikram.mehta@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543218','DONOR','vikram.mehta'),(12,_binary '','pooja.nair@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543219','DONOR','pooja.nair'),(13,_binary '','suresh.reddy@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543220','DONOR','suresh.reddy'),(14,_binary '','deepa.iyer@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543221','DONOR','deepa.iyer'),(15,_binary '','admin@cityhospital.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543222','HOSPITAL','city.hospital'),(16,_binary '','admin@apollohospital.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO','9876543223','HOSPITAL','apollo.hospital'),(17,_binary '','abhijeet.rane@bbms.com','$2a$10$GeWLJQAf/IP8llrY6EqoueGqf/KmjNBmaE/lKfXL.zpx4pX.Np1ty','1234567890','ADMIN','abhijeet.rane'),(24,_binary '','priya.sharma@bbms.com','$2a$10$24eAHfAih4ohIUql0jyTxelTQiLu1nc0MhnXAofX0QuuhVb./eC6C','9876543258','BLOOD_BANK','priya.sharma'),(27,_binary '','city.hospital@test.com','$2a$10$dXJ3SW6G7P2lh8RlXPSPqeuyvy8KJqfsRTvnhXpbBF7zQz1V7L6Oi','9876543210','HOSPITAL','city_hospital'),(28,_binary '','metro.hospital@test.com','$2a$10$dXJ3SW6G7P2lh8RlXPSPqeuyvy8KJqfsRTvnhXpbBF7zQz1V7L6Oi','9876543211','HOSPITAL','metro_hospital'),(30,_binary '','test.user@bbms.com','$2a$10$NkOiFVT2jK9D1Tez0h8/QOIcSZDdP8jPKV4qIhyoK/fYGjhZf6aJu','9999999999','DONOR','test.user');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wastage_records`
--

DROP TABLE IF EXISTS `wastage_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wastage_records` (
  `wastage_id` bigint NOT NULL AUTO_INCREMENT,
  `blood_unit_id` bigint DEFAULT NULL,
  `component_id` bigint DEFAULT NULL,
  `wastage_reason` enum('EXPIRED','CONTAMINATED','DAMAGED','FAILED_TESTING','EQUIPMENT_FAILURE','TEMPERATURE_DEVIATION','OTHER') NOT NULL,
  `wastage_date` date NOT NULL,
  `disposal_method` varchar(100) DEFAULT NULL,
  `disposal_date` date DEFAULT NULL,
  `quantity_ml` int NOT NULL,
  `disposed_by` bigint NOT NULL,
  `cost_value` decimal(10,2) DEFAULT NULL,
  `notes` text,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`wastage_id`),
  KEY `idx_wastage_date` (`wastage_date`),
  KEY `idx_wastage_reason` (`wastage_reason`),
  KEY `idx_blood_unit` (`blood_unit_id`),
  KEY `idx_component` (`component_id`),
  KEY `idx_disposed_by` (`disposed_by`),
  KEY `idx_wastage_records_date` (`wastage_date`),
  KEY `idx_wastage_records_reason` (`wastage_reason`),
  KEY `idx_wastage_records_unit_id` (`blood_unit_id`),
  KEY `idx_wastage_records_component_id` (`component_id`),
  KEY `idx_wastage_records_date_reason` (`wastage_date`,`wastage_reason`),
  KEY `idx_wastage_records_disposed_by` (`disposed_by`),
  CONSTRAINT `wastage_records_ibfk_1` FOREIGN KEY (`blood_unit_id`) REFERENCES `blood_units` (`blood_unit_id`) ON DELETE SET NULL,
  CONSTRAINT `wastage_records_ibfk_2` FOREIGN KEY (`component_id`) REFERENCES `blood_components` (`component_id`) ON DELETE SET NULL,
  CONSTRAINT `wastage_records_ibfk_3` FOREIGN KEY (`disposed_by`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Records of blood wastage and disposal for compliance and analytics';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wastage_records`
--

LOCK TABLES `wastage_records` WRITE;
/*!40000 ALTER TABLE `wastage_records` DISABLE KEYS */;
INSERT INTO `wastage_records` VALUES (26,NULL,11,'EXPIRED','2026-03-18','Incineration','2026-03-19',50,17,250.00,'Component CRYO-2026-001 expired','2026-03-21 08:43:16','2026-03-21 08:43:16'),(27,NULL,2,'EXPIRED','2026-03-18','Incineration','2026-03-19',200,17,300.00,'Component FFP-2026-001 expired','2026-03-21 08:43:16','2026-03-21 08:43:16'),(28,NULL,4,'EXPIRED','2026-03-18','Incineration','2026-03-19',150,17,300.00,'Component FFP-2026-002 expired','2026-03-21 08:43:16','2026-03-21 08:43:16'),(29,NULL,7,'EXPIRED','2026-03-18','Incineration','2026-03-19',200,17,300.00,'Component FFP-2026-003 expired','2026-03-21 08:43:16','2026-03-21 08:43:16'),(30,NULL,9,'EXPIRED','2026-03-18','Incineration','2026-03-19',200,17,300.00,'Component FFP-2026-004 expired','2026-03-21 08:43:16','2026-03-21 08:43:16'),(33,NULL,5,'TEMPERATURE_DEVIATION','2026-03-19','Incineration','2026-03-20',50,17,600.00,'Platelet incubator temperature deviation','2026-03-21 08:43:16','2026-03-21 08:43:16'),(34,NULL,12,'TEMPERATURE_DEVIATION','2026-03-19','Incineration','2026-03-20',50,17,600.00,'Platelet incubator temperature deviation','2026-03-21 08:43:16','2026-03-21 08:43:16'),(36,19,NULL,'DAMAGED','2026-03-06','Incineration','2026-03-07',450,17,500.00,'Blood bag damaged during transport','2026-03-21 08:43:16','2026-03-21 08:43:16'),(37,21,NULL,'FAILED_TESTING','2026-03-14','Incineration','2026-03-15',450,17,500.00,'Positive for infectious disease markers','2026-03-21 08:43:16','2026-03-21 08:43:16'),(38,NULL,2,'EQUIPMENT_FAILURE','2026-03-01','Incineration','2026-03-02',200,17,300.00,'Freezer malfunction - FFP thawed prematurely','2026-03-21 08:43:16','2026-03-21 08:43:16'),(39,NULL,11,'OTHER','2026-02-24','Incineration','2026-02-25',50,17,250.00,'Quality control failure','2026-03-21 08:43:16','2026-03-21 08:43:16'),(40,NULL,1,'EXPIRED','2026-03-21','Incineration','2026-03-22',250,17,400.00,'PRBC component expired','2026-03-21 08:02:13','2026-03-21 08:02:13'),(41,NULL,2,'TEMPERATURE_DEVIATION','2026-03-21','Incineration','2026-03-22',50,17,300.00,'Platelet incubator temperature exceeded limits','2026-03-21 08:02:13','2026-03-21 08:02:13'),(42,NULL,1,'EXPIRED','2026-03-21','Incineration','2026-03-22',250,17,400.00,'PRBC component expired','2026-03-21 08:04:21','2026-03-21 08:04:21'),(43,NULL,2,'TEMPERATURE_DEVIATION','2026-03-21','Incineration','2026-03-22',50,17,300.00,'Platelet incubator temperature exceeded limits','2026-03-21 08:04:21','2026-03-21 08:04:21'),(44,NULL,1,'EXPIRED','2026-03-21','Incineration','2026-03-22',250,17,400.00,'PRBC component expired','2026-03-21 08:05:28','2026-03-21 08:05:28'),(45,NULL,2,'TEMPERATURE_DEVIATION','2026-03-21','Incineration','2026-03-22',50,17,300.00,'Platelet incubator temperature exceeded limits','2026-03-21 08:05:29','2026-03-21 08:05:29');
/*!40000 ALTER TABLE `wastage_records` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-22 11:17:12
