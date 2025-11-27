package edu.augusta.sccs.betting.mysql;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Simple DB service for betting application.
 * Uses a single SessionFactory from DbConfig (no sharding).
 */
public class BettingDbService {

    private static final Logger logger = Logger.getLogger(BettingDbService.class.getName());

    private final SessionFactory sessionFactory;

    public BettingDbService() {
        this.sessionFactory = DbConfig.getSessionFactory();
    }

    public PlaceBetResult placeBetWithIdempotency(
            String userId,
            String eventId,
            long amountCents,
            String selection,
            String idempotencyKey
    ) {
        Transaction tx = null;
        try (Session session = sessionFactory.openSession()) {
            tx = session.beginTransaction();

            // 1. Check existing idempotency record
            Query<DbIdempotencyRecord> idemQuery = session.createQuery(
                    "from DbIdempotencyRecord r where r.userId = :userId and r.idempotencyKey = :key",
                    DbIdempotencyRecord.class
            );
            idemQuery.setParameter("userId", userId);
            idemQuery.setParameter("key", idempotencyKey);

            DbIdempotencyRecord existingRecord = idemQuery.uniqueResult();
            if (existingRecord != null) {
                DbBet existingBet = session.get(DbBet.class, existingRecord.getBetId());
                if (tx != null) {
                    tx.commit();
                }
                boolean accepted = existingBet != null && "ACCEPTED".equals(existingBet.getStatus());
                return new PlaceBetResult(existingBet, false, accepted, "IDEMPOTENT_REUSE");
            }

            // 2. Get or create wallet
            DbWallet wallet = session.get(DbWallet.class, userId);
            if (wallet == null) {
                wallet = new DbWallet();
                wallet.setUserId(userId);
                wallet.setBalanceCents(100_000L); // starting demo balance
                session.persist(wallet);
            }

            // 3. Check funds
            if (wallet.getBalanceCents() < amountCents) {
                DbBet rejectedBet = createBet(session, userId, eventId, amountCents, selection, "REJECTED");
                createIdempotencyRecord(session, userId, idempotencyKey, rejectedBet.getId());
                tx.commit();
                return new PlaceBetResult(rejectedBet, true, false, "INSUFFICIENT_FUNDS");
            }

            // 4. Debit wallet and create bet
            wallet.setBalanceCents(wallet.getBalanceCents() - amountCents);
            session.merge(wallet);

            DbBet acceptedBet = createBet(session, userId, eventId, amountCents, selection, "ACCEPTED");
            createIdempotencyRecord(session, userId, idempotencyKey, acceptedBet.getId());

            tx.commit();
            return new PlaceBetResult(acceptedBet, true, true, null);

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            logger.severe("Error in placeBetWithIdempotency: " + e.getMessage());
            throw e;
        }
    }

    private DbBet createBet(Session session,
                            String userId,
                            String eventId,
                            long amountCents,
                            String selection,
                            String status) {
        DbBet bet = new DbBet();
        bet.setId(UUID.randomUUID().toString());
        bet.setUserId(userId);
        bet.setEventId(eventId);
        bet.setAmountCents(amountCents);
        bet.setSelection(selection);
        bet.setStatus(status);
        bet.setCreatedAt(Instant.now().toEpochMilli());
        session.persist(bet);
        return bet;
    }

    private DbIdempotencyRecord createIdempotencyRecord(Session session,
                                                        String userId,
                                                        String idempotencyKey,
                                                        String betId) {
        DbIdempotencyRecord record = new DbIdempotencyRecord();
        record.setId(UUID.randomUUID().toString());
        record.setUserId(userId);
        record.setIdempotencyKey(idempotencyKey);
        record.setBetId(betId);
        record.setCreatedAt(Instant.now().toEpochMilli());
        session.persist(record);
        return record;
    }

    public Optional<DbBet> getBetById(String betId) {
        try (Session session = sessionFactory.openSession()) {
            DbBet bet = session.get(DbBet.class, betId);
            return Optional.ofNullable(bet);
        }
    }

    public static class PlaceBetResult {
        private final DbBet bet;
        private final boolean createdNew;
        private final boolean accepted;
        private final String reason;

        public PlaceBetResult(DbBet bet, boolean createdNew, boolean accepted, String reason) {
            this.bet = bet;
            this.createdNew = createdNew;
            this.accepted = accepted;
            this.reason = reason;
        }

        public DbBet getBet() {
            return bet;
        }

        public boolean isCreatedNew() {
            return createdNew;
        }

        public boolean isAccepted() {
            return accepted;
        }

        public String getReason() {
            return reason;
        }
    }
}
