package com.parking.dao.impl;

import com.parking.dao.interfaces.PaymentDAO;
import com.parking.model.Payment;
import com.parking.util.DatabaseConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;           
import java.util.Optional;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class PaymentDAOImpl implements PaymentDAO {

    private static final Logger logger = LoggerFactory.getLogger(PaymentDAOImpl.class);

    private static final String INSERT_PAYMENT = 
        "INSERT INTO paiements (id_stationnement, montant_du, montant_paye, montant_rendu, mode_paiement, " +
        "id_tarif_applique, date_paiement, id_caissier, statut) " +
        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?, 'COMPLETE')";

    @Override
    public boolean recordPayment(Payment payment) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_PAYMENT)) {

            ps.setInt(1, payment.getIdStationnement());
            ps.setBigDecimal(2, payment.getMontantDu());
            ps.setBigDecimal(3, payment.getMontantPaye());
            ps.setBigDecimal(4, payment.getMontantRendu());
            ps.setString(5, payment.getModePaiement());
            ps.setObject(6, payment.getIdTarifApplique());
            ps.setInt(7, payment.getIdCaissier());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            logger.error("Erreur enregistrement paiement pour session {}", payment.getIdStationnement(), e);
            return false;
        }
    }

    // Méthodes GenericDAO
    @Override public Optional<Payment> findById(Integer id) { return Optional.empty(); }
    @Override public List<Payment> findAll() { return List.of(); }
    @Override public void save(Payment entity) {}
    @Override public void update(Payment entity) {}
    @Override public void delete(Payment entity) {}
    @Override public void deleteById(Integer id) {}
}