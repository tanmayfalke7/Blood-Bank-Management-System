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
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-22 11:19:04
