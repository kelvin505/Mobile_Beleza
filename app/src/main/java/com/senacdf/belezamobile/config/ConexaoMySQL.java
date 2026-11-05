package com.senacdf.belezamobile.config;

import android.os.StrictMode;
import android.util.Log;

import com.senacdf.belezamobile.BuildConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoMySQL {
    private static final String TAG = "ConexaoMySQL";
    private static final String URL = sanitize(BuildConfig.DB_URL);
    private static final String USUARIO = sanitize(BuildConfig.DB_USUARIO);
    private static final String SENHA = sanitize(BuildConfig.DB_SENHA);
    private static String lastError = "";

    private static String sanitize(String str) {
        if (str == null) return "";
        return str.trim().replace("\r", "").replace("\n", "");
    }

    public static String getLastError() {
        return lastError;
    }

    public static Connection conectar() {
        lastError = "";
        try {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                try {
                    Class.forName("com.mysql.jdbc.Driver");
                } catch (ClassNotFoundException ex) {
                    lastError = "Driver MySQL não encontrado: " + ex.getMessage();
                    Log.e(TAG, lastError, ex);
                    return null;
                }
            }

            StrictMode.ThreadPolicy policy = new
                    StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);

            String dbUrl = URL;
            if (dbUrl != null && !dbUrl.isEmpty()) {
                if (!dbUrl.contains("?")) {
                    dbUrl += "?useSSL=false&verifyServerCertificate=false&allowPublicKeyRetrieval=true&connectTimeout=10000&socketTimeout=10000";
                } else {
                    if (dbUrl.contains("useSSL=true") && !dbUrl.contains("verifyServerCertificate")) {
                        dbUrl += "&verifyServerCertificate=false";
                    }
                    if (!dbUrl.contains("allowPublicKeyRetrieval")) {
                        dbUrl += "&allowPublicKeyRetrieval=true";
                    }
                    if (!dbUrl.contains("connectTimeout")) {
                        dbUrl += "&connectTimeout=10000";
                    }
                    if (!dbUrl.contains("socketTimeout")) {
                        dbUrl += "&socketTimeout=10000";
                    }
                }
            }

            DriverManager.setLoginTimeout(10);
            return DriverManager.getConnection(dbUrl, USUARIO, SENHA);
        } catch (Throwable e) {
            lastError = e.getMessage() != null ? e.getMessage() : e.toString();
            Log.e(TAG, "Erro ao conectar ao banco de dados: " + lastError, e);
            return null;
        }
    }

    public static void fecharConexao(Connection conexao) {
        try {
            if (conexao != null) {
                conexao.close();
            }
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao fechar conexão: " + e.getMessage(), e);
        }
    }

}
