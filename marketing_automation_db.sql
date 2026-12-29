CREATE DATABASE  IF NOT EXISTS `marketing_automation_db` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `marketing_automation_db`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: marketing_automation_db
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `campaign_stats`
--

DROP TABLE IF EXISTS `campaign_stats`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `campaign_stats` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bounce_count` int NOT NULL,
  `bounce_rate` double NOT NULL,
  `click_rate` double NOT NULL,
  `clickeda` int NOT NULL,
  `clickedb` int NOT NULL,
  `clicked_count` int NOT NULL,
  `conversion_rate` double NOT NULL,
  `converted_count` int NOT NULL,
  `open_rate` double NOT NULL,
  `openeda` int NOT NULL,
  `openedb` int NOT NULL,
  `opened_count` int NOT NULL,
  `senta` int NOT NULL,
  `sentb` int NOT NULL,
  `sent_count` int NOT NULL,
  `campaign_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKt2qkdq0g6ckf79y27hoj79jaw` (`campaign_id`),
  CONSTRAINT `FKakkf9ejn81phcfs2xafyfgkxv` FOREIGN KEY (`campaign_id`) REFERENCES `campaigns` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `campaign_stats`
--

LOCK TABLES `campaign_stats` WRITE;
/*!40000 ALTER TABLE `campaign_stats` DISABLE KEYS */;
INSERT INTO `campaign_stats` VALUES (1,18,1.4481094127111827,9.142857142857142,112,0,112,3.2653061224489797,40,28.489795918367346,349,0,349,1225,0,1225,1),(2,25,1.3477088948787062,11.639344262295081,95,118,213,2.240437158469945,41,31.693989071038253,270,310,580,910,920,1830,2),(3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3),(4,30,2.027027027027027,3.793103448275862,55,0,55,0.6206896551724138,9,15.172413793103448,220,0,220,1450,0,1450,4);
/*!40000 ALTER TABLE `campaign_stats` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `campaigns`
--

DROP TABLE IF EXISTS `campaigns`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `campaigns` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `ab_test` bit(1) DEFAULT NULL,
  `content` text,
  `created_at` datetime(6) DEFAULT NULL,
  `created_by` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `scheduled_at` datetime(6) DEFAULT NULL,
  `sent_at` datetime(6) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `subject` varchar(255) DEFAULT NULL,
  `subjectb` varchar(255) DEFAULT NULL,
  `segment_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKppf3l9sowpa5xguqru72ji7m` (`segment_id`),
  CONSTRAINT `FKppf3l9sowpa5xguqru72ji7m` FOREIGN KEY (`segment_id`) REFERENCES `segments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `campaigns`
--

LOCK TABLES `campaigns` WRITE;
/*!40000 ALTER TABLE `campaigns` DISABLE KEYS */;
INSERT INTO `campaigns` VALUES (1,_binary '\0','<h2>Hi {{firstName}},</h2><p>Here are this week\'s top stories.</p>','2026-12-21 11:16:44.766591','admin@marketing.com','Weekly Newsletter #45',NULL,'2026-12-26 11:16:44.766591','COMPLETED','This Week\'s Top Stories',NULL,NULL),(2,_binary '','<h2>Hi {{firstName}},</h2><p>Pro Plan is live with advanced analytics.</p>','2026-12-21 11:16:44.966366','admin@marketing.com','Product Launch - Pro Plan',NULL,'2026-12-28 11:16:44.966366','COMPLETED','Introducing Our New Pro Features','New: Pro Plan is here, {{firstName}}!',2),(3,_binary '\0','<h2>Hi {{firstName}},</h2><p>Enjoy a special holiday discount.</p>','2026-12-21 11:16:45.037323','admin@marketing.com','Holiday Special Offer','2026-12-31 11:16:45.037323',NULL,'SCHEDULED','Exclusive Holiday Discount',NULL,3),(4,_binary '\0','<h2>Hi {{firstName}},</h2><p>Please take our 2 minute survey.</p>','2026-12-21 11:16:45.060308','admin@marketing.com','Customer Feedback Survey',NULL,'2026-12-22 11:16:45.060308','PAUSED','Help Us Improve',NULL,NULL);
/*!40000 ALTER TABLE `campaigns` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contacts`
--

DROP TABLE IF EXISTS `contacts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contacts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `first_name` varchar(255) DEFAULT NULL,
  `last_engaged_at` datetime(6) DEFAULT NULL,
  `last_name` varchar(255) DEFAULT NULL,
  `lead_score` int DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK728mksvqr0n907kujew6p3jc0` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contacts`
--

LOCK TABLES `contacts` WRITE;
/*!40000 ALTER TABLE `contacts` DISABLE KEYS */;
INSERT INTO `contacts` VALUES (1,'Infosys','2026-11-19 11:16:44.140975','aarav.shah@example.com','Aarav','2026-12-29 11:37:25.571015','Shah',100,'9876500001','ENGAGED'),(2,'TCS','2026-12-04 11:16:44.161962','priya.patel@example.com','Priya','2026-12-27 11:16:44.161962','Patel',85,'9876500002','ENGAGED'),(3,'Wipro','2026-10-30 11:16:44.173955','rohan.mehta@example.com','Rohan','2026-12-26 11:16:44.174955','Mehta',81,'9876500003','ENGAGED'),(4,'Zoho','2026-12-14 11:16:44.185948','neha.joshi@example.com','Neha','2026-12-24 11:16:44.186948','Joshi',67,'9876500004','ENGAGED'),(5,'Freshworks','2026-12-19 11:16:44.198940','karan.desai@example.com','Karan','2026-12-20 11:16:44.198940','Desai',58,'9876500005','NEW'),(6,NULL,'2026-12-24 11:16:44.220927','sneha.rao@example.com','Sneha',NULL,'Rao',52,NULL,'NEW'),(7,'L&T','2026-12-26 11:16:44.238917','vikram.singh@example.com','Vikram',NULL,'Singh',44,'9876500007','NEW'),(8,NULL,'2026-12-09 11:16:44.250907','anjali.nair@example.com','Anjali',NULL,'Nair',38,NULL,'NEW'),(9,'Reliance','2026-11-09 11:16:44.261901','manish.gupta@example.com','Manish',NULL,'Gupta',29,'9876500009','NEW'),(10,NULL,'2026-12-27 11:16:44.278890','pooja.verma@example.com','Pooja',NULL,'Verma',21,NULL,'NEW'),(11,'HCL','2026-10-20 11:16:44.307873','deepak.kumar@example.com','Deepak',NULL,'Kumar',12,'9876500011','NEW'),(12,NULL,'2026-09-30 11:16:44.323862','ritu.sharma@example.com','Ritu',NULL,'Sharma',5,NULL,'UNSUBSCRIBED');
/*!40000 ALTER TABLE `contacts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `email_templates`
--

DROP TABLE IF EXISTS `email_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `email_templates` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `body` text,
  `category` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `subject` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `email_templates`
--

LOCK TABLES `email_templates` WRITE;
/*!40000 ALTER TABLE `email_templates` DISABLE KEYS */;
INSERT INTO `email_templates` VALUES (1,'<h2>Hi {{firstName}},</h2><p>Thanks for joining us. We are happy to have {{company}} on board.</p>','Onboarding','2026-12-29 11:16:44.062025','Welcome Email','Welcome to our community, {{firstName}}!'),(2,'<h2>Hi {{firstName}},</h2><p>Welcome to this week\'s newsletter!</p><p><b>Featured:</b> our new platform update with AI recommendations.</p><p><b>Offer:</b> use code WEEKLY45 for 20% off all Pro plans.</p>','Newsletter','2026-12-29 11:16:44.086008','Weekly Newsletter','This Week\'s Top Stories'),(3,'<h2>Hi {{firstName}},</h2><p>The wait is over. Pro Plan is live with advanced analytics and automation.</p>','Promotion','2026-12-29 11:16:44.096004','Product Launch','Introducing Our New Pro Features'),(4,'<h2>Season\'s greetings, {{firstName}}!</h2><p>Get a special holiday discount, valid this week only.</p>','Promotion','2026-12-29 11:16:44.106996','Holiday Offer','Exclusive Holiday Discount'),(5,'<h2>Hi {{firstName}},</h2><p>Join our free live webinar on marketing automation. Seats are limited.</p>','Event','2026-12-29 11:16:44.127984','Webinar Invitation','Join Our Free Webinar');
/*!40000 ALTER TABLE `email_templates` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lead_scoring_rules`
--

DROP TABLE IF EXISTS `lead_scoring_rules`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lead_scoring_rules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `rule_condition` varchar(255) DEFAULT NULL,
  `score_value` int DEFAULT NULL,
  `weight` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lead_scoring_rules`
--

LOCK TABLES `lead_scoring_rules` WRITE;
/*!40000 ALTER TABLE `lead_scoring_rules` DISABLE KEYS */;
INSERT INTO `lead_scoring_rules` VALUES (1,'2026-12-29 11:16:43.847120','EMAIL_OPENED',5,1),(2,'2026-12-29 11:16:43.892093','EMAIL_CLICKED',10,1),(3,'2026-12-29 11:16:43.919077','PAGE_VISIT',8,1),(4,'2026-12-29 11:16:44.000063','FORM_SUBMIT',25,1),(5,'2026-12-29 11:16:44.018051','PROFILE_COMPANY',10,1),(6,'2026-12-29 11:16:44.031043','PROFILE_PHONE',5,1),(7,'2026-12-29 11:16:44.048033','UNSUBSCRIBED',-30,1);
/*!40000 ALTER TABLE `lead_scoring_rules` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `segment_members`
--

DROP TABLE IF EXISTS `segment_members`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `segment_members` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `added_at` datetime(6) DEFAULT NULL,
  `contact_id` bigint DEFAULT NULL,
  `segment_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKoxndjwvlie1u7edmy4t4rcmaa` (`contact_id`),
  KEY `FK795fdxxrniaoa1cugp7kjyuq9` (`segment_id`),
  CONSTRAINT `FK795fdxxrniaoa1cugp7kjyuq9` FOREIGN KEY (`segment_id`) REFERENCES `segments` (`id`),
  CONSTRAINT `FKoxndjwvlie1u7edmy4t4rcmaa` FOREIGN KEY (`contact_id`) REFERENCES `contacts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `segment_members`
--

LOCK TABLES `segment_members` WRITE;
/*!40000 ALTER TABLE `segment_members` DISABLE KEYS */;
INSERT INTO `segment_members` VALUES (1,'2026-12-29 11:16:44.458780',1,1),(2,'2026-12-29 11:16:44.465778',2,1),(3,'2026-12-29 11:16:44.472773',3,1),(4,'2026-12-29 11:16:44.524739',1,2),(5,'2026-12-29 11:16:44.530737',2,2),(6,'2026-12-29 11:16:44.534734',3,2),(7,'2026-12-29 11:16:44.539732',4,2),(8,'2026-12-29 11:16:44.544727',5,2),(9,'2026-12-29 11:16:44.549724',7,2),(10,'2026-12-29 11:16:44.554721',9,2),(11,'2026-12-29 11:16:44.558717',11,2),(12,'2026-12-29 11:16:44.612684',2,3),(13,'2026-12-29 11:16:44.616682',4,3),(14,'2026-12-29 11:16:44.621681',5,3),(15,'2026-12-29 11:16:44.625676',6,3),(16,'2026-12-29 11:16:44.629674',7,3),(17,'2026-12-29 11:16:44.633672',8,3),(18,'2026-12-29 11:16:44.637670',10,3),(19,'2026-12-29 11:16:44.679643',1,4),(20,'2026-12-29 11:16:44.684641',2,4),(21,'2026-12-29 11:16:44.687638',3,4),(22,'2026-12-29 11:16:44.691637',4,4);
/*!40000 ALTER TABLE `segment_members` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `segments`
--

DROP TABLE IF EXISTS `segments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `segments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `criteria` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `segments`
--

LOCK TABLES `segments` WRITE;
/*!40000 ALTER TABLE `segments` DISABLE KEYS */;
INSERT INTO `segments` VALUES (1,'2026-12-29 11:16:44.344849','SCORE_GE:80','Score 80 or more','Hot Leads'),(2,'2026-12-29 11:16:44.491761','HAS_COMPANY','Contacts that have a company','Enterprise'),(3,'2026-12-29 11:16:44.568713','NEW_DAYS:30','Joined in the last 30 days','New Subscribers'),(4,'2026-12-29 11:16:44.651661','ENGAGED_DAYS:7','Active in the last 7 days','Engaged This Week');
/*!40000 ALTER TABLE `segments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tracking_events`
--

DROP TABLE IF EXISTS `tracking_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tracking_events` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `campaign_id` bigint DEFAULT NULL,
  `event_time` datetime(6) DEFAULT NULL,
  `event_type` varchar(255) DEFAULT NULL,
  `metadata` varchar(500) DEFAULT NULL,
  `contact_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKbojtq9o0a2tec76ovv2k70jv6` (`contact_id`),
  CONSTRAINT `FKbojtq9o0a2tec76ovv2k70jv6` FOREIGN KEY (`contact_id`) REFERENCES `contacts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tracking_events`
--

LOCK TABLES `tracking_events` WRITE;
/*!40000 ALTER TABLE `tracking_events` DISABLE KEYS */;
INSERT INTO `tracking_events` VALUES (1,2,'2026-12-28 11:16:45.193228','EMAIL_OPENED','variant:B',1),(2,2,'2026-12-28 11:16:45.219212','EMAIL_CLICKED','variant:B',1),(3,NULL,'2026-12-27 11:16:45.245194','PAGE_VISIT','pricing page',2),(4,2,'2026-12-26 11:16:45.260189','FORM_SUBMIT','variant:A',3),(5,1,'2026-12-24 11:16:45.276177','EMAIL_OPENED','variant:A',4),(6,NULL,'2026-12-29 11:37:25.531040','PAGE_VISIT','manual',1);
/*!40000 ALTER TABLE `tracking_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'2026-12-29 11:16:42.311049','admin@marketing.com','Admin','$2a$10$0Bz9K0h3dZWDN3XyoUCzJO0PMTTQl./Tldk.ECV0.BS35pBxWEroq','ADMIN'),(2,'2026-12-29 11:16:43.414369','marketing@marketing.com','Marketing Manager','$2a$10$Khwn//4kDyaegNKuzydReuhdDxs809uNTfVT9ifIHD1uTs6kIfMha','MARKETING'),(3,'2026-12-29 11:16:43.792134','user@marketing.com','Viewer','$2a$10$3SSf.AAlYrmIHgLjZWmAj./YSfb6LfDWLxXSFRi1OemEwNI6gRxGO','USER'),(4,'2026-12-29 11:32:05.119765','nikul@gmail.com','np','$2a$10$z7Z3euuxNCIGThtDqbDV7.0/z/WruBZU4ikDR47gbNjJZQMPw5HlG','MARKETING');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `workflows`
--

DROP TABLE IF EXISTS `workflows`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `workflows` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` varchar(255) DEFAULT NULL,
  `action_value` varchar(255) DEFAULT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `trigger_event` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `workflows`
--

LOCK TABLES `workflows` WRITE;
/*!40000 ALTER TABLE `workflows` DISABLE KEYS */;
INSERT INTO `workflows` VALUES (1,'SEND_EMAIL','1',_binary '','2026-12-29 11:16:44.703631','Welcome email for new contacts','CONTACT_CREATED'),(2,'ADD_TO_SEGMENT','1',_binary '','2026-12-29 11:16:44.723617','Move to Hot Leads when score reaches 80','BECAME_HOT'),(3,'ADD_SCORE','5',_binary '','2026-12-29 11:16:44.734610','Click bonus','EMAIL_CLICKED'),(4,'SET_STATUS','ENGAGED',_binary '','2026-12-29 11:16:44.752601','Mark engaged after open','EMAIL_OPENED');
/*!40000 ALTER TABLE `workflows` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-29 12:10:06
