package com.senacdf.belezamobile.Login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.databinding.ActivityRecuperarSenhaNovaBinding;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.concurrent.Executors;

public class RecuperarSenhaNovaActivity extends AppCompatActivity {

    private ActivityRecuperarSenhaNovaBinding binding;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRecuperarSenhaNovaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email = getIntent().getStringExtra("email");

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnResetPassword.setOnClickListener(v -> redefinirSenha());
    }

    private void redefinirSenha() {
        if (binding.etNewPassword.getText() == null || binding.etConfirmNewPassword.getText() == null) return;

        String novaSenha = binding.etNewPassword.getText().toString().trim();
        String confirmarSenha = binding.etConfirmNewPassword.getText().toString().trim();

        if (novaSenha.isEmpty() || confirmarSenha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isStrongPassword(novaSenha)) {
            Toast.makeText(this, "A senha deve ter no mínimo 8 caracteres, com letra maiúscula, minúscula, número e caractere especial.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!novaSenha.equals(confirmarSenha)) {
            Toast.makeText(this, "As senhas não coincidem", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "E-mail não identificado", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnResetPassword.setEnabled(false);

        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = null;
            try {
                conexao = ConexaoMySQL.conectar();
                if (conexao != null) {
                    String senhaHashed = BCrypt.hashpw(novaSenha, BCrypt.gensalt());
                    PreparedStatement ps = conexao.prepareStatement("UPDATE usuario SET senha = ? WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))");
                    ps.setString(1, senhaHashed);
                    ps.setString(2, email);
                    int affected = ps.executeUpdate();
                    ps.close();

                    if (affected > 0) {
                        try {
                            PreparedStatement psClean = conexao.prepareStatement(
                                "DELETE FROM passwordresettoken WHERE id_usuario IN (SELECT id_usuario FROM usuario WHERE LOWER(TRIM(email)) = LOWER(TRIM(?)))"
                            );
                            psClean.setString(1, email);
                            psClean.executeUpdate();
                            psClean.close();
                        } catch (Exception exDel) {
                            android.util.Log.w("RecuperarSenhaNova", "Erro ao limpar tokens residuais", exDel);
                        }
                    }

                    runOnUiThread(() -> {
                        if (affected > 0) {
                            Toast.makeText(RecuperarSenhaNovaActivity.this, "Senha redefinida com sucesso!", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(RecuperarSenhaNovaActivity.this, Login.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(RecuperarSenhaNovaActivity.this, "Erro ao atualizar a senha", Toast.LENGTH_SHORT).show();
                            binding.btnResetPassword.setEnabled(true);
                        }
                    });
                    ConexaoMySQL.fecharConexao(conexao);
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(RecuperarSenhaNovaActivity.this, "Erro ao conectar ao servidor", Toast.LENGTH_SHORT).show();
                        binding.btnResetPassword.setEnabled(true);
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(RecuperarSenhaNovaActivity.this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    binding.btnResetPassword.setEnabled(true);
                });
            } finally {
                if (conexao != null) {
                    ConexaoMySQL.fecharConexao(conexao);
                }
            }
        });
    }

    private boolean isStrongPassword(String password) {
        if (password.length() < 8) return false;
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
}
