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

public class AgendamentoActivity extends AppCompatActivity {

    private ActivityAgendamentoBinding binding;
    private List<GenericModel> productList = new ArrayList<>();
    private List<GenericModel> unitList = new ArrayList<>();
    private List<Disponibilidade> slotList = new ArrayList<>();
    private HashSet<CalendarDay> diasDisponiveis = new HashSet<>();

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

        Calendar calendar = Calendar.getInstance();
        String dataHoje = String.format(Locale.getDefault(), "%04d-%02d-%02d", 
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
        binding.etDate.setText(dataHoje);

        binding.tilDate.setEndIconOnClickListener(v -> mostrarCalendarioColorido());
        binding.etDate.setOnClickListener(v -> mostrarCalendarioColorido());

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
                // Ao mudar o serviço, limpamos a data e horários para forçar nova consulta
                binding.etDate.setText("");
                slotList.clear();
                // Limpando o Spinner de horários com segurança
                binding.spTimes.setAdapter(null);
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

    private void carregarFiltrosIniciais() {
        Connection conexao = ConexaoMySQL.conectar();
        unitList.clear();
        if (conexao != null) {
            try {
                PreparedStatement psU = conexao.prepareStatement("SELECT id_unidade, nome_unidade FROM unidade WHERE situacao = 'A'");
                ResultSet rsU = psU.executeQuery();
                while (rsU.next()) unitList.add(new GenericModel(rsU.getInt(1), rsU.getString(2)));
                rsU.close(); psU.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) { e.printStackTrace(); }
        }

        if (unitList.isEmpty()) {
            unitList.add(new GenericModel(1, "Ceilândia"));
            unitList.add(new GenericModel(2, "Gama"));
            unitList.add(new GenericModel(3, "Plano Piloto"));
            unitList.add(new GenericModel(4, "Recanto das Emas"));
            unitList.add(new GenericModel(5, "Santa Maria"));
            unitList.add(new GenericModel(6, "São Sebastião"));
            unitList.add(new GenericModel(7, "Sobradinho"));
            unitList.add(new GenericModel(8, "Taguatinga"));
        }
        ArrayAdapter<GenericModel> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, unitList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spUnidade.setAdapter(adapter);
    }

    private void carregarServicosPorUnidade(int idUnidade) {
        String unitName = "";
        for (GenericModel u : unitList) {
            if (u.getId() == idUnidade) {
                unitName = u.getName();
                break;
            }
        }

        productList.clear();

        if ("Plano Piloto".equalsIgnoreCase(unitName)) {
            productList.add(new GenericModel(1, "corte feminino"));
            productList.add(new GenericModel(2, "corte masculino"));
            productList.add(new GenericModel(3, "escova"));
            productList.add(new GenericModel(4, "chapinha"));
            productList.add(new GenericModel(5, "babyliss"));
            productList.add(new GenericModel(6, "coloração"));
            productList.add(new GenericModel(7, "nutrição capilar"));
            productList.add(new GenericModel(8, "reconstrução capilar"));
            productList.add(new GenericModel(9, "design de barba"));
        } else {
            productList.add(new GenericModel(1, "design de barba"));
            productList.add(new GenericModel(2, "corte masculino"));
            productList.add(new GenericModel(3, "depilação"));
            productList.add(new GenericModel(4, "design de sobrancelhas"));
            productList.add(new GenericModel(5, "extensão de cílios"));
            productList.add(new GenericModel(6, "micropigmentação"));
            productList.add(new GenericModel(7, "maquiagem"));
            productList.add(new GenericModel(8, "drenagem linfática"));
            productList.add(new GenericModel(9, "massagem modeladora"));
            productList.add(new GenericModel(10, "manicure"));
            productList.add(new GenericModel(11, "pedicure"));
            productList.add(new GenericModel(12, "alongamento de unhas"));
            productList.add(new GenericModel(13, "spa dos pés"));
        }

        ArrayAdapter<GenericModel> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, productList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spProcedimento.setAdapter(adapter);
    }

    private void carregarDiasDisponiveis() {
        if (binding.spProcedimento.getSelectedItem() == null || binding.spUnidade.getSelectedItem() == null) return;
        
        int idProduto = ((GenericModel) binding.spProcedimento.getSelectedItem()).getId();
        int idUnidade = ((GenericModel) binding.spUnidade.getSelectedItem()).getId();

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
                diasDisponiveis.clear();
                while (rs.next()) {
                    java.sql.Date date = rs.getDate(1);
                    Calendar cal = Calendar.getInstance(); cal.setTime(date);
                    diasDisponiveis.add(CalendarDay.from(cal));
                }
                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    private void mostrarCalendarioColorido() {
        carregarDiasDisponiveis();
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_calendario, null);
        MaterialCalendarView calendarView = view.findViewById(R.id.calendarViewDialog);

        calendarView.addDecorator(new DayViewDecorator() {
            @Override
            public boolean shouldDecorate(CalendarDay day) {
                return diasDisponiveis.contains(day);
            }
            @Override
            public void decorate(DayViewFacade view) {
                view.setBackgroundDrawable(ContextCompat.getDrawable(AgendamentoActivity.this, R.drawable.bg_circle_green));
            }
        });

        builder.setView(view);
        AlertDialog dialog = builder.create();

        calendarView.setOnDateChangedListener((widget, date, selected) -> {
            if (diasDisponiveis.contains(date)) {
                String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", 
                        date.getYear(), date.getMonth() + 1, date.getDay());
                binding.etDate.setText(selectedDate);
                carregarHorariosDisponiveis(selectedDate);
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Não há disponibilidade para esta data", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void carregarHorariosDisponiveis(String data) {
        if (binding.spProcedimento.getSelectedItem() == null || binding.spUnidade.getSelectedItem() == null) return;
        
        int idProduto = ((GenericModel) binding.spProcedimento.getSelectedItem()).getId();
        int idUnidade = ((GenericModel) binding.spUnidade.getSelectedItem()).getId();

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT d.id_disponibilidade, d.hora_inicio, d.hora_fim, (d.total_vagas - IFNULL(a.ocupados, 0)) as vagas_restantes " +
                         "FROM disponibilidade d " +
                         "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                         "LEFT JOIN (SELECT id_disponibilidade, COUNT(*) as ocupados FROM agendamento " +
                         "WHERE situacao NOT IN ('Cancelado', 'Não Compareceu') GROUP BY id_disponibilidade) a " +
                         "ON d.id_disponibilidade = a.id_disponibilidade " +
                         "WHERE pu.id_unidade = ? AND pu.id_produto = ? AND d.data_disponibilidade = ? " +
                         "AND (d.total_vagas - IFNULL(a.ocupados, 0)) > 0";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUnidade);
                ps.setInt(2, idProduto);
                ps.setString(3, data);
                ResultSet rs = ps.executeQuery();

                slotList.clear();
                while (rs.next()) {
                    slotList.add(new Disponibilidade(
                            rs.getInt(1), 
                            rs.getString(2),
                            rs.getString(3),
                            rs.getInt(4)
                    ));
                }

                ArrayAdapter<Disponibilidade> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, slotList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spTimes.setAdapter(adapter);

                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmarAgendamento() {
        if (slotList.isEmpty()) {
            Toast.makeText(this, "Selecione um horário", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences preferences = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        int idUsuario = preferences.getInt("id_usuario", -1);
        if (idUsuario == -1) return;

        int dispId = slotList.get(binding.spTimes.getSelectedItemPosition()).getId();
        String data = binding.etDate.getText().toString().trim();
        String time = slotList.get(binding.spTimes.getSelectedItemPosition()).getHoraInicio();

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                int idModelo = -1;
                PreparedStatement psM = conexao.prepareStatement("SELECT id_modelo FROM modelo WHERE id_usuario = ?");
                psM.setInt(1, idUsuario);
                ResultSet rsM = psM.executeQuery();
                if (rsM.next()) idModelo = rsM.getInt(1);
                rsM.close(); psM.close();

                if (idModelo != -1) {
                    String sql = "INSERT INTO agendamento (data_hora_agendamento, situacao, id_disponibilidade, id_modelo, id_usuario) " +
                                 "VALUES (?, 'Pendente', ?, ?, ?)";
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    
                    // Ajuste: O 'time' já vem como HH:mm:ss do banco, não precisa somar :00
                    String dataHoraMySQL = data + " " + time;
                    
                    ps.setString(1, dataHoraMySQL);
                    ps.setInt(2, dispId);
                    ps.setInt(3, idModelo);
                    ps.setInt(4, idUsuario);

                    if (ps.executeUpdate() > 0) {
                        Toast.makeText(this, "Agendamento realizado!", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    ps.close();
                } else {
                    Toast.makeText(this, "Perfil incompleto", Toast.LENGTH_SHORT).show();
                }
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}