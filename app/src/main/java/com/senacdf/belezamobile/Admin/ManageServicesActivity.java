package com.senacdf.belezamobile.Admin;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.ActivityManageServicesBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ManageServicesActivity extends AppCompatActivity {

    private ActivityManageServicesBinding binding;
    private List<GenericModel> unidades = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityManageServicesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        carregarUnidades();
        configurarSpinnerStatus();

        binding.spManageServiceUnidade.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                GenericModel selection = unidades.get(position);
                if (selection.getId() == -1) {
                    binding.tilNewUnitName.setVisibility(View.VISIBLE);
                    binding.etServiceAddress.setText("");
                    binding.spUnitStatus.setSelection(0); // Ativo por padrão para novas
                } else {
                    binding.tilNewUnitName.setVisibility(View.GONE);
                    binding.etServiceAddress.setText(selection.getAddress() != null ? selection.getAddress() : "");
                    
                    // Selecionar status correto
                    if ("D".equals(selection.getStatus())) {
                        binding.spUnitStatus.setSelection(1);
                    } else {
                        binding.spUnitStatus.setSelection(0);
                    }
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.btnSaveNewService.setOnClickListener(v -> salvarServico());
        binding.btnSaveUnitOnly.setOnClickListener(v -> salvarApenasUnidade());
    }

    private void configurarSpinnerStatus() {
        String[] statusOptions = {getString(R.string.status_active), getString(R.string.status_inactive)};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spUnitStatus.setAdapter(adapter);
    }

    private void carregarUnidades() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                PreparedStatement ps = conexao.prepareStatement("SELECT id_unidade, nome_unidade, endereco, situacao FROM unidade");
                ResultSet rs = ps.executeQuery();
                unidades.clear();
                // Adicionar opção de cadastro manual
                unidades.add(new GenericModel(-1, "--- Cadastrar Nova Unidade ---"));
                
                while (rs.next()) {
                    unidades.add(new GenericModel(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
                }
                ArrayAdapter<GenericModel> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, unidades);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spManageServiceUnidade.setAdapter(adapter);
                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar unidades", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void salvarApenasUnidade() {
        String endereco = binding.etServiceAddress.getText().toString().trim();
        String novaUnidadeNome = binding.etNewUnitName.getText().toString().trim();
        GenericModel unidadeSelecionada = (GenericModel) binding.spManageServiceUnidade.getSelectedItem();
        String statusFinal = binding.spUnitStatus.getSelectedItemPosition() == 0 ? "A" : "D";

        if (unidadeSelecionada == null) return;

        if (unidadeSelecionada.getId() == -1 && novaUnidadeNome.isEmpty()) {
            Toast.makeText(this, "Digite o nome da nova unidade", Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                if (unidadeSelecionada.getId() == -1) {
                    PreparedStatement psU = conexao.prepareStatement("INSERT INTO unidade (nome_unidade, situacao, endereco) VALUES (?, ?, ?)");
                    psU.setString(1, novaUnidadeNome);
                    psU.setString(2, statusFinal);
                    psU.setString(3, endereco);
                    psU.executeUpdate();
                    psU.close();
                    Toast.makeText(this, "Nova unidade cadastrada!", Toast.LENGTH_SHORT).show();
                } else {
                    PreparedStatement psU = conexao.prepareStatement("UPDATE unidade SET endereco = ?, situacao = ? WHERE id_unidade = ?");
                    psU.setString(1, endereco);
                    psU.setString(2, statusFinal);
                    psU.setInt(3, unidadeSelecionada.getId());
                    psU.executeUpdate();
                    psU.close();
                    Toast.makeText(this, "Unidade atualizada!", Toast.LENGTH_SHORT).show();
                }
                carregarUnidades(); // Recarrega a lista
                binding.etNewUnitName.setText(""); // Limpa se for nova
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao salvar unidade: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            } finally {
                ConexaoMySQL.fecharConexao(conexao);
            }
        }
    }

    private void salvarServico() {
        String nome = binding.etServiceName.getText().toString().trim();
        String desc = binding.etServiceDescription.getText().toString().trim();
        String endereco = binding.etServiceAddress.getText().toString().trim();
        String novaUnidadeNome = binding.etNewUnitName.getText().toString().trim();
        GenericModel unidadeSelecionada = (GenericModel) binding.spManageServiceUnidade.getSelectedItem();
        
        String statusFinal = binding.spUnitStatus.getSelectedItemPosition() == 0 ? "A" : "D";

        if (nome.isEmpty() || unidadeSelecionada == null) {
            Toast.makeText(this, "Preencha o nome do serviço", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validar nova unidade se selecionada
        if (unidadeSelecionada.getId() == -1 && novaUnidadeNome.isEmpty()) {
            Toast.makeText(this, "Digite o nome da nova unidade", Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                conexao.setAutoCommit(false);

                int idUnidadeFinal = unidadeSelecionada.getId();

                // 1. Criar nova unidade se necessário ou atualizar endereço da existente
                if (idUnidadeFinal == -1) {
                    PreparedStatement psU = conexao.prepareStatement("INSERT INTO unidade (nome_unidade, situacao, endereco) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
                    psU.setString(1, novaUnidadeNome);
                    psU.setString(2, statusFinal);
                    psU.setString(3, endereco);
                    psU.executeUpdate();
                    ResultSet rsU = psU.getGeneratedKeys();
                    if (rsU.next()) idUnidadeFinal = rsU.getInt(1);
                    rsU.close(); psU.close();
                } else {
                    // Opcional: Atualizar endereço e status da unidade existente se mudou
                    PreparedStatement psU = conexao.prepareStatement("UPDATE unidade SET endereco = ?, situacao = ? WHERE id_unidade = ?");
                    psU.setString(1, endereco);
                    psU.setString(2, statusFinal);
                    psU.setInt(3, idUnidadeFinal);
                    psU.executeUpdate();
                    psU.close();
                }

                // 2. Inserir em produto (Nome e Descrição apenas)
                String sqlProd = "INSERT INTO produto (nome_produto, descricao) VALUES (?, ?)";
                PreparedStatement psProd = conexao.prepareStatement(sqlProd, Statement.RETURN_GENERATED_KEYS);
                psProd.setString(1, nome);
                psProd.setString(2, desc);
                psProd.executeUpdate();

                ResultSet rs = psProd.getGeneratedKeys();
                if (rs.next()) {
                    int idProd = rs.getInt(1);

                    // 3. Vincular em produto_unidade
                    String sqlLink = "INSERT INTO produto_unidade (id_unidade, id_produto) VALUES (?, ?)";
                    PreparedStatement psLink = conexao.prepareStatement(sqlLink);
                    psLink.setInt(1, idUnidadeFinal);
                    psLink.setInt(2, idProd);
                    psLink.executeUpdate();
                    psLink.close();
                }
                rs.close(); psProd.close();

                conexao.commit();
                Toast.makeText(this, "Serviço e Unidade cadastrados!", Toast.LENGTH_SHORT).show();
                finish();

                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                try { conexao.rollback(); } catch (SQLException ex) {}
                Toast.makeText(this, "Erro ao salvar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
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