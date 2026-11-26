package com.senacdf.belezamobile.Cadastro;

import android.os.Bundle;
import android.util.Log;
import android.app.DatePickerDialog;
import android.content.res.Configuration;
import android.view.ContextThemeWrapper;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.config.ConexaoMySQL;
import com.senacdf.belezamobile.R;
import com.senacdf.belezamobile.databinding.ActivityCadastroBinding;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.Executors;

public class Cadastro extends AppCompatActivity {

    private static final String TAG = "Cadastro";
    private ActivityCadastroBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityCadastroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnRegister.setOnClickListener(v -> cadastrarUsuario());
        binding.etDataNascimento.setOnClickListener(v -> selecionarDataNascimento());

        binding.tvBackToLogin.setOnClickListener(v -> finish());

        binding.etEmailRegister.addTextChangedListener(new android.text.TextWatcher() {
            boolean isFormatting = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (isFormatting) return;

                String email = s.toString();
                int atIndex = email.indexOf('@');

                if (atIndex == -1 && email.length() > 64) {
                    isFormatting = true;
                    s.replace(0, s.length(), email.substring(0, 64));
                    isFormatting = false;
                } else if (atIndex > 64) {
                    String local = email.substring(0, 64);
                    String domain = email.substring(atIndex);
                    String fixed = local + domain;
                    isFormatting = true;
                    s.replace(0, s.length(), fixed);
                    isFormatting = false;
                }
            }
        });

        binding.etPhone.addTextChangedListener(new android.text.TextWatcher() {
            boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (isUpdating) return;

                String str = s.toString().replaceAll("[^0-9]", "");
                if (str.length() > 11) {
                    str = str.substring(0, 11);
                }

                String formatted = "";
                if (str.length() > 0) {
                    if (str.length() <= 2) {
                        formatted = "(" + str;
                    } else if (str.length() <= 3) {
                        formatted = "(" + str.substring(0, 2) + ") " + str.substring(2);
                    } else if (str.length() <= 7) {
                        formatted = "(" + str.substring(0, 2) + ") " + str.substring(2, 3) + " " + str.substring(3);
                    } else {
                        formatted = "(" + str.substring(0, 2) + ") " + str.substring(2, 3) + " " + str.substring(3, 7) + "-" + str.substring(7);
                    }
                }

                isUpdating = true;
                s.replace(0, s.length(), formatted);
                isUpdating = false;
            }
        });
    }

    private void selecionarDataNascimento() {
        Calendar hoje = Calendar.getInstance();
        Locale localeAnterior = Locale.getDefault();
        Locale.setDefault(new Locale("pt", "BR"));
        Configuration configuration = new Configuration(getResources().getConfiguration());
        configuration.setLocale(new Locale("pt", "BR"));
        ContextThemeWrapper contextoPtBr = new ContextThemeWrapper(this, R.style.Theme_SenacBeleza);
        contextoPtBr.applyOverrideConfiguration(configuration);
        DatePickerDialog seletor = new DatePickerDialog(contextoPtBr, (view, year, month, day) -> {
            binding.etDataNascimento.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year));
        }, hoje.get(Calendar.YEAR), hoje.get(Calendar.MONTH), hoje.get(Calendar.DAY_OF_MONTH));
        seletor.getDatePicker().setMaxDate(hoje.getTimeInMillis());
        seletor.setOnDismissListener(dialog -> Locale.setDefault(localeAnterior));
        seletor.show();
    }

    private void cadastrarUsuario() {
        if (binding.etNome.getText() == null || binding.etEmailRegister.getText() == null ||
            binding.etPhone.getText() == null || binding.etPasswordRegister.getText() == null ||
            binding.etConfirmPassword.getText() == null || binding.etDataNascimento.getText() == null) return;

        String nome = binding.etNome.getText().toString().trim();
        String email = binding.etEmailRegister.getText().toString().trim();
        String telefone = binding.etPhone.getText().toString().trim();
        String senha = binding.etPasswordRegister.getText().toString().trim();
        String confirmarSenha = binding.etConfirmPassword.getText().toString().trim();
        String dataNascimento = binding.etDataNascimento.getText().toString().trim();

        if (nome.isEmpty() || email.isEmpty() || telefone.isEmpty() || dataNascimento.isEmpty() || senha.isEmpty() || confirmarSenha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            Toast.makeText(this, "O e-mail deve conter '@' e '.'", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.contains(" ")) {
            Toast.makeText(this, "O e-mail não pode conter espaços", Toast.LENGTH_SHORT).show();
            return;
        }

        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String localPart = email.substring(0, atIndex);
            if (localPart.length() > 64) {
                Toast.makeText(this, "A parte do e-mail antes do '@' deve ter no máximo 64 caracteres", Toast.LENGTH_LONG).show();
                return;
            }
        }

        if (email.length() > 255) {
            Toast.makeText(this, "O e-mail deve ter no máximo 255 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nome.length() > 255) {
            Toast.makeText(this, "O nome deve ter no máximo 255 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        String telefoneLimpo = telefone.replaceAll("[^0-9]", "");
        if (telefoneLimpo.length() != 11) {
            Toast.makeText(this, "O telefone deve ter 11 dígitos no formato (XX) 9 XXXX-XXXX", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isStrongPassword(senha)) {
            Toast.makeText(this, "Senha fraca! Use pelo menos 8 caracteres com maiúscula, minúscula, número e caractere especial.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!senha.equals(confirmarSenha)) {
            Toast.makeText(this, "As senhas não coincidem", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnRegister.setEnabled(false);

        Executors.newSingleThreadExecutor().execute(() -> {
            Connection conexao = null;
            try {
                conexao = ConexaoMySQL.conectar();
                if (conexao != null) {
                    // Verificar se já existe usuário cadastrado com o mesmo e-mail
                    String sqlCheck = "SELECT id_usuario FROM usuario WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))";
                    PreparedStatement psCheck = conexao.prepareStatement(sqlCheck);
                    psCheck.setString(1, email);
                    ResultSet rsCheck = psCheck.executeQuery();
                    if (rsCheck.next()) {
                        rsCheck.close();
                        psCheck.close();
                        ConexaoMySQL.fecharConexao(conexao);
                        mostrarMensagem("Já existe um usuário cadastrado com o e-mail informado");
                        return;
                    }
                    rsCheck.close();
                    psCheck.close();

                    String sqlUsuario = "INSERT INTO usuario (email, nome_usuario, senha) VALUES (?, ?, ?)";
                    String sqlModelo = "INSERT INTO modelo (id_usuario, telefone, data_nascimento) VALUES (?, ?, ?)";
                    
                    try {
                        conexao.setAutoCommit(false); // Transação
                        
                        // 1. Criptografar a senha
                        String senhaCriptografada = BCrypt.hashpw(senha, BCrypt.gensalt());

                        // 2. Inserir na tabela usuario
                        PreparedStatement psUsuario = conexao.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS);
                        psUsuario.setString(1, email);
                        psUsuario.setString(2, nome);
                        psUsuario.setString(3, senhaCriptografada);

                        int affectedRows = psUsuario.executeUpdate();

                        if (affectedRows > 0) {
                            ResultSet generatedKeys = psUsuario.getGeneratedKeys();
                            if (generatedKeys.next()) {
                                int idUsuario = generatedKeys.getInt(1);
                                
                                // 3. Inserir na tabela modelo
                                PreparedStatement psModelo = conexao.prepareStatement(sqlModelo);
                                psModelo.setInt(1, idUsuario);
                                psModelo.setString(2, telefone);
                                String[] partesData = dataNascimento.split("/");
                                psModelo.setDate(3, java.sql.Date.valueOf(String.format(Locale.ROOT, "%04d-%02d-%02d",
                                        Integer.parseInt(partesData[2]), Integer.parseInt(partesData[1]), Integer.parseInt(partesData[0]))));
                                psModelo.executeUpdate();
                                psModelo.close();
                                
                                conexao.commit();
                                runOnUiThread(() -> {
                                    Toast.makeText(Cadastro.this, "Usuário cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                            }
                            generatedKeys.close();
                        } else {
                            conexao.rollback();
                            mostrarMensagem("Erro ao realizar cadastro");
                        }

                        psUsuario.close();

                    } catch (SQLException e) {
                        try { if (conexao != null) conexao.rollback(); } catch (SQLException ex) {}
                        Log.e(TAG, "Erro no banco de dados ao cadastrar usuário", e);
                        if (e.getErrorCode() == 1062 || (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate"))) {
                            mostrarMensagem("Já existe um usuário cadastrado com o e-mail informado");
                        } else {
                            mostrarMensagem("Erro ao realizar cadastro");
                        }
                    } finally {
                        ConexaoMySQL.fecharConexao(conexao);
                    }
                } else {
                    String erro = ConexaoMySQL.getLastError();
                    if (erro == null || erro.trim().isEmpty()) {
                        erro = "Verifique a conexão de rede ou as configurações do servidor";
                    }
                    Log.e(TAG, "Erro ao conectar ao banco de dados: " + erro);
                    mostrarMensagem("Erro ao conectar ao servidor. Tente novamente mais tarde.");
                }
            } catch (Throwable e) {
                Log.e(TAG, "Erro ao cadastrar usuário", e);
                mostrarMensagem("Erro ao realizar cadastro");
            } finally {
                runOnUiThread(() -> binding.btnRegister.setEnabled(true));
            }
        });
    }

    private boolean isStrongPassword(String password) {
        if (password.length() < 8) return false;
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    private void mostrarMensagem(String mensagem) {
        runOnUiThread(() -> {
            binding.btnRegister.setEnabled(true);
            Toast.makeText(Cadastro.this, mensagem, Toast.LENGTH_LONG).show();
        });
    }
}
