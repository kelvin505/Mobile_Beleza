package com.senacdf.belezamobile.ui.Perfil;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.app.DatePickerDialog;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.senacdf.belezamobile.Admin.AdminActivity;
import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.Login.Login;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.FragmentPerfilBinding;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.Executors;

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
        binding.etProfileBirthDate.setOnClickListener(v -> selecionarDataNascimento());
        binding.btnLogout.setOnClickListener(v -> logout());

        binding.swipeRefreshPerfil.setOnRefreshListener(() -> carregarDadosUsuario());

        setupConfiguracoes();
    }

    private void selecionarDataNascimento() {
        Calendar hoje = Calendar.getInstance();
        Locale localeAnterior = Locale.getDefault();
        Locale.setDefault(new Locale("pt", "BR"));
        Configuration configuration = new Configuration(getResources().getConfiguration());
        configuration.setLocale(new Locale("pt", "BR"));
        ContextThemeWrapper contextoPtBr = new ContextThemeWrapper(requireContext(), R.style.Theme_SenacBeleza);
        contextoPtBr.applyOverrideConfiguration(configuration);
        DatePickerDialog seletor = new DatePickerDialog(contextoPtBr, (view, year, month, day) -> {
            if (binding != null) {
                binding.etProfileBirthDate.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year));
            }
        }, hoje.get(Calendar.YEAR), hoje.get(Calendar.MONTH), hoje.get(Calendar.DAY_OF_MONTH));
        seletor.getDatePicker().setMaxDate(hoje.getTimeInMillis());
        seletor.setOnDismissListener(dialog -> Locale.setDefault(localeAnterior));
        seletor.show();
    }

    private String formatarDataNascimento(String dataIso) {
        if (dataIso == null || dataIso.isEmpty()) return "";
        try {
            SimpleDateFormat entrada = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            entrada.setLenient(false);
            return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(entrada.parse(dataIso));
        } catch (ParseException e) {
            return dataIso;
        }
    }

    private java.sql.Date converterDataNascimento(String data) throws ParseException {
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy", Locale.ROOT);
        formato.setLenient(false);
        return new java.sql.Date(formato.parse(data).getTime());
    }

    private void mostrarCarregamento(boolean carregando) {
        if (binding != null) {
            if (binding.progressBarPerfil != null && !binding.swipeRefreshPerfil.isRefreshing()) {
                binding.progressBarPerfil.setVisibility(carregando ? View.VISIBLE : View.GONE);
            }
            if (!carregando && binding.swipeRefreshPerfil != null) {
                binding.swipeRefreshPerfil.setRefreshing(false);
            }
        }
    }

    private void setupConfiguracoes() {
        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);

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
        mostrarCarregamento(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    String sqlCheck = "SELECT senha FROM usuario WHERE id_usuario = ?";
                    PreparedStatement psCheck = conexao.prepareStatement(sqlCheck);
                    psCheck.setInt(1, idUsuario);
                    ResultSet rs = psCheck.executeQuery();

                    if (rs.next()) {
                        String senhaHashed = rs.getString("senha");
                        if (BCrypt.checkpw(currentPass, senhaHashed)) {
                            String novaSenhaHashed = BCrypt.hashpw(newPass, BCrypt.gensalt());
                            String sqlUpdate = "UPDATE usuario SET senha = ? WHERE id_usuario = ?";
                            PreparedStatement psUpdate = conexao.prepareStatement(sqlUpdate);
                            psUpdate.setString(1, novaSenhaHashed);
                            psUpdate.setInt(2, idUsuario);
                            psUpdate.executeUpdate();
                            if (isAdded() && getActivity() != null) {
                                requireActivity().runOnUiThread(() ->
                                    Toast.makeText(requireContext(), R.string.password_change_success, Toast.LENGTH_SHORT).show()
                                );
                            }
                            psUpdate.close();
                        } else {
                            if (isAdded() && getActivity() != null) {
                                requireActivity().runOnUiThread(() ->
                                    Toast.makeText(requireContext(), R.string.password_incorrect, Toast.LENGTH_SHORT).show()
                                );
                            }
                        }
                    }

                    rs.close();
                    psCheck.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) {
                    if (isAdded() && getActivity() != null) {
                        requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Erro: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
                    }
                }
            }
            if (isAdded() && getActivity() != null) {
                requireActivity().runOnUiThread(() -> mostrarCarregamento(false));
            }
        });
    }

    private void carregarDadosUsuario() {
        mostrarCarregamento(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                String sql = "SELECT u.nome_usuario, u.email, m.telefone, m.data_nascimento FROM usuario u " +
                             "LEFT JOIN modelo m ON u.id_usuario = m.id_usuario " +
                             "WHERE u.id_usuario = ?";
                try {
                    PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                    preparedStatement.setInt(1, idUsuario);
                    ResultSet resultSet = preparedStatement.executeQuery();

                    if (resultSet.next()) {
                        String nome = resultSet.getString(1);
                        String email = resultSet.getString(2);
                        String telefone = resultSet.getString(3);
                        String dataNascimento = formatarDataNascimento(resultSet.getString(4));
                        if (isAdded() && getActivity() != null) {
                            requireActivity().runOnUiThread(() -> {
                                if (binding != null) {
                                    binding.etProfileName.setText(nome);
                                    binding.etProfileEmail.setText(email);
                                    binding.etProfilePhone.setText(telefone);
                                    binding.etProfileBirthDate.setText(dataNascimento);
                                }
                            });
                        }
                    }

                    resultSet.close();
                    preparedStatement.close();
                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) {
                    if (isAdded() && getActivity() != null) {
                        requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Erro ao carregar perfil: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
                    }
                }
            }
            if (isAdded() && getActivity() != null) {
                requireActivity().runOnUiThread(() -> mostrarCarregamento(false));
            }
        });
    }

    private void atualizarDados() {
        String nome = binding.etProfileName.getText().toString().trim();
        String telefone = binding.etProfilePhone.getText().toString().trim();
        String dataNascimento = binding.etProfileBirthDate.getText().toString().trim();

        if (nome.isEmpty() || telefone.isEmpty() || dataNascimento.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        mostrarCarregamento(true);
        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = ConexaoMySQL.conectar();
            if (conexao != null) {
                try {
                    conexao.setAutoCommit(false);

                    PreparedStatement psU = conexao.prepareStatement("UPDATE usuario SET nome_usuario = ? WHERE id_usuario = ?");
                    psU.setString(1, nome);
                    psU.setInt(2, idUsuario);
                    psU.executeUpdate();
                    psU.close();

                    PreparedStatement psM = conexao.prepareStatement("UPDATE modelo SET telefone = ?, data_nascimento = ? WHERE id_usuario = ?");
                    psM.setString(1, telefone);
                    try {
                        psM.setDate(2, converterDataNascimento(dataNascimento));
                    } catch (ParseException e) {
                        throw new SQLException("Data de nascimento inválida", e);
                    }
                    psM.setInt(3, idUsuario);
                    psM.executeUpdate();
                    psM.close();

                    conexao.commit();

                    if (isAdded() && getActivity() != null) {
                        SharedPreferences preferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
                        preferences.edit().putString("nome_usuario", nome).apply();

                        requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), R.string.update_success, Toast.LENGTH_SHORT).show()
                        );
                    }

                    ConexaoMySQL.fecharConexao(conexao);
                } catch (SQLException e) {
                    try { conexao.rollback(); } catch (SQLException ex) {}
                    if (isAdded() && getActivity() != null) {
                        requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Erro ao atualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
                    }
                }
            }
            if (isAdded() && getActivity() != null) {
                requireActivity().runOnUiThread(() -> mostrarCarregamento(false));
            }
        });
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
