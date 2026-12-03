package com.senacdf.belezamobile.Agendamento;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.Admin.GenericModel;
import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.ActivityAgendamentoBinding;
import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import android.graphics.Typeface;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;

public class AgendamentoActivity extends AppCompatActivity {

    private ActivityAgendamentoBinding binding;
    private List<GenericModel> productList = new ArrayList<>();
    private List<GenericModel> unitList = new ArrayList<>();
    private List<Disponibilidade> slotList = new ArrayList<>();
    private HashSet<CalendarDay> diasDisponiveis = new HashSet<>();
    private String dataSelecionadaParaAgendamento = "";
    private CalendarDay ultimaDataValidaSelecionada = null;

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
        binding = ActivityAgendamentoBinding.inflate(getLayoutInflater());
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

        configurarCalendario();

        binding.spUnidade.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                GenericModel unit = unitList.get(position);
                carregarServicosPorUnidade(unit.getId());
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.spProcedimento.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                slotList.clear();
                binding.spTimes.setAdapter(null);

                carregarDiasDisponiveis(() -> {
                    if (binding == null) return;

                    if (!diasDisponiveis.isEmpty()) {
                        CalendarDay primeiraData = diasDisponiveis.iterator().next();
                        ultimaDataValidaSelecionada = primeiraData;

                        // 1. Prepara a data para o banco
                        int mesCorreto = primeiraData.getMonth() + 1;
                        dataSelecionadaParaAgendamento = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                                primeiraData.getYear(), mesCorreto, primeiraData.getDay());

                        // 2. Seleciona a data no calendário
                        binding.calendarView.setSelectedDate(primeiraData);

                        // 3. Configura o calendário (com a data já selecionada)
                        configurarCalendario();

                        // 4. Força o redesenho imediato para o número ficar branco na hora
                        binding.calendarView.invalidateDecorators();

                        // 5. Carrega os horários dessa data
                        carregarHorariosDisponiveis(dataSelecionadaParaAgendamento);

                    } else {
                        binding.calendarView.clearSelection();
                        configurarCalendario(); // Redesenha para limpar as bolinhas antigas
                        binding.calendarView.invalidateDecorators();
                        dataSelecionadaParaAgendamento = "";
                        Toast.makeText(AgendamentoActivity.this, "Não há datas disponíveis para este serviço.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.btnConfirmSchedule.setOnClickListener(v -> confirmarAgendamento());
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarFiltrosIniciais();
    }

    private void mostrarCarregamento(boolean carregando) {
        if (binding != null && binding.progressBarAgendamento != null) {
            binding.progressBarAgendamento.setVisibility(carregando ? View.VISIBLE : View.GONE);
        }
    }

    private void carregarFiltrosIniciais() {
        mostrarCarregamento(true);
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            List<GenericModel> tempUnitList = new ArrayList<>();
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    PreparedStatement psU = conexao.prepareStatement("SELECT id_unidade, nome_unidade FROM unidade WHERE situacao = 'A' ORDER BY nome_unidade ASC");
                    ResultSet rsU = psU.executeQuery();
                    while (rsU.next()) tempUnitList.add(new GenericModel(rsU.getInt(1), rsU.getString(2)));
                    rsU.close(); psU.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) { e.printStackTrace(); }
            }

            if (tempUnitList.isEmpty()) {
                tempUnitList.add(new GenericModel(1, "Ceilândia"));
                tempUnitList.add(new GenericModel(2, "Gama"));
                tempUnitList.add(new GenericModel(3, "Plano Piloto"));
                tempUnitList.add(new GenericModel(4, "Recanto das Emas"));
                tempUnitList.add(new GenericModel(5, "Santa Maria"));
                tempUnitList.add(new GenericModel(6, "São Sebastião"));
                tempUnitList.add(new GenericModel(7, "Sobradinho"));
                tempUnitList.add(new GenericModel(8, "Taguatinga"));
            }

            runOnUiThread(() -> {
                if (binding == null) return;
                mostrarCarregamento(false);
                unitList.clear();
                unitList.addAll(tempUnitList);
                ArrayAdapter<GenericModel> adapter = new ArrayAdapter<>(AgendamentoActivity.this, android.R.layout.simple_spinner_item, unitList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spUnidade.setAdapter(adapter);

                String targetUnit = getIntent().getStringExtra("selected_unit_name");
                if (targetUnit != null) {
                    for (int i = 0; i < unitList.size(); i++) {
                        if (unitList.get(i).getName().equalsIgnoreCase(targetUnit)) {
                            binding.spUnidade.setSelection(i);
                            break;
                        }
                    }
                    getIntent().removeExtra("selected_unit_name");
                }
            });
        });
    }

    private void carregarServicosPorUnidade(int idUnidade) {
        mostrarCarregamento(true);
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            List<GenericModel> tempProductList = new ArrayList<>();
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    String sql = "SELECT DISTINCT p.id_produto, p.nome_produto FROM produto p " +
                                 "JOIN produto_unidade pu ON p.id_produto = pu.id_produto " +
                                 "WHERE pu.id_unidade = ? ORDER BY p.nome_produto ASC";
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setInt(1, idUnidade);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        tempProductList.add(new GenericModel(rs.getInt("id_produto"), rs.getString("nome_produto")));
                    }
                    rs.close(); ps.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) { e.printStackTrace(); }
            }

            runOnUiThread(() -> {
                if (binding == null) return;
                mostrarCarregamento(false);
                productList.clear();
                productList.addAll(tempProductList);
                ArrayAdapter<GenericModel> adapter = new ArrayAdapter<>(AgendamentoActivity.this, android.R.layout.simple_spinner_item, productList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spProcedimento.setAdapter(adapter);

                int targetProductId = getIntent().getIntExtra("selected_product_id", -1);
                String targetProductName = getIntent().getStringExtra("selected_product_name");
                if (targetProductId != -1 || targetProductName != null) {
                    for (int i = 0; i < productList.size(); i++) {
                        GenericModel p = productList.get(i);
                        if (p.getId() == targetProductId || (targetProductName != null && p.getName().equalsIgnoreCase(targetProductName))) {
                            binding.spProcedimento.setSelection(i);
                            break;
                        }
                    }
                    getIntent().removeExtra("selected_product_id");
                    getIntent().removeExtra("selected_product_name");
                }
            });
        });
    }

    private void carregarDiasDisponiveis(Runnable onLoaded) {
        if (binding == null) {
            if (onLoaded != null) onLoaded.run();
            return;
        }
        if (binding.spProcedimento.getSelectedItem() == null || binding.spUnidade.getSelectedItem() == null) {
            if (onLoaded != null) onLoaded.run();
            return;
        }

        int idProduto = ((GenericModel) binding.spProcedimento.getSelectedItem()).getId();
        int idUnidade = ((GenericModel) binding.spUnidade.getSelectedItem()).getId();

        mostrarCarregamento(true);
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            HashSet<CalendarDay> tempDias = new HashSet<>();
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    String sql = "SELECT DISTINCT d.data_disponibilidade FROM disponibilidade d " +
                                 "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                                 "WHERE pu.id_unidade = ? AND pu.id_produto = ?";
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setInt(1, idUnidade);
                    ps.setInt(2, idProduto);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        java.sql.Date date = rs.getDate(1);
                        Calendar cal = Calendar.getInstance(); cal.setTime(date);
                        tempDias.add(CalendarDay.from(cal));
                    }
                    rs.close(); ps.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) { e.printStackTrace(); }
            }

            runOnUiThread(() -> {
                if (binding == null) return;
                mostrarCarregamento(false);
                diasDisponiveis.clear();
                diasDisponiveis.addAll(tempDias);
                if (onLoaded != null) onLoaded.run();
            });
        });
    }

    private void configurarCalendario() {
        binding.calendarView.state().edit()
                .setMinimumDate(CalendarDay.from(Calendar.getInstance()))
                .commit();

        binding.calendarView.removeDecorators();

        // Decorador 1: Pinta e destaca TODOS os dias disponíveis com borda/fundo
        binding.calendarView.addDecorator(new DayViewDecorator() {
            @Override
            public boolean shouldDecorate(CalendarDay day) {
                return diasDisponiveis.contains(day);
            }

            @Override
            public void decorate(DayViewFacade view) {
                view.addSpan(new StyleSpan(Typeface.BOLD));
                view.setBackgroundDrawable(ContextCompat.getDrawable(AgendamentoActivity.this, R.drawable.bg_circle_orange_outline));
                view.addSpan(new ForegroundColorSpan(ContextCompat.getColor(AgendamentoActivity.this, R.color.senac_laranja)));
            }
        });

        // Decorador 2: Pinta o dia SELECIONADO com círculo laranja preenchido e texto branco
        binding.calendarView.addDecorator(new DayViewDecorator() {
            @Override
            public boolean shouldDecorate(CalendarDay day) {
                CalendarDay selected = binding.calendarView.getSelectedDate();
                return selected != null && selected.equals(day) && diasDisponiveis.contains(day);
            }

            @Override
            public void decorate(DayViewFacade view) {
                view.addSpan(new StyleSpan(Typeface.BOLD));
                view.setBackgroundDrawable(ContextCompat.getDrawable(AgendamentoActivity.this, R.drawable.bg_circle_orange));
                view.addSpan(new ForegroundColorSpan(ContextCompat.getColor(AgendamentoActivity.this, R.color.white)));
            }
        });

        // Listener de clique
        binding.calendarView.setOnDateChangedListener((widget, date, selected) -> {
            if (diasDisponiveis.contains(date)) {
                ultimaDataValidaSelecionada = date;
                int mesCorreto = date.getMonth() + 1;
                dataSelecionadaParaAgendamento = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                        date.getYear(), mesCorreto, date.getDay());
                binding.spTimes.setAdapter(null);
                carregarHorariosDisponiveis(dataSelecionadaParaAgendamento);
                binding.calendarView.invalidateDecorators();
            } else {
                Toast.makeText(this, "Não há vagas para esta data.", Toast.LENGTH_SHORT).show();
                if (ultimaDataValidaSelecionada != null) {
                    binding.calendarView.setSelectedDate(ultimaDataValidaSelecionada);
                } else {
                    binding.calendarView.clearSelection();
                }
                binding.calendarView.invalidateDecorators();
            }
        });
    }

    private void carregarHorariosDisponiveis(String data) {
        if (binding == null) return;
        if (binding.spProcedimento.getSelectedItem() == null || binding.spUnidade.getSelectedItem() == null) return;
        
        int idProduto = ((GenericModel) binding.spProcedimento.getSelectedItem()).getId();
        int idUnidade = ((GenericModel) binding.spUnidade.getSelectedItem()).getId();

        mostrarCarregamento(true);
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            List<Disponibilidade> tempSlotList = new ArrayList<>();
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    java.sql.DatabaseMetaData metaData = conexao.getMetaData();
                    ResultSet cols = metaData.getColumns(null, null, "agendamento", null);
                    boolean hasFkDisp = false;
                    boolean hasSituacaoAgendamento = false;
                    while (cols.next()) {
                        String colName = cols.getString("COLUMN_NAME");
                        if ("FK_DISPONIBILIDADE_id_disponibilidade".equalsIgnoreCase(colName)) hasFkDisp = true;
                        if ("situacao_agendamento".equalsIgnoreCase(colName)) hasSituacaoAgendamento = true;
                    }
                    cols.close();

                    String colDisp = hasFkDisp ? "FK_DISPONIBILIDADE_id_disponibilidade" : "id_disponibilidade";
                    String colStatus = hasSituacaoAgendamento ? "situacao_agendamento" : "situacao";

                    String sql = "SELECT d.id_disponibilidade, d.hora_inicio, d.hora_fim, (d.total_vagas - IFNULL(a.ocupados, 0)) as vagas_restantes " +
                                 "FROM disponibilidade d " +
                                 "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                                 "LEFT JOIN (SELECT " + colDisp + " AS disp_id_col, COUNT(*) as ocupados FROM agendamento " +
                                 "WHERE " + colStatus + " NOT IN ('CANCELADO', 'Cancelado', 'NÃO COMPARECEU', 'Não Compareceu') GROUP BY " + colDisp + ") a " +
                                 "ON d.id_disponibilidade = a.disp_id_col " +
                                 "WHERE pu.id_unidade = ? AND pu.id_produto = ? AND d.data_disponibilidade = ? " +
                                 "AND (d.total_vagas - IFNULL(a.ocupados, 0)) > 0";

                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setInt(1, idUnidade);
                    ps.setInt(2, idProduto);
                    ps.setDate(3, java.sql.Date.valueOf(data));
                    ResultSet rs = ps.executeQuery();

                    while (rs.next()) {
                        tempSlotList.add(new Disponibilidade(
                                rs.getInt(1),
                                rs.getString(2),
                                rs.getString(3),
                                rs.getInt(4)
                        ));
                    }

                    rs.close(); ps.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            runOnUiThread(() -> {
                if (binding == null) return;
                mostrarCarregamento(false);
                slotList.clear();
                slotList.addAll(tempSlotList);
                ArrayAdapter<Disponibilidade> adapter = new ArrayAdapter<>(AgendamentoActivity.this, android.R.layout.simple_spinner_item, slotList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spTimes.setAdapter(adapter);
            });
        });
    }

    private void confirmarAgendamento() {
        if (slotList.isEmpty() || binding.spTimes.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "Selecione um horário", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dataSelecionadaParaAgendamento == null || dataSelecionadaParaAgendamento.isEmpty()) {
            Toast.makeText(this, "Por favor, selecione uma data no calendário", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences preferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);
        if (idUsuario == -1) return;

        int dispId = slotList.get(binding.spTimes.getSelectedItemPosition()).getId();
        String time = slotList.get(binding.spTimes.getSelectedItemPosition()).getHoraInicio();
        String dataBanco = dataSelecionadaParaAgendamento;

        binding.btnConfirmSchedule.setEnabled(false);
        mostrarCarregamento(true);

        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    int idModelo = -1;
                    PreparedStatement psM = conexao.prepareStatement("SELECT id_modelo FROM modelo WHERE id_usuario = ?");
                    psM.setInt(1, idUsuario);
                    ResultSet rsM = psM.executeQuery();
                    if (rsM.next()) idModelo = rsM.getInt(1);
                    rsM.close(); psM.close();

                    if (idModelo == -1) {
                        try {
                            PreparedStatement psCreateM = conexao.prepareStatement("INSERT INTO modelo (id_usuario, data_nascimento, telefone) VALUES (?, '2000-01-01', '(61) 99999-9999')", java.sql.Statement.RETURN_GENERATED_KEYS);
                            psCreateM.setInt(1, idUsuario);
                            psCreateM.executeUpdate();
                            ResultSet rsKeys = psCreateM.getGeneratedKeys();
                            if (rsKeys.next()) {
                                idModelo = rsKeys.getInt(1);
                            }
                            rsKeys.close(); psCreateM.close();
                        } catch (Exception exM) {
                            android.util.Log.e("AgendamentoActivity", "Erro ao criar perfil modelo para usuario " + idUsuario, exM);
                        }
                    }

                    if (idModelo != -1) {
                        java.sql.DatabaseMetaData metaData = conexao.getMetaData();
                        ResultSet cols = metaData.getColumns(null, null, "agendamento", null);
                        boolean hasFkDisp = false;
                        boolean hasFkMod = false;
                        boolean hasFkUser = false;
                        boolean hasSituacaoAgendamento = false;
                        boolean hasLembreteEnviado = false;
                        boolean hasIdInstrutor = false;

                        while (cols.next()) {
                            String colName = cols.getString("COLUMN_NAME");
                            if ("id_disponibilidade".equalsIgnoreCase(colName)) hasFkDisp = true;
                            if ("id_modelo".equalsIgnoreCase(colName)) hasFkMod = true;
                            if ("id_usuario".equalsIgnoreCase(colName)) hasFkUser = true;
                            if ("situacao_agendamento".equalsIgnoreCase(colName)) hasSituacaoAgendamento = true;
                            if ("lembrete_enviado".equalsIgnoreCase(colName)) hasLembreteEnviado = true;
                            if ("id_instrutor".equalsIgnoreCase(colName)) hasIdInstrutor = true;
                        }
                        cols.close();

                        int idInstrutor = -1;
                        if (hasIdInstrutor) {
                            try {
                                PreparedStatement psI = conexao.prepareStatement("SELECT id_instrutor FROM instrutor LIMIT 1");
                                ResultSet rsI = psI.executeQuery();
                                if (rsI.next()) idInstrutor = rsI.getInt(1);
                                rsI.close(); psI.close();
                            } catch (Exception exI) {
                                idInstrutor = 1;
                            }
                            if (idInstrutor <= 0) idInstrutor = 1;
                        }

                        String dataHoraMySQL = dataBanco + " " + time;
                        List<String> insertCols = new ArrayList<>();
                        List<String> insertVals = new ArrayList<>();
                        List<Object> insertParams = new ArrayList<>();

                        insertCols.add("data_hora_agendamento");
                        insertVals.add("?");
                        insertParams.add(dataHoraMySQL);

                        String colStatus = hasSituacaoAgendamento ? "situacao_agendamento" : "situacao";
                        insertCols.add(colStatus);
                        insertVals.add("'CONFIRMADO'");

                        insertCols.add("observacao");
                        insertVals.add("'Agendamento via aplicativo'");

                        if (hasLembreteEnviado) {
                            insertCols.add("lembrete_enviado");
                            insertVals.add("false");
                        }

                        insertCols.add("id_disponibilidade");
                        insertVals.add("?");
                        insertParams.add(dispId);

                        insertCols.add("id_modelo");
                        insertVals.add("?");
                        insertParams.add(idModelo);

                        if (hasFkUser) {
                            insertCols.add("id_usuario");
                            insertVals.add("?");
                            insertParams.add(idUsuario);
                        }

                        if (hasIdInstrutor) {
                            insertCols.add("id_instrutor");
                            insertVals.add("?");
                            insertParams.add(idInstrutor);
                        }

                        StringBuilder sbSql = new StringBuilder("INSERT INTO agendamento (");
                        for (int i = 0; i < insertCols.size(); i++) {
                            sbSql.append(insertCols.get(i));
                            if (i < insertCols.size() - 1) sbSql.append(", ");
                        }
                        sbSql.append(") VALUES (");
                        for (int i = 0; i < insertVals.size(); i++) {
                            sbSql.append(insertVals.get(i));
                            if (i < insertVals.size() - 1) sbSql.append(", ");
                        }
                        sbSql.append(")");

                        String sql = sbSql.toString();
                        android.util.Log.d("AgendamentoActivity", "SQL de inserção gerado: " + sql);

                        PreparedStatement ps = conexao.prepareStatement(sql);
                        for (int i = 0; i < insertParams.size(); i++) {
                            Object param = insertParams.get(i);
                            if (param instanceof String) {
                                ps.setString(i + 1, (String) param);
                            } else if (param instanceof Integer) {
                                ps.setInt(i + 1, (Integer) param);
                            }
                        }

                        int inserted = ps.executeUpdate();
                        ps.close();

                        runOnUiThread(() -> {
                            mostrarCarregamento(false);
                            binding.btnConfirmSchedule.setEnabled(true);
                            if (inserted > 0) {
                                new AlertDialog.Builder(AgendamentoActivity.this)
                                        .setTitle("Agendamento Confirmado")
                                        .setMessage("Seu agendamento foi realizado com sucesso!")
                                        .setCancelable(false)
                                        .setPositiveButton("OK", (dialog, which) -> {
                                            dialog.dismiss();
                                            finish();
                                        })
                                        .show();
                            } else {
                                Toast.makeText(AgendamentoActivity.this, "Erro ao salvar agendamento.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        runOnUiThread(() -> {
                            mostrarCarregamento(false);
                            binding.btnConfirmSchedule.setEnabled(true);
                            Toast.makeText(AgendamentoActivity.this, "Perfil incompleto. Complete seu cadastro.", Toast.LENGTH_SHORT).show();
                        });
                    }
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) {
                    android.util.Log.e("AgendamentoActivity", "Erro SQL ao agendar", e);
                    runOnUiThread(() -> {
                        mostrarCarregamento(false);
                        binding.btnConfirmSchedule.setEnabled(true);
                        Toast.makeText(AgendamentoActivity.this, "Erro ao agendar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            } else {
                runOnUiThread(() -> {
                    mostrarCarregamento(false);
                    binding.btnConfirmSchedule.setEnabled(true);
                    Toast.makeText(AgendamentoActivity.this, "Erro de conexão com o banco de dados.", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}