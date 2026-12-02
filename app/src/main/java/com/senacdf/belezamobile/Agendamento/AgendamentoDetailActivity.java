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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AgendamentoDetailActivity extends AppCompatActivity {

    private ActivityAgendamentoDetailBinding binding;
    private int idAgendamento;
    private String situacaoAtual = "";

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

        // Começa escondido: só aparece depois de confirmar que pode cancelar
        binding.btnCancelAgendamentoDetail.setVisibility(View.GONE);

        idAgendamento = getIntent().getIntExtra("id_agendamento", -1);
        if (idAgendamento != -1) {
            carregarDetalhes();
        }

        binding.btnCancelAgendamentoDetail.setOnClickListener(v -> confirmarCancelamento());
    }

    /** Somente estes status permitem cancelar. */
    private boolean podeCancelar(String situacao) {
        if (situacao == null) return false;
        String s = situacao.trim().toUpperCase(Locale.ROOT);
        return s.equals("PENDENTE") || s.equals("CONFIRMADO") || s.equals("AGENDADO");
    }

    /** Retorna true se a data/hora do agendamento já passou. */
    private boolean jaPassou(String dataIso, String hora) {
        if (dataIso == null || hora == null || dataIso.length() < 10 || hora.length() < 5) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT);
            Date quando = sdf.parse(dataIso.substring(0, 10) + " " + hora.substring(0, 5));
            return quando != null && quando.before(new Date());
        } catch (Exception e) {
            return false;
        }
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
                        String dataIsoBruta = rs.getString("data_disponibilidade");
                        String dataFormatada = formatarData(dataIsoBruta);
                        String hora = rs.getString("hora_inicio");
                        if (hora != null && hora.length() >= 5) {
                            hora = hora.substring(0, 5);
                        }
                        String horaFinal = hora;
                        String situacao = rs.getString("situacao");

                        // Bloqueia também se a data/hora já passou
                        boolean passou = jaPassou(dataIsoBruta, horaFinal);

                        runOnUiThread(() -> {
                            if (binding == null) return;
                            binding.tvUnitNameDetail.setText(nomeUnidade);
                            binding.tvServiceNameDetail.setText(nomeProduto);
                            binding.tvDateDetail.setText(dataFormatada);
                            binding.tvTimeDetail.setText(horaFinal);
                            binding.tvStatusDetail.setText("Status: " + situacao);

                            boolean permitido = podeCancelar(situacao) && !passou;
                            situacaoAtual = permitido ? situacao : "BLOQUEADO";
                            binding.btnCancelAgendamentoDetail.setVisibility(
                                    permitido ? View.VISIBLE : View.GONE);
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
        // Proteção extra no clique
        if (!podeCancelar(situacaoAtual)) {
            Toast.makeText(this, "Este agendamento não pode ser cancelado.", Toast.LENGTH_SHORT).show();
            return;
        }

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
                // O UPDATE só cancela se o status permitir E o horário ainda não passou
                String sql = "UPDATE agendamento a " +
                        "JOIN disponibilidade d ON a.id_disponibilidade = d.id_disponibilidade " +
                        "SET a.situacao = 'CANCELADO' " +
                        "WHERE a.id_agendamento = ? " +
                        "AND UPPER(a.situacao) IN ('PENDENTE', 'CONFIRMADO', 'AGENDADO') " +
                        "AND TIMESTAMP(d.data_disponibilidade, d.hora_inicio) > NOW()";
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
                            Toast.makeText(AgendamentoDetailActivity.this,
                                    "Este agendamento não pode ser cancelado.", Toast.LENGTH_SHORT).show();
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