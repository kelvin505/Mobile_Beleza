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
import com.senacdf.belezamobile.databinding.ActivityRecuperarSenhaEmailBinding;
import com.senacdf.belezamobile.util.EmailSender;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Random;
import java.util.concurrent.Executors;

public class RecuperarSenhaEmailActivity extends AppCompatActivity {

    private ActivityRecuperarSenhaEmailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRecuperarSenhaEmailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnSendCode.setOnClickListener(v -> verificarEmailEEnviarCodigo());

        binding.tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void verificarEmailEEnviarCodigo() {
        if (binding.etEmailRecovery.getText() == null) return;
        String email = binding.etEmailRecovery.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Preencha o campo de e-mail", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            Toast.makeText(this, "E-mail inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnSendCode.setEnabled(false);
        binding.progressBarRecovery.setVisibility(android.view.View.VISIBLE);

        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = null;
            try {
                conexao = ConexaoMySQL.conectar();
                if (conexao != null) {
                    PreparedStatement ps = conexao.prepareStatement("SELECT id_usuario FROM usuario WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))");
                    ps.setString(1, email);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        int idUsuario = rs.getInt("id_usuario");
                        
                        // Gerar código de 6 dígitos
                        String codigo = String.format("%06d", new Random().nextInt(1000000));
                        
                        // Remover tokens anteriores para este usuário
                        try {
                            PreparedStatement psDel = conexao.prepareStatement("DELETE FROM passwordresettoken WHERE id_usuario = ?");
                            psDel.setInt(1, idUsuario);
                            psDel.executeUpdate();
                            psDel.close();
                        } catch (Exception delEx) {
                            android.util.Log.w("RecuperarSenhaEmail", "Erro ao limpar tokens antigos", delEx);
                        }

                        // Salvar novo token com expiração de 10 minutos no MySQL
                        PreparedStatement psIns = conexao.prepareStatement("INSERT INTO passwordresettoken (token, data_expiracao, id_usuario) VALUES (?, DATE_ADD(NOW(), INTERVAL 10 MINUTE), ?)");
                        psIns.setString(1, codigo);
                        psIns.setInt(2, idUsuario);
                        psIns.executeUpdate();
                        psIns.close();

                        try {
                            EmailSender.enviarCodigo(email, codigo);
                            runOnUiThread(() -> {
                                binding.btnSendCode.setEnabled(true);
                                binding.progressBarRecovery.setVisibility(android.view.View.GONE);
                                Toast.makeText(RecuperarSenhaEmailActivity.this, "Código enviado para o seu e-mail com sucesso!", Toast.LENGTH_LONG).show();
                                
                                Intent intent = new Intent(RecuperarSenhaEmailActivity.this, RecuperarSenhaCodigoActivity.class);
                                intent.putExtra("email", email);
                                startActivity(intent);
                            });
                        } catch (Exception mailEx) {
                            android.util.Log.e("EmailSender", "Erro ao enviar e-mail", mailEx);
                            runOnUiThread(() -> {
                                binding.btnSendCode.setEnabled(true);
                                binding.progressBarRecovery.setVisibility(android.view.View.GONE);
                                Toast.makeText(RecuperarSenhaEmailActivity.this, "Erro ao enviar e-mail: " + mailEx.getMessage(), Toast.LENGTH_LONG).show();
                                
                                Intent intent = new Intent(RecuperarSenhaEmailActivity.this, RecuperarSenhaCodigoActivity.class);
                                intent.putExtra("email", email);
                                startActivity(intent);
                            });
                        }
                    } else {
                        runOnUiThread(() -> {
                            binding.btnSendCode.setEnabled(true);
                            binding.progressBarRecovery.setVisibility(android.view.View.GONE);
                            Toast.makeText(RecuperarSenhaEmailActivity.this, "E-mail não cadastrado no sistema", Toast.LENGTH_SHORT).show();
                        });
                    }
                    rs.close();
                    ps.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } else {
                    runOnUiThread(() -> {
                        binding.btnSendCode.setEnabled(true);
                        binding.progressBarRecovery.setVisibility(android.view.View.GONE);
                        Toast.makeText(RecuperarSenhaEmailActivity.this, "Erro ao conectar ao servidor", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    binding.btnSendCode.setEnabled(true);
                    binding.progressBarRecovery.setVisibility(android.view.View.GONE);
                    Toast.makeText(RecuperarSenhaEmailActivity.this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } finally {
                if (conexao != null) {
                    ConexaoMySQL.fecharConexao(conexao);
                }
            }
        });
    }
}
