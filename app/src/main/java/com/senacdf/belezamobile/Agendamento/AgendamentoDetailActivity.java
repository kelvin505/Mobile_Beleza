package com.senacdf.belezamobile.Agendamento;

import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.databinding.ActivityAgendamentoDetailBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class AgendamentoDetailActivity extends AppCompatActivity {

    private ActivityAgendamentoDetailBinding binding;
    private int idAgendamento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Locale locale = new Locale("pt", "BR");
        Locale.setDefault(locale);
        Resources resources = getResources();
        Configuration config = resources.getConfiguration();
        config.setLocale(locale);
        resources.updateConfiguration(config, resources.getDisplayMetrics());

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAgendamentoDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        idAgendamento = getIntent().getIntExtra("id_agendamento", -1);
        if (idAgendamento != -1) {
            carregarDetalhes();
        }

        binding.btnCancelAgendamentoDetail.setOnClickListener(v -> confirmarCancelamento());
    }

    private void carregarDetalhes() {
        new Thread(() -> {
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                String sql = "SELECT a.*, p.nome_produto, u.nome_unidade, d.hora_inicio, d.data_disponibilidade " +
                             "FROM agendamento a " +
                             "JOIN disponibilidade d ON a.id_disponibilidade = d.id_disponibilidade " +
                             "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                             "JOIN produto p ON pu.id_produto = p.id_produto " +
                             "JOIN unidade u ON pu.id_unidade = u.id_unidade " +
                             "WHERE a.id_agendamento = ?";
                try {
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setInt(1, idAgendamento);
                    ResultSet rs = ps.executeQuery();

                    if (rs.next()) {
                        String nomeUnidade = rs.getString("nome_unidade");
                        String nomeProduto = rs.getString("nome_produto");
                        String dataFormatada = formatarData(rs.getString("data_disponibilidade"));
                        String hora = rs.getString("hora_inicio");
                        if (hora != null && hora.length() >= 5) {
                            hora = hora.substring(0, 5);
                        }
                        String horaFinal = hora;
                        String situacao = rs.getString("situacao");

                        runOnUiThread(() -> {
                            if (binding == null) return;
                            binding.tvUnitNameDetail.setText(nomeUnidade);
                            binding.tvServiceNameDetail.setText(nomeProduto);
                            binding.tvDateDetail.setText(dataFormatada);
                            binding.tvTimeDetail.setText(horaFinal);
                            binding.tvStatusDetail.setText("Status: " + situacao);

                            if (situacao.equalsIgnoreCase("Cancelado")) {
                                binding.btnCancelAgendamentoDetail.setVisibility(View.GONE);
                            }
                        });
                    }

                    rs.close(); ps.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) {
                    runOnUiThread(() ->
                        Toast.makeText(AgendamentoDetailActivity.this, "Erro ao carregar detalhes", Toast.LENGTH_SHORT).show()
                    );
                }
            }
        }).start();
    }

    private void confirmarCancelamento() {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar Agendamento")
                .setMessage("Deseja realmente cancelar?")
                .setPositiveButton("Sim", (dialog, which) -> cancelarNoBanco())
                .setNegativeButton("Não", null)
                .show();
    }

    private String formatarData(String dataIso) {
        if (dataIso == null || dataIso.length() < 10) return dataIso;
        try {
            String[] partes = dataIso.split("-");
            if (partes.length == 3) {
                return partes[2] + "/" + partes[1] + "/" + partes[0];
            }
        } catch (Exception ignored) {}
        return dataIso;
    }

    private void cancelarNoBanco() {
        new Thread(() -> {
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                String sql = "UPDATE agendamento SET situacao = 'Cancelado' WHERE id_agendamento = ?";
                try {
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setInt(1, idAgendamento);
                    boolean sucesso = ps.executeUpdate() > 0;
                    ps.close();
                    ConexaoMySQL.fecharConexao(conexao);

                    runOnUiThread(() -> {
                        if (sucesso) {
                            Toast.makeText(AgendamentoDetailActivity.this, "Cancelado com sucesso!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AgendamentoDetailActivity.this, "Erro ao cancelar", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (SQLException e) {
                    runOnUiThread(() ->
                        Toast.makeText(AgendamentoDetailActivity.this, "Erro ao cancelar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
            }
        }).start();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}