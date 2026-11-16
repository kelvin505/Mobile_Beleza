package com.senacdf.belezamobile.Login;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.ActivityRecuperarSenhaCodigoBinding;
import com.senacdf.belezamobile.util.EmailSender;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Executors;

public class RecuperarSenhaCodigoActivity extends AppCompatActivity {

    private ActivityRecuperarSenhaCodigoBinding binding;
    private String email;
    private CountDownTimer countDownTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityRecuperarSenhaCodigoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email = getIntent().getStringExtra("email");

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnVerifyCode.setOnClickListener(v -> verificarCodigo());
        binding.btnResendCode.setOnClickListener(v -> reenviarCodigo());

        iniciarContadorCooldown();
    }

    private void iniciarContadorCooldown() {
        binding.btnResendCode.setEnabled(false);
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        // 3 minutos = 180.000 ms
        countDownTimer = new CountDownTimer(180000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = (millisUntilFinished / 1000) / 60;
                long seconds = (millisUntilFinished / 1000) % 60;
                String timeFormatted = String.format(Locale.getDefault(), "Reenviar Código (%02d:%02d)", minutes, seconds);
                binding.btnResendCode.setText(timeFormatted);
            }

            @Override
            public void onFinish() {
                binding.btnResendCode.setEnabled(true);
                binding.btnResendCode.setText(getString(R.string.btn_resend_code));
            }
        }.start();
    }

    private void reenviarCodigo() {
        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "E-mail não identificado", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnResendCode.setEnabled(false);
        Toast.makeText(this, "Enviando novo código...", Toast.LENGTH_SHORT).show();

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
                        String novoCodigo = String.format(Locale.getDefault(), "%06d", new Random().nextInt(1000000));

                        try {
                            PreparedStatement psDel = conexao.prepareStatement("DELETE FROM passwordresettoken WHERE id_usuario = ?");
                            psDel.setInt(1, idUsuario);
                            psDel.executeUpdate();
                            psDel.close();
                        } catch (Exception ignored) {}

                        PreparedStatement psIns = conexao.prepareStatement("INSERT INTO passwordresettoken (token, data_expiracao, id_usuario) VALUES (?, DATE_ADD(NOW(), INTERVAL 10 MINUTE), ?)");
                        psIns.setString(1, novoCodigo);
                        psIns.setInt(2, idUsuario);
                        psIns.executeUpdate();
                        psIns.close();

                        try {
                            EmailSender.enviarCodigo(email, novoCodigo);
                            runOnUiThread(() -> {
                                Toast.makeText(RecuperarSenhaCodigoActivity.this, "Novo código enviado com sucesso!", Toast.LENGTH_LONG).show();
                                iniciarContadorCooldown();
                            });
                        } catch (Exception mailEx) {
                            runOnUiThread(() -> {
                                Toast.makeText(RecuperarSenhaCodigoActivity.this, "Erro ao enviar e-mail: " + mailEx.getMessage(), Toast.LENGTH_LONG).show();
                                binding.btnResendCode.setEnabled(true);
                                binding.btnResendCode.setText("Reenviar Código");
                            });
                        }
                    } else {
                        runOnUiThread(() -> {
                            Toast.makeText(RecuperarSenhaCodigoActivity.this, "E-mail não encontrado", Toast.LENGTH_SHORT).show();
                            binding.btnResendCode.setEnabled(true);
                            binding.btnResendCode.setText("Reenviar Código");
                        });
                    }
                    rs.close();
                    ps.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(RecuperarSenhaCodigoActivity.this, "Erro ao conectar ao servidor", Toast.LENGTH_SHORT).show();
                        binding.btnResendCode.setEnabled(true);
                        binding.btnResendCode.setText("Reenviar Código");
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(RecuperarSenhaCodigoActivity.this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    binding.btnResendCode.setEnabled(true);
                    binding.btnResendCode.setText("Reenviar Código");
                });
            } finally {
                if (conexao != null) {
                    ConexaoMySQL.fecharConexao(conexao);
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    private void verificarCodigo() {
        if (binding.etCode.getText() == null) return;
        String enteredCode = binding.etCode.getText().toString().trim();

        if (enteredCode.isEmpty()) {
            Toast.makeText(this, "Digite o código de verificação", Toast.LENGTH_SHORT).show();
            return;
        }

        if (enteredCode.length() < 6) {
            Toast.makeText(this, "O código deve ter 6 dígitos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "E-mail não identificado", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnVerifyCode.setEnabled(false);
        binding.progressBarCode.setVisibility(View.VISIBLE);

        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = null;
            try {
                conexao = ConexaoMySQL.conectar();
                if (conexao != null) {
                    String sql = "SELECT p.id_usuario, (p.data_expiracao > NOW()) AS is_valido " +
                                 "FROM passwordresettoken p " +
                                 "JOIN usuario u ON p.id_usuario = u.id_usuario " +
                                 "WHERE LOWER(TRIM(u.email)) = LOWER(TRIM(?)) AND p.token = ?";
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setString(1, email);
                    ps.setString(2, enteredCode);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        int idUsuario = rs.getInt("id_usuario");
                        boolean isValido = rs.getBoolean("is_valido");

                        if (isValido) {
                            try {
                                PreparedStatement psDel = conexao.prepareStatement("DELETE FROM passwordresettoken WHERE id_usuario = ?");
                                psDel.setInt(1, idUsuario);
                                psDel.executeUpdate();
                                psDel.close();
                            } catch (Exception delEx) {
                                android.util.Log.w("RecuperarSenhaCodigo", "Erro ao apagar token", delEx);
                            }

                            runOnUiThread(() -> {
                                binding.btnVerifyCode.setEnabled(true);
                                binding.progressBarCode.setVisibility(View.GONE);
                                Toast.makeText(RecuperarSenhaCodigoActivity.this, "Código verificado com sucesso!", Toast.LENGTH_SHORT).show();
                                
                                Intent intent = new Intent(RecuperarSenhaCodigoActivity.this, RecuperarSenhaNovaActivity.class);
                                intent.putExtra("email", email);
                                startActivity(intent);
                                finish();
                            });
                        } else {
                            runOnUiThread(() -> {
                                binding.btnVerifyCode.setEnabled(true);
                                binding.progressBarCode.setVisibility(View.GONE);
                                Toast.makeText(RecuperarSenhaCodigoActivity.this, "Código expirado. Por favor, solicite um novo código.", Toast.LENGTH_LONG).show();
                            });
                        }
                    } else {
                        runOnUiThread(() -> {
                            binding.btnVerifyCode.setEnabled(true);
                            binding.progressBarCode.setVisibility(View.GONE);
                            Toast.makeText(RecuperarSenhaCodigoActivity.this, "Código incorreto. Tente novamente.", Toast.LENGTH_SHORT).show();
                        });
                    }

                    rs.close();
                    ps.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } else {
                    runOnUiThread(() -> {
                        binding.btnVerifyCode.setEnabled(true);
                        binding.progressBarCode.setVisibility(View.GONE);
                        Toast.makeText(RecuperarSenhaCodigoActivity.this, "Erro ao conectar ao servidor", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    binding.btnVerifyCode.setEnabled(true);
                    binding.progressBarCode.setVisibility(View.GONE);
                    Toast.makeText(RecuperarSenhaCodigoActivity.this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } finally {
                if (conexao != null) {
                    ConexaoMySQL.fecharConexao(conexao);
                }
            }
        });
    }
}
