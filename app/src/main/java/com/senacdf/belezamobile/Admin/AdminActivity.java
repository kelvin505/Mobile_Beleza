package com.senacdf.belezamobile.Admin;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import androidx.recyclerview.widget.RecyclerView;

import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.ActivityAdminBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdminActivity extends AppCompatActivity {

    private ActivityAdminBinding binding;
    private String selectedDateStr;
    private Calendar calendar = Calendar.getInstance();
    private List<ActiveTime> activeTimes = new ArrayList<>();
    private ActiveTimeAdapter adapter;
    
    private List<GenericModel> unidades = new ArrayList<>();
    private List<GenericModel> produtos = new ArrayList<>();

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
        binding = ActivityAdminBinding.inflate(getLayoutInflater());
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

        adapter = new ActiveTimeAdapter(activeTimes);
        binding.rvTimeLinks.setAdapter(adapter);

        binding.spAdminUnidade.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                GenericModel unit = unidades.get(position);
                carregarProdutosPorUnidade(unit.getId());
                
                // Limpar data e lista ao trocar a unidade
                binding.etAdminDate.setText("");
                activeTimes.clear();
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.spAdminProduto.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Limpar data e lista ao trocar o serviço
                binding.etAdminDate.setText("");
                activeTimes.clear();
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Seletores de Data
        binding.tilAdminDate.setEndIconOnClickListener(v -> showDatePicker());
        binding.etAdminDate.setOnClickListener(v -> showDatePicker());

        binding.btnSaveCalendar.setOnClickListener(v -> saveSchedule());
        binding.btnManageUsers.setOnClickListener(v -> {
             Intent intent = new Intent(this, ManageUsersActivity.class);
             startActivity(intent);
        });
        binding.btnManageServices.setOnClickListener(v -> {
             Intent intent = new Intent(this, ManageServicesActivity.class);
             startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarFiltros();
        if (selectedDateStr != null) {
            carregarDadosData(selectedDateStr);
        }
    }

    private void carregarFiltros() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                PreparedStatement psU = conexao.prepareStatement("SELECT id_unidade, nome_unidade FROM unidade WHERE situacao = 'A'");
                ResultSet rsU = psU.executeQuery();
                unidades.clear();
                while (rsU.next()) unidades.add(new GenericModel(rsU.getInt(1), rsU.getString(2)));
                rsU.close(); psU.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) { e.printStackTrace(); }
        }

        if (unidades.isEmpty()) {
            unidades.add(new GenericModel(1, "Ceilândia"));
            unidades.add(new GenericModel(2, "Gama"));
            unidades.add(new GenericModel(3, "Plano Piloto"));
            unidades.add(new GenericModel(4, "Recanto das Emas"));
            unidades.add(new GenericModel(5, "Santa Maria"));
            unidades.add(new GenericModel(6, "São Sebastião"));
            unidades.add(new GenericModel(7, "Sobradinho"));
            unidades.add(new GenericModel(8, "Taguatinga"));
        }
        binding.spAdminUnidade.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, unidades));
    }

    private void carregarProdutosPorUnidade(int idUnidade) {
        String unitName = "";
        for (GenericModel u : unidades) {
            if (u.getId() == idUnidade) {
                unitName = u.getName();
                break;
            }
        }

        produtos.clear();

        if ("Plano Piloto".equalsIgnoreCase(unitName)) {
            produtos.add(new GenericModel(1, "corte feminino"));
            produtos.add(new GenericModel(2, "corte masculino"));
            produtos.add(new GenericModel(3, "escova"));
            produtos.add(new GenericModel(4, "chapinha"));
            produtos.add(new GenericModel(5, "babyliss"));
            produtos.add(new GenericModel(6, "coloração"));
            produtos.add(new GenericModel(7, "nutrição capilar"));
            produtos.add(new GenericModel(8, "reconstrução capilar"));
            produtos.add(new GenericModel(9, "design de barba"));
        } else {
            produtos.add(new GenericModel(1, "design de barba"));
            produtos.add(new GenericModel(2, "corte masculino"));
            produtos.add(new GenericModel(3, "depilação"));
            produtos.add(new GenericModel(4, "design de sobrancelhas"));
            produtos.add(new GenericModel(5, "extensão de cílios"));
            produtos.add(new GenericModel(6, "micropigmentação"));
            produtos.add(new GenericModel(7, "maquiagem"));
            produtos.add(new GenericModel(8, "drenagem linfática"));
            produtos.add(new GenericModel(9, "massagem modeladora"));
            produtos.add(new GenericModel(10, "manicure"));
            produtos.add(new GenericModel(11, "pedicure"));
            produtos.add(new GenericModel(12, "alongamento de unhas"));
            produtos.add(new GenericModel(13, "spa dos pés"));
        }

        ArrayAdapter<GenericModel> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, produtos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spAdminProduto.setAdapter(adapter);
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            selectedDateStr = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            binding.etAdminDate.setText(selectedDateStr);
            carregarDadosData(selectedDateStr);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void carregarDadosData(String data) {
        if (binding.spAdminUnidade.getSelectedItem() == null || binding.spAdminProduto.getSelectedItem() == null) return;
        
        int idUnidade = ((GenericModel) binding.spAdminUnidade.getSelectedItem()).getId();
        int idProduto = ((GenericModel) binding.spAdminProduto.getSelectedItem()).getId();

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                // Lógica de agenda 100% dinâmica: A existência de registros em disponibilidade define o atendimento.
                String sql = "SELECT d.id_disponibilidade, d.hora_inicio, d.hora_fim, d.total_vagas " +
                             "FROM disponibilidade d " +
                             "JOIN produto_unidade pu ON d.id_produto_unidade = pu.id_produto_unidade " +
                             "WHERE pu.id_unidade = ? AND pu.id_produto = ? AND d.data_disponibilidade = ? " +
                             "ORDER BY d.hora_inicio ASC";
                PreparedStatement ps = conexao.prepareStatement(sql);
                ps.setInt(1, idUnidade);
                ps.setInt(2, idProduto);
                ps.setString(3, data);
                ResultSet rs = ps.executeQuery();
                
                activeTimes.clear();
                while (rs.next()) {
                    activeTimes.add(new ActiveTime(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getInt(4)
                    ));
                }
                adapter.notifyDataSetChanged();
                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) { 
                Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void saveSchedule() {
        if (selectedDateStr == null || selectedDateStr.isEmpty()) {
            Toast.makeText(this, "Selecione uma data no calendário", Toast.LENGTH_SHORT).show();
            return;
        }
        if (binding.spAdminUnidade.getSelectedItem() == null || binding.spAdminProduto.getSelectedItem() == null) return;
        
        int idUnidade = ((GenericModel) binding.spAdminUnidade.getSelectedItem()).getId();
        int idProduto = ((GenericModel) binding.spAdminProduto.getSelectedItem()).getId();
        String timeStart = binding.etAdminTime.getText().toString().trim();
        String timeEnd = binding.etAdminTimeEnd.getText().toString().trim();
        String vacancies = binding.etAdminVagas.getText().toString().trim();

        if (timeStart.isEmpty() || vacancies.isEmpty()) {
             Toast.makeText(this, "Preencha hora início e vagas para cadastrar", Toast.LENGTH_SHORT).show();
             return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                conexao.setAutoCommit(false);
                int idPU = -1;
                PreparedStatement psPU = conexao.prepareStatement("SELECT id_produto_unidade FROM produto_unidade WHERE id_unidade = ? AND id_produto = ?");
                psPU.setInt(1, idUnidade);
                psPU.setInt(2, idProduto);
                ResultSet rsPU = psPU.executeQuery();
                if (rsPU.next()) idPU = rsPU.getInt(1);
                else {
                    PreparedStatement psInsPU = conexao.prepareStatement("INSERT INTO produto_unidade (id_unidade, id_produto) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
                    psInsPU.setInt(1, idUnidade);
                    psInsPU.setInt(2, idProduto);
                    psInsPU.executeUpdate();
                    ResultSet rsKey = psInsPU.getGeneratedKeys();
                    if (rsKey.next()) idPU = rsKey.getInt(1);
                    rsKey.close(); psInsPU.close();
                }
                rsPU.close(); psPU.close();

                if (idPU != -1) {
                    if (timeStart.length() == 5) timeStart += ":00";
                    if (timeEnd.length() == 5) timeEnd += ":00";
                    
                    String sqlDisp = "INSERT INTO disponibilidade (id_produto_unidade, data_disponibilidade, hora_inicio, hora_fim, total_vagas) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement psDisp = conexao.prepareStatement(sqlDisp);
                    psDisp.setInt(1, idPU);
                    psDisp.setString(2, selectedDateStr);
                    psDisp.setString(3, timeStart);
                    psDisp.setString(4, timeEnd.isEmpty() ? null : timeEnd);
                    psDisp.setInt(5, Integer.parseInt(vacancies));
                    psDisp.executeUpdate();
                    psDisp.close();
                }
                conexao.commit();
                Toast.makeText(this, "Horário cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
                carregarDadosData(selectedDateStr);
                binding.etAdminTime.setText("");
                binding.etAdminTimeEnd.setText("");
                binding.etAdminVagas.setText("");
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                try { conexao.rollback(); } catch (SQLException ex) {}
                Toast.makeText(this, "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteTimeFromDay(int idDisp) {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                PreparedStatement ps = conexao.prepareStatement("DELETE FROM disponibilidade WHERE id_disponibilidade = ?");
                ps.setInt(1, idDisp);
                if (ps.executeUpdate() > 0) {
                    Toast.makeText(this, "Horário removido!", Toast.LENGTH_SHORT).show();
                    carregarDadosData(selectedDateStr);
                }
                ps.close(); ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // Modelo para a lista de horários ativos
    class ActiveTime {
        int id;
        String timeStart;
        String timeEnd;
        int vacancies;
        ActiveTime(int id, String ts, String te, int v) {
            this.id = id;
            this.timeStart = ts;
            this.timeEnd = te;
            this.vacancies = v;
        }
    }

    // Adapter para mostrar os horários do dia com botão de excluir
    class ActiveTimeAdapter extends RecyclerView.Adapter<ActiveTimeAdapter.ViewHolder> {
        private List<ActiveTime> list;
        ActiveTimeAdapter(List<ActiveTime> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_time_link_delete, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ActiveTime item = list.get(position);
            // Formatar horário para HH:mm
            String hI = item.timeStart.length() > 5 ? item.timeStart.substring(0, 5) : item.timeStart;
            String hF = (item.timeEnd != null && item.timeEnd.length() > 5) ? " às " + item.timeEnd.substring(0, 5) : "";
            
            holder.tv.setText(hI + hF + " (" + item.vacancies + " vagas)");
            
            holder.btnDel.setOnClickListener(v -> deleteTimeFromDay(item.id));
        }
        @Override
        public int getItemCount() { return list.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tv; View btnDel;
            ViewHolder(View v) { super(v); tv = v.findViewById(R.id.tvTimeValue); btnDel = v.findViewById(R.id.ivDeleteTime); }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}