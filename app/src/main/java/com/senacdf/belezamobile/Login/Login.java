package com.senacdf.belezamobile.Login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.senacdf.belezamobile.Cadastro.Cadastro;
import com.senacdf.belezamobile.ConexaoMySQL;
import com.senacdf.belezamobile.MainActivity;
import com.senacdf.belezamobile.databinding.ActivityLoginBinding;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnLogin.setOnClickListener(v -> realizarLogin());

        binding.tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, Cadastro.class);
            startActivity(intent);
        });

        // Preenchimento automático do e-mail (Lembrar último e-mail)
        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String ultimoEmail = preferences.getString("last_email", "");
        if (!ultimoEmail.isEmpty()) {
            binding.etEmail.setText(ultimoEmail);
        }
    }

    private void realizarLogin() {
        if (binding.etEmail.getText() == null || binding.etPassword.getText() == null) return;

        String email = binding.etEmail.getText().toString().trim();
        String senha = binding.etPassword.getText().toString().trim();

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Connection conexao = ConexaoMySQL.conectar();
        if (conexao != null) {
            String sql = "SELECT * FROM usuario WHERE email = ?";
            try {
                PreparedStatement preparedStatement = conexao.prepareStatement(sql);
                preparedStatement.setString(1, email);

                ResultSet resultSet = preparedStatement.executeQuery();

                if (resultSet.next()) {
                    String senhaHashed = resultSet.getString("senha");

                    // Verificar a senha usando BCrypt
                    if (BCrypt.checkpw(senha, senhaHashed)) {
                        // Login com sucesso
                        String nomeUsuario = resultSet.getString("nome_usuario");
                        int idUsuario = resultSet.getInt("id_usuario");
                        
                        // Verificar se é instrutor (Admin)
                        int nivel = 1;
                        PreparedStatement psAdmin = conexao.prepareStatement("SELECT id_instrutor FROM instrutor WHERE id_usuario = ?");
                        psAdmin.setInt(1, idUsuario);
                        ResultSet rsAdmin = psAdmin.executeQuery();
                        if (rsAdmin.next()) {
                            nivel = 2;
                        }
                        rsAdmin.close(); psAdmin.close();

                        // Salvar dados do usuário
                        SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
                        SharedPreferences.Editor editor = preferences.edit();
                        editor.putInt("id_usuario", idUsuario);
                        editor.putString("nome_usuario", nomeUsuario);
                        editor.putInt("user_level", nivel); // Salvar nível localmente
                        editor.putString("last_email", email); // Lembrar e-mail para a próxima vez
                        editor.apply();

                        Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(Login.this, MainActivity.class);
                        startActivity(intent);
                        finish(); // Fecha a tela de login
                    } else {
                        // Falha na senha
                        Toast.makeText(this, "E-mail ou senha incorretos", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Usuário não encontrado
                    Toast.makeText(this, "E-mail ou senha incorretos", Toast.LENGTH_SHORT).show();
                }

                resultSet.close();
                preparedStatement.close();
                ConexaoMySQL.fecharConexao(conexao);

            } catch (SQLException e) {
                Toast.makeText(this, "Erro ao consultar banco de dados: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Erro ao conectar ao servidor", Toast.LENGTH_SHORT).show();
        }
    }
}