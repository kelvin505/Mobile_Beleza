package com.senacdf.belezamobile.ui.Perfil;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.senacdf.belezamobile.Admin.AdminActivity;
import com.senacdf.belezamobile.ConexaoMySQL;
import com.senacdf.belezamobile.Login.Login;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.FragmentPerfilBinding;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class PerfilFragment extends Fragment {

    private FragmentPerfilBinding binding;
    private int idUsuario;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPerfilBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        idUsuario = preferences.getInt("id_usuario", -1);

        if (idUsuario != -1) {
            carregarDadosUsuario();
        }

        // Verificar nível para mostrar botão de Admin
        int nivel = preferences.getInt("user_level", 1);
        if (nivel == 2) {
            binding.btnAdminPanel.setVisibility(View.VISIBLE);
        }

        binding.btnAdminPanel.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AdminActivity.class);
            startActivity(intent);
        });

        binding.btnSaveProfile.setOnClickListener(v -> atualizarDados());
        binding.btnLogout.setOnClickListener(v -> logout());

        setupConfiguracoes();
    }

    private void setupConfiguracoes() {
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);

        // Modo Escuro
        boolean darkMode = preferences.getBoolean("dark_mode", false);
        binding.switchDarkMode.setChecked(darkMode);
        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("dark_mode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // Notificações
        boolean notifications = preferences.getBoolean("notifications", true);
        binding.switchNotifications.setChecked(notifications);
        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("notifications", isChecked).apply();
        });

        // Alterar Senha
        binding.tvChangePassword.setOnClickListener(v -> showAlterarSenhaDialog());
    }

    private void showAlterarSenhaDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(R.string.label_change_password);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final EditText etCurrentPass = new EditText(requireContext());
        etCurrentPass.setHint(R.string.hint_current_password);
        etCurrentPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etCurrentPass);

        final EditText etNewPass = new EditText(requireContext());
        etNewPass.setHint(R.string.hint_new_password);
        etNewPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNewPass);

        builder.setView(layout);

        builder.setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
            String currentPass = etCurrentPass.getText().toString();
            String newPass = etNewPass.getText().toString();
            if (!currentPass.isEmpty() && !newPass.isEmpty()) {
                validarEAlterarSenha(currentPass, newPass);
            }
        });
        builder.setNegativeButton(R.string.btn_cancel, null);
        builder.show();
    }

    private void validarEAlterarSenha(String currentPass, String newPass) {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                // Verificar senha atual na tabela usuario
                String sqlCheck = "SELECT senha FROM usuario WHERE id_usuario = ?";
                PreparedStatement psCheck = conexao.prepareStatement(sqlCheck);
                psCheck.setInt(1, idUsuario);
                ResultSet rs = psCheck.executeQuery();

                if (rs.next()) {
                    String senhaHashed = rs.getString("senha");
                    // Verificar usando BCrypt
                    if (BCrypt.checkpw(currentPass, senhaHashed)) {
                        // Atualizar para nova senha (Hashed) na tabela usuario
                        String novaSenhaHashed = BCrypt.hashpw(newPass, BCrypt.gensalt());
                        String sqlUpdate = "UPDATE usuario SET senha = ? WHERE id_usuario = ?";
                        PreparedStatement psUpdate = conexao.prepareStatement(sqlUpdate);
                        psUpdate.setString(1, novaSenhaHashed);
                        psUpdate.setInt(2, idUsuario);
                        psUpdate.executeUpdate();
                        Toast.makeText(requireContext(), R.string.password_change_success, Toast.LENGTH_SHORT).show();
                        psUpdate.close();
                    } else {
                        Toast.makeText(requireContext(), R.string.password_incorrect, Toast.LENGTH_SHORT).show();
                    }
                }

                rs.close();
                psCheck.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(requireContext(), "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void carregarDadosUsuario() {
        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT u.nome_usuario, u.email, m.telefone FROM usuario u " +
                         "LEFT JOIN modelo m ON u.id_usuario = m.id_usuario " +
                         "WHERE u.id_usuario = ?";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setInt(1, idUsuario);
                ResultSet resultSet = preparedStatement.executeQuery();

                if (resultSet.next()) {
                    binding.etProfileName.setText(resultSet.getString(1));
                    binding.etProfileEmail.setText(resultSet.getString(2));
                    binding.etProfilePhone.setText(resultSet.getString(3));
                }

                resultSet.close();
                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                Toast.makeText(requireContext(), "Erro ao carregar perfil: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void atualizarDados() {
        String nome = binding.etProfileName.getText().toString().trim();
        String telefone = binding.etProfilePhone.getText().toString().trim();

        if (nome.isEmpty() || telefone.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            try {
                conexao.setAutoCommit(false);
                
                // 1. Atualizar Nome na tabela usuario
                PreparedStatement psU = conexao.prepareStatement("UPDATE usuario SET nome_usuario = ? WHERE id_usuario = ?");
                psU.setString(1, nome);
                psU.setInt(2, idUsuario);
                psU.executeUpdate();
                psU.close();

                // 2. Atualizar Telefone na tabela modelo
                PreparedStatement psM = conexao.prepareStatement("UPDATE modelo SET telefone = ? WHERE id_usuario = ?");
                psM.setString(1, telefone);
                psM.setInt(2, idUsuario);
                psM.executeUpdate();
                psM.close();

                conexao.commit();
                
                // Atualizar SharedPreferences também
                SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                preferences.edit().putString("nome_usuario", nome).apply();

                Toast.makeText(requireContext(), R.string.update_success, Toast.LENGTH_SHORT).show();
                
                ConexaoMySQL.fecharConexao(conexao);
            } catch (SQLException e) {
                try { conexao.rollback(); } catch (SQLException ex) {}
                Toast.makeText(requireContext(), "Erro ao atualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void logout() {
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        preferences.edit().clear().apply();

        Intent intent = new Intent(requireContext(), Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}