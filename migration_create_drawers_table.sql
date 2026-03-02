-- Migration: Create drawers table for physical drawer management
-- Date: 2026-01-26
-- Description: Creates table to manage physical drawer hardware (code, name, location, etc.)

-- Create drawers table
CREATE TABLE IF NOT EXISTS `drawers` (
  `id` int NOT NULL AUTO_INCREMENT,
  `code` varchar(50) NOT NULL,
  `name` varchar(100) NOT NULL,
  `location` varchar(100) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_drawer_code` (`code`),
  KEY `idx_drawer_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Optional: Add drawer_id to cash_drawers table to link sessions to physical drawers
-- Uncomment the following if you want to link cash drawer sessions to physical drawers
/*
ALTER TABLE `cash_drawers`
ADD COLUMN `drawer_id` int DEFAULT NULL AFTER `user_id`,
ADD KEY `fk_cash_drawer_drawer` (`drawer_id`),
ADD CONSTRAINT `fk_cash_drawer_drawer` FOREIGN KEY (`drawer_id`) REFERENCES `drawers` (`id`);
*/

