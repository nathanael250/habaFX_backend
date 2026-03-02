-- phpMyAdmin SQL Dump
-- version 5.1.1deb5ubuntu1
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Feb 06, 2026 at 03:03 AM
-- Server version: 8.0.43-0ubuntu0.22.04.2
-- PHP Version: 8.1.2-1ubuntu2.22

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `haba_fx_bm`
--

-- --------------------------------------------------------

--
-- Table structure for table `accounting_periods`
--

CREATE TABLE `accounting_periods` (
  `id` int NOT NULL,
  `period` varchar(7) NOT NULL,
  `status` enum('open','locked') NOT NULL DEFAULT 'open',
  `locked_by` int DEFAULT NULL,
  `locked_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Table structure for table `accounts`
--

CREATE TABLE `accounts` (
  `id` int NOT NULL,
  `code` varchar(20) NOT NULL,
  `name` varchar(120) NOT NULL,
  `category` enum('asset','liability','equity','income','expense') NOT NULL,
  `parent_id` int DEFAULT NULL,
  `currency_id` int DEFAULT NULL,
  `is_postable` tinyint(1) NOT NULL DEFAULT '1',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `accounts`
--

INSERT INTO `accounts` (`id`, `code`, `name`, `category`, `parent_id`, `currency_id`, `is_postable`, `is_active`, `created_at`, `updated_at`) VALUES
(34, '1000', 'Cash on Hand', 'asset', NULL, 1, 0, 1, '2026-01-22 13:34:14', '2026-01-22 13:34:14'),
(35, '1100', 'Bank Accounts', 'asset', NULL, 1, 0, 1, '2026-01-22 13:34:14', '2026-01-22 13:34:14'),
(47, '1010', 'Cash - RWF', 'asset', 34, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(48, '1020', 'Cash - EUR', 'asset', 34, 2, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(49, '1030', 'Cash - KES', 'asset', 34, 3, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(50, '1040', 'Cash - GBP', 'asset', 34, 4, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(51, '1050', 'Cash - CAD', 'asset', 34, 5, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(52, '1060', 'Cash - USD', 'asset', 34, 6, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(53, '1110', 'Bank - Local', 'asset', 35, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(54, '1120', 'Bank - Foreign', 'asset', 35, NULL, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(62, '1200', 'Accounts Receivable', 'asset', NULL, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(63, '2000', 'Accounts Payable', 'liability', NULL, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(64, '2100', 'Taxes Payable', 'liability', NULL, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(65, '2200', 'Other Liabilities', 'liability', NULL, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(66, '3000', 'Owner\'s Capital', 'equity', NULL, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(67, '3100', 'Retained Earnings', 'equity', NULL, 1, 1, 1, '2026-01-22 13:36:28', '2026-01-22 13:36:28'),
(68, '4000', 'Currency Exchange Income', 'income', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(69, '4100', 'Service Fees Income', 'income', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(70, '5000', 'Rent Expense', 'expense', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(71, '5100', 'Utilities Expense', 'expense', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(72, '5200', 'Salaries Expense', 'expense', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(73, '5300', 'Insurance Expense', 'expense', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(74, '5400', 'Transport Expense', 'expense', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(75, '5500', 'Miscellaneous Expense', 'expense', NULL, 1, 1, 1, '2026-01-22 13:36:29', '2026-01-22 13:36:29'),
(76, '1300', 'Vault / Safe', 'asset', NULL, NULL, 0, 1, '2026-01-26 08:09:54', '2026-01-26 08:09:54'),
(83, '1310', 'Vault - RWF', 'asset', 76, 1, 1, 1, '2026-01-26 08:11:11', '2026-02-06 00:35:05'),
(84, '1320', 'Vault - EUR', 'asset', 76, 2, 1, 1, '2026-01-26 08:11:11', '2026-01-26 08:11:11'),
(85, '1330', 'Vault - KES', 'asset', 76, 3, 1, 1, '2026-01-26 08:11:11', '2026-01-26 08:11:11'),
(86, '1340', 'Vault - GBP', 'asset', 76, 4, 1, 1, '2026-01-26 08:11:11', '2026-01-26 08:11:11'),
(87, '1350', 'Vault - CAD', 'asset', 76, 5, 1, 1, '2026-01-26 08:11:11', '2026-01-26 08:11:11'),
(88, '1360', 'Vault - USD', 'asset', 76, 6, 1, 1, '2026-01-26 08:11:11', '2026-02-06 00:35:05');

-- --------------------------------------------------------

--
-- Table structure for table `bank_accounts`
--

CREATE TABLE `bank_accounts` (
  `id` int NOT NULL,
  `account_id` int NOT NULL,
  `bank_name` varchar(100) NOT NULL,
  `branch` varchar(100) DEFAULT NULL,
  `account_number` varchar(50) NOT NULL,
  `account_type` enum('checking','savings','current') NOT NULL DEFAULT 'checking',
  `currency_id` int NOT NULL,
  `opening_balance` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `current_balance` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `status` enum('active','inactive','closed') NOT NULL DEFAULT 'active',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `bank_accounts`
--

INSERT INTO `bank_accounts` (`id`, `account_id`, `bank_name`, `branch`, `account_number`, `account_type`, `currency_id`, `opening_balance`, `current_balance`, `status`, `created_at`, `updated_at`) VALUES
(1, 35, 'Bank of Kigali', 'Kigali Main Branch', 'BK-123456789', 'checking', 1, '5000000.000000', '5500000.000000', 'active', '2026-01-22 17:53:21', '2026-01-22 17:58:52'),
(2, 53, 'Equity', 'Kigali', '124235674534', 'current', 1, '1000000.000000', '1000000.000000', 'active', '2026-01-26 20:24:42', '2026-01-26 20:24:42'),
(3, 53, 'Cogebacnk', '', '90089345023897450', 'savings', 1, '1000000.000000', '1000000.000000', 'active', '2026-01-27 12:38:16', '2026-01-27 12:38:16');

-- --------------------------------------------------------

--
-- Table structure for table `bank_transactions`
--

CREATE TABLE `bank_transactions` (
  `id` int NOT NULL,
  `bank_account_id` int NOT NULL,
  `transaction_type` enum('deposit','withdrawal','transfer','fee','interest') NOT NULL,
  `amount` decimal(24,6) NOT NULL,
  `currency_id` int NOT NULL,
  `description` text,
  `reference_number` varchar(100) DEFAULT NULL,
  `transaction_date` date NOT NULL,
  `entry_id` int DEFAULT NULL,
  `related_bank_account_id` int DEFAULT NULL,
  `created_by` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `bank_transactions`
--

INSERT INTO `bank_transactions` (`id`, `bank_account_id`, `transaction_type`, `amount`, `currency_id`, `description`, `reference_number`, `transaction_date`, `entry_id`, `related_bank_account_id`, `created_by`, `created_at`) VALUES
(1, 1, 'deposit', '1000000.000000', 1, 'Cash deposit', 'DEP-001', '2026-01-22', 8, NULL, 1, '2026-01-22 17:54:22'),
(2, 1, 'withdrawal', '500000.000000', 1, 'Cash withdrawal', 'WD-001', '2026-01-22', 9, NULL, 1, '2026-01-22 17:58:52');

-- --------------------------------------------------------

--
-- Table structure for table `cash_drawers`
--

CREATE TABLE `cash_drawers` (
  `id` int NOT NULL,
  `user_id` int NOT NULL,
  `drawer_id` int DEFAULT NULL,
  `status` enum('open','closed','pending_approval') NOT NULL DEFAULT 'closed',
  `opened_at` timestamp NULL DEFAULT NULL,
  `closed_at` timestamp NULL DEFAULT NULL,
  `business_date` date NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `cash_drawers`
--

INSERT INTO `cash_drawers` (`id`, `user_id`, `drawer_id`, `status`, `opened_at`, `closed_at`, `business_date`, `created_at`, `updated_at`) VALUES
(1, 1, NULL, 'closed', '2026-01-22 11:04:58', '2026-01-22 17:04:44', '2026-01-22', '2026-01-22 11:04:58', '2026-01-26 07:34:02'),
(2, 1, NULL, 'closed', '2026-01-22 11:53:06', '2026-01-26 00:23:40', '2026-01-22', '2026-01-22 11:53:06', '2026-01-26 07:34:02'),
(3, 2, NULL, 'closed', '2026-01-26 07:07:30', '2026-01-26 07:33:18', '2026-01-26', '2026-01-26 07:07:30', '2026-01-26 07:33:18'),
(4, 2, NULL, 'pending_approval', '2026-01-26 07:36:26', NULL, '2026-01-26', '2026-01-26 07:36:26', '2026-01-27 05:58:54'),
(5, 3, NULL, 'pending_approval', '2026-01-27 10:44:09', NULL, '2026-01-27', '2026-01-27 10:44:09', '2026-01-27 11:29:03'),
(6, 2, NULL, 'pending_approval', '2026-01-27 11:30:20', NULL, '2026-01-27', '2026-01-27 11:30:20', '2026-01-27 11:47:43'),
(7, 1, NULL, 'closed', '2026-01-27 12:48:33', '2026-02-05 22:12:10', '2026-01-27', '2026-01-27 12:48:33', '2026-02-05 22:12:10');

-- --------------------------------------------------------

--
-- Table structure for table `cash_drawer_currencies`
--

CREATE TABLE `cash_drawer_currencies` (
  `id` int NOT NULL,
  `drawer_id` int NOT NULL,
  `currency_id` int NOT NULL,
  `opening_balance` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `current_balance` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `closing_balance` decimal(24,6) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `cash_drawer_currencies`
--

INSERT INTO `cash_drawer_currencies` (`id`, `drawer_id`, `currency_id`, `opening_balance`, `current_balance`, `closing_balance`, `created_at`, `updated_at`) VALUES
(1, 1, 2, '1000000.000000', '1000000.000000', '250000.000000', '2026-01-22 11:04:58', '2026-01-22 17:04:44'),
(2, 2, 1, '1000000.000000', '1245000.000000', '1245000.000000', '2026-01-22 11:53:06', '2026-01-26 00:23:40'),
(3, 3, 1, '500000.000000', '500000.000000', '500000.000000', '2026-01-26 07:07:30', '2026-01-26 07:33:18'),
(4, 3, 2, '0.000000', '0.000000', '0.000000', '2026-01-26 07:07:30', '2026-01-26 07:33:18'),
(5, 3, 3, '0.000000', '0.000000', '0.000000', '2026-01-26 07:07:30', '2026-01-26 07:33:18'),
(6, 3, 4, '0.000000', '0.000000', '0.000000', '2026-01-26 07:07:30', '2026-01-26 07:33:18'),
(7, 3, 5, '0.000000', '0.000000', '0.000000', '2026-01-26 07:07:30', '2026-01-26 07:33:18'),
(8, 3, 6, '0.000000', '0.000000', '0.000000', '2026-01-26 07:07:30', '2026-01-26 07:33:18'),
(9, 4, 1, '500000.000000', '750000.000000', '750000.000000', '2026-01-26 07:36:26', '2026-01-27 05:58:54'),
(10, 4, 2, '0.000000', '0.000000', '0.000000', '2026-01-26 07:36:26', '2026-01-27 05:58:54'),
(11, 4, 3, '0.000000', '0.000000', '0.000000', '2026-01-26 07:36:26', '2026-01-27 05:58:54'),
(12, 4, 4, '0.000000', '0.000000', '0.000000', '2026-01-26 07:36:26', '2026-01-27 05:58:54'),
(13, 4, 5, '0.000000', '0.000000', '0.000000', '2026-01-26 07:36:26', '2026-01-27 05:58:54'),
(14, 4, 6, '0.000000', '0.000000', '0.000000', '2026-01-26 07:36:26', '2026-01-27 05:58:54'),
(15, 5, 1, '249999.980000', '125.480000', '125.480000', '2026-01-27 10:44:09', '2026-01-27 11:29:03'),
(16, 5, 2, '0.000000', '0.000000', '0.000000', '2026-01-27 10:44:09', '2026-01-27 11:29:03'),
(17, 5, 3, '0.000000', '0.000000', '0.000000', '2026-01-27 10:44:09', '2026-01-27 11:29:03'),
(18, 5, 4, '0.000000', '0.000000', '0.000000', '2026-01-27 10:44:09', '2026-01-27 11:29:03'),
(19, 5, 5, '0.000000', '0.000000', '0.000000', '2026-01-27 10:44:09', '2026-01-27 11:29:03'),
(20, 5, 6, '0.000000', '0.000000', '0.000000', '2026-01-27 10:44:09', '2026-01-27 11:29:03'),
(21, 6, 1, '500000.000000', '175475.000000', '175475.000000', '2026-01-27 11:30:20', '2026-01-27 11:47:43'),
(22, 6, 2, '0.000000', '27.010000', '27.010000', '2026-01-27 11:30:20', '2026-01-27 11:47:43'),
(23, 6, 3, '0.000000', '0.000000', '0.000000', '2026-01-27 11:30:20', '2026-01-27 11:47:43'),
(24, 6, 4, '0.000000', '0.000000', '0.000000', '2026-01-27 11:30:20', '2026-01-27 11:47:43'),
(25, 6, 5, '0.000000', '0.000000', '0.000000', '2026-01-27 11:30:20', '2026-01-27 11:47:43'),
(26, 6, 6, '0.000000', '0.000000', '0.000000', '2026-01-27 11:30:20', '2026-01-27 11:47:43'),
(27, 7, 1, '500000.000000', '500000.000000', '500000.000000', '2026-01-27 12:48:33', '2026-02-05 22:12:10'),
(28, 7, 2, '0.000000', '0.000000', '0.000000', '2026-01-27 12:48:33', '2026-02-05 22:12:10'),
(29, 7, 3, '0.000000', '0.000000', '0.000000', '2026-01-27 12:48:33', '2026-02-05 22:12:10'),
(30, 7, 4, '0.000000', '0.000000', '0.000000', '2026-01-27 12:48:33', '2026-02-05 22:12:10'),
(31, 7, 5, '0.000000', '0.000000', '0.000000', '2026-01-27 12:48:33', '2026-02-05 22:12:10'),
(32, 7, 6, '0.000000', '0.000000', '0.000000', '2026-01-27 12:48:33', '2026-02-05 22:12:10');

-- --------------------------------------------------------

--
-- Table structure for table `cash_movements`
--

CREATE TABLE `cash_movements` (
  `id` int NOT NULL,
  `drawer_id` int NOT NULL,
  `movement_type` enum('transaction','float_in','float_out','adjustment','transfer_in','transfer_out','expense','ar','ap') NOT NULL,
  `reference_type` varchar(30) NOT NULL,
  `reference_id` int DEFAULT NULL,
  `amount` decimal(24,6) NOT NULL,
  `note` varchar(255) DEFAULT NULL,
  `created_by` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `cash_movements`
--

INSERT INTO `cash_movements` (`id`, `drawer_id`, `movement_type`, `reference_type`, `reference_id`, `amount`, `note`, `created_by`, `created_at`) VALUES
(2, 2, 'transaction', 'FX_TRANSACTION', 2, '-250000.000000', 'FX BUY transaction', 1, '2026-01-22 11:53:14'),
(3, 2, 'transaction', 'FX_TRANSACTION', 3, '122500.000000', 'FX SELL transaction', 1, '2026-01-22 12:00:24'),
(4, 1, 'transaction', 'FX_TRANSACTION', 4, '-250000.000000', 'FX BUY transaction', 1, '2026-01-22 17:00:17'),
(5, 1, 'transaction', 'FX_TRANSACTION', 5, '-250000.000000', 'FX BUY transaction', 1, '2026-01-22 17:00:48'),
(6, 1, 'transaction', 'FX_TRANSACTION', 6, '-250000.000000', 'FX BUY transaction', 1, '2026-01-22 17:01:01'),
(7, 2, 'transaction', 'FX_TRANSACTION', 7, '-500000.000000', 'FX BUY transaction - Paid: 500000.000000', 1, '2026-01-23 02:04:48'),
(8, 2, 'expense', 'EXPENSE', 1, '-10000.000000', 'Expense: This expense if for office utility', 1, '2026-01-23 09:24:18'),
(9, 2, 'transaction', 'FX_TRANSACTION', 8, '245000.000000', 'FX SELL transaction - Paid: 245000.000000', 1, '2026-01-26 00:08:01'),
(10, 4, 'transaction', 'FX_TRANSACTION', 9, '250000.000000', 'FX SELL transaction - Paid: 250000.000000', 2, '2026-01-27 05:30:43'),
(11, 5, 'transaction', 'FX_TRANSACTION', 10, '-249874.500000', 'FX BUY transaction - Paid: 249874.500000', 3, '2026-01-27 11:10:36'),
(12, 6, 'transaction', 'FX_TRANSACTION', 11, '-255000.000000', 'FX BUY transaction - Paid: 255000.000000', 2, '2026-01-27 11:35:14'),
(13, 6, 'transaction', 'FX_TRANSACTION', 12, '102000.000000', 'FX BUY - RWF OUT: 102000', 2, '2026-01-27 11:36:49'),
(14, 6, 'transaction', 'FX_TRANSACTION', 12, '40.000000', 'FX BUY - EUR IN: 40.00', 2, '2026-01-27 11:36:49'),
(15, 6, 'transaction', 'FX_TRANSACTION', 13, '24975.000000', 'FX SELL - RWF IN: 24975', 2, '2026-01-27 11:37:49'),
(16, 6, 'transaction', 'FX_TRANSACTION', 13, '9.990000', 'FX SELL - EUR OUT: 9.99', 2, '2026-01-27 11:37:49'),
(17, 6, 'transaction', 'FX_TRANSACTION', 14, '7500.000000', 'FX SELL - RWF IN: 7500', 2, '2026-01-27 11:46:28'),
(18, 6, 'transaction', 'FX_TRANSACTION', 14, '3.000000', 'FX SELL - EUR OUT: 3.00', 2, '2026-01-27 11:46:28');

-- --------------------------------------------------------

--
-- Table structure for table `clients`
--

CREATE TABLE `clients` (
  `id` int NOT NULL,
  `full_name` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `id_type` enum('passport','national_id','driver_license','other') CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `id_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phone` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `nationality` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `credit_allowed` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'Whether this client is allowed to make credit purchases',
  `credit_limit` decimal(24,6) DEFAULT NULL COMMENT 'Maximum outstanding balance allowed for this client',
  `payment_terms_days` int DEFAULT NULL COMMENT 'Default payment terms in days for credit transactions',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `clients`
--

INSERT INTO `clients` (`id`, `full_name`, `id_type`, `id_number`, `phone`, `nationality`, `credit_allowed`, `credit_limit`, `payment_terms_days`, `created_at`, `updated_at`) VALUES
(9, 'Ahmed Hassan', 'passport', 'AB123456', '+255123456789', 'Tanzania', 0, NULL, NULL, '2026-01-22 11:53:14', '2026-01-22 11:53:14'),
(10, 'Niyo Mugabo', 'passport', 'PASS456', NULL, NULL, 0, NULL, NULL, '2026-01-22 12:00:24', '2026-01-25 21:57:55'),
(11, 'Ahmed Hassan', 'passport', 'AB1238456', '+255123456789', 'Tanzania', 0, NULL, NULL, '2026-01-22 17:01:01', '2026-01-22 17:01:01'),
(12, 'NIYOGUSHIMWA Nathanael', 'national_id', '11998293828372323', '+250781796824', 'Rwanda', 0, NULL, NULL, '2026-01-23 02:04:38', '2026-01-23 02:04:38'),
(13, 'MUGABO Jean', 'national_id', '23243234123412341', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-26 00:07:58', '2026-01-26 00:07:58'),
(14, 'Niyo john', 'national_id', '1209389238923', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-26 00:24:59', '2026-01-26 00:24:59'),
(15, 'MUGABO Jean', 'national_id', '123982398797823', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 05:28:09', '2026-01-27 05:28:09'),
(16, 'MUGABO Jules', 'national_id', '23182768769623', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 05:30:38', '2026-01-27 05:30:38'),
(17, 'MUNEZA Aime', 'national_id', '12', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 05:47:35', '2026-01-27 05:47:35'),
(18, 'NIYO Mugenda', 'national_id', '123', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 11:09:31', '2026-01-27 11:09:31'),
(19, 'NIYO Nathanael', 'national_id', '12928293823', '07816796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 11:35:07', '2026-01-27 11:35:07'),
(20, 'John Tende', 'national_id', '1209282323', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 11:36:46', '2026-01-27 11:36:46'),
(21, 'John Nini', 'driver_license', '12090327832', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 11:37:47', '2026-01-27 11:37:47'),
(22, 'Jean Jaques', 'national_id', '129002802323', '0781796824', 'Rwanda', 0, NULL, NULL, '2026-01-27 11:46:27', '2026-01-27 11:46:27');

-- --------------------------------------------------------

--
-- Table structure for table `creditors`
--

CREATE TABLE `creditors` (
  `id` int NOT NULL,
  `name` varchar(150) NOT NULL,
  `contact_info` varchar(255) DEFAULT NULL,
  `amount` decimal(24,6) NOT NULL,
  `currency_id` int NOT NULL,
  `account_id` int DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `description` text,
  `status` enum('unpaid','paid','partial') NOT NULL DEFAULT 'unpaid',
  `entry_id` int DEFAULT NULL,
  `payment_entry_id` int DEFAULT NULL,
  `due_date` date DEFAULT NULL,
  `paid_amount` decimal(24,6) DEFAULT '0.000000',
  `created_by` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `creditors`
--

INSERT INTO `creditors` (`id`, `name`, `contact_info`, `amount`, `currency_id`, `account_id`, `reason`, `description`, `status`, `entry_id`, `payment_entry_id`, `due_date`, `paid_amount`, `created_by`, `created_at`, `updated_at`) VALUES
(1, 'NIYOGUSHIMWA Nathanael', '0781796824', '1000000.000000', 1, NULL, 'Purchase invoice', 'This is the record', 'paid', NULL, NULL, '2026-01-31', '1000000.000000', 1, '2026-01-27 13:31:07', '2026-01-27 13:44:09'),
(2, 'sdfgdf', 'werewrtewrt', '200000.000000', 1, NULL, 'assafdasfsaf', 'asf', 'paid', NULL, NULL, '2026-01-31', '200000.000000', 1, '2026-01-27 14:23:03', '2026-01-27 14:36:56');

-- --------------------------------------------------------

--
-- Table structure for table `currencies`
--

CREATE TABLE `currencies` (
  `id` int NOT NULL,
  `code` varchar(3) NOT NULL,
  `name` varchar(50) NOT NULL,
  `is_local` tinyint(1) NOT NULL DEFAULT '0',
  `decimals` int DEFAULT NULL,
  `status` enum('active','inactive') NOT NULL DEFAULT 'active',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `currencies`
--

INSERT INTO `currencies` (`id`, `code`, `name`, `is_local`, `decimals`, `status`, `created_at`, `updated_at`) VALUES
(1, 'RWF', 'Rwandan Franc', 1, 0, 'active', '2026-01-22 10:23:52', '2026-01-22 13:28:13'),
(2, 'EUR', 'Euro', 0, 2, 'active', '2026-01-22 10:23:11', '2026-01-22 10:23:11'),
(3, 'KES', 'Kenyan Shilling', 0, 2, 'active', '2026-01-22 10:23:22', '2026-01-22 10:23:22'),
(4, 'GBP', 'British Pound', 0, 2, 'active', '2026-01-22 10:23:34', '2026-01-22 10:23:34'),
(5, 'CAD', 'Canadian Dollar', 0, 2, 'active', '2026-01-22 10:23:44', '2026-01-22 10:23:44'),
(6, 'USD', 'US Dollar', 0, 2, 'active', '2026-01-22 09:52:49', '2026-01-22 13:28:13');

-- --------------------------------------------------------

--
-- Table structure for table `day_close`
--

CREATE TABLE `day_close` (
  `id` int NOT NULL,
  `close_date` date NOT NULL,
  `closed_by` int NOT NULL,
  `status` enum('open','closed','locked') NOT NULL DEFAULT 'open',
  `total_cash_expected` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `total_cash_actual` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `total_variance` decimal(24,6) GENERATED ALWAYS AS ((`total_cash_actual` - `total_cash_expected`)) STORED,
  `total_transactions` int DEFAULT '0',
  `total_buy_amount` decimal(24,6) DEFAULT '0.000000',
  `total_sell_amount` decimal(24,6) DEFAULT '0.000000',
  `total_profit` decimal(24,6) DEFAULT '0.000000',
  `notes` text,
  `closed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `day_close`
--

INSERT INTO `day_close` (`id`, `close_date`, `closed_by`, `status`, `total_cash_expected`, `total_cash_actual`, `total_transactions`, `total_buy_amount`, `total_sell_amount`, `total_profit`, `notes`, `closed_at`, `created_at`, `updated_at`) VALUES
(1, '2026-01-22', 1, 'closed', '872500.000000', '872500.000000', 5, '1000000.000000', '122500.000000', '-877500.000000', 'Day closing completed successfully', '2026-01-22 18:08:46', '2026-01-22 18:00:26', '2026-01-22 18:08:46');

-- --------------------------------------------------------

--
-- Table structure for table `day_close_drawers`
--

CREATE TABLE `day_close_drawers` (
  `id` int NOT NULL,
  `day_close_id` int NOT NULL,
  `drawer_id` int NOT NULL,
  `opening_balance` decimal(24,6) NOT NULL,
  `system_balance` decimal(24,6) NOT NULL,
  `physical_count` decimal(24,6) DEFAULT NULL,
  `variance` decimal(24,6) GENERATED ALWAYS AS ((coalesce(`physical_count`,`system_balance`) - `system_balance`)) STORED,
  `notes` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `day_close_drawers`
--

INSERT INTO `day_close_drawers` (`id`, `day_close_id`, `drawer_id`, `opening_balance`, `system_balance`, `physical_count`, `notes`, `created_at`) VALUES
(1, 1, 2, '1000000.000000', '872500.000000', '872500.000000', 'Physical count completed', '2026-01-22 18:00:26');

-- --------------------------------------------------------

--
-- Table structure for table `day_currency_inventory`
--

CREATE TABLE `day_currency_inventory` (
  `id` int NOT NULL,
  `day_close_id` int NOT NULL,
  `currency_id` int NOT NULL,
  `opening_balance` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `bought` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `sold` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `system_closing` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `actual_closing` decimal(24,6) DEFAULT NULL,
  `variance` decimal(24,6) GENERATED ALWAYS AS ((coalesce(`actual_closing`,0) - `system_closing`)) STORED,
  `notes` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `day_currency_inventory`
--

INSERT INTO `day_currency_inventory` (`id`, `day_close_id`, `currency_id`, `opening_balance`, `bought`, `sold`, `system_closing`, `actual_closing`, `notes`, `created_at`) VALUES
(1, 1, 1, '0.000000', '300.000000', '0.000000', '300.000000', '12005000.000000', 'Physical count completed', '2026-01-22 18:00:26'),
(2, 1, 2, '0.000000', '0.000000', '0.000000', '0.000000', NULL, NULL, '2026-01-22 18:00:26'),
(3, 1, 3, '0.000000', '0.000000', '0.000000', '0.000000', NULL, NULL, '2026-01-22 18:00:26'),
(4, 1, 4, '0.000000', '0.000000', '0.000000', '0.000000', NULL, NULL, '2026-01-22 18:00:26'),
(5, 1, 5, '0.000000', '0.000000', '0.000000', '0.000000', NULL, NULL, '2026-01-22 18:00:26'),
(6, 1, 6, '0.000000', '100.000000', '50.000000', '50.000000', NULL, NULL, '2026-01-22 18:00:26');

-- --------------------------------------------------------

--
-- Table structure for table `debtors`
--

CREATE TABLE `debtors` (
  `id` int NOT NULL,
  `client_name` varchar(150) NOT NULL,
  `amount` decimal(24,6) NOT NULL,
  `currency_id` int NOT NULL,
  `account_id` int DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `description` text,
  `status` enum('unpaid','paid','partial') NOT NULL DEFAULT 'unpaid',
  `entry_id` int DEFAULT NULL,
  `payment_entry_id` int DEFAULT NULL,
  `due_date` date DEFAULT NULL,
  `paid_amount` decimal(24,6) DEFAULT '0.000000',
  `created_by` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `debtors`
--

INSERT INTO `debtors` (`id`, `client_name`, `amount`, `currency_id`, `account_id`, `reason`, `description`, `status`, `entry_id`, `payment_entry_id`, `due_date`, `paid_amount`, `created_by`, `created_at`, `updated_at`) VALUES
(1, 'NIYOGUSHIMWA Nathanael', '100000.000000', 1, NULL, 'Credit sale', 'This is credit sale', 'paid', NULL, NULL, '2026-01-27', '100000.000000', 1, '2026-01-27 13:27:29', '2026-01-27 13:43:41'),
(2, 'MURENZI Elvis', '200000.000000', 1, NULL, 'asjd;fasdf', 'asdfsadf', 'paid', NULL, NULL, NULL, '200000.000000', 1, '2026-01-27 14:09:00', '2026-01-27 14:09:18');

-- --------------------------------------------------------

--
-- Table structure for table `drawers`
--

CREATE TABLE `drawers` (
  `id` int NOT NULL,
  `code` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `location` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `drawers`
--

INSERT INTO `drawers` (`id`, `code`, `name`, `location`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'ASDFASDF', 'Counter 1', 'Main counter', 'This is the counter', 1, '2026-01-26 05:55:53', '2026-01-26 05:55:53'),
(2, 'AAS232', 'Counter 2', '2nd Counter', NULL, 1, '2026-01-27 10:43:35', '2026-01-27 10:43:35');

-- --------------------------------------------------------

--
-- Table structure for table `exchange_rates`
--

CREATE TABLE `exchange_rates` (
  `id` int NOT NULL,
  `currency_id` int NOT NULL,
  `base_rate_type` enum('buy','sell') NOT NULL,
  `buy_rate` decimal(18,6) NOT NULL,
  `sell_rate` decimal(18,6) NOT NULL,
  `calculation_mode` enum('manual','auto','hybrid') NOT NULL,
  `effective_from` timestamp NOT NULL,
  `effective_to` timestamp NULL DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_by` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `exchange_rates`
--

INSERT INTO `exchange_rates` (`id`, `currency_id`, `base_rate_type`, `buy_rate`, `sell_rate`, `calculation_mode`, `effective_from`, `effective_to`, `is_active`, `created_by`, `created_at`, `updated_at`) VALUES
(1, 6, 'buy', '2500.000000', '2450.000000', 'manual', '2026-01-21 20:00:00', NULL, 1, 1, '2026-01-22 10:41:25', '2026-01-22 13:28:13'),
(2, 1, 'buy', '2500.000000', '2450.000000', 'manual', '2026-01-21 20:00:00', NULL, 1, 1, '2026-01-22 17:00:12', '2026-01-22 17:00:12'),
(3, 2, 'buy', '2550.000000', '2500.000000', 'manual', '2026-01-21 18:00:00', NULL, 1, 1, '2026-01-23 02:53:00', '2026-01-23 05:48:20'),
(4, 4, 'buy', '1250.000000', '2029.000000', 'auto', '2026-01-22 19:23:00', NULL, 1, 1, '2026-01-23 05:27:05', '2026-01-23 05:48:12'),
(5, 3, 'buy', '1500.000000', '1300.000000', 'manual', '2026-02-05 15:02:00', NULL, 1, 1, '2026-02-05 21:03:10', '2026-02-05 21:04:10'),
(6, 5, 'buy', '1500.000000', '1450.000000', 'manual', '2026-02-05 13:03:00', NULL, 1, 1, '2026-02-05 21:04:01', '2026-02-05 22:58:20');

-- --------------------------------------------------------

--
-- Table structure for table `expenses`
--

CREATE TABLE `expenses` (
  `id` int NOT NULL,
  `category_id` int NOT NULL,
  `amount` decimal(24,6) NOT NULL,
  `currency_id` int NOT NULL,
  `description` text,
  `expense_date` date NOT NULL,
  `payment_method` enum('cash','bank','other') NOT NULL DEFAULT 'cash',
  `drawer_id` int DEFAULT NULL,
  `bank_account_id` int DEFAULT NULL,
  `entry_id` int DEFAULT NULL,
  `created_by` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `expenses`
--

INSERT INTO `expenses` (`id`, `category_id`, `amount`, `currency_id`, `description`, `expense_date`, `payment_method`, `drawer_id`, `bank_account_id`, `entry_id`, `created_by`, `created_at`) VALUES
(1, 1, '10000.000000', 1, 'This expense if for office utility', '2026-01-23', 'cash', 2, NULL, 11, 1, '2026-01-23 09:24:18');

-- --------------------------------------------------------

--
-- Table structure for table `expense_categories`
--

CREATE TABLE `expense_categories` (
  `id` int NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `account_id` int NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `expense_categories`
--

INSERT INTO `expense_categories` (`id`, `name`, `description`, `account_id`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Office suppliers', '', 71, 1, '2026-01-23 09:23:41', '2026-01-23 09:23:41');

-- --------------------------------------------------------

--
-- Table structure for table `fx_transactions`
--

CREATE TABLE `fx_transactions` (
  `id` int NOT NULL,
  `cashier_id` int NOT NULL,
  `client_id` int NOT NULL,
  `traded_currency_id` int NOT NULL,
  `local_currency_id` int NOT NULL,
  `side` enum('buy','sell') NOT NULL,
  `amount_traded` decimal(24,6) NOT NULL,
  `local_amount` decimal(24,6) NOT NULL,
  `rate_applied` decimal(18,6) NOT NULL,
  `exchange_rate_id` int NOT NULL,
  `status` enum('posted','void') NOT NULL DEFAULT 'posted',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `paid_amount` decimal(24,6) DEFAULT NULL COMMENT 'Amount actually paid by client',
  `balance_amount` decimal(24,6) DEFAULT NULL COMMENT 'Outstanding balance (local_amount - paid_amount)',
  `due_date` date DEFAULT NULL COMMENT 'Due date for payment of outstanding balance'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `fx_transactions`
--

INSERT INTO `fx_transactions` (`id`, `cashier_id`, `client_id`, `traded_currency_id`, `local_currency_id`, `side`, `amount_traded`, `local_amount`, `rate_applied`, `exchange_rate_id`, `status`, `created_at`, `updated_at`, `paid_amount`, `balance_amount`, `due_date`) VALUES
(2, 1, 9, 6, 1, 'buy', '100.000000', '250000.000000', '2500.000000', 1, 'posted', '2026-01-22 11:53:14', '2026-01-22 19:40:51', '250000.000000', '0.000000', NULL),
(3, 1, 10, 6, 1, 'sell', '50.000000', '122500.000000', '2450.000000', 1, 'posted', '2026-01-22 12:00:24', '2026-01-22 19:40:51', '122500.000000', '0.000000', NULL),
(4, 1, 9, 1, 2, 'buy', '100.000000', '250000.000000', '2500.000000', 2, 'posted', '2026-01-22 17:00:17', '2026-01-22 19:40:51', '250000.000000', '0.000000', NULL),
(5, 1, 9, 1, 2, 'buy', '100.000000', '250000.000000', '2500.000000', 2, 'posted', '2026-01-22 17:00:48', '2026-01-22 19:40:51', '250000.000000', '0.000000', NULL),
(6, 1, 11, 1, 2, 'buy', '100.000000', '250000.000000', '2500.000000', 2, 'posted', '2026-01-22 17:01:01', '2026-01-22 19:40:51', '250000.000000', '0.000000', NULL),
(7, 1, 12, 6, 1, 'buy', '200.000000', '500000.000000', '2500.000000', 1, 'posted', '2026-01-23 02:04:48', '2026-01-23 02:04:48', '500000.000000', '0.000000', NULL),
(8, 1, 13, 6, 1, 'sell', '100.000000', '245000.000000', '2450.000000', 1, 'posted', '2026-01-26 00:08:01', '2026-01-26 00:08:01', '245000.000000', '0.000000', NULL),
(9, 2, 16, 2, 1, 'sell', '100.000000', '250000.000000', '2500.000000', 3, 'posted', '2026-01-27 05:30:43', '2026-01-27 05:30:43', '250000.000000', '0.000000', NULL),
(10, 3, 18, 2, 1, 'buy', '97.990000', '249874.500000', '2550.000000', 3, 'posted', '2026-01-27 11:10:36', '2026-01-27 11:10:36', '249874.500000', '0.000000', NULL),
(11, 2, 19, 2, 1, 'buy', '100.000000', '255000.000000', '2550.000000', 3, 'posted', '2026-01-27 11:35:14', '2026-01-27 11:35:14', '255000.000000', '0.000000', NULL),
(12, 2, 20, 2, 1, 'buy', '40.000000', '102000.000000', '2550.000000', 3, 'posted', '2026-01-27 11:36:49', '2026-01-27 11:36:49', '102000.000000', '0.000000', NULL),
(13, 2, 21, 2, 1, 'sell', '9.990000', '24975.000000', '2500.000000', 3, 'posted', '2026-01-27 11:37:49', '2026-01-27 11:37:49', '24975.000000', '0.000000', NULL),
(14, 2, 22, 2, 1, 'sell', '3.000000', '7500.000000', '2500.000000', 3, 'posted', '2026-01-27 11:46:28', '2026-01-27 11:46:28', '7500.000000', '0.000000', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `journals`
--

CREATE TABLE `journals` (
  `id` int NOT NULL,
  `name` varchar(50) NOT NULL,
  `code` varchar(20) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `journals`
--

INSERT INTO `journals` (`id`, `name`, `code`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Forex Transaction Journal', 'FXJ', 'Automatic entries from currency buy/sell transactions', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00'),
(2, 'General Journal', 'GJ', 'Manual journal entries and adjustments', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00'),
(3, 'Cash Receipts Journal', 'CRJ', 'Cash received transactions', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00'),
(4, 'Cash Disbursements Journal', 'CDJ', 'Cash paid transactions', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00'),
(5, 'Expense Journal', 'EJ', 'Expense transactions', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00'),
(6, 'Accounts Receivable Journal', 'ARJ', 'Debtor transactions', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00'),
(7, 'Accounts Payable Journal', 'APJ', 'Creditor transactions', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00'),
(8, 'Bank Journal', 'BJ', 'Bank account transactions', 1, '2026-01-22 15:10:00', '2026-01-22 15:10:00');

-- --------------------------------------------------------

--
-- Table structure for table `journal_entries`
--

CREATE TABLE `journal_entries` (
  `id` int NOT NULL,
  `journal_id` int DEFAULT NULL,
  `source_type` varchar(30) NOT NULL,
  `source_id` int DEFAULT NULL,
  `entry_date` date NOT NULL DEFAULT (curdate()),
  `period` varchar(7) NOT NULL,
  `status` enum('posted','void') NOT NULL DEFAULT 'posted',
  `created_by` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `journal_entries`
--

INSERT INTO `journal_entries` (`id`, `journal_id`, `source_type`, `source_id`, `entry_date`, `period`, `status`, `created_by`, `created_at`) VALUES
(16, 2, 'MANUAL', NULL, '2026-01-26', '2026-01', 'posted', 1, '2026-01-26 06:42:11'),
(17, 1, 'FX_TRANSACTION', 9, '2026-01-27', '2026-01', 'posted', 2, '2026-01-27 05:30:43'),
(18, 1, 'FX_TRANSACTION', 10, '2026-01-27', '2026-01', 'posted', 3, '2026-01-27 11:10:36'),
(19, 1, 'FX_TRANSACTION', 11, '2026-01-27', '2026-01', 'posted', 2, '2026-01-27 11:35:14'),
(20, 1, 'FX_TRANSACTION', 12, '2026-01-27', '2026-01', 'posted', 2, '2026-01-27 11:36:49'),
(21, 1, 'FX_TRANSACTION', 13, '2026-01-27', '2026-01', 'posted', 2, '2026-01-27 11:37:49'),
(22, 1, 'FX_TRANSACTION', 14, '2026-01-27', '2026-01', 'posted', 2, '2026-01-27 11:46:28');

-- --------------------------------------------------------

--
-- Table structure for table `journal_lines`
--

CREATE TABLE `journal_lines` (
  `id` int NOT NULL,
  `journal_entry_id` int NOT NULL,
  `account_id` int NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `debit` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `credit` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `currency_id` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `journal_lines`
--

INSERT INTO `journal_lines` (`id`, `journal_entry_id`, `account_id`, `description`, `debit`, `credit`, `currency_id`, `created_at`) VALUES
(31, 16, 83, 'Journal entry line', '500000.000000', '0.000000', 1, '2026-01-26 06:42:11'),
(32, 16, 66, 'Journal entry line', '0.000000', '500000.000000', 1, '2026-01-26 06:42:11'),
(33, 16, 83, 'Journal entry line', '200.000000', '0.000000', 6, '2026-01-26 06:42:11'),
(34, 16, 66, 'Journal entry line', '0.000000', '200.000000', 6, '2026-01-26 06:42:11'),
(35, 17, 48, 'FX Transaction SELL - EUR', '250000.000000', '0.000000', 2, '2026-01-27 05:30:43'),
(36, 17, 34, 'FX Transaction SELL - RWF', '0.000000', '100.000000', 1, '2026-01-27 05:30:43'),
(37, 18, 48, 'FX Transaction BUY - EUR', '97.990000', '0.000000', 2, '2026-01-27 11:10:36'),
(38, 18, 34, 'FX Transaction BUY - RWF', '0.000000', '249874.500000', 1, '2026-01-27 11:10:36'),
(39, 19, 48, 'FX Transaction BUY - EUR', '100.000000', '0.000000', 2, '2026-01-27 11:35:14'),
(40, 19, 34, 'FX Transaction BUY - RWF', '0.000000', '255000.000000', 1, '2026-01-27 11:35:14'),
(41, 20, 48, 'FX Transaction BUY - EUR', '40.000000', '0.000000', 2, '2026-01-27 11:36:49'),
(42, 20, 34, 'FX Transaction BUY - RWF', '0.000000', '102000.000000', 1, '2026-01-27 11:36:49'),
(43, 21, 48, 'FX Transaction SELL - EUR', '24975.000000', '0.000000', 2, '2026-01-27 11:37:49'),
(44, 21, 34, 'FX Transaction SELL - RWF', '0.000000', '9.990000', 1, '2026-01-27 11:37:49'),
(45, 22, 48, 'FX Transaction SELL - EUR', '7500.000000', '0.000000', 2, '2026-01-27 11:46:28'),
(46, 22, 34, 'FX Transaction SELL - RWF', '0.000000', '3.000000', 1, '2026-01-27 11:46:28');

-- --------------------------------------------------------

--
-- Table structure for table `menu_items`
--

CREATE TABLE `menu_items` (
  `id` int NOT NULL,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Menu item title',
  `route` varchar(250) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Frontend route, e.g., /dashboard',
  `module` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Module name for grouping',
  `parent_id` int DEFAULT NULL COMMENT 'Parent menu item ID for nested menus',
  `is_report` tinyint(1) DEFAULT '0' COMMENT 'Whether this is a report menu item',
  `permission_code` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Required permission code to view this menu',
  `icon` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'Icon name or class',
  `order_index` int DEFAULT '0' COMMENT 'Display order',
  `is_active` tinyint(1) DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `permissions`
--

CREATE TABLE `permissions` (
  `id` int NOT NULL,
  `code` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Permission code, e.g., operations:transaction:create',
  `name` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Human-readable permission name',
  `module` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Module name, e.g., operations, finance',
  `resource` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Resource name, e.g., transaction, clients',
  `action` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Action name, e.g., view, create, update, delete',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT 'Optional description of the permission',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `permissions`
--

INSERT INTO `permissions` (`id`, `code`, `name`, `module`, `resource`, `action`, `description`, `created_at`, `updated_at`) VALUES
(1, 'main:dashboard:view', 'View Dashboard', 'main', 'dashboard', 'view', 'View dashboard statistics and charts', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(2, 'operations:transaction:view', 'View Transaction Form', 'operations', 'transaction', 'view', 'View transaction form', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(3, 'operations:transaction:create', 'Create Transaction', 'operations', 'transaction', 'create', 'Create buy/sell transactions', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(4, 'operations:transaction:buy', 'Create Buy Transaction', 'operations', 'transaction', 'buy', 'Create buy transactions only', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(5, 'operations:transaction:sell', 'Create Sell Transaction', 'operations', 'transaction', 'sell', 'Create sell transactions only', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(6, 'operations:transaction-history:view', 'View Transaction History', 'operations', 'transaction-history', 'view', 'View transaction history', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(7, 'operations:transaction-history:export', 'Export Transaction History', 'operations', 'transaction-history', 'export', 'Export transaction history report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(8, 'operations:clients:view', 'View Clients', 'operations', 'clients', 'view', 'View clients list', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(9, 'operations:clients:create', 'Create Client', 'operations', 'clients', 'create', 'Create new client', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(10, 'operations:clients:update', 'Update Client', 'operations', 'clients', 'update', 'Edit client information', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(11, 'operations:clients:delete', 'Delete Client', 'operations', 'clients', 'delete', 'Delete client', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(12, 'operations:clients:manage', 'Manage Clients', 'operations', 'clients', 'manage', 'Full client management access', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(13, 'currency:exchange-rates:view', 'View Exchange Rates', 'currency', 'exchange-rates', 'view', 'View all exchange rates', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(14, 'currency:exchange-rates:create', 'Create Exchange Rate', 'currency', 'exchange-rates', 'create', 'Create new exchange rate', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(15, 'currency:exchange-rates:update', 'Update Exchange Rate', 'currency', 'exchange-rates', 'update', 'Update exchange rate', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(16, 'currency:exchange-rates:delete', 'Delete Exchange Rate', 'currency', 'exchange-rates', 'delete', 'Delete exchange rate', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(17, 'currency:exchange-rates:manage', 'Manage Exchange Rates', 'currency', 'exchange-rates', 'manage', 'Full exchange rate management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(18, 'currency:configurations:view', 'View Rate Policies', 'currency', 'configurations', 'view', 'View rate policies', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(19, 'currency:configurations:create', 'Create Rate Policy', 'currency', 'configurations', 'create', 'Create new rate policy', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(20, 'currency:configurations:update', 'Update Rate Policy', 'currency', 'configurations', 'update', 'Update rate policy', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(21, 'currency:configurations:delete', 'Delete Rate Policy', 'currency', 'configurations', 'delete', 'Delete rate policy', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(22, 'currency:configurations:manage', 'Manage Rate Policies', 'currency', 'configurations', 'manage', 'Full rate policy management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(23, 'currency:inventory:view', 'View Currency Inventory', 'currency', 'inventory', 'view', 'View currency inventory', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(24, 'currency:inventory:export', 'Export Inventory Report', 'currency', 'inventory', 'export', 'Export inventory report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(25, 'finance:accounts:view', 'View Chart of Accounts', 'finance', 'accounts', 'view', 'View chart of accounts', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(26, 'finance:accounts:create', 'Create Account', 'finance', 'accounts', 'create', 'Create new account', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(27, 'finance:accounts:update', 'Update Account', 'finance', 'accounts', 'update', 'Update account', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(28, 'finance:accounts:delete', 'Delete Account', 'finance', 'accounts', 'delete', 'Delete account', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(29, 'finance:accounts:manage', 'Manage Accounts', 'finance', 'accounts', 'manage', 'Full account management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(30, 'finance:general-ledger:view', 'View General Ledger', 'finance', 'general-ledger', 'view', 'View ledger entries', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(31, 'finance:general-ledger:export', 'Export General Ledger', 'finance', 'general-ledger', 'export', 'Export general ledger report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(32, 'finance:receivables:view', 'View Accounts Receivable', 'finance', 'receivables', 'view', 'View receivables list', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(33, 'finance:receivables:create', 'Create Receivable', 'finance', 'receivables', 'create', 'Create new receivable', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(34, 'finance:receivables:update', 'Update Receivable', 'finance', 'receivables', 'update', 'Update receivable', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(35, 'finance:receivables:pay', 'Record Payment', 'finance', 'receivables', 'pay', 'Record payment on receivable', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(36, 'finance:receivables:manage', 'Manage Receivables', 'finance', 'receivables', 'manage', 'Full receivables management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(37, 'finance:payables:view', 'View Accounts Payable', 'finance', 'payables', 'view', 'View payables list', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(38, 'finance:payables:create', 'Create Payable', 'finance', 'payables', 'create', 'Create new payable', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(39, 'finance:payables:update', 'Update Payable', 'finance', 'payables', 'update', 'Update payable', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(40, 'finance:payables:pay', 'Record Payment', 'finance', 'payables', 'pay', 'Record payment on payable', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(41, 'finance:payables:manage', 'Manage Payables', 'finance', 'payables', 'manage', 'Full payables management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(42, 'finance:cash-bank:view', 'View Cash & Bank', 'finance', 'cash-bank', 'view', 'View cash drawers and movements', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(43, 'finance:cash-bank:open-drawer', 'Open Cash Drawer', 'finance', 'cash-bank', 'open-drawer', 'Open cash drawer', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(44, 'finance:cash-bank:close-drawer', 'Close Cash Drawer', 'finance', 'cash-bank', 'close-drawer', 'Close cash drawer', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(45, 'finance:cash-bank:create-movement', 'Create Cash Movement', 'finance', 'cash-bank', 'create-movement', 'Create cash movement', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(46, 'finance:cash-bank:manage', 'Manage Cash & Bank', 'finance', 'cash-bank', 'manage', 'Full cash & bank management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(47, 'finance:expenses:view', 'View Expenses', 'finance', 'expenses', 'view', 'View expenses list', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(48, 'finance:expenses:create', 'Create Expense', 'finance', 'expenses', 'create', 'Create new expense', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(49, 'finance:expenses:update', 'Update Expense', 'finance', 'expenses', 'update', 'Update expense', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(50, 'finance:expenses:delete', 'Delete Expense', 'finance', 'expenses', 'delete', 'Delete expense', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(51, 'finance:expenses:manage', 'Manage Expenses', 'finance', 'expenses', 'manage', 'Full expense management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(52, 'finance:expense-categories:view', 'View Expense Categories', 'finance', 'expense-categories', 'view', 'View expense categories', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(53, 'finance:expense-categories:create', 'Create Expense Category', 'finance', 'expense-categories', 'create', 'Create new expense category', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(54, 'finance:expense-categories:update', 'Update Expense Category', 'finance', 'expense-categories', 'update', 'Update expense category', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(55, 'finance:expense-categories:delete', 'Delete Expense Category', 'finance', 'expense-categories', 'delete', 'Delete expense category', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(56, 'finance:journal:view', 'View Journal Entries', 'finance', 'journal', 'view', 'View journal entries', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(57, 'finance:journal:create', 'Create Journal Entry', 'finance', 'journal', 'create', 'Create journal entry', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(58, 'finance:journal:post', 'Post Journal Entry', 'finance', 'journal', 'post', 'Post journal entry', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(59, 'finance:journal:save-draft', 'Save Draft', 'finance', 'journal', 'save-draft', 'Save journal entry as draft', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(60, 'finance:journal:update', 'Update Journal Entry', 'finance', 'journal', 'update', 'Update journal entry', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(61, 'finance:journal:delete', 'Delete Journal Entry', 'finance', 'journal', 'delete', 'Delete journal entry', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(62, 'finance:journal:manage', 'Manage Journal Entries', 'finance', 'journal', 'manage', 'Full journal management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(63, 'reports:daily-transactions:view', 'View Daily Transactions Report', 'reports', 'daily-transactions', 'view', 'View daily transactions report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(64, 'reports:daily-transactions:export', 'Export Daily Transactions Report', 'reports', 'daily-transactions', 'export', 'Export daily transactions report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(65, 'reports:profit-loss:view', 'View Profit & Loss Report', 'reports', 'profit-loss', 'view', 'View profit & loss report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(66, 'reports:profit-loss:export', 'Export Profit & Loss Report', 'reports', 'profit-loss', 'export', 'Export profit & loss report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(67, 'reports:balance-sheet:view', 'View Balance Sheet Report', 'reports', 'balance-sheet', 'view', 'View balance sheet report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(68, 'reports:balance-sheet:export', 'Export Balance Sheet Report', 'reports', 'balance-sheet', 'export', 'Export balance sheet report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(69, 'reports:trial-balance:view', 'View Trial Balance Report', 'reports', 'trial-balance', 'view', 'View trial balance report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(70, 'reports:trial-balance:export', 'Export Trial Balance Report', 'reports', 'trial-balance', 'export', 'Export trial balance report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(71, 'reports:cash-flow:view', 'View Cash Flow Report', 'reports', 'cash-flow', 'view', 'View cash flow report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(72, 'reports:cash-flow:export', 'Export Cash Flow Report', 'reports', 'cash-flow', 'export', 'Export cash flow report', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(73, 'administration:users:view', 'View Users', 'administration', 'users', 'view', 'View users list', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(74, 'administration:users:create', 'Create User', 'administration', 'users', 'create', 'Create new user', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(75, 'administration:users:update', 'Update User', 'administration', 'users', 'update', 'Update user', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(76, 'administration:users:delete', 'Delete User', 'administration', 'users', 'delete', 'Delete user', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(77, 'administration:users:manage', 'Manage Users', 'administration', 'users', 'manage', 'Full user management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(78, 'administration:users:activate', 'Activate/Deactivate User', 'administration', 'users', 'activate', 'Activate or deactivate user', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(79, 'administration:users:reset-password', 'Reset User Password', 'administration', 'users', 'reset-password', 'Reset user password', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(80, 'administration:roles:view', 'View Roles', 'administration', 'roles', 'view', 'View roles and permissions', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(81, 'administration:roles:create', 'Create Role', 'administration', 'roles', 'create', 'Create new role', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(82, 'administration:roles:update', 'Update Role', 'administration', 'roles', 'update', 'Update role', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(83, 'administration:roles:delete', 'Delete Role', 'administration', 'roles', 'delete', 'Delete role', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(84, 'administration:roles:manage', 'Manage Roles', 'administration', 'roles', 'manage', 'Full role management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(85, 'administration:roles:assign-permissions', 'Assign Permissions', 'administration', 'roles', 'assign-permissions', 'Assign permissions to role', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(86, 'administration:settings:view', 'View Settings', 'administration', 'settings', 'view', 'View system settings', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(87, 'administration:settings:update', 'Update Settings', 'administration', 'settings', 'update', 'Update system settings', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(88, 'administration:settings:manage', 'Manage Settings', 'administration', 'settings', 'manage', 'Full settings management', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(89, 'auth:login', 'Login', 'auth', 'login', 'login', 'Access to login page', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(90, 'auth:logout', 'Logout', 'auth', 'logout', 'logout', 'Ability to logout', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(91, 'currency:rates:override', 'Override Exchange Rates', 'currency', 'rates', 'override', 'Override exchange rates (admin only)', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(92, 'currency:rates:configure', 'Configure Rate Policies', 'currency', 'rates', 'configure', 'Configure rate policies (admin only)', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(93, 'finance:periods:lock', 'Lock Accounting Periods', 'finance', 'periods', 'lock', 'Lock accounting periods', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(94, 'finance:periods:unlock', 'Unlock Accounting Periods', 'finance', 'periods', 'unlock', 'Unlock accounting periods', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(95, 'finance:periods:view', 'View Accounting Periods', 'finance', 'periods', 'view', 'View accounting periods', '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(185, 'operations:drawers:setup', 'Drawer Setup', 'OPERATIONS', 'drawers', 'setup', 'Permission to access drawer setup page (create/edit physical drawers)', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(186, 'operations:drawers:manage', 'Drawer Management', 'OPERATIONS', 'drawers', 'manage', 'Permission to manage drawer assignments and float', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(187, 'operations:drawers:open', 'Open Drawer', 'OPERATIONS', 'drawers', 'open', 'Permission to open a drawer for a cashier', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(188, 'operations:drawers:approve', 'Approve Drawer Closing', 'OPERATIONS', 'drawers', 'approve', 'Permission to approve drawer closing requests', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(189, 'operations:drawers:adjust', 'Adjust Drawer Balance', 'OPERATIONS', 'drawers', 'adjust', 'Permission to adjust drawer balances', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(190, 'operations:drawers:transfer', 'Transfer Between Drawers', 'OPERATIONS', 'drawers', 'transfer', 'Permission to transfer cash between drawers', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(191, 'operations:drawers:view', 'View Drawers', 'OPERATIONS', 'drawers', 'view', 'Permission to view drawer information', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(192, 'operations:cash-movements:view', 'View Cash Movements', 'OPERATIONS', 'cash-movements', 'view', 'Permission to view cash movements', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(193, 'operations:day:open', 'Open Day', 'OPERATIONS', 'day', 'open', 'Permission to open a business day', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(194, 'operations:day:close', 'Close Day', 'OPERATIONS', 'day', 'close', 'Permission to close a business day', '2026-01-26 10:21:38', '2026-01-27 06:00:23'),
(195, 'admin:audit-trail:view', 'View Audit Trail', 'ADMIN', 'audit-trail', 'view', 'Permission to view system audit trail (alternative code)', '2026-01-26 10:21:38', '2026-01-27 06:49:31'),
(196, 'operations:day:view', 'View Day Status', 'OPERATIONS', 'day', 'view', 'Permission to view day opening/closing status', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(199, 'operations:drawers:assign', 'Assign Drawer Float', 'OPERATIONS', 'drawers', 'assign', 'Permission to assign float to drawers', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(200, 'operations:drawers:close', 'Close Drawer', 'OPERATIONS', 'drawers', 'close', 'Permission to close a drawer', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(208, 'operations:cash-movements:create', 'Create Cash Movement', 'OPERATIONS', 'cash-movements', 'create', 'Permission to create cash movement entries', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(209, 'operations:cash-movements:update', 'Update Cash Movement', 'OPERATIONS', 'cash-movements', 'update', 'Permission to update cash movement entries', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(210, 'operations:cash-movements:delete', 'Delete Cash Movement', 'OPERATIONS', 'cash-movements', 'delete', 'Permission to delete cash movement entries', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(211, 'operations:cash-movements:approve', 'Approve Cash Movement', 'OPERATIONS', 'cash-movements', 'approve', 'Permission to approve cash movement entries', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(213, 'cashier:drawer:view', 'View My Drawer', 'CASHIER', 'drawer', 'view', 'Permission to view own drawer summary and balance', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(214, 'cashier:drawer:details', 'View Drawer Details', 'CASHIER', 'drawer', 'details', 'Permission to view detailed drawer information', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(215, 'cashier:cash:in', 'Cash In', 'CASHIER', 'cash', 'in', 'Permission to record cash in (add money to drawer)', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(216, 'cashier:cash:out', 'Cash Out', 'CASHIER', 'cash', 'out', 'Permission to record cash out (remove money from drawer)', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(217, 'cashier:cash:view', 'View Cash Operations', 'CASHIER', 'cash', 'view', 'Permission to view cash in/out history', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(218, 'cashier:day-close:submit', 'Submit Day Close', 'CASHIER', 'day-close', 'submit', 'Permission to submit end-of-day drawer closing request', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(219, 'cashier:day-close:view', 'View Day Close Status', 'CASHIER', 'day-close', 'view', 'Permission to view day close submission status', '2026-01-27 06:00:23', '2026-01-27 06:00:23'),
(244, 'finance:bank-accounts:view', 'View Bank Accounts', 'FINANCE', 'bank-accounts', 'view', 'Permission to view bank accounts list', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(245, 'finance:bank-accounts:create', 'Create Bank Account', 'FINANCE', 'bank-accounts', 'create', 'Permission to create new bank accounts', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(246, 'finance:bank-accounts:update', 'Update Bank Account', 'FINANCE', 'bank-accounts', 'update', 'Permission to update bank account information', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(247, 'finance:bank-accounts:delete', 'Delete Bank Account', 'FINANCE', 'bank-accounts', 'delete', 'Permission to delete bank accounts', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(248, 'finance:bank-accounts:manage', 'Manage Bank Accounts', 'FINANCE', 'bank-accounts', 'manage', 'Full bank account management access', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(249, 'finance:bank-transactions:view', 'View Bank Transactions', 'FINANCE', 'bank-transactions', 'view', 'Permission to view bank transactions', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(250, 'finance:bank-transactions:create', 'Create Bank Transaction', 'FINANCE', 'bank-transactions', 'create', 'Permission to create bank transactions (deposits, withdrawals, transfers)', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(251, 'finance:bank-transactions:update', 'Update Bank Transaction', 'FINANCE', 'bank-transactions', 'update', 'Permission to update bank transactions', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(252, 'finance:bank-transactions:delete', 'Delete Bank Transaction', 'FINANCE', 'bank-transactions', 'delete', 'Permission to delete bank transactions', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(253, 'finance:bank-transactions:manage', 'Manage Bank Transactions', 'FINANCE', 'bank-transactions', 'manage', 'Full bank transaction management access', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(254, 'reports:drawer:view', 'View Drawer Report', 'REPORTS', 'drawer', 'view', 'Permission to view drawer activity and status report', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(255, 'reports:drawer:export', 'Export Drawer Report', 'REPORTS', 'drawer', 'export', 'Permission to export drawer report', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(256, 'reports:currency-inventory:view', 'View Currency Inventory Report', 'REPORTS', 'currency-inventory', 'view', 'Permission to view currency inventory report', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(257, 'reports:currency-inventory:export', 'Export Currency Inventory Report', 'REPORTS', 'currency-inventory', 'export', 'Permission to export currency inventory report', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(258, 'reports:day-close:view', 'View Day Close Report', 'REPORTS', 'day-close', 'view', 'Permission to view day close report', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(259, 'reports:day-close:export', 'Export Day Close Report', 'REPORTS', 'day-close', 'export', 'Permission to export day close report', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(260, 'admin:approvals:view', 'View Approvals', 'ADMIN', 'approvals', 'view', 'Permission to view approval requests and pending approvals', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(261, 'admin:approvals:approve', 'Approve Requests', 'ADMIN', 'approvals', 'approve', 'Permission to approve pending requests', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(262, 'admin:approvals:reject', 'Reject Requests', 'ADMIN', 'approvals', 'reject', 'Permission to reject pending requests', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(263, 'admin:approvals:manage', 'Manage Approvals', 'ADMIN', 'approvals', 'manage', 'Full approval management access', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(264, 'admin:audit:view', 'View Audit Trail', 'ADMIN', 'audit', 'view', 'Permission to view system audit trail', '2026-01-27 06:49:31', '2026-01-27 06:49:31'),
(265, 'admin:audit-trail:export', 'Export Audit Trail', 'ADMIN', 'audit-trail', 'export', 'Permission to export audit trail', '2026-01-27 06:49:31', '2026-01-27 06:49:31');

-- --------------------------------------------------------

--
-- Table structure for table `roles`
--

CREATE TABLE `roles` (
  `id` int NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'Role name, e.g., Cashier, Manager, Admin',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT 'Role description',
  `is_system` tinyint(1) NOT NULL DEFAULT '0' COMMENT 'System roles cannot be deleted',
  `is_active` tinyint(1) NOT NULL DEFAULT '1' COMMENT 'Whether the role is active',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `roles`
--

INSERT INTO `roles` (`id`, `name`, `description`, `is_system`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Super Admin', 'Full system access with all permissions', 1, 1, '2026-01-24 00:20:27', '2026-01-27 05:10:04'),
(2, 'Admin', 'Administrative access with most permissions', 1, 1, '2026-01-24 00:20:27', '2026-01-24 00:20:27'),
(4, 'Cashier', 'Cashier access for daily operations', 1, 1, '2026-01-24 00:20:27', '2026-01-27 05:29:49');

-- --------------------------------------------------------

--
-- Table structure for table `role_permissions`
--

CREATE TABLE `role_permissions` (
  `id` int NOT NULL,
  `role_id` int NOT NULL,
  `permission_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `role_permissions`
--

INSERT INTO `role_permissions` (`id`, `role_id`, `permission_id`, `created_at`) VALUES
(416, 1, 54, '2026-01-27 07:10:04'),
(417, 1, 45, '2026-01-27 07:10:04'),
(418, 1, 16, '2026-01-27 07:10:04'),
(419, 1, 58, '2026-01-27 07:10:04'),
(420, 1, 210, '2026-01-27 07:10:04'),
(421, 1, 32, '2026-01-27 07:10:04'),
(422, 1, 42, '2026-01-27 07:10:04'),
(423, 1, 48, '2026-01-27 07:10:04'),
(424, 1, 244, '2026-01-27 07:10:04'),
(425, 1, 209, '2026-01-27 07:10:04'),
(426, 1, 33, '2026-01-27 07:10:04'),
(427, 1, 94, '2026-01-27 07:10:04'),
(428, 1, 73, '2026-01-27 07:10:04'),
(429, 1, 59, '2026-01-27 07:10:04'),
(430, 1, 10, '2026-01-27 07:10:04'),
(431, 1, 23, '2026-01-27 07:10:04'),
(432, 1, 4, '2026-01-27 07:10:04'),
(433, 1, 259, '2026-01-27 07:10:04'),
(434, 1, 26, '2026-01-27 07:10:04'),
(435, 1, 14, '2026-01-27 07:10:04'),
(436, 1, 21, '2026-01-27 07:10:04'),
(437, 1, 76, '2026-01-27 07:10:04'),
(438, 1, 44, '2026-01-27 07:10:04'),
(439, 1, 22, '2026-01-27 07:10:04'),
(440, 1, 72, '2026-01-27 07:10:04'),
(441, 1, 247, '2026-01-27 07:10:04'),
(442, 1, 53, '2026-01-27 07:10:04'),
(443, 1, 2, '2026-01-27 07:10:04'),
(444, 1, 6, '2026-01-27 07:10:04'),
(445, 1, 70, '2026-01-27 07:10:04'),
(446, 1, 39, '2026-01-27 07:10:04'),
(447, 1, 36, '2026-01-27 07:10:04'),
(448, 1, 251, '2026-01-27 07:10:04'),
(449, 1, 215, '2026-01-27 07:10:04'),
(450, 1, 78, '2026-01-27 07:10:04'),
(451, 1, 77, '2026-01-27 07:10:04'),
(452, 1, 20, '2026-01-27 07:10:04'),
(453, 1, 91, '2026-01-27 07:10:04'),
(454, 1, 12, '2026-01-27 07:10:04'),
(455, 1, 191, '2026-01-27 07:10:04'),
(456, 1, 249, '2026-01-27 07:10:04'),
(457, 1, 258, '2026-01-27 07:10:04'),
(458, 1, 260, '2026-01-27 07:10:04'),
(459, 1, 79, '2026-01-27 07:10:04'),
(460, 1, 92, '2026-01-27 07:10:04'),
(461, 1, 93, '2026-01-27 07:10:04'),
(462, 1, 95, '2026-01-27 07:10:04'),
(463, 1, 88, '2026-01-27 07:10:04'),
(464, 1, 192, '2026-01-27 07:10:04'),
(465, 1, 250, '2026-01-27 07:10:04'),
(466, 1, 27, '2026-01-27 07:10:04'),
(467, 1, 56, '2026-01-27 07:10:04'),
(468, 1, 50, '2026-01-27 07:10:04'),
(469, 1, 217, '2026-01-27 07:10:04'),
(470, 1, 255, '2026-01-27 07:10:04'),
(471, 1, 37, '2026-01-27 07:10:04'),
(472, 1, 38, '2026-01-27 07:10:04'),
(473, 1, 63, '2026-01-27 07:10:04'),
(474, 1, 195, '2026-01-27 07:10:04'),
(475, 1, 28, '2026-01-27 07:10:04'),
(476, 1, 257, '2026-01-27 07:10:04'),
(477, 1, 252, '2026-01-27 07:10:04'),
(478, 1, 65, '2026-01-27 07:10:04'),
(479, 1, 9, '2026-01-27 07:10:04'),
(480, 1, 8, '2026-01-27 07:10:04'),
(481, 1, 245, '2026-01-27 07:10:04'),
(482, 1, 90, '2026-01-27 07:10:04'),
(483, 1, 196, '2026-01-27 07:10:04'),
(484, 1, 265, '2026-01-27 07:10:04'),
(485, 1, 43, '2026-01-27 07:10:04'),
(486, 1, 89, '2026-01-27 07:10:04'),
(487, 1, 62, '2026-01-27 07:10:04'),
(488, 1, 82, '2026-01-27 07:10:04'),
(489, 1, 83, '2026-01-27 07:10:04'),
(490, 1, 71, '2026-01-27 07:10:04'),
(491, 1, 3, '2026-01-27 07:10:04'),
(492, 1, 29, '2026-01-27 07:10:04'),
(493, 1, 46, '2026-01-27 07:10:04'),
(494, 1, 264, '2026-01-27 07:10:04'),
(495, 1, 51, '2026-01-27 07:10:04'),
(496, 1, 84, '2026-01-27 07:10:04'),
(497, 1, 208, '2026-01-27 07:10:04'),
(498, 1, 246, '2026-01-27 07:10:04'),
(499, 1, 17, '2026-01-27 07:10:04'),
(500, 1, 49, '2026-01-27 07:10:04'),
(501, 1, 47, '2026-01-27 07:10:04'),
(502, 1, 7, '2026-01-27 07:10:04'),
(503, 1, 61, '2026-01-27 07:10:04'),
(504, 1, 254, '2026-01-27 07:10:04'),
(505, 1, 34, '2026-01-27 07:10:04'),
(506, 1, 219, '2026-01-27 07:10:04'),
(507, 1, 40, '2026-01-27 07:10:04'),
(508, 1, 261, '2026-01-27 07:10:04'),
(509, 1, 13, '2026-01-27 07:10:04'),
(510, 1, 68, '2026-01-27 07:10:04'),
(511, 1, 57, '2026-01-27 07:10:04'),
(512, 1, 15, '2026-01-27 07:10:04'),
(513, 1, 25, '2026-01-27 07:10:04'),
(514, 1, 31, '2026-01-27 07:10:04'),
(515, 1, 5, '2026-01-27 07:10:04'),
(516, 1, 256, '2026-01-27 07:10:04'),
(517, 1, 24, '2026-01-27 07:10:04'),
(518, 1, 18, '2026-01-27 07:10:04'),
(519, 1, 41, '2026-01-27 07:10:04'),
(520, 1, 30, '2026-01-27 07:10:04'),
(521, 1, 11, '2026-01-27 07:10:04'),
(522, 1, 218, '2026-01-27 07:10:04'),
(523, 1, 67, '2026-01-27 07:10:04'),
(524, 1, 87, '2026-01-27 07:10:04'),
(525, 1, 55, '2026-01-27 07:10:04'),
(526, 1, 80, '2026-01-27 07:10:04'),
(527, 1, 1, '2026-01-27 07:10:04'),
(528, 1, 263, '2026-01-27 07:10:04'),
(529, 1, 85, '2026-01-27 07:10:04'),
(530, 1, 35, '2026-01-27 07:10:04'),
(531, 1, 52, '2026-01-27 07:10:04'),
(532, 1, 74, '2026-01-27 07:10:04'),
(533, 1, 60, '2026-01-27 07:10:04'),
(534, 1, 86, '2026-01-27 07:10:04'),
(535, 1, 19, '2026-01-27 07:10:04'),
(536, 1, 75, '2026-01-27 07:10:04'),
(537, 1, 213, '2026-01-27 07:10:04'),
(538, 1, 64, '2026-01-27 07:10:04'),
(539, 1, 69, '2026-01-27 07:10:04'),
(540, 1, 81, '2026-01-27 07:10:04'),
(597, 4, 3, '2026-01-27 07:29:49'),
(598, 4, 217, '2026-01-27 07:29:49'),
(599, 4, 18, '2026-01-27 07:29:49'),
(600, 4, 11, '2026-01-27 07:29:49'),
(601, 4, 218, '2026-01-27 07:29:49'),
(602, 4, 6, '2026-01-27 07:29:49'),
(603, 4, 4, '2026-01-27 07:29:49'),
(604, 4, 216, '2026-01-27 07:29:49'),
(605, 4, 13, '2026-01-27 07:29:49'),
(606, 4, 10, '2026-01-27 07:29:49'),
(607, 4, 89, '2026-01-27 07:29:49'),
(608, 4, 23, '2026-01-27 07:29:49'),
(609, 4, 9, '2026-01-27 07:29:49'),
(610, 4, 2, '2026-01-27 07:29:49'),
(611, 4, 1, '2026-01-27 07:29:49'),
(612, 4, 8, '2026-01-27 07:29:49'),
(613, 4, 213, '2026-01-27 07:29:49'),
(614, 4, 91, '2026-01-27 07:29:49'),
(615, 4, 5, '2026-01-27 07:29:49'),
(616, 4, 90, '2026-01-27 07:29:49'),
(617, 4, 219, '2026-01-27 07:29:49');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(150) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `role` enum('SUPER_ADMIN','MONITOR','CASHIER','MANAGER','AUDITOR') NOT NULL,
  `is_super_admin` tinyint(1) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `name`, `email`, `password`, `role`, `is_super_admin`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Super Administrator', 'superadmin@habafx.com', '$2a$10$p3kWpU9KColEwhGT4HbQzul7MAnb06TGqTmTna0tnzTBsEYQcChK6', 'SUPER_ADMIN', 1, 1, '2026-01-22 11:38:02', '2026-01-25 19:19:06'),
(2, 'MUTATENGUHA Regis', 'regis@gmail.com', '$2a$10$M7mPyxcgZXS/uNov8fnQmeLyvdE6OhRekarWq3tw.eTHPjwm.ARM6', 'SUPER_ADMIN', 0, 1, '2026-01-25 19:51:15', '2026-01-25 21:13:42'),
(3, 'MURANGIRA Joel', 'mujoel@gmail.com', '$2a$10$bxMkNvv8oxn/2grMgJbJ8OLU4CLea8f.Ccw/fR8fP2Pghp.30UH.K', 'SUPER_ADMIN', 0, 1, '2026-01-27 06:38:33', '2026-01-27 06:38:44');

-- --------------------------------------------------------

--
-- Table structure for table `user_roles`
--

CREATE TABLE `user_roles` (
  `id` int NOT NULL,
  `user_id` int NOT NULL,
  `role_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `user_roles`
--

INSERT INTO `user_roles` (`id`, `user_id`, `role_id`, `created_at`) VALUES
(1, 1, 1, '2026-01-24 00:20:27'),
(7, 2, 4, '2026-01-25 23:13:41'),
(8, 3, 4, '2026-01-27 08:38:44');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `accounting_periods`
--
ALTER TABLE `accounting_periods`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `period` (`period`),
  ADD KEY `locked_by` (`locked_by`);

--
-- Indexes for table `accounts`
--
ALTER TABLE `accounts`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`),
  ADD KEY `parent_id` (`parent_id`),
  ADD KEY `currency_id` (`currency_id`);

--
-- Indexes for table `bank_accounts`
--
ALTER TABLE `bank_accounts`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_account_number` (`account_number`),
  ADD KEY `idx_account_id` (`account_id`),
  ADD KEY `idx_currency_id` (`currency_id`);

--
-- Indexes for table `bank_transactions`
--
ALTER TABLE `bank_transactions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_bank_account_id` (`bank_account_id`),
  ADD KEY `idx_currency_id` (`currency_id`),
  ADD KEY `idx_entry_id` (`entry_id`),
  ADD KEY `idx_related_bank_account_id` (`related_bank_account_id`),
  ADD KEY `idx_created_by` (`created_by`);

--
-- Indexes for table `cash_drawers`
--
ALTER TABLE `cash_drawers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_user_status_opened` (`user_id`,`status`,`opened_at`),
  ADD KEY `idx_cash_drawers_business_date` (`business_date`),
  ADD KEY `fk_cash_drawer_drawer` (`drawer_id`);

--
-- Indexes for table `cash_drawer_currencies`
--
ALTER TABLE `cash_drawer_currencies`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_drawer_currency` (`drawer_id`,`currency_id`),
  ADD KEY `fk_drawer_currency_drawer` (`drawer_id`),
  ADD KEY `fk_drawer_currency_currency` (`currency_id`);

--
-- Indexes for table `cash_movements`
--
ALTER TABLE `cash_movements`
  ADD PRIMARY KEY (`id`),
  ADD KEY `drawer_id` (`drawer_id`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `clients`
--
ALTER TABLE `clients`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_id_number` (`id_type`,`id_number`),
  ADD KEY `idx_clients_credit_allowed` (`credit_allowed`);

--
-- Indexes for table `creditors`
--
ALTER TABLE `creditors`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_currency_id` (`currency_id`),
  ADD KEY `idx_entry_id` (`entry_id`),
  ADD KEY `idx_payment_entry_id` (`payment_entry_id`),
  ADD KEY `idx_created_by` (`created_by`),
  ADD KEY `idx_creditor_account_id` (`account_id`);

--
-- Indexes for table `currencies`
--
ALTER TABLE `currencies`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`);

--
-- Indexes for table `day_close`
--
ALTER TABLE `day_close`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_close_date` (`close_date`),
  ADD KEY `idx_closed_by` (`closed_by`),
  ADD KEY `idx_status` (`status`);

--
-- Indexes for table `day_close_drawers`
--
ALTER TABLE `day_close_drawers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_day_drawer` (`day_close_id`,`drawer_id`),
  ADD KEY `idx_drawer_id` (`drawer_id`);

--
-- Indexes for table `day_currency_inventory`
--
ALTER TABLE `day_currency_inventory`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_day_currency` (`day_close_id`,`currency_id`),
  ADD KEY `idx_currency_id` (`currency_id`);

--
-- Indexes for table `debtors`
--
ALTER TABLE `debtors`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_currency_id` (`currency_id`),
  ADD KEY `idx_entry_id` (`entry_id`),
  ADD KEY `idx_payment_entry_id` (`payment_entry_id`),
  ADD KEY `idx_created_by` (`created_by`),
  ADD KEY `idx_debtor_account_id` (`account_id`);

--
-- Indexes for table `drawers`
--
ALTER TABLE `drawers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_drawer_code` (`code`),
  ADD KEY `idx_drawer_active` (`is_active`);

--
-- Indexes for table `exchange_rates`
--
ALTER TABLE `exchange_rates`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_currency_effective` (`currency_id`,`effective_from`),
  ADD KEY `created_by` (`created_by`),
  ADD KEY `idx_exchange_rates_currency_active` (`currency_id`,`is_active`);

--
-- Indexes for table `expenses`
--
ALTER TABLE `expenses`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_category_id` (`category_id`),
  ADD KEY `idx_currency_id` (`currency_id`),
  ADD KEY `idx_drawer_id` (`drawer_id`),
  ADD KEY `idx_bank_account_id` (`bank_account_id`),
  ADD KEY `idx_entry_id` (`entry_id`),
  ADD KEY `idx_created_by` (`created_by`);

--
-- Indexes for table `expense_categories`
--
ALTER TABLE `expense_categories`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_account_id` (`account_id`);

--
-- Indexes for table `fx_transactions`
--
ALTER TABLE `fx_transactions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `cashier_id` (`cashier_id`),
  ADD KEY `traded_currency_id` (`traded_currency_id`),
  ADD KEY `local_currency_id` (`local_currency_id`),
  ADD KEY `exchange_rate_id` (`exchange_rate_id`),
  ADD KEY `fk_fx_client` (`client_id`),
  ADD KEY `idx_fx_transactions_due_date` (`due_date`),
  ADD KEY `idx_fx_transactions_balance` (`balance_amount`);

--
-- Indexes for table `journals`
--
ALTER TABLE `journals`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_journal_code` (`code`);

--
-- Indexes for table `journal_entries`
--
ALTER TABLE `journal_entries`
  ADD PRIMARY KEY (`id`),
  ADD KEY `created_by` (`created_by`),
  ADD KEY `journal_id` (`journal_id`);

--
-- Indexes for table `journal_lines`
--
ALTER TABLE `journal_lines`
  ADD PRIMARY KEY (`id`),
  ADD KEY `journal_entry_id` (`journal_entry_id`),
  ADD KEY `account_id` (`account_id`),
  ADD KEY `currency_id` (`currency_id`);

--
-- Indexes for table `menu_items`
--
ALTER TABLE `menu_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_module` (`module`),
  ADD KEY `idx_parent_id` (`parent_id`),
  ADD KEY `idx_permission_code` (`permission_code`);

--
-- Indexes for table `permissions`
--
ALTER TABLE `permissions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`),
  ADD KEY `idx_code` (`code`),
  ADD KEY `idx_module` (`module`),
  ADD KEY `idx_resource` (`resource`),
  ADD KEY `idx_action` (`action`),
  ADD KEY `idx_module_resource` (`module`,`resource`);

--
-- Indexes for table `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD KEY `idx_is_system` (`is_system`),
  ADD KEY `idx_is_active` (`is_active`);

--
-- Indexes for table `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `unique_role_permission` (`role_id`,`permission_id`),
  ADD KEY `idx_role_id` (`role_id`),
  ADD KEY `idx_permission_id` (`permission_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `user_roles`
--
ALTER TABLE `user_roles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `unique_user_role` (`user_id`,`role_id`),
  ADD KEY `idx_user_id` (`user_id`),
  ADD KEY `idx_role_id` (`role_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `accounting_periods`
--
ALTER TABLE `accounting_periods`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `accounts`
--
ALTER TABLE `accounts`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=89;

--
-- AUTO_INCREMENT for table `bank_accounts`
--
ALTER TABLE `bank_accounts`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `bank_transactions`
--
ALTER TABLE `bank_transactions`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `cash_drawers`
--
ALTER TABLE `cash_drawers`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `cash_drawer_currencies`
--
ALTER TABLE `cash_drawer_currencies`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `cash_movements`
--
ALTER TABLE `cash_movements`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT for table `clients`
--
ALTER TABLE `clients`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT for table `creditors`
--
ALTER TABLE `creditors`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `currencies`
--
ALTER TABLE `currencies`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1000;

--
-- AUTO_INCREMENT for table `day_close`
--
ALTER TABLE `day_close`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `day_close_drawers`
--
ALTER TABLE `day_close_drawers`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `day_currency_inventory`
--
ALTER TABLE `day_currency_inventory`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `debtors`
--
ALTER TABLE `debtors`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `drawers`
--
ALTER TABLE `drawers`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `exchange_rates`
--
ALTER TABLE `exchange_rates`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `expenses`
--
ALTER TABLE `expenses`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `expense_categories`
--
ALTER TABLE `expense_categories`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `fx_transactions`
--
ALTER TABLE `fx_transactions`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `journals`
--
ALTER TABLE `journals`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `journal_entries`
--
ALTER TABLE `journal_entries`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT for table `journal_lines`
--
ALTER TABLE `journal_lines`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=47;

--
-- AUTO_INCREMENT for table `menu_items`
--
ALTER TABLE `menu_items`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `permissions`
--
ALTER TABLE `permissions`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=266;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `role_permissions`
--
ALTER TABLE `role_permissions`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=618;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `user_roles`
--
ALTER TABLE `user_roles`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `accounting_periods`
--
ALTER TABLE `accounting_periods`
  ADD CONSTRAINT `accounting_periods_ibfk_1` FOREIGN KEY (`locked_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `accounts`
--
ALTER TABLE `accounts`
  ADD CONSTRAINT `accounts_ibfk_1` FOREIGN KEY (`parent_id`) REFERENCES `accounts` (`id`),
  ADD CONSTRAINT `accounts_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`);

--
-- Constraints for table `bank_accounts`
--
ALTER TABLE `bank_accounts`
  ADD CONSTRAINT `bank_accounts_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`),
  ADD CONSTRAINT `bank_accounts_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`);

--
-- Cleanup invalid bank_transactions.entry_id references before adding FK
--
DELETE bt
FROM bank_transactions bt
LEFT JOIN journal_entries je ON je.id = bt.entry_id
WHERE bt.entry_id IS NOT NULL
  AND je.id IS NULL;

--
-- Constraints for table `bank_transactions`
--
ALTER TABLE `bank_transactions`
  ADD CONSTRAINT `bank_transactions_ibfk_1` FOREIGN KEY (`bank_account_id`) REFERENCES `bank_accounts` (`id`),
  ADD CONSTRAINT `bank_transactions_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `bank_transactions_ibfk_3` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `bank_transactions_ibfk_4` FOREIGN KEY (`related_bank_account_id`) REFERENCES `bank_accounts` (`id`),
  ADD CONSTRAINT `bank_transactions_ibfk_5` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `cash_drawers`
--
ALTER TABLE `cash_drawers`
  ADD CONSTRAINT `cash_drawers_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_cash_drawer_drawer` FOREIGN KEY (`drawer_id`) REFERENCES `drawers` (`id`);

--
-- Constraints for table `cash_drawer_currencies`
--
ALTER TABLE `cash_drawer_currencies`
  ADD CONSTRAINT `fk_drawer_currency_currency` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `fk_drawer_currency_drawer` FOREIGN KEY (`drawer_id`) REFERENCES `cash_drawers` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `cash_movements`
--
ALTER TABLE `cash_movements`
  ADD CONSTRAINT `cash_movements_ibfk_1` FOREIGN KEY (`drawer_id`) REFERENCES `cash_drawers` (`id`),
  ADD CONSTRAINT `cash_movements_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `creditors`
--
ALTER TABLE `creditors`
  ADD CONSTRAINT `creditors_ibfk_1` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `creditors_ibfk_2` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `creditors_ibfk_3` FOREIGN KEY (`payment_entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `creditors_ibfk_4` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_creditor_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE;

--
-- Constraints for table `day_close`
--
ALTER TABLE `day_close`
  ADD CONSTRAINT `day_close_ibfk_1` FOREIGN KEY (`closed_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `day_close_drawers`
--
ALTER TABLE `day_close_drawers`
  ADD CONSTRAINT `day_close_drawers_ibfk_1` FOREIGN KEY (`day_close_id`) REFERENCES `day_close` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `day_close_drawers_ibfk_2` FOREIGN KEY (`drawer_id`) REFERENCES `cash_drawers` (`id`);

--
-- Constraints for table `day_currency_inventory`
--
ALTER TABLE `day_currency_inventory`
  ADD CONSTRAINT `day_currency_inventory_ibfk_1` FOREIGN KEY (`day_close_id`) REFERENCES `day_close` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `day_currency_inventory_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`);

--
-- Constraints for table `debtors`
--
ALTER TABLE `debtors`
  ADD CONSTRAINT `debtors_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `debtors_ibfk_3` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `debtors_ibfk_4` FOREIGN KEY (`payment_entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `debtors_ibfk_5` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_debtor_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE;

--
-- Constraints for table `exchange_rates`
--
ALTER TABLE `exchange_rates`
  ADD CONSTRAINT `exchange_rates_ibfk_1` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `exchange_rates_ibfk_3` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Cleanup invalid expenses.entry_id references before adding FK
--
DELETE e
FROM expenses e
LEFT JOIN journal_entries je ON je.id = e.entry_id
WHERE e.entry_id IS NOT NULL
  AND je.id IS NULL;

--
-- Constraints for table `expenses`
--
ALTER TABLE `expenses`
  ADD CONSTRAINT `expenses_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `expense_categories` (`id`),
  ADD CONSTRAINT `expenses_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `expenses_ibfk_3` FOREIGN KEY (`drawer_id`) REFERENCES `cash_drawers` (`id`),
  ADD CONSTRAINT `expenses_ibfk_4` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `expenses_ibfk_5` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `expense_categories`
--
ALTER TABLE `expense_categories`
  ADD CONSTRAINT `expense_categories_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`);

--
-- Constraints for table `fx_transactions`
--
ALTER TABLE `fx_transactions`
  ADD CONSTRAINT `fk_fx_client` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`),
  ADD CONSTRAINT `fx_transactions_ibfk_1` FOREIGN KEY (`cashier_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fx_transactions_ibfk_2` FOREIGN KEY (`traded_currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `fx_transactions_ibfk_3` FOREIGN KEY (`local_currency_id`) REFERENCES `currencies` (`id`),
  ADD CONSTRAINT `fx_transactions_ibfk_4` FOREIGN KEY (`exchange_rate_id`) REFERENCES `exchange_rates` (`id`);

--
-- Constraints for table `journal_entries`
--
ALTER TABLE `journal_entries`
  ADD CONSTRAINT `journal_entries_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `journal_entries_ibfk_journal` FOREIGN KEY (`journal_id`) REFERENCES `journals` (`id`) ON DELETE RESTRICT;

--
-- Constraints for table `journal_lines`
--
ALTER TABLE `journal_lines`
  ADD CONSTRAINT `journal_lines_ibfk_1` FOREIGN KEY (`journal_entry_id`) REFERENCES `journal_entries` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `journal_lines_ibfk_2` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`),
  ADD CONSTRAINT `journal_lines_ibfk_3` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`);

--
-- Constraints for table `menu_items`
--
ALTER TABLE `menu_items`
  ADD CONSTRAINT `menu_items_ibfk_1` FOREIGN KEY (`parent_id`) REFERENCES `menu_items` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD CONSTRAINT `role_permissions_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `role_permissions_ibfk_2` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `user_roles`
--
ALTER TABLE `user_roles`
  ADD CONSTRAINT `user_roles_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `user_roles_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
