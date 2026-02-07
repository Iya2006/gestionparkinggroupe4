-- Mettre à jour tous les tarifs existants pour SUPPRIMER la période de grâce (0 minute)
UPDATE pricing_tiers SET grace_period_minutes = 0 WHERE grace_period_minutes > 0;

-- Vérification
SELECT tier_name, grace_period_minutes FROM pricing_tiers;
