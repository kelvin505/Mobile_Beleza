package com.senacdf.belezamobile.Login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.Cadastro.Cadastro;
import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.MainActivity;
import com.senacdf.belezamobile.databinding.ActivityLoginBinding;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.Executors;

public class Login extends AppCompatActivity {

    private static final String TAG = "Login";
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Limitar e-mail para no máximo 64 caracteres antes do '@'
        InputFilter emailLocalPartFilter = (source, start, end, dest, dstart, dend) -> {
            StringBuilder builder = new StringBuilder(dest);
            builder.replace(dstart, dend, source.subSequence(start, end).toString());
            String newText = builder.toString();
            int atIndex = newText.indexOf('@');
            String localPart = (atIndex != -1) ? newText.substring(0, atIndex) : newText;
            if (localPart.length() > 64) {
                return "";
            }
            return null;
        };
        binding.etEmail.setFilters(new InputFilter[]{emailLocalPartFilter});

        // Limitar senha para no máximo 150 caracteres
        binding.etPassword.setFilters(new InputFilter[]{new InputFilter.LengthFilter(150)});

        binding.btnLogin.setOnClickListener(v -> realizarLogin());

        binding.tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, Cadastro.class);
            startActivity(intent);
        });

        binding.tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, RecuperarSenhaEmailActivity.class);
            startActivity(intent);
        });

        // Preenchimento automático do e-mail (Lembrar último e-mail)
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String ultimoEmail = preferences.getString("last_email", "");
        if (!ultimoEmail.isEmpty()) {
            binding.etEmail.setText(ultimoEmail);
        }
    }

    private void realizarLogin() {
        if (binding.etEmail.getText() == null || binding.etPassword.getText() == null) return;

        String email = binding.etEmail.getText().toString().trim();
        String senha = binding.etPassword.getText().toString().trim();

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int atPos = email.indexOf('@');
        String localPart = (atPos != -1) ? email.substring(0, atPos) : email;
        if (localPart.length() > 64) {
            Toast.makeText(this, "O e-mail deve ter no máximo 64 caracteres antes do '@'", Toast.LENGTH_SHORT).show();
            return;
        }

        if (senha.length() > 150) {
            Toast.makeText(this, "A senha deve ter no máximo 150 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        mostrarCarregamento(true);

        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = null;
            try {
                conexao = ConexaoMySQL.conectar();
                if (conexao != null) {
                    String sql = "SELECT * FROM usuario WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))";
                    PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                    preparedStatement.setString(1, email);

                    ResultSet resultSet = preparedStatement.executeQuery();

                    if (resultSet.next()) {
                        String senhaHashed = resultSet.getString("senha");

                        boolean senhaValida = false;
                        if (senhaHashed != null) {
                            String hashLimpa = senhaHashed.trim();
                            if (hashLimpa.startsWith("$2")) {
                                try {
                                    senhaValida = BCrypt.checkpw(senha, hashLimpa);
                                } catch (Exception ex) {
                                    Log.e(TAG, "Erro ao verificar BCrypt, tentando comparação direta", ex);
                                    senhaValida = senha.equals(senhaHashed) || senha.equals(hashLimpa);
                                }
                            } else {
                                senhaValida = senha.equals(senhaHashed) || senha.equals(hashLimpa);
                            }
                        }

                        if (senhaValida) {
                            // Login com sucesso
                            String nomeUsuario = resultSet.getString("nome_usuario");
                            int idUsuario = resultSet.getInt("id_usuario");
                            
                            // Verificar se é instrutor (Admin) isoladamente
                            int nivel = 1;
                            try {
                                PreparedStatement psAdmin = conexao.prepareStatement("SELECT id_instrutor FROM instrutor WHERE id_usuario = ?");
                                psAdmin.setInt(1, idUsuario);
                                ResultSet rsAdmin = psAdmin.executeQuery();
                                if (rsAdmin.next()) {
                                    nivel = 2;
                                }
                                rsAdmin.close();
                                psAdmin.close();
                            } catch (Exception e) {
                                Log.w(TAG, "Não foi possível verificar status de instrutor: " + e.getMessage());
                            }

                            // Salvar dados do usuário
                            SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
                            SharedPreferences.Editor editor = preferences.edit();
                            editor.putInt("id_usuario", idUsuario);
                            editor.putString("nome_usuario", nomeUsuario);
                            editor.putInt("user_level", nivel);
                            editor.putString("last_email", email);
                            editor.apply();

                            runOnUiThread(() -> {
                                mostrarCarregamento(false);
                                //Toast.makeText(Login.this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(Login.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            });
                            
                            resultSet.close();
                            preparedStatement.close();
                            ConexaoMySQL.fecharConexao(conexao);
                            return;
                        } else {
                            // Falha na senha
                            mostrarMensagem("E-mail ou senha incorretos");
                        }

                        resultSet.close();
                        preparedStatement.close();
                    } else {
                        // Usuário não encontrado
                        mostrarMensagem("E-mail ou senha incorretos");
                    }

                    ConexaoMySQL.fecharConexao(conexao);
                } else {
                    String erro = ConexaoMySQL.getLastError();
                    if (erro == null || erro.trim().isEmpty()) {
                        erro = "Verifique a conexão de rede ou as configurações do servidor";
                    }
                    mostrarMensagem("Erro ao conectar ao servidor: " + erro);
                }
            } catch (Throwable e) {
                Log.e(TAG, "Erro no login", e);
                mostrarMensagem("Erro no login: " + e.getMessage());
            } finally {
                if (conexao != null) {
                    ConexaoMySQL.fecharConexao(conexao);
                }
                runOnUiThread(() -> mostrarCarregamento(false));
            }
        });
    }

    private void mostrarCarregamento(boolean carregando) {
        if (binding.progressBarLogin != null) {
            binding.progressBarLogin.setVisibility(carregando ? View.VISIBLE : View.GONE);
        }
        binding.btnLogin.setEnabled(!carregando);
        binding.etEmail.setEnabled(!carregando);
        binding.etPassword.setEnabled(!carregando);
    }

    private void mostrarMensagem(String mensagem) {
        runOnUiThread(() -> {
            mostrarCarregamento(false);
            Toast.makeText(Login.this, mensagem, Toast.LENGTH_LONG).show();
        });
    }
}
