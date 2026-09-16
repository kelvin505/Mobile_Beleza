package com.senacdf.belezamobile.Admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.databinding.ActivityManageUsersBinding;
import com.senacdf.belezamobile.databinding.ItemUserBinding;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ManageUsersActivity extends AppCompatActivity {

    private ActivityManageUsersBinding binding;
    private List<User> userList = new ArrayList<>();
    private UserAdapter adapter;
    private User selectedUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityManageUsersBinding.inflate(getLayoutInflater());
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

        adapter = new UserAdapter(userList);
        binding.rvUsers.setAdapter(adapter);

        carregarUsuarios();

        binding.btnCancelEdit.setOnClickListener(v -> binding.cardEditUser.setVisibility(View.GONE));
        binding.btnSaveUserLevel.setOnClickListener(v -> salvarNivelUsuario());
    }

    private void carregarUsuarios() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            // JOIN com modelo para pegar telefone e LEFT JOIN com instrutor para saber se é admin
            String sql = "SELECT u.id_usuario, u.nome_usuario, u.email, m.telefone, (i.id_instrutor IS NOT NULL) as is_admin " +
                         "FROM usuario u " +
                         "LEFT JOIN modelo m ON u.id_usuario = m.id_usuario " +
                         "LEFT JOIN instrutor i ON u.id_usuario = i.id_usuario " +
                         "ORDER BY u.nome_usuario ASC";
            try {
                PreparedStatement ps = conexao.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                userList.clear();
                while (rs.next()) {
                    userList.add(new User(
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getString(4),
                            rs.getBoolean(5) ? 2 : 1 // Nível 2 = Admin/Instrutor
                    ));
                }
                adapter.notifyDataSetChanged();
                rs.close(); ps.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao carregar usuários", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void salvarNivelUsuario() {
        if (selectedUser == null) return;

        int novoNivel = binding.rbLevel2.isChecked() ? 2 : 1;
        boolean tornarAdmin = (novoNivel == 2);

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                if (tornarAdmin) {
                    // Inserir na tabela instrutor se não for admin
                    String sql = "INSERT IGNORE INTO instrutor (id_usuario) VALUES (?)";
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setInt(1, selectedUser.getId());
                    ps.executeUpdate();
                    ps.close();
                } else {
                    // Remover da tabela instrutor
                    String sql = "DELETE FROM instrutor WHERE id_usuario = ?";
                    PreparedStatement ps = conexao.prepareStatement(sql);
                    ps.setInt(1, selectedUser.getId());
                    ps.executeUpdate();
                    ps.close();
                }
                
                Toast.makeText(this, "Permissões atualizadas!", Toast.LENGTH_SHORT).show();
                binding.cardEditUser.setVisibility(View.GONE);
                carregarUsuarios();
                
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao salvar nível", Toast.LENGTH_SHORT).show();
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

    class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
        private List<User> list;

        public UserAdapter(List<User> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemUserBinding itemBinding = ItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            User user = list.get(position);
            holder.binding.tvUserName.setText(user.getNome());
            holder.binding.tvUserEmail.setText(user.getEmail());
            holder.binding.tvUserLevel.setText("Nível " + user.getNivel());

            holder.itemView.setOnClickListener(v -> {
                selectedUser = user;
                binding.tvEditUserName.setText(user.getNome());
                binding.tvEditUserInfo.setText(user.getEmail() + " | " + user.getTelefone());
                if (user.getNivel() == 2) binding.rbLevel2.setChecked(true);
                else binding.rbLevel1.setChecked(true);
                binding.cardEditUser.setVisibility(View.VISIBLE);
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemUserBinding binding;
            public ViewHolder(ItemUserBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}