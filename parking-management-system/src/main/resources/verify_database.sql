-- ============================================
-- DATABASE VERIFICATION AND ALIGNMENT SCRIPT
-- ============================================
-- This script checks your current database structure and aligns it with the application code

USE parking_management;

-- ============================================
-- STEP 1: VERIFY CURRENT STRUCTURE
-- ============================================

SELECT '=== CHECKING JOURNAL_ACTIVITES TABLE ===' as '';

-- Check if table exists and show its structure
SHOW TABLES LIKE 'journal_activites';
DESCRIBE journal_activites;

-- ============================================
-- STEP 2: FIX COLUMN NAME IF NEEDED
-- ============================================

SELECT '=== FIXING COLUMN NAME ===' as '';

-- Check if we need to rename id_journal to id_log
-- This query will show if id_journal exists
SELECT COLUMN_NAME 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'parking_management' 
  AND TABLE_NAME = 'journal_activites' 
  AND COLUMN_NAME = 'id_journal';

-- ALTER TABLE journal_activites CHANGE COLUMN id_journal id_log BIGINT AUTO_INCREMENT;

-- Check if we need to add photo_path to utilisateurs
SELECT count(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = 'parking_management' AND TABLE_NAME = 'utilisateurs' AND COLUMN_NAME = 'photo_path';
-- If the above returns 0, run:
-- ALTER TABLE utilisateurs ADD COLUMN photo_path VARCHAR(255) DEFAULT NULL;

-- ============================================
-- STEP 3: VERIFY ALL TABLES EXIST
-- ============================================

SELECT '=== VERIFYING ALL REQUIRED TABLES ===' as '';

SELECT 
    TABLE_NAME,
    TABLE_ROWS,
    CREATE_TIME
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_SCHEMA = 'parking_management'
ORDER BY TABLE_NAME;

-- ============================================
-- STEP 4: CHECK DATA INTEGRITY
-- ============================================

SELECT '=== CHECKING DATA COUNTS ===' as '';

SELECT 'Users' as table_name, COUNT(*) as count FROM utilisateurs
UNION ALL
SELECT 'Roles', COUNT(*) FROM roles
UNION ALL
SELECT 'Vehicles', COUNT(*) FROM vehicules
UNION ALL
SELECT 'Vehicle Types', COUNT(*) FROM types_vehicules
UNION ALL
SELECT 'Parking Zones', COUNT(*) FROM zones_parking
UNION ALL
SELECT 'Parking Spots', COUNT(*) FROM places_parking
UNION ALL
SELECT 'Tariffs', COUNT(*) FROM tarifs
UNION ALL
SELECT 'Active Sessions', COUNT(*) FROM stationnements WHERE statut = 'EN_COURS'
UNION ALL
SELECT 'Completed Sessions', COUNT(*) FROM stationnements WHERE statut = 'TERMINE'
UNION ALL
SELECT 'Payments', COUNT(*) FROM paiements
UNION ALL
SELECT 'Activity Logs', COUNT(*) FROM journal_activites;

-- ============================================
-- STEP 5: SHOW RECENT ACTIVITY LOGS
-- ============================================

SELECT '=== RECENT ACTIVITY LOGS ===' as '';

SELECT 
    id_log,
    id_utilisateur,
    action,
    module,
    description,
    date_action
FROM journal_activites
ORDER BY date_action DESC
LIMIT 10;

-- ============================================
-- STEP 6: CHECK FOR ORPHANED DATA
-- ============================================

SELECT '=== CHECKING FOR ORPHANED RECORDS ===' as '';

-- Check for sessions without vehicles
SELECT 'Sessions without vehicles' as issue, COUNT(*) as count
FROM stationnements s
LEFT JOIN vehicules v ON s.id_vehicule = v.id_vehicule
WHERE v.id_vehicule IS NULL;

-- Check for payments without sessions
SELECT 'Payments without sessions' as issue, COUNT(*) as count
FROM paiements p
LEFT JOIN stationnements s ON p.id_stationnement = s.id_stationnement
WHERE s.id_stationnement IS NULL;

-- ============================================
-- STEP 7: VERIFY INDEXES
-- ============================================

SELECT '=== CHECKING INDEXES ===' as '';

SELECT 
    TABLE_NAME,
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX
FROM INFORMATION_SCHEMA.STATISTICS
WHERE TABLE_SCHEMA = 'parking_management'
  AND TABLE_NAME = 'journal_activites'
ORDER BY INDEX_NAME, SEQ_IN_INDEX;

-- ============================================
-- END OF VERIFICATION SCRIPT
-- ============================================

SELECT '=== VERIFICATION COMPLETE ===' as '';
