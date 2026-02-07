package com.parking.util;

import com.parking.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestionnaire de connexions à la base de données
 * Implémente un pool de connexions simple
 * Pattern Singleton
 * 
 * @author Groupe 4
 * @version 1.0.0
 */
public class DatabaseConnection {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);

    private static final String URL = AppConfig.getDatabaseUrl();
    private static final String USERNAME = AppConfig.getDatabaseUsername();
    private static final String PASSWORD = AppConfig.getDatabasePassword();
    private static final String DRIVER = AppConfig.getDatabaseDriver();

    private static final int POOL_SIZE = AppConfig.getConnectionPoolMaxSize();
    private static final List<Connection> connectionPool = new ArrayList<>();
    private static final List<Connection> usedConnections = new ArrayList<>();

    private static boolean initialized = false;

    // Empêcher l'instanciation
    private DatabaseConnection() {
    }

    /**
     * Initialise le pool de connexions
     */
    private static synchronized void initializePool() {
        if (initialized) {
            return;
        }

        try {
            // Charger le driver MySQL
            Class.forName(DRIVER);
            logger.info("Driver MySQL chargé avec succès");

            // Créer les connexions initiales
            int minSize = AppConfig.getConnectionPoolMinSize();
            for (int i = 0; i < minSize; i++) {
                connectionPool.add(createConnection());
            }

            initialized = true;
            logger.info("Pool de connexions initialisé avec {} connexions", minSize);

        } catch (ClassNotFoundException e) {
            logger.error("Driver MySQL introuvable", e);
            throw new RuntimeException("Driver MySQL introuvable", e);
        } catch (SQLException e) {
            logger.error("Erreur lors de l'initialisation du pool", e);
            throw new RuntimeException("Erreur lors de l'initialisation du pool", e);
        }
    }

    /**
     * Crée une nouvelle connexion physique
     */
    private static Connection createConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        logger.debug("Nouvelle connexion physique créée");
        return connection;
    }

    /**
     * Récupère une connexion du pool (enveloppée dans un wrapper auto-close)
     * 
     * @return Connexion disponible
     * @throws SQLException Si aucune connexion disponible
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (!initialized) {
            initializePool();
        }

        if (connectionPool.isEmpty()) {
            if (usedConnections.size() < POOL_SIZE) {
                connectionPool.add(createConnection());
                logger.debug("Nouvelle connexion ajoutée au pool (total utilisées: {})", usedConnections.size());
            } else {
                logger.warn("Pool de connexions saturé ({} utilisées). Attente...", usedConnections.size());
                throw new SQLException("Aucune connexion disponible dans le pool");
            }
        }

        Connection rawConnection = connectionPool.remove(connectionPool.size() - 1);

        // Vérifier validité
        if (!isConnectionValid(rawConnection)) {
            logger.warn("Connexion invalide détectée, remplacement...");
            try {
                if (rawConnection != null)
                    rawConnection.close();
            } catch (Exception e) {
                /* ignore */ }
            rawConnection = createConnection();
        }

        // Initialiser ou réinitialiser l'état de la connexion (AutoCommit = true par
        // défaut)
        try {
            if (!rawConnection.getAutoCommit()) {
                rawConnection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            logger.warn("Erreur lors du reset de l'autoCommit, remplacement de la connexion...");
            try {
                closePhysicalConnection(rawConnection);
            } catch (Exception ex) {
                // Ignore
            }
            rawConnection = createConnection();
        }

        usedConnections.add(rawConnection);
        logger.debug("Connexion allouée (Pool: {} free, {} used)", connectionPool.size(), usedConnections.size());

        // Retourne un wrapper qui appellera releaseConnection() au lieu de close()
        return new AutoCloseConnectionWrapper(rawConnection);
    }

    private static boolean isConnectionValid(Connection conn) {
        try {
            return conn != null && !conn.isClosed() && conn.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Libère une connexion et la retourne au pool
     */
    public static synchronized void releaseConnection(Connection connection) {
        if (connection == null)
            return;

        Connection rawConnection = connection;
        // Si c'est notre wrapper, on récupère la vraie connexion
        if (connection instanceof AutoCloseConnectionWrapper) {
            rawConnection = ((AutoCloseConnectionWrapper) connection).getDelegate();
        }

        boolean removed = usedConnections.remove(rawConnection);
        if (!removed) {
            // Déjà libérée ou inconnue
            return;
        }

        if (isConnectionValid(rawConnection)) {
            connectionPool.add(rawConnection);
            logger.debug("Connexion retournée au pool (Pool: {} free, {} used)", connectionPool.size(),
                    usedConnections.size());
        } else {
            logger.warn("Connexion retournée invalide, fermeture définitive.");
            closePhysicalConnection(rawConnection);
        }
    }

    /**
     * Ferme toutes les connexions du pool
     */
    public static synchronized void closePool() {
        logger.info("Fermeture du pool de connexions...");
        for (Connection c : usedConnections)
            closePhysicalConnection(c);
        usedConnections.clear();
        for (Connection c : connectionPool)
            closePhysicalConnection(c);
        connectionPool.clear();
        initialized = false;
        logger.info("Pool fermé.");
    }

    private static void closePhysicalConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                logger.error("Erreur fermeture connexion physique", e);
            }
        }
    }

    /**
     * Teste la connexion à la base de données
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(2);
        } catch (SQLException e) {
            logger.error("Échec du test de connexion", e);
            return false;
        }
    }

    public static synchronized String getPoolStats() {
        return String.format("Pool: %d disponibles, %d utilisées, %d max",
                connectionPool.size(),
                usedConnections.size(),
                POOL_SIZE);
    }

    // Rétrocompatibilité (alias)
    public static Connection getAutoCloseConnection() throws SQLException {
        return getConnection();
    }

    /**
     * Wrapper pour connexion avec auto-close qui retourne au pool
     */
    private static class AutoCloseConnectionWrapper implements Connection {
        private final Connection delegate;

        public AutoCloseConnectionWrapper(Connection connection) {
            this.delegate = connection;
        }

        public Connection getDelegate() {
            return delegate;
        }

        @Override
        public void close() throws SQLException {
            // Au lieu de fermer, on retourne au pool
            releaseConnection(delegate);
        }

        // --- Délégation standard ---
        @Override
        public java.sql.Statement createStatement() throws SQLException {
            return delegate.createStatement();
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql) throws SQLException {
            return delegate.prepareStatement(sql);
        }

        @Override
        public java.sql.CallableStatement prepareCall(String sql) throws SQLException {
            return delegate.prepareCall(sql);
        }

        @Override
        public String nativeSQL(String sql) throws SQLException {
            return delegate.nativeSQL(sql);
        }

        @Override
        public void setAutoCommit(boolean autoCommit) throws SQLException {
            delegate.setAutoCommit(autoCommit);
        }

        @Override
        public boolean getAutoCommit() throws SQLException {
            return delegate.getAutoCommit();
        }

        @Override
        public void commit() throws SQLException {
            delegate.commit();
        }

        @Override
        public void rollback() throws SQLException {
            delegate.rollback();
        }

        @Override
        public boolean isClosed() throws SQLException {
            return delegate.isClosed();
        } // Logique: wrapper ouvert tant que pas close(), mais ici on proxy

        @Override
        public java.sql.DatabaseMetaData getMetaData() throws SQLException {
            return delegate.getMetaData();
        }

        @Override
        public void setReadOnly(boolean readOnly) throws SQLException {
            delegate.setReadOnly(readOnly);
        }

        @Override
        public boolean isReadOnly() throws SQLException {
            return delegate.isReadOnly();
        }

        @Override
        public void setCatalog(String catalog) throws SQLException {
            delegate.setCatalog(catalog);
        }

        @Override
        public String getCatalog() throws SQLException {
            return delegate.getCatalog();
        }

        @Override
        public void setTransactionIsolation(int level) throws SQLException {
            delegate.setTransactionIsolation(level);
        }

        @Override
        public int getTransactionIsolation() throws SQLException {
            return delegate.getTransactionIsolation();
        }

        @Override
        public java.sql.SQLWarning getWarnings() throws SQLException {
            return delegate.getWarnings();
        }

        @Override
        public void clearWarnings() throws SQLException {
            delegate.clearWarnings();
        }

        @Override
        public java.sql.Statement createStatement(int resultSetType, int resultSetConcurrency) throws SQLException {
            return delegate.createStatement(resultSetType, resultSetConcurrency);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency)
                throws SQLException {
            return delegate.prepareStatement(sql, resultSetType, resultSetConcurrency);
        }

        @Override
        public java.sql.CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency)
                throws SQLException {
            return delegate.prepareCall(sql, resultSetType, resultSetConcurrency);
        }

        @Override
        public java.util.Map<String, Class<?>> getTypeMap() throws SQLException {
            return delegate.getTypeMap();
        }

        @Override
        public void setTypeMap(java.util.Map<String, Class<?>> map) throws SQLException {
            delegate.setTypeMap(map);
        }

        @Override
        public void setHoldability(int holdability) throws SQLException {
            delegate.setHoldability(holdability);
        }

        @Override
        public int getHoldability() throws SQLException {
            return delegate.getHoldability();
        }

        @Override
        public java.sql.Savepoint setSavepoint() throws SQLException {
            return delegate.setSavepoint();
        }

        @Override
        public java.sql.Savepoint setSavepoint(String name) throws SQLException {
            return delegate.setSavepoint(name);
        }

        @Override
        public void rollback(java.sql.Savepoint savepoint) throws SQLException {
            delegate.rollback(savepoint);
        }

        @Override
        public void releaseSavepoint(java.sql.Savepoint savepoint) throws SQLException {
            delegate.releaseSavepoint(savepoint);
        }

        @Override
        public java.sql.Statement createStatement(int resultSetType, int resultSetConcurrency, int resultSetHoldability)
                throws SQLException {
            return delegate.createStatement(resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency,
                int resultSetHoldability) throws SQLException {
            return delegate.prepareStatement(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        @Override
        public java.sql.CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency,
                int resultSetHoldability) throws SQLException {
            return delegate.prepareCall(sql, resultSetType, resultSetConcurrency, resultSetHoldability);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
            return delegate.prepareStatement(sql, autoGeneratedKeys);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
            return delegate.prepareStatement(sql, columnIndexes);
        }

        @Override
        public java.sql.PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
            return delegate.prepareStatement(sql, columnNames);
        }

        @Override
        public java.sql.Clob createClob() throws SQLException {
            return delegate.createClob();
        }

        @Override
        public java.sql.Blob createBlob() throws SQLException {
            return delegate.createBlob();
        }

        @Override
        public java.sql.NClob createNClob() throws SQLException {
            return delegate.createNClob();
        }

        @Override
        public java.sql.SQLXML createSQLXML() throws SQLException {
            return delegate.createSQLXML();
        }

        @Override
        public boolean isValid(int timeout) throws SQLException {
            return delegate.isValid(timeout);
        }

        @Override
        public void setClientInfo(String name, String value) throws java.sql.SQLClientInfoException {
            delegate.setClientInfo(name, value);
        }

        @Override
        public void setClientInfo(java.util.Properties properties) throws java.sql.SQLClientInfoException {
            delegate.setClientInfo(properties);
        }

        @Override
        public String getClientInfo(String name) throws SQLException {
            return delegate.getClientInfo(name);
        }

        @Override
        public java.util.Properties getClientInfo() throws SQLException {
            return delegate.getClientInfo();
        }

        @Override
        public java.sql.Array createArrayOf(String typeName, Object[] elements) throws SQLException {
            return delegate.createArrayOf(typeName, elements);
        }

        @Override
        public java.sql.Struct createStruct(String typeName, Object[] attributes) throws SQLException {
            return delegate.createStruct(typeName, attributes);
        }

        @Override
        public void setSchema(String schema) throws SQLException {
            delegate.setSchema(schema);
        }

        @Override
        public String getSchema() throws SQLException {
            return delegate.getSchema();
        }

        @Override
        public void abort(java.util.concurrent.Executor executor) throws SQLException {
            delegate.abort(executor);
        }

        @Override
        public void setNetworkTimeout(java.util.concurrent.Executor executor, int milliseconds) throws SQLException {
            delegate.setNetworkTimeout(executor, milliseconds);
        }

        @Override
        public int getNetworkTimeout() throws SQLException {
            return delegate.getNetworkTimeout();
        }

        @Override
        public <T> T unwrap(Class<T> iface) throws SQLException {
            return delegate.unwrap(iface);
        }

        @Override
        public boolean isWrapperFor(Class<?> iface) throws SQLException {
            return delegate.isWrapperFor(iface);
        }
    }
}